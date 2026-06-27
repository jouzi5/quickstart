package org.wildfly.quickstarts.microprofile.config.remote;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 使用 Nacos 官方客户端拉取指定 dataId 的配置内容（假设为 properties 格式）。
 * 需要 NACOS_SERVER (serverAddr)，NACOS_DATA_IDS (逗号分隔), NACOS_GROUP (可选)
 */
public class NacosConfigSource extends RemotePollingConfigSource {

    private final ConfigService configService;
    private final String group;
    private final String[] dataIds;

    public NacosConfigSource(String serverAddr, String dataIdsCsv, String group, long refreshSec, Duration timeout) throws Exception {
        super("nacos-config-source", refreshSec, timeout);
        Properties props = new Properties();
        props.setProperty("serverAddr", serverAddr);
        this.configService = NacosFactory.createConfigService(props);
        this.group = group == null ? "DEFAULT_GROUP" : group;
        this.dataIds = dataIdsCsv.split(",");
    }

    @Override
    protected Map<String, String> fetchRemoteProperties() throws Exception {
        Map<String, String> out = new HashMap<>();
        for (String dataId : dataIds) {
            String content = configService.getConfig(dataId, group, 5000);
            if (content == null) continue;
            java.util.Properties p = new java.util.Properties();
            try (java.io.StringReader r = new java.io.StringReader(content)) {
                p.load(r);
            }
            for (String name : p.stringPropertyNames()) {
                out.put(name, p.getProperty(name));
            }
        }
        return out;
    }
}
