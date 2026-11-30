package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.RoleRef;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * @author Qinloren
 * @date 2026/11/29 20:16
 */
@Component
public class RoleRefConverter implements Converter<String, RoleRef> {
    @Override
    public @Nullable RoleRef convert(String source) {
        return RoleRef.parse(source);
    }
}
