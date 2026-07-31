package com.bookshop.module.order.service;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookshop.common.constants.Constants;
import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.exception.BizException;
import com.bookshop.common.result.ResultCode;
import com.bookshop.module.order.config.MqConfig;
import com.bookshop.module.order.dto.OrderCreateReq;
import com.bookshop.module.order.dto.OrderItemResp;
import com.bookshop.module.order.dto.OrderResp;
import com.bookshop.module.order.entity.Order;
import com.bookshop.module.order.entity.OrderItem;
import com.bookshop.module.order.entity.OrderLog;
import com.bookshop.module.order.enums.OrderStatus;
import com.bookshop.module.order.mapper.OrderItemMapper;
import com.bookshop.module.order.mapper.OrderLogMapper;
import com.bookshop.module.order.mapper.OrderMapper;
import com.bookshop.module.product.entity.BookSku;
import com.bookshop.module.product.mapper.BookSkuMapper;
import com.bookshop.module.system.entity.User;
import com.bookshop.module.system.entity.UserAddress;
import com.bookshop.module.system.mapper.UserAddressMapper;
import com.bookshop.module.system.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final OrderLogMapper orderLogMapper;
    private final UserAddressMapper addressMapper;
    private final BookSkuMapper skuMapper;
    private final UserMapper userMapper;
    private final CartService cartService;
    private final StockService stockService;
    @Autowired(required = false)
    private RabbitTemplate rabbit;
    /** 可选,避免循环依赖;marketing 模块未引入时为 null */
    @Autowired(required = false)
    @Lazy
    private com.bookshop.module.marketing.service.CouponService couponService;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper, OrderLogMapper orderLogMapper,
                        UserAddressMapper addressMapper, BookSkuMapper skuMapper, UserMapper userMapper,
                        CartService cartService, StockService stockService) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.orderLogMapper = orderLogMapper;
        this.addressMapper = addressMapper;
        this.skuMapper = skuMapper;
        this.userMapper = userMapper;
        this.cartService = cartService;
        this.stockService = stockService;
    }

    /** 下单:购物车 → 校验地址/SKU/库存 → 预扣 → 写订单 → 启动延时关单 */
    @Transactional
    public OrderResp create(Long userId, OrderCreateReq req) {
        if (req == null || req.getAddressId() == null) {
            throw BizException.of(ResultCode.BAD_REQUEST, "收货地址必填");
        }
        UserAddress addr = addressMapper.selectById(req.getAddressId());
        if (addr == null || !addr.getUserId().equals(userId)) {
            throw BizException.of(ResultCode.ADDRESS_NOT_FOUND);
        }
        List<Map<String, Object>> cart = cartService.list();
        List<Map<String, Object>> items = req.getCheckedOnly()
                ? cart.stream().filter(m -> Integer.valueOf(1).equals(m.get("checked"))).toList()
                : cart;
        if (items.isEmpty()) throw BizException.of(ResultCode.CART_EMPTY);

        // 单 SKU 上限 99,总数上限 50(防止大数攻击 / 价格溢出)
        final int MAX_PER_SKU = 99;
        final int MAX_TOTAL_ITEMS = 50;
        int totalItems = 0;
        for (Map<String, Object> it : items) {
            int qty = ((Number) it.get("qty")).intValue();
            if (qty <= 0) throw BizException.of(ResultCode.BAD_REQUEST, "数量必须 > 0");
            if (qty > MAX_PER_SKU) throw BizException.of(ResultCode.BAD_REQUEST, "单 SKU 上限 " + MAX_PER_SKU);
            totalItems += qty;
            if (totalItems > MAX_TOTAL_ITEMS) throw BizException.of(ResultCode.BAD_REQUEST, "总件数超限");
        }

        // 二次校验库存(预扣失败的 SKU 集中报错)
        List<Map<String, Object>> deducted = new ArrayList<>();
        try {
            for (Map<String, Object> it : items) {
                Long skuId = ((Number) it.get("skuId")).longValue();
                int qty = ((Number) it.get("qty")).intValue();
                boolean ok = stockService.tryDeduct(skuId, qty);
                if (!ok) {
                    // 立即回滚已扣的
                    for (Map<String, Object> d : deducted) {
                        stockService.release(((Number) d.get("skuId")).longValue(), ((Number) d.get("qty")).intValue());
                    }
                    throw BizException.of(ResultCode.STOCK_NOT_ENOUGH,
                            "SKU " + skuId + " 库存不足");
                }
                deducted.add(it);
            }

            // 计算金额并写订单
            BigDecimal total = BigDecimal.ZERO;
            Order order = new Order();
            order.setOrderNo(IdUtil.fastSimpleUUID());
            order.setUserId(userId);
            order.setAddressId(addr.getId());
            order.setReceiverName(addr.getReceiverName());
            order.setReceiverPhone(addr.getReceiverPhone());
            order.setProvince(addr.getProvince());
            order.setCity(addr.getCity());
            order.setDistrict(addr.getDistrict());
            order.setDetail(addr.getDetail());
            order.setStatus(OrderStatus.PENDING.name());
            order.setFreight(BigDecimal.ZERO);
            order.setRemark(req.getRemark() == null ? "" : req.getRemark());
            order.setCreatedAt(LocalDateTime.now());
            orderMapper.insert(order);

            for (Map<String, Object> it : deducted) {
                Long skuId = ((Number) it.get("skuId")).longValue();
                Long bookId = ((Number) it.get("bookId")).longValue();
                int qty = ((Number) it.get("qty")).intValue();
                BigDecimal price = new BigDecimal(String.valueOf(it.get("price")));
                BookSku sku = skuMapper.selectById(skuId);
                BigDecimal amount = price.multiply(BigDecimal.valueOf(qty));
                total = total.add(amount);

                OrderItem item = new OrderItem();
                item.setOrderId(order.getId());
                item.setBookId(bookId);
                item.setSkuId(skuId);
                item.setBookTitle(String.valueOf(it.get("title")));
                item.setSkuBinding(sku == null ? "" : sku.getBinding());
                item.setCover(String.valueOf(it.get("cover")));
                item.setPrice(price);
                item.setQuantity(qty);
                item.setAmount(amount);
                orderItemMapper.insert(item);
            }
            order.setTotalAmount(total);
            order.setPayAmount(total);

            // 营销:VIP 折扣 + 优惠券
            BigDecimal pay = total;
            BigDecimal discount = BigDecimal.ZERO;
            if (couponService != null) {
                User u = userMapper.selectById(userId);
                discount = couponService.vipDiscount(pay, u == null ? 0 : u.getVipLevel());
                if (discount.signum() > 0) {
                    order.setVipDiscount(discount);
                    pay = pay.subtract(discount);
                }
                if (req.getCouponCode() != null && !req.getCouponCode().isBlank()) {
                    // 简化:couponCode 实际是 userCouponId
                    try {
                        Long ucId = Long.valueOf(req.getCouponCode());
                        BigDecimal off = couponService.applyCoupon(pay, ucId, userId);
                        if (off.signum() > 0) {
                            order.setUserCouponId(ucId);
                            pay = pay.subtract(off);
                            discount = discount.add(off);
                        }
                    } catch (BizException ignored) {
                        // 校验失败视为不使用优惠券,继续下单
                    } catch (Exception ignored) {}
                }
            }
            order.setDiscountAmount(discount);
            order.setPayAmount(pay);
            orderMapper.updateById(order);

            // 写日志
            OrderLog orderLog = new OrderLog();
            orderLog.setOrderId(order.getId());
            orderLog.setToStatus(OrderStatus.PENDING.name());
            orderLog.setOperator("user:" + userId);
            orderLog.setMemo("下单");
            orderLog.setCreatedAt(LocalDateTime.now());
            orderLogMapper.insert(orderLog);

            // 启动延时关单(30 分钟)。RabbitMQ 不可用则跳过(本地测试环境)
            if (rabbit != null) {
                try {
                    rabbit.convertAndSend(MqConfig.EX_DELAY, MqConfig.RK_CLOSE,
                            order.getId(),
                            msg -> {
                                msg.getMessageProperties().setHeader("x-delay", 30 * 60 * 1000);
                                return msg;
                            });
                } catch (Exception e) {
                    log.warn("[RMQ] delay send fail (test env?): {}", e.getMessage());
                }
            }

            // 清理已结算的购物车项
            cartService.clearChecked();

            return detail(order.getId(), userId);
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("create order fail", e);
            // 回滚库存
            for (Map<String, Object> d : deducted) {
                stockService.release(((Number) d.get("skuId")).longValue(), ((Number) d.get("qty")).intValue());
            }
            throw e;
        }
    }

    public OrderResp detail(Long orderId, Long userId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) {
            throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        }
        List<OrderItem> list = orderItemMapper.listByOrder(orderId);
        return toResp(o, list);
    }

    public List<OrderResp> list(Long userId) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
                        .orderByDesc(Order::getId));
        List<OrderResp> out = new ArrayList<>();
        for (Order o : orders) {
            out.add(toResp(o, orderItemMapper.listByOrder(o.getId())));
        }
        return out;
    }

    /** 模拟支付(阶段 4)→ 真正把库存从 MySQL 扣掉 */
    @Transactional
    public synchronized OrderResp pay(Long userId, Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        // CAS:仅 PENDING → PAID;并发双花直接拒
        if (!OrderStatus.PENDING.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_ALREADY_PAID, "订单非待支付状态");
        }
        List<OrderItem> items = orderItemMapper.listByOrder(orderId);
        for (OrderItem it : items) {
            BookSku sku = skuMapper.selectById(it.getSkuId());
            if (sku == null) throw BizException.of(ResultCode.NOT_FOUND, "SKU 不存在");
            if (sku.getStockNum() < it.getQuantity()) {
                // 退还预扣、撤单
                stockService.release(it.getSkuId(), it.getQuantity());
                markStatus(o, OrderStatus.CANCELED, "支付时库存不足,自动取消");
                throw BizException.of(ResultCode.STOCK_NOT_ENOUGH, "已退款并取消");
            }
            sku.setStockNum(sku.getStockNum() - it.getQuantity());
            sku.setSales((sku.getSales() == null ? 0 : sku.getSales()) + it.getQuantity());
            skuMapper.updateById(sku);
        }

        o.setStatus(OrderStatus.PAID.name());
        o.setPaidAt(LocalDateTime.now());
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.PAID, "用户支付成功");

        // 营销: 积分 + 优惠券标记
        if (couponService != null) {
            try {
                int points = couponService.pointsFromAmount(o.getPayAmount());
                User u = userMapper.selectById(userId);
                if (u != null) {
                    u.setPoints((u.getPoints() == null ? 0 : u.getPoints()) + points);
                    userMapper.updateById(u);
                }
            } catch (Exception ignored) {}
            try {
                if (o.getUserCouponId() != null) couponService.markUsed(o.getUserCouponId(), orderId);
            } catch (Exception ignored) {}
        }
        return detail(orderId, userId);
    }

    /** 用户主动取消未支付订单 */
    @Transactional
    public void cancel(Long userId, Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.PENDING.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单非待支付,无法取消");
        }
        List<OrderItem> items = orderItemMapper.listByOrder(orderId);
        for (OrderItem it : items) {
            stockService.release(it.getSkuId(), it.getQuantity());
        }
        markStatus(o, OrderStatus.CANCELED, "用户主动取消");
        o.setStatus(OrderStatus.CANCELED.name());
        o.setClosedAt(LocalDateTime.now());
        orderMapper.updateById(o);
    }

    /** 由消费者驱动,把超时订单关闭 */
    @Transactional
    public void closeIfPending(Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) return;
        if (!OrderStatus.PENDING.name().equals(o.getStatus())) return;
        List<OrderItem> items = orderItemMapper.listByOrder(orderId);
        for (OrderItem it : items) {
            stockService.release(it.getSkuId(), it.getQuantity());
        }
        markStatus(o, OrderStatus.CANCELED, "30 分钟未支付自动关单");
        o.setStatus(OrderStatus.CANCELED.name());
        o.setClosedAt(LocalDateTime.now());
        orderMapper.updateById(o);
    }

    /** 用户确认收货 */
    @Transactional
    public void userConfirm(Long userId, Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.SHIPPED.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单未发货,无法确认");
        }
        o.setStatus(OrderStatus.COMPLETED.name());
        o.setCompletedAt(LocalDateTime.now());
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.COMPLETED, "用户确认收货");
    }

    /** 用户发起退款 */
    @Transactional
    public void requestRefund(Long userId, Long orderId, String reason) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.PAID.name().equals(o.getStatus()) && !OrderStatus.SHIPPED.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单当前状态不允许退款");
        }
        o.setStatus(OrderStatus.REFUNDING.name());
        o.setRefundReason(reason);
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.REFUNDING, "用户申请退款:" + reason);
    }

    /** 物流查询(此处返回订单自有字段;真实环境可调用第三方) */
    public Map<String, String> logistics(Long userId, Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        Map<String, String> res = new LinkedHashMap<>();
        res.put("status", o.getStatus());
        res.put("carrier", o.getCarrier() == null ? "未发货" : o.getCarrier());
        res.put("trackingNo", o.getTrackingNo() == null ? "-" : o.getTrackingNo());
        res.put("shippedAt", o.getShippedAt() == null ? "" : o.getShippedAt().toString());
        return res;
    }

    private void markStatus(Order o, OrderStatus to, String memo) {
        OrderLog lg = new OrderLog();
        lg.setOrderId(o.getId());
        lg.setFromStatus(o.getStatus());
        lg.setToStatus(to.name());
        lg.setOperator("system");
        lg.setMemo(memo);
        lg.setCreatedAt(LocalDateTime.now());
        orderLogMapper.insert(lg);
    }

    // ============================ Admin ============================

    public List<OrderResp> adminList(String status, String orderNo) {
        LambdaQueryWrapper<Order> w = new LambdaQueryWrapper<Order>()
                .orderByDesc(Order::getId);
        if (status != null && !status.isBlank()) w.eq(Order::getStatus, status);
        if (orderNo != null && !orderNo.isBlank()) w.like(Order::getOrderNo, orderNo);
        List<Order> orders = orderMapper.selectList(w);
        List<OrderResp> out = new ArrayList<>();
        for (Order o : orders) {
            out.add(toResp(o, orderItemMapper.listByOrder(o.getId())));
        }
        return out;
    }

    public OrderResp adminDetail(Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        return toResp(o, orderItemMapper.listByOrder(orderId));
    }

    @Transactional
    public void ship(Long orderId, String carrier, String trackingNo) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.PAID.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单未支付,无法发货");
        }
        o.setCarrier(carrier);
        o.setTrackingNo(trackingNo);
        o.setShippedAt(LocalDateTime.now());
        o.setStatus(OrderStatus.SHIPPED.name());
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.SHIPPED, "已发货:" + carrier + " " + trackingNo);
    }

    @Transactional
    public void complete(Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.SHIPPED.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单未发货,无法确认收货");
        }
        o.setStatus(OrderStatus.COMPLETED.name());
        o.setCompletedAt(LocalDateTime.now());
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.COMPLETED, "已确认收货");
    }

    @Transactional
    public void approveRefund(Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.REFUNDING.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单非退款中");
        }
        // 实际库存 / 销量回退
        List<OrderItem> items = orderItemMapper.listByOrder(orderId);
        for (OrderItem it : items) {
            BookSku sku = skuMapper.selectById(it.getSkuId());
            if (sku != null) {
                sku.setStockNum(sku.getStockNum() + it.getQuantity());
                sku.setSales(Math.max(0, (sku.getSales() == null ? 0 : sku.getSales()) - it.getQuantity()));
                skuMapper.updateById(sku);
            }
        }
        o.setStatus(OrderStatus.REFUNDED.name());
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.REFUNDED, "管理员批准退款");
    }

    @Transactional
    public void rejectRefund(Long orderId, String reason) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (!OrderStatus.REFUNDING.name().equals(o.getStatus())) {
            throw BizException.of(ResultCode.ORDER_STATUS_INVALID, "订单非退款中");
        }
        o.setStatus(OrderStatus.PAID.name());
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.PAID, "退款被拒:" + (reason == null ? "" : reason));
    }

    @Transactional
    public void adminCancel(Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null) throw BizException.of(ResultCode.NOT_FOUND, "订单不存在");
        if (OrderStatus.PENDING.name().equals(o.getStatus())) {
            List<OrderItem> items = orderItemMapper.listByOrder(orderId);
            for (OrderItem it : items) stockService.release(it.getSkuId(), it.getQuantity());
        }
        o.setStatus(OrderStatus.CANCELED.name());
        o.setClosedAt(LocalDateTime.now());
        orderMapper.updateById(o);
        markStatus(o, OrderStatus.CANCELED, "管理员取消");
    }

    private OrderResp toResp(Order o, List<OrderItem> items) {
        List<OrderItemResp> itemResps = items.stream().map(it -> OrderItemResp.builder()
                .id(it.getId()).bookId(it.getBookId()).skuId(it.getSkuId())
                .bookTitle(it.getBookTitle()).skuBinding(it.getSkuBinding())
                .cover(it.getCover()).price(it.getPrice()).quantity(it.getQuantity())
                .amount(it.getAmount()).build()).toList();
        return OrderResp.builder()
                .id(o.getId()).orderNo(o.getOrderNo()).status(o.getStatus())
                .totalAmount(o.getTotalAmount()).payAmount(o.getPayAmount()).freight(o.getFreight())
                .receiverName(o.getReceiverName()).receiverPhone(o.getReceiverPhone())
                .province(o.getProvince()).city(o.getCity()).district(o.getDistrict()).detail(o.getDetail())
                .createdAt(o.getCreatedAt()).paidAt(o.getPaidAt()).closedAt(o.getClosedAt())
                .remark(o.getRemark()).items(itemResps).build();
    }
}
