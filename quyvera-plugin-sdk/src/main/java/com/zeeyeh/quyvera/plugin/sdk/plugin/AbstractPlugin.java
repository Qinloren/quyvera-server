package com.zeeyeh.quyvera.plugin.sdk.plugin;

import com.zeeyeh.quyvera.plugin.sdk.model.entity.PluginMeta;
import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.EventRegistry;
import com.zeeyeh.quyvera.plugin.sdk.extension.PluginExtensionRegistry;
import com.zeeyeh.quyvera.plugin.sdk.http.PluginHttpRegistry;
import com.zeeyeh.quyvera.plugin.sdk.service.PluginServiceInvoker;
import lombok.Data;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.*;

/**
 * 项目插件抽象类
 *
 * @author Qinloren
 * @date 2026/10/25 17:59
 */
@Data
public abstract class AbstractPlugin {
    /**
     * 插件程序运行时目录
     */
    private File runtimeFolder;

    /**
     * 插件元数据信息
     */
    private PluginMeta pluginMeta;
    private String pluginName;
    private EventRegistry eventRegistry;
    private PluginServiceInvoker serviceRegistry;
    private PluginServiceInvoker serviceInvoker;
    private PluginExtensionRegistry extensionRegistry;
    private PluginHttpRegistry httpRegistry;

    public AbstractPlugin(File runtimeFolder) {
        this.runtimeFolder = runtimeFolder;
    }

    public final void attachMeta(PluginMeta meta) {
        if (this.pluginMeta != null) {
            throw new IllegalStateException("插件元数据重复注入: " + pluginName());
        }
        this.pluginMeta = Objects.requireNonNull(meta, "meta");
    }

    /**
     * 插件名，未注入元数据时退化为运行时目录名
     * @return 插件名
     */
    public final String pluginName() {
        String name = this.pluginName;
        if (name != null) {
            return name;
        }
        PluginMeta meta = this.pluginMeta;
        return meta == null ? null : meta.getName();
    }

    /**
     * 获取插件国际化目录
     * @return 插件国际化目录
     */
    public final File getLocaleFolder() {
        return new File(runtimeFolder, "locale");
    }

    /**
     * 获取插件配置目录
     * @return 插件配置目录
     */
    public final File getConfigFolder() {
        return new File(runtimeFolder, "config");
    }

    /**
     * 获取插件数据目录
     * @return 插件数据目录
     */
    public final File getDataFolder() {
        return new File(runtimeFolder, "data");
    }

    /**
     * 声明本插件对外暴露、允许被远程触发的事件类型
     * <p>
     * 插件服务加载插件后会遍历本方法返回值，把这些类型登记到远程分发器上，
     * 从而允许其他微服务通过 gRPC 触发。默认不暴露任何类型；
     * 需要被远程触发的事件重写本方法即可，无需依赖任何中间件类型。
     *
     * @return 对外暴露的事件类型，默认空列表
     */
    public List<Class<? extends Event>> remoteEventTypes() {
        return Collections.emptyList();
    }

    /**
     * 对外暴露的事件逻辑名，默认取类全限定名
     * <p>
     * 其他微服务通过这个名称触发事件，建议重写为稳定的业务名（如 {@code order.created}），
     * 这样重构包名或类名不会破坏调用方契约。
     *
     * @param eventType 事件类型
     * @return 逻辑事件名
     */
    public String remoteEventName(Class<? extends Event> eventType) {
        return eventType.getName();
    }

    /**
     * 插件初始化时执行
     */
    public abstract void init();

    /**
     * 插件加载时执行
     */
    public abstract void load();

    /**
     * 插件卸载时执行
     */
    public abstract void unload();

    /**
     * 获取资源读取流
     * @param path 资源路径
     * @return 资源读取流
     */
    public InputStream getResource(String path) {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path);
        if (inputStream == null) {
            throw new IllegalArgumentException("插件资源 %s 不存在".formatted(path));
        }
        return inputStream;
    }

    /**
     * 获取资源url
     * @param path 资源路径
     * @return 资源url
     */
    public URL getResourceUrl(String path) {
        URL url = getClass().getClassLoader().getResource(path);
        if (url == null) {
            throw new IllegalArgumentException("插件资源 %s 不存在".formatted(path));
        }
        return url;
    }

    /**
     * 获取资源url列表
     * @param path 资源路径
     * @return 资源url列表
     * @throws IOException 读取失败
     */
    public Enumeration<URL> getResourceUrls(String path) throws IOException {
        Enumeration<URL> urls = getClass().getClassLoader().getResources(path);
        if (urls == null) {
            throw new IllegalArgumentException("插件资源 %s 不存在".formatted(path));
        }
        return urls;
    }

    @Override
    public String toString() {
        return pluginMeta == null ? pluginName() : pluginMeta.getFullName();
    }

    public final void attachEventRegistry(EventRegistry eventRegistry) {
        Objects.requireNonNull(eventRegistry, "eventRegistry");
        if (this.eventRegistry != null) {
            throw new IllegalStateException("插件 %s 事件注册器重复绑定".formatted(pluginName()));
        }
        this.eventRegistry = eventRegistry;
    }

    protected final EventRegistry events() {
        if (eventRegistry == null) {
            throw new IllegalStateException("插件 %s 事件注册器尚未初始化".formatted(pluginName()));
        }
        return eventRegistry;
    }

    public final void attachServiceInvoker(PluginServiceInvoker serviceInvoker) {
        if (this.serviceInvoker != null) {
            throw new IllegalStateException("插件服务调用器已注入");
        }
        this.serviceInvoker = serviceInvoker;
    }

    public final <T> T invoke(String api, Map<String, Object> params, Type returnType) {
        if (serviceInvoker == null) {
            throw new IllegalStateException("插件服务调用器未注入");
        }
        return serviceInvoker.invoke(api, params, returnType);
    }

    public final <T> T invoke(String api, Map<String, Object> params, Class<T> returnType) {
        if (serviceInvoker == null) {
            throw new IllegalStateException("插件服务调用器未注入");
        }
        return serviceInvoker.invoke(api, params, returnType);
    }

    public final Object invoke(String api, Type returnType) {
        return invoke(api, Map.of(), returnType);
    }

    public final <T> T invoke(String api, Class<T> returnType) {
        return invoke(api, Map.of(), returnType);
    }

    public final void attachExtensionRegistry(
            PluginExtensionRegistry extensionRegistry
    ) {
        this.extensionRegistry = extensionRegistry;
    }

    protected final PluginExtensionRegistry extensions() {
        if (extensionRegistry == null) {
            throw new IllegalStateException("插件扩展注册器尚未初始化");
        }

        return extensionRegistry;
    }
    /**
     * 注入插件 HTTP 路由注册器
     *
     * @param httpRegistry HTTP 路由注册器
     */
    public final void attachHttpRegistry(
            PluginHttpRegistry httpRegistry
    ) {
        Objects.requireNonNull(
                httpRegistry,
                "httpRegistry"
        );
        if (this.httpRegistry != null) {
            throw new IllegalStateException(
                    "插件 %s HTTP 注册器重复绑定"
                            .formatted(pluginName())
            );
        }
        this.httpRegistry = httpRegistry;
    }

    /**
     * 获取插件 HTTP 路由注册器
     *
     * @return HTTP 路由注册器
     */
    protected final PluginHttpRegistry http() {
        if (httpRegistry == null) {
            throw new IllegalStateException(
                    "插件 %s HTTP 注册器尚未初始化"
                            .formatted(pluginName())
            );
        }

        return httpRegistry;
    }
}
