package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.PermissionRef;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * @author Qinloren
 * @date 2026/11/30 16:20
 */
@Component
public class PermissionRefConverter implements Converter<String, PermissionRef> {
    @Override
    public @Nullable PermissionRef convert(String source) {
        return PermissionRef.parse(source);
    }
}
