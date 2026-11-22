package com.zeeyeh.quyvera.common.plugin.api;

import com.zeeyeh.quyvera.plugin.sdk.service.PluginApi;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.core.BridgeMethodResolver;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Qinloren
 * @date 2026/11/16 22:09
 */
@Component
public class PluginApiRegistry implements SmartInitializingSingleton {

    private final ConfigurableListableBeanFactory beanFactory;

    private final Map<String, PluginApiDefinition> definitions =
            new ConcurrentHashMap<>();

    public PluginApiRegistry(ConfigurableListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public void afterSingletonsInstantiated() {
        Map<String, PluginApiDefinition> registered = new LinkedHashMap<>();

        for (String beanName : beanFactory.getBeanDefinitionNames()) {

            if (beanName.startsWith("scopedTarget.")) {
                continue;
            }

            Class<?> beanType = beanFactory.getType(beanName, false);

            if (beanType == null) {
                continue;
            }

            Class<?> targetClass = ClassUtils.getUserClass(beanType);

            Map<Method, PluginApi> methods =
                    MethodIntrospector.selectMethods(
                            targetClass,
                            (MethodIntrospector.MetadataLookup<PluginApi>) method ->
                                    AnnotatedElementUtils.findMergedAnnotation(
                                            BridgeMethodResolver.findBridgedMethod(method),
                                            PluginApi.class
                                    )
                    );

            if (methods.isEmpty()) {
                continue;
            }

            // 只有真正声明了 PluginApi 的 Bean 才获取实例
            Object bean = beanFactory.getBean(beanName);

            for (Map.Entry<Method, PluginApi> entry : methods.entrySet()) {

                Method targetMethod =
                        BridgeMethodResolver.findBridgedMethod(entry.getKey());

                PluginApi annotation = entry.getValue();

                String apiName = annotation.value().trim();

                if (apiName.isEmpty()) {
                    throw new IllegalStateException(
                            "PluginApi 名称不能为空：" + targetMethod
                    );
                }

                if (!Modifier.isPublic(targetMethod.getModifiers())
                        || Modifier.isStatic(targetMethod.getModifiers())) {
                    throw new IllegalStateException(
                            "PluginApi 必须标注在 public 非 static 方法上："
                                    + targetMethod
                    );
                }

                String[] parameterNames = annotation.params();

                if (parameterNames.length != targetMethod.getParameterCount()) {
                    throw new IllegalStateException(
                            "PluginApi 参数名称数量与方法参数数量不一致："
                                    + apiName
                    );
                }

                for (String parameterName : parameterNames) {
                    if (parameterName == null || parameterName.isBlank()) {
                        throw new IllegalStateException(
                                "PluginApi 参数名称不能为空：" + apiName
                        );
                    }
                }

                if (java.util.Arrays.stream(parameterNames).distinct().count()
                        != parameterNames.length) {
                    throw new IllegalStateException(
                            "PluginApi 参数名称不能重复：" + apiName
                    );
                }

                Method invocableMethod;

                try {
                    invocableMethod =
                            AopUtils.selectInvocableMethod(
                                    targetMethod,
                                    bean.getClass()
                            );
                } catch (IllegalStateException exception) {
                    throw new IllegalStateException(
                            "PluginApi 方法无法通过 Spring Bean 代理调用："
                                    + apiName,
                            exception
                    );
                }

                PluginApiDefinition definition =
                        new PluginApiDefinition(
                                apiName,
                                bean,
                                invocableMethod,
                                parameterNames
                        );

                PluginApiDefinition previous =
                        registered.putIfAbsent(apiName, definition);

                if (previous != null) {
                    throw new IllegalStateException(
                            "重复注册 PluginApi：" + apiName
                    );
                }
            }
        }

        definitions.putAll(registered);
    }

    public PluginApiDefinition get(String apiName) {
        return definitions.get(apiName);
    }

    public Map<String, PluginApiDefinition> getAll() {
        return Map.copyOf(definitions);
    }
}
