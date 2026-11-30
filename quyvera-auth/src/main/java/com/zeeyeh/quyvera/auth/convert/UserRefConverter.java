package com.zeeyeh.quyvera.auth.convert;

import com.zeeyeh.quyvera.plugin.sdk.event.permission.domain.UserRef;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * @author Qinloren
 * @date 2026/11/29 20:14
 */
@Component
public class UserRefConverter implements Converter<String, UserRef> {
    @Override
    public @Nullable UserRef convert(String source) {
        return UserRef.parse(source);
    }
}
