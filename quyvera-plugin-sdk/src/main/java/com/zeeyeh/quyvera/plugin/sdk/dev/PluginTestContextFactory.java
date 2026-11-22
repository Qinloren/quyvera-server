package com.zeeyeh.quyvera.plugin.sdk.dev;

/** Creates an IPC-backed test context; no in-process static bridge is used. */
public final class PluginTestContextFactory {
    private PluginTestContextFactory() { }
    public static PluginTestContext connect() { return PluginTestClient.connect(); }
}
