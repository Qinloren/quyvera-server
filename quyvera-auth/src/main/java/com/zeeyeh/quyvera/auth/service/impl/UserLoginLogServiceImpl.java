package com.zeeyeh.quyvera.auth.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.zeeyeh.quyvera.auth.convert.UserLoginLogConvert;
import com.zeeyeh.quyvera.auth.domain.UserLoginLog;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogCreateDto;
import com.zeeyeh.quyvera.auth.dto.UserLoginLogPageQueryDto;
import com.zeeyeh.quyvera.auth.enums.AuthErrorCode;
import com.zeeyeh.quyvera.auth.mapper.UserLoginLogMapper;
import com.zeeyeh.quyvera.auth.service.UserLoginLogService;
import com.zeeyeh.quyvera.auth.vo.UserLoginLogVo;
import com.zeeyeh.quyvera.common.core.entity.PageResult;
import com.zeeyeh.quyvera.common.core.utils.BusinessAsserts;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginApi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 登录历史业务接口实现
 * @author Qinloren
 * @date  2026-10-23 23:40:26
 */
@Service
public class UserLoginLogServiceImpl extends ServiceImpl<UserLoginLogMapper, UserLoginLog>
    implements UserLoginLogService{

    private final UserLoginLogConvert userLoginLogConvert;
    private final Snowflake snowflake;

    public UserLoginLogServiceImpl(UserLoginLogConvert userLoginLogConvert, Snowflake snowflake) {
        this.userLoginLogConvert = userLoginLogConvert;
        this.snowflake = snowflake;
    }

    @PluginApi(value = "userLoginLog.createLoginLog", params = {"dto"})
    @Override
    public void createLoginLog(UserLoginLogCreateDto dto) {
        BusinessAsserts.check(!StringUtils.isBlank(dto.getLoginType()), AuthErrorCode.AUTH_LOGIN_TYPE_NOT_NULL);
        UserLoginLog userLoginLog = userLoginLogConvert.toEntity(dto);
        userLoginLog.setId(snowflake.nextId());
        userLoginLog.setCreateTime(LocalDateTime.now());
        this.save(userLoginLog);
        userLoginLogConvert.toVo(userLoginLog);
    }

    @PluginApi(value = "userLoginLog.pageQuery", params = {"dto"})
    @Override
    public PageResult<UserLoginLogVo> pageQuery(UserLoginLogPageQueryDto dto) {
        int pageNumber = Math.max(0, dto.getPage() - 1);
        Page<UserLoginLog> page = Page.of(pageNumber, dto.getSize());
        page.addOrder(OrderItem.asc(dto.getSort()));
        Page<UserLoginLog> userLoginLogPage = this.lambdaQuery()
                .eq(dto.getId() != null, UserLoginLog::getId, dto.getId())
                .eq(dto.getUserId() != null, UserLoginLog::getUserId, dto.getUserId())
                .like(StringUtils.isNotBlank(dto.getLoginType()), UserLoginLog::getLoginType, dto.getLoginType())
                .like(StringUtils.isNotBlank(dto.getIp()), UserLoginLog::getId, dto.getId())
                .like(StringUtils.isNotBlank(dto.getLocation()), UserLoginLog::getLocation, dto.getLocation())
                .like(StringUtils.isNotBlank(dto.getDevice()), UserLoginLog::getDevice, dto.getDevice())
                .eq(dto.getStatus() != null, UserLoginLog::getStatus, dto.getStatus())
                .like(StringUtils.isNotBlank(dto.getFailReason()), UserLoginLog::getFailReason, dto.getFailReason())
                .ge(dto.getCreateTimeStart() != null, UserLoginLog::getCreateTime, dto.getCreateTimeStart())
                .le(dto.getCreateTimeEnd() != null, UserLoginLog::getCreateTime, dto.getCreateTimeEnd())
                .page(page);
        List<UserLoginLog> list = userLoginLogPage.getRecords();
        List<UserLoginLogVo> result = userLoginLogConvert.toVoList(list);
        return new PageResult<>(
                result,
                userLoginLogPage.getCurrent(),
                userLoginLogPage.getSize(),
                userLoginLogPage.getTotal(),
                userLoginLogPage.getPages(),
                userLoginLogPage.getCurrent() == 0,
                userLoginLogPage.getCurrent() == userLoginLogPage.getTotal(),
                userLoginLogPage.hasPrevious(),
                userLoginLogPage.hasNext()
        );
    }
}




