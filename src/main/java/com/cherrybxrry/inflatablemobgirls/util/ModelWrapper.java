package com.cherrybxrry.inflatablemobgirls.util;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public class ModelWrapper extends HierarchicalModel<Entity> {
    private final ModelPart rootPart;

    /**
     * @param rootPart  the root ModelPart
     */
    public ModelWrapper(ModelPart rootPart) {
        // use same RenderType supplier as your model class
        super(RenderType::entityCutoutNoCull);
        this.rootPart = rootPart;
    }

    @Override
    public @NotNull ModelPart root() {
        return rootPart;
    }

    /** no-op; we only need this wrapper for KeyframeAnimations */
    @Override
    public void setupAnim(@NotNull Entity entity,
                          float limbSwing,
                          float limbSwingAmount,
                          float ageInTicks,
                          float netHeadYaw,
                          float headPitch) {
    }
}

