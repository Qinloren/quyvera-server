package com.zeeyeh.quyvera.common.plugin.annotations;

import java.lang.annotation.*;

/**
 * 插件事件是否忽略参数。应用于单参数接口方法
 * @author Qinloren
 * @date 2026/11/29 15:02
 */
@Target({
        ElementType.METHOD
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PluginIgnoreParam {
}
