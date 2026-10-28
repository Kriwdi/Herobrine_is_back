package hu.kriwdi.herobrine.client.rig;

import com.mojang.blaze3d.vertex.PoseStack;
import hu.kriwdi.herobrine.HerobrineMod;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.HashSet;
import java.util.Set;

/** Saját modellű mobok renderere (26.x): a geometria és az animáció a közös Rig-ben van. */
public class RigRenderer<T extends Mob> extends MobRenderer<T, RigRenderer.State, RigRenderer.Model> {
	private static final Set<ModelLayerLocation> LAYERS = new HashSet<>();

	public static class State extends ArmedEntityRenderState {
		public final RigPose pose = new RigPose();
	}

	public static class Model extends EntityModel<State> implements ArmedModel<State> {
		private final Rig rig;
		private final RigParts parts;

		Model(ModelPart root, Rig rig) {
			super(root, rig.translucent ? RenderTypes::entityTranslucent : RenderTypes::entityCutout);
			this.rig = rig;
			this.parts = new RigParts(root);
		}

		@Override
		public void setupAnim(State state) {
			super.setupAnim(state);
			rig.animate(parts, state.pose);
		}

		@Override
		public void translateToHand(State state, HumanoidArm arm, PoseStack poseStack) {
			if (rig.isArmed()) rig.translateToHand(this.root, parts, arm == HumanoidArm.RIGHT, poseStack);
		}
	}

	private final Rig rig;
	private final Identifier texture;

	public RigRenderer(EntityRendererProvider.Context context, Rig rig) {
		super(context, new Model(context.bakeLayer(rig.layer), rig), rig.shadow);
		this.rig = rig;
		this.texture = HerobrineMod.id("textures/entity/rig/" + rig.mesh + ".png");
		if (rig.isArmed()) this.addLayer(new ItemInHandLayer<>(this));
		if (rig.glow) {
			RenderType glowType = RenderTypes.eyes(HerobrineMod.id("textures/entity/rig/" + rig.mesh + "_glow.png"));
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return glowType;
				}
			});
		}
	}

	public static <T extends Mob> void register(EntityType<T> type, Rig rig) {
		if (LAYERS.add(rig.layer)) ModelLayerRegistry.registerModelLayer(rig.layer, rig.definition::get);
		EntityRendererRegistry.register(type, context -> new RigRenderer<>(context, rig));
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(T entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		if (rig.isArmed()) ArmedEntityRenderState.extractArmedEntityRenderState(entity, state, this.itemModelResolver, partialTicks);
		RigPose pose = state.pose;
		pose.fill(entity, entity.getSwingAnimation(partialTicks));
		pose.age = state.ageInTicks;
		pose.walkPos = state.walkAnimationPos;
		pose.walkSpeed = state.walkAnimationSpeed;
		pose.headYaw = state.yRot;
		pose.headPitch = state.xRot;
	}

	@Override
	public Identifier getTextureLocation(State state) {
		return texture;
	}

	@Override
	protected void scale(State state, PoseStack poseStack) {
		poseStack.scale(rig.scale, rig.scale, rig.scale);
	}
}
