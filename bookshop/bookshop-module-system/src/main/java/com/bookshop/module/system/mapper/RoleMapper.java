package com.bookshop.module.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookshop.module.system.entity.Role;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /** 查一个用户的所有角色编码。简单关联,阶段 2 只返回 List<String> 即可。 */
    @org.apache.ibatis.annotations.Select(
            "SELECT r.code FROM t_role r JOIN t_user_role ur ON ur.role_id = r.id " +
            "WHERE ur.user_id = #{userId} AND r.deleted = 0")
    java.util.List<String> listRoleCodesByUserId(@org.apache.ibatis.annotations.Param("userId") Long userId);
}
