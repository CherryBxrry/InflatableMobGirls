package com.cherrybxrry.inflatablemobgirls.util;

import net.minecraft.resources.ResourceLocation;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

@SuppressWarnings("removal")
public class SafeResourceLocation {
    private static final MethodHandle MH_FROM_NS_PATH;
    private static final MethodHandle MH_WITH_DEFAULT_NS;
    private static final MethodHandle MH_CTOR_NS_PATH;
    private static final MethodHandle MH_CTOR_SINGLE;

    static {
        MethodHandle fromNsPath = null;
        MethodHandle withDefault = null;
        MethodHandle ctorNsPath = null;
        MethodHandle ctorSingle = null;

        MethodHandles.Lookup lookup = MethodHandles.lookup();
        try {
            // Try to bind Forge-added static helpers if present
            fromNsPath = lookup.findStatic(
                    ResourceLocation.class,
                    "fromNamespaceAndPath",
                    MethodType.methodType(ResourceLocation.class, String.class, String.class)
            );
        } catch (Throwable ignored) {}

        try {
            withDefault = lookup.findStatic(
                    ResourceLocation.class,
                    "withDefaultNamespace",
                    MethodType.methodType(ResourceLocation.class, String.class)
            );
        } catch (Throwable ignored) {}

        try {
            ctorNsPath = lookup.findConstructor(
                    ResourceLocation.class,
                    MethodType.methodType(void.class, String.class, String.class)
            );
        } catch (Throwable ignored) {}

        try {
            ctorSingle = lookup.findConstructor(
                    ResourceLocation.class,
                    MethodType.methodType(void.class, String.class)
            );
        } catch (Throwable ignored) {}

        MH_FROM_NS_PATH = fromNsPath;
        MH_WITH_DEFAULT_NS = withDefault;
        MH_CTOR_NS_PATH = ctorNsPath;
        MH_CTOR_SINGLE = ctorSingle;
    }

    private SafeResourceLocation() {}

    public static ResourceLocation of(String namespace, String path) {
        try {
            if (MH_FROM_NS_PATH != null) {
                return (ResourceLocation) MH_FROM_NS_PATH.invokeExact(namespace, path);
            }
        } catch (Throwable ignored) {}

        // fallback to constructor
        try {
            if (MH_CTOR_NS_PATH != null) {
                return (ResourceLocation) MH_CTOR_NS_PATH.invokeExact(namespace, path);
            }
        } catch (Throwable ignored) {}

        // final fallback (reflectively construct)
        return new ResourceLocation(namespace, path);
    }

    public static ResourceLocation withDefaultNamespace(String path) {
        try {
            if (MH_WITH_DEFAULT_NS != null) {
                return (ResourceLocation) MH_WITH_DEFAULT_NS.invokeExact(path);
            }
        } catch (Throwable ignored) {}

        // if single-arg ctor exists and behaves as parser, use it
        try {
            if (MH_CTOR_SINGLE != null) {
                return (ResourceLocation) MH_CTOR_SINGLE.invokeExact(path);
            }
        } catch (Throwable ignored) {}

        // fallback
        return new ResourceLocation("minecraft", path);
    }

    public static ResourceLocation parse(String s) {
        try {
            if (MH_CTOR_SINGLE != null) {
                return (ResourceLocation) MH_CTOR_SINGLE.invokeExact(s);
            }
        } catch (Throwable ignored) {}

        // fallback parse
        int i = s.indexOf(':');
        if (i >= 0) return new ResourceLocation(s.substring(0, i), s.substring(i + 1));
        return new ResourceLocation("minecraft", s);
    }
}
