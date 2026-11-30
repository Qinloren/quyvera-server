package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.auth.domain.RolePermissionRel;
import com.zeeyeh.quyvera.auth.vo.RolePermissionRelVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 角色-权限关联转换器接口
 * @author Qinloren
 * @date 2026/11/30 16:09
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RolePermissionRelConvert {

    /**
     * 将角色-权限关联实体对象转换为角色-权限关联视图对象
     * @param rolePermissionRel 角色-权限关联实体对象
     * @return 角色-权限关联视图对象
     */
    RolePermissionRelVo toVo(RolePermissionRel rolePermissionRel);

    /**
     * 将角色-权限关联实体列表转换为角色-权限关联视图列表
     * @param rolePermissionRels 角色-权限关联实体列表
     * @return 角色-权限关联视图列表
     */
    List<RolePermissionRelVo> toVoList(List<RolePermissionRel> rolePermissionRels);
}
