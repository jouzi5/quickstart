package org.wildfly.quickstarts.microprofile.config.remote;

import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.ConfigService;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 使用 Apollo 官方客户端获取 namespace 下配置。
 * 需要系统属性或环境变量 apollo.meta（APOLLO_META）、APOLLO_APPID、APOLLO_CLUSTER、APOLLO_NAMESPACE
 */
public class ApolloConfigSource extends RemotePollingConfigSource {

    private final Config apolloConfig;

    public ApolloConfigSource(String namespace, long refreshSec, Duration timeout) {
        super("apollo-config-source", refreshSec, timeout);
        this.apolloConfig = ConfigService.getConfig(namespace == null ? "application" : namespace);
    }

    @Override
    protected Map<String, String> fetchRemoteProperties() throws Exception {
        Map<String, String> out = new HashMap<>();
        for (String name : apolloConfig.getPropertyNames()) {
            out.put(name, apolloConfig.getProperty(name, null));
        }
        return out;
    }
}
