package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.auth.domain.UserLoginLog;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogCreateDto;
import com.zeeyeh.quyvera.auth.vo.UserLoginLogVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 用户登录记录转换器接口
 * @author Qinloren
 * @date 2026/11/22 21:20
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserLoginLogConvert {

    /**
     * 将用户登录记录创建请求参数对象转换为实体
     * @param dto 用户登录记录创建请求参数对象
     * @return 实体对象
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    UserLoginLog toEntity(UserLoginLogCreateDto dto);

    /**
     * 将实体对象转换为用户视图对象
     * @param userLoginLog 实体对象
     * @return 用户登录记录视图对象
     */
    UserLoginLogVo toVo(UserLoginLog userLoginLog);

    /**
     * 将用户登录记录实体列表转换为用户视图列表
     * @param userLoginLogs 实体视图列表
     * @return 用户登录记录视图列表
     */
    List<UserLoginLogVo> toVoList(List<UserLoginLog> userLoginLogs);
}
