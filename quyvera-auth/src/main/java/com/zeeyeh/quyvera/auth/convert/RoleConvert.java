package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.auth.domain.Role;
import com.zeeyeh.quyvera.auth.dto.RoleCreateDto;
import com.zeeyeh.quyvera.auth.vo.RoleVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 角色转换器接口
 * @author Qinloren
 * @date 2026/11/29 16:06
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoleConvert {

    /**
     * 将角色创建请求参数转换为角色实体对象
     * @param dto 角色创建请求参数
     * @return 角色实体对象
     */
    Role toEntity(RoleCreateDto dto);

    /**
     * 将角色实体对象转换为角色视图对象
     * @param role 角色实体对象
     * @return 角色视图对象
     */
    RoleVo toVo(Role role);

    /**
     * 将角色实体列表转换为角色视图列表
     * @param roles 角色实体列表
     * @return 角色视图列表
     */
    List<RoleVo> toVoList(List<Role> roles);
}
