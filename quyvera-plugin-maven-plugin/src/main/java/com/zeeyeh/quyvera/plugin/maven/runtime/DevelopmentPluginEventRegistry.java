package com.zeeyeh.quyvera.plugin.maven.runtime;

import com.zeeyeh.quyvera.plugin.sdk.event.Event;
import com.zeeyeh.quyvera.plugin.sdk.event.EventRegistry;
import com.zeeyeh.quyvera.plugin.sdk.event.Listener;
import com.zeeyeh.quyvera.plugin.sdk.event.Vetoable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/** Development runtime event registry. */
public final class DevelopmentPluginEventRegistry implements EventRegistry, AutoCloseable {

    private final Map<Class<? extends Event>, CopyOnWriteArrayList<Listener<? extends Event>>> listeners = new ConcurrentHashMap<>();
    private final AtomicBoolean closed = new AtomicBoolean();

    @Override
    public <T extends Event> void register(Class<T> eventType, Listener<T> listener) {
        ensureOpen();
        if (eventType == null || listener == null) throw new IllegalArgumentException("eventType 和 listener 不能为空");
        CopyOnWriteArrayList<Listener<? extends Event>> list = listeners.computeIfAbsent(eventType, ignored -> new CopyOnWriteArrayList<>());
        if (list.stream().anyMatch(existing -> existing == listener)) throw new IllegalStateException("事件监听器重复注册: " + eventType.getName());
        list.add(listener);
        list.sort(Comparator.comparingInt(Listener::order));
    }

    @Override
    public <T extends Event> boolean unregister(Class<T> eventType, Listener<T> listener) {
        if (eventType == null || listener == null) return false;
        CopyOnWriteArrayList<Listener<? extends Event>> list = listeners.get(eventType);
        if (list == null) return false;
        boolean removed = list.removeIf(existing -> existing == listener);
        if (list.isEmpty()) listeners.remove(eventType, list);
        return removed;
    }

    @Override
    public void callEvent(Event event) {
        ensureOpen();
        if (event == null) throw new IllegalArgumentException("event 不能为空");
        List<Listener<? extends Event>> dispatch = new ArrayList<>();
        Class<?> type = event.getClass();
        for (Map.Entry<Class<? extends Event>, CopyOnWriteArrayList<Listener<? extends Event>>> entry : listeners.entrySet()) {
            if (entry.getKey().isAssignableFrom(type)) dispatch.addAll(entry.getValue());
        }
        dispatch.sort(Comparator.comparingInt(Listener::order));
        for (Listener<? extends Event> raw : dispatch) {
            if (event instanceof Vetoable vetoable && vetoable.isVetoed() && raw.skipOnVeto()) continue;
            invoke(raw, event);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Event> void invoke(Listener<?> listener, Event event) {
        ((Listener<T>) listener).on((T) event);
    }

    public void ensureOpen() {
        if (closed.get()) throw new IllegalStateException("Development event registry 已关闭");
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) listeners.clear();
    }
}
