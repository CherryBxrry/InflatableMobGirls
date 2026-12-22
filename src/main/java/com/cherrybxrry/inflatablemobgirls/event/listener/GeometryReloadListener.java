package com.cherrybxrry.inflatablemobgirls.event.listener;

import com.cherrybxrry.inflatablemobgirls.util.model.GeometryLoader;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class GeometryReloadListener implements PreparableReloadListener {
    @Override
    public @NotNull CompletableFuture<Void> reload(@NotNull PreparationBarrier preparationBarrier, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller preparationsProfiler, @NotNull ProfilerFiller reloadProfiler, @NotNull Executor backgroundExecutor, @NotNull Executor gameExecutor) {
        return CompletableFuture.runAsync(() -> {
            GeometryLoader.loadGeometry(resourceManager);
        }, backgroundExecutor).thenCompose(preparationBarrier::wait);
    }
}
