package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.auth.domain.UserRoleRel;
import com.zeeyeh.quyvera.auth.vo.UserRoleRelVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 用户-角色关联转换器接口
 * @author Qinloren
 * @date 2026/11/29 18:37
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserRoleRelConvert {

    /**
     * 将用户-角色关联实体对象转换为用户-角色关联视图对象
     * @param userRoleRel 用户-角色关联实体对象
     * @return 用户-角色关联视图对象
     */
    UserRoleRelVo toVo(UserRoleRel userRoleRel);

    /**
     * 将用户-角色关联实体列表转换为用户-角色关联视图列表
     * @param userRoleRels 用户-角色关联实体列表
     * @return 用户-角色关联视图列表
     */
    List<UserRoleRelVo> toVoList(List<UserRoleRel> userRoleRels);
}
