package com.cherrybxrry.inflatablemobgirls.entity.client.model;

import com.cherrybxrry.inflatablemobgirls.entity.ModEntities;
import com.cherrybxrry.inflatablemobgirls.entity.custom.CreeperGirlMinionEntity;
import com.cherrybxrry.inflatablemobgirls.util.model.AnimationLoader;
import com.cherrybxrry.inflatablemobgirls.util.model.DynamicModelParts;
import com.cherrybxrry.inflatablemobgirls.util.model.GeometryLayerBuilder;
import com.cherrybxrry.inflatablemobgirls.util.model.GeometryLoader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class CreeperGirlMinionModel<T extends CreeperGirlMinionEntity> extends HierarchicalModel<T> {
	private static final String ID = "creeper_girl_minion";

	private final DynamicModelParts parts;
	private final ModelPart root, head;

	public CreeperGirlMinionModel(ModelPart root) {
		GeometryLoader.GeometryData geometry = GeometryLoader.getGeometry(ID);
		this.parts = new DynamicModelParts(root, geometry.parentByName());
		this.root = parts.root();

		this.head = this.part("head");
	}

	public static LayerDefinition createBodyLayer() {
		GeometryLoader.GeometryData geometry = GeometryLoader.getGeometry(ID);
		return GeometryLayerBuilder.build(geometry);
	}

	private ModelPart part(String name) {
		return parts.get(name);
	}

	@Override
	public void setupAnim(@NotNull CreeperGirlMinionEntity creeperGirlMinion, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root.getAllParts().forEach(ModelPart::resetPose);
		this.applyHeadRotation(netHeadYaw, headPitch, ageInTicks);

        String id = "entity/" + ID;
        Map<String, AnimationDefinition> defMap = AnimationLoader.getEntityAnimations(id);

		String walkAnim = "walk";

		this.animateWalk(defMap.get(walkAnim), limbSwing, limbSwingAmount, 2.0F, 2.5F);

        for (Map.Entry<String, AnimationDefinition> entry : defMap.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(walkAnim)) continue;
            AnimationDefinition def = entry.getValue();
            AnimationState state = creeperGirlMinion.getAnimState(key);

            this.animate(
                    state,
                    def,
                    ageInTicks,
                    1.0F
            );
        }
	}

	private void applyHeadRotation(float netHeadYaw, float headPitch, float ageInTicks) {
		netHeadYaw = Mth.clamp(netHeadYaw, -30.0F, 30.0F);
		headPitch = Mth.clamp(headPitch, -25.0F, 45.0F);

		this.head.yRot = netHeadYaw * (float) (Math.PI / 180F);
		this.head.xRot = headPitch * (float) (Math.PI / 180F);
	}

	@Override
	public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}

	@Override
	public @NotNull ModelPart root() {
		return root;
	}
}