package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.auth.domain.Permission;
import com.zeeyeh.quyvera.auth.dto.PermissionCreateDto;
import com.zeeyeh.quyvera.auth.vo.PermissionVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 权限转换器接口
 * @author Qinloren
 * @date 2026/11/30 13:31
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PermissionConvert {

    /**
     * 将权限创建请求参数转换为权限实体对象
     * @param dto 权限创建请求参数
     * @return 权限实体对象
     */
    Permission toEntity(PermissionCreateDto dto);

    /**
     * 将权限实体对象转换为权限视图对象
     * @param permission 权限实体对象
     * @return 权限视图对象
     */
    PermissionVo toVo(Permission permission);

    /**
     * 将权限实体对象列表转换为权限视图对象列表
     * @param permissions 权限实体对象列表
     * @return 权限视图对象列表
     */
    List<PermissionVo> toVoList(List<Permission> permissions);
}
