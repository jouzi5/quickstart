package org.wildfly.quickstarts.microprofile.config.remote;

import org.eclipse.microprofile.config.spi.ConfigSource;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 通用轮询 ConfigSource。子类负责实现 fetchRemoteProperties()。
 * 在构造时会触发首次拉取，并启动后台轮询定期刷新。
 */
public abstract class RemotePollingConfigSource implements ConfigSource {

    private final AtomicReference<Map<String, String>> cache = new AtomicReference<>(Collections.emptyMap());
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "remote-config-refresh");
        t.setDaemon(true);
        return t;
    });

    private final String name;
    private final long refreshIntervalSeconds;
    private final Duration fetchTimeout;

    protected RemotePollingConfigSource(String name, long refreshIntervalSeconds, Duration fetchTimeout) {
        this.name = name;
        this.refreshIntervalSeconds = refreshIntervalSeconds;
        this.fetchTimeout = fetchTimeout;
        // 首次同步拉取（可抛出异常或记录）
        try {
            Map<String, String> props = fetchRemoteProperties();
            if (props != null) cache.set(props);
        } catch (Exception e) {
            // 记录日志（示例使用 stderr）
            System.err.println("Initial config fetch failed for " + name + ": " + e.getMessage());
        }
        // 启动轮询刷新
        scheduler.scheduleAtFixedRate(this::refreshSafely, refreshIntervalSeconds, refreshIntervalSeconds, TimeUnit.SECONDS);
    }

    private void refreshSafely() {
        try {
            Map<String, String> newProps = fetchRemoteProperties();
            if (newProps != null) {
                cache.set(newProps);
            }
        } catch (Exception e) {
            System.err.println("Config refresh failed for " + name + ": " + e.getMessage());
        }
    }

    // 子类实现：负责向远端请求并返回 Map
    protected abstract Map<String, String> fetchRemoteProperties() throws Exception;

    @Override
    public Map<String, String> getProperties() {
        return cache.get();
    }

    @Override
    public Set<String> getPropertyNames() {
        return cache.get().keySet();
    }

    @Override
    public String getValue(String propertyName) {
        return cache.get().get(propertyName);
    }

    @Override
    public String getName() {
        return name;
    }

    // 可被外部调用以立即刷新
    public void refreshNow() {
        refreshSafely();
    }
}
