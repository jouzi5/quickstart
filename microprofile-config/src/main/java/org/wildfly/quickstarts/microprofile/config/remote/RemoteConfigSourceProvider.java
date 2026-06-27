package org.wildfly.quickstarts.microprofile.config.remote;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 根据环境变量/系统属性选择注册哪个远端 ConfigSource（Consul/Nacos/Apollo）。
 */
public class RemoteConfigSourceProvider implements ConfigSourceProvider {

    @Override
    public Iterable<ConfigSource> getConfigSources(ClassLoader forClassLoader) {
        List<ConfigSource> list = new ArrayList<>();

        String consulHost = System.getenv("CONSUL_HOST");
        String consulPort = System.getenv("CONSUL_PORT");
        String consulPrefix = System.getenv("CONSUL_KEY_PREFIX");

        String nacosServer = System.getenv("NACOS_SERVER");
        String nacosDataIds = System.getenv("NACOS_DATA_IDS");
        String nacosGroup = System.getenv("NACOS_GROUP");

        String apolloMeta = System.getenv("APOLLO_META");
        String apolloAppId = System.getenv("APOLLO_APPID");
        String apolloCluster = System.getenv("APOLLO_CLUSTER");
        String apolloNamespace = System.getenv("APOLLO_NAMESPACE");

        long refreshSec = Long.parseLong(System.getenv().getOrDefault("REMOTE_CONFIG_REFRESH_SEC","15"));

        try {
            if (consulHost != null && !consulHost.isBlank()) {
                int port = consulPort != null ? Integer.parseInt(consulPort) : 8500;
                list.add(new ConsulConfigSource(consulHost, port, consulPrefix == null ? "" : consulPrefix, System.getenv("CONSUL_TOKEN"), refreshSec, Duration.ofSeconds(10)));
            }

            if (nacosServer != null && !nacosServer.isBlank()) {
                String dataIdsCsv = nacosDataIds == null ? "application" : nacosDataIds;
                list.add(new NacosConfigSource(nacosServer, dataIdsCsv, nacosGroup, refreshSec, Duration.ofSeconds(10)));
            }

            if (apolloMeta != null && !apolloMeta.isBlank()) {
                // Apollo 客户端使用系统属性 apollo.meta 指向 meta server
                System.setProperty("apollo.meta", apolloMeta);
                String ns = apolloNamespace == null ? "application" : apolloNamespace;
                list.add(new ApolloConfigSource(ns, refreshSec, Duration.ofSeconds(10)));
            }
        } catch (Exception e) {
            System.err.println("Error creating remote config sources: " + e.getMessage());
        }

        return list;
    }
}
