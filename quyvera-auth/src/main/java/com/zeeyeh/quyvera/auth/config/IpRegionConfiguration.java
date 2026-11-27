package com.zeeyeh.quyvera.auth.config;

import cn.hutool.core.io.resource.ClassPathResource;
import org.lionsoul.ip2region.service.Config;
import org.lionsoul.ip2region.service.ConfigBuilder;
import org.lionsoul.ip2region.service.Ip2Region;
import org.lionsoul.ip2region.xdb.Searcher;
import org.lionsoul.ip2region.xdb.Version;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.FileCopyUtils;

/**
 * @author Qinloren
 * @date 2026/11/22 22:42
 */
@Configuration
public class IpRegionConfiguration {

    @Value("${app.ipdb.v4.path:classpath:ipdb/ip2region_v4.xdb}")
    private String v4dbPath;

    @Value("${app.ipdb.v6.path:classpath:ipdb/ip2region_v6.xdb}")
    private String v6dbPath;

    @Bean(destroyMethod = "close")
    public Ip2Region ip2Region() {
        try {
            ClassPathResource v4PathResource = new ClassPathResource(v4dbPath);
            ConfigBuilder v4Builder = Config.custom()
                    .setCachePolicy(Config.VIndexCache)
                    .setSearchers(15);
            Config v4 = v4Builder.setXdbInputStream(v4PathResource.getStream()).asV4();
            ClassPathResource v6PathResource = new ClassPathResource(v6dbPath);
            ConfigBuilder v6Builder = Config.custom()
                    .setCachePolicy(Config.VIndexCache)
                    .setSearchers(15);
            Config v6 = v6Builder.setXdbInputStream(v6PathResource.getStream()).asV6();
            return Ip2Region.create(v4, v6);
        } catch (Exception e) {
            throw new IllegalStateException("Ip2Region 加载失败", e);
        }
    }
}
