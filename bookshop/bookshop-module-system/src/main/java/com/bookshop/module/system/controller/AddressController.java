package com.bookshop.module.system.controller;

import com.bookshop.common.context.SecurityContext;
import com.bookshop.common.result.Result;
import com.bookshop.module.system.dto.AddressReq;
import com.bookshop.module.system.dto.AddressResp;
import com.bookshop.module.system.entity.UserAddress;
import com.bookshop.module.system.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Tag(name = "03. 用户-收货地址")
@RestController
@RequestMapping("/user/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService service;

    @Operation(summary = "地址列表")
    @GetMapping
    public Result<List<AddressResp>> list() {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(service.listByUser(uid).stream().map(this::toResp).collect(Collectors.toList()));
    }

    @Operation(summary = "新增地址")
    @PostMapping
    public Result<AddressResp> create(@Valid @RequestBody AddressReq req) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(toResp(service.create(uid, req)));
    }

    @Operation(summary = "修改地址")
    @PatchMapping("/{id}")
    public Result<AddressResp> update(@PathVariable Long id, @Valid @RequestBody AddressReq req) {
        Long uid = SecurityContext.requireUserId();
        return Result.ok(toResp(service.update(uid, id, req)));
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        service.delete(uid, id);
        return Result.ok();
    }

    @Operation(summary = "设为默认地址")
    @PatchMapping("/{id}/default")
    public Result<Void> setDefault(@PathVariable Long id) {
        Long uid = SecurityContext.requireUserId();
        service.setDefault(uid, id);
        return Result.ok();
    }

    private AddressResp toResp(UserAddress a) {
        return AddressResp.builder()
                .id(a.getId()).receiverName(a.getReceiverName())
                .receiverPhone(a.getReceiverPhone())
                .province(a.getProvince()).city(a.getCity()).district(a.getDistrict())
                .detail(a.getDetail()).isDefault(a.getIsDefault())
                .createdAt(a.getCreatedAt())
                .build();
    }
}
