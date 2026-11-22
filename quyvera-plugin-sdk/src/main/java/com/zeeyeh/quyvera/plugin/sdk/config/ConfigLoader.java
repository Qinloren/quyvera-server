package com.zeeyeh.quyvera.plugin.sdk.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONReader;
import de.marhali.json5.Json5;
import de.marhali.json5.Json5Element;
import de.marhali.json5.config.DuplicateKeyStrategy;
import de.marhali.json5.config.Json5Options;

import java.io.*;
import java.nio.charset.StandardCharsets;

/**
 * 配置加载器
 * @author Qinloren
 * @date 2026/11/17 12:28
 */
public final class ConfigLoader {

    private static final Json5 JSON_5 = Json5.builder(builder -> builder
            .parseComments()
            .duplicateKeyStrategy(DuplicateKeyStrategy.UNIQUE)
            .build());

    private ConfigLoader() {
    }

    public static <T> T load(InputStream in, Class<T> type) {
        return load(new InputStreamReader(in, StandardCharsets.UTF_8), type);
    }

    public static <T> T load(Reader reader, Class<T> type) {
        Json5Element root;

        try (reader) {
            root = JSON_5.parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        return convert(root, type);
    }

    public static <T> T load(String content, Class<T> type) {
        return convert(JSON_5.parse(content), type);
    }

    /**
     * JSON5 字符串 -> Fastjson2 JSONObject
     */
    public static JSONObject toJsonObject(String json5Content) {
        return JSON.parseObject(
                stringify(JSON_5.parse(json5Content)),
                JSONReader.Feature.AllowUnQuotedFieldNames
        );
    }

    /**
     * JSON5 输入流（UTF-8） -> Fastjson2 JSONObject
     */
    public static JSONObject toJsonObject(InputStream in) {
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return JSON.parseObject(
                    stringify(JSON_5.parse(reader)),
                    JSONReader.Feature.AllowUnQuotedFieldNames
            );
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * JSON5 Element -> 字符串
     */
    private static String stringify(Json5Element root) {
        if (root == null) {
            throw new IllegalStateException("json5 内容为空");
        }

        return root.toString(Json5Options.DEFAULT);
    }

    /**
     * JSON5 -> Java 对象
     */
    private static <T> T convert(Json5Element root, Class<T> type) {
        return JSON.parseObject(
                stringify(root),
                type,
                JSONReader.Feature.AllowUnQuotedFieldNames
        );
    }
}