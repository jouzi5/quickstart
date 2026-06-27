package org.wildfly.quickstarts.microprofile.config.remote;

import com.ecwid.consul.v1.ConsulClient;
import com.ecwid.consul.v1.kv.model.GetValue;
import com.ecwid.consul.v1.kv.KVApi;
import com.ecwid.consul.v1.kv.KeyValueClient;
import com.ecwid.consul.transport.TransportException;
import com.ecwid.consul.v1.Response;

import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 使用 ecwid consul-api 客户端从 Consul KV 拉取（递归）。
 * 需要环境变量/参数：CONSUL_HOST, CONSUL_PORT, CONSUL_KEY_PREFIX（可选）, CONSUL_TOKEN（��选）
 */
public class ConsulConfigSource extends RemotePollingConfigSource {

    private final ConsulClient client;
    private final String prefix;

    public ConsulConfigSource(String host, int port, String prefix, String token, long refreshSec, Duration timeout) {
        super("consul-config-source", refreshSec, timeout);
        this.client = new ConsulClient(host, port);
        this.prefix = prefix == null ? "" : prefix;
        if (token != null && !token.isBlank()) {
            // ecwid consul client doesn't support token in constructor; token support may require custom transport.
            System.err.println("Consul token provided but client may require additional configuration for ACL tokens.");
        }
    }

    @Override
    protected Map<String, String> fetchRemoteProperties() throws Exception {
        Map<String, String> out = new HashMap<>();
        Response<List<GetValue>> resp = client.getKVValues(prefix);
        List<GetValue> values = resp.getValue();
        if (values == null) return out;
        for (GetValue v : values) {
            String key = v.getKey();
            String raw = v.getValue();
            String val = "";
            if (raw != null) {
                try {
                    byte[] decoded = Base64.getDecoder().decode(raw);
                    val = new String(decoded);
                } catch (IllegalArgumentException iae) {
                    // 如果不是 base64，则直接使用原始
                    val = raw;
                }
            }
            out.put(key, val);
        }
        return out;
    }
}
