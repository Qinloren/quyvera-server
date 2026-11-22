package com.zeeyeh.quyvera.plugin.sdk.extension;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author Qinloren
 * @date 2026/11/17 10:11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PluginExtensionResult {

    private String extensionId;

    private String name;

    /**
     * 扩展声明的返回类型。
     */
    private String resultType;

    /**
     * JSON 格式的执行结果。
     */
    private String resultJson;
}