package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.CultistEntity;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.network.WhiteEyesPayload;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Bármely mobra világító fehér szemet rajzol (a szerver jelzi, melyikre).
 * A szem helyét a mob szemmagasságából és fejirányából számolja, így
 * modolt mobokon is működik.
 */
public final class WhiteEyesRenderer {
	private static final IntSet IDS = new IntOpenHashSet();
	/** Akiknél ebben a képkockában a modell-alapú réteg már kirajzolta a szemet. */
	private static final IntSet RENDERED = new IntOpenHashSet();

	/** Fehér szemű-e (és nincs saját világító szeme). */
	public static boolean hasWhiteEyes(LivingEntity entity) {
		return IDS.contains(entity.getId()) && !hasOwnEyes(entity);
	}

	static void markRendered(LivingEntity entity) {
		RENDERED.add(entity.getId());
	}

	private static boolean hasOwnEyes(LivingEntity entity) {
		return entity instanceof Spider || entity instanceof EnderMan || entity instanceof HerobrineEntity
				|| entity instanceof CultistEntity || entity instanceof hu.kriwdi.herobrine.entity.HeroMob
				|| entity instanceof hu.kriwdi.herobrine.entity.HerobrineBossEntity;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void addLayer(net.minecraft.client.renderer.entity.LivingEntityRenderer renderer,
								 net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper) {
		helper.register(new WhiteEyesLayer(renderer));
	}
	private static final RenderType EYES = RenderType.eyes(HerobrineMod.id("textures/misc/white.png"));

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(WhiteEyesPayload.TYPE, (payload, context) -> {
			if (payload.enabled()) {
				IDS.add(payload.entityId());
			} else {
				IDS.remove(payload.entityId());
			}
		});
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> IDS.clear());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> IDS.clear());
		// Elsődleges: a mob saját fejére rajzol (pontos). Tartalék: világ-térbeli becslés, ha nincs fej.
		net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
				(entityType, renderer, helper, context) -> addLayer(renderer, helper));
		WorldRenderEvents.AFTER_ENTITIES.register(WhiteEyesRenderer::render);
	}

	private static void render(WorldRenderContext context) {
		if (IDS.isEmpty()) {
			RENDERED.clear();
			return;
		}
		ClientLevel level = context.world();
		if (level == null) {
			return;
		}
		Vec3 cam = context.camera().getPosition();
		float partialTick = context.tickCounter().getGameTimeDeltaPartialTick(false);
		MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
		VertexConsumer consumer = buffers.getBuffer(EYES);
		PoseStack poseStack = new PoseStack();

		for (int id : IDS) {
			Entity entity = level.getEntity(id);
			if (!(entity instanceof LivingEntity living) || living.isInvisible() || !living.isAlive()
					|| hasOwnEyes(living) || RENDERED.contains(id)) {
				continue;
			}
			if (entity.distanceToSqr(cam) > 64 * 64) {
				continue;
			}
			drawEyes(living, poseStack, consumer, cam, partialTick);
		}
		buffers.endBatch(EYES);
		RENDERED.clear();
	}

	private static void drawEyes(LivingEntity entity, PoseStack poseStack, VertexConsumer consumer, Vec3 cam, float partialTick) {
		float width = entity.getBbWidth();
		float height = entity.getBbHeight();
		boolean upright = height > width * 1.6F;

		// Arányok a mob méretéből: álló (humanoid) és négylábú testalkat.
		float scale = width / 0.6F;
		float spacing = Mth.clamp(0.125F * scale, 0.05F, 0.3F);
		float eyeW = Mth.clamp(0.11F * scale, 0.04F, 0.2F);
		float eyeH = eyeW * 0.55F;
		float forward = upright ? width * 0.42F + 0.01F : width * 0.62F + 0.04F;
		float up = upright ? 0.0F : 0.05F;

		Vec3 eye = entity.getEyePosition(partialTick);
		float yaw = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot);
		float pitch = entity.getViewXRot(partialTick);

		poseStack.pushPose();
		poseStack.translate(eye.x - cam.x, eye.y - cam.y + up, eye.z - cam.z);
		poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
		poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
		PoseStack.Pose pose = poseStack.last();
		quad(consumer, pose, -spacing, 0F, forward, eyeW, eyeH);
		quad(consumer, pose, spacing, 0F, forward, eyeW, eyeH);
		poseStack.popPose();
	}

	private static void quad(VertexConsumer consumer, PoseStack.Pose pose, float cx, float cy, float z, float w, float h) {
		Matrix4f matrix = pose.pose();
		float x0 = cx - w / 2F, x1 = cx + w / 2F;
		float y0 = cy - h / 2F, y1 = cy + h / 2F;
		// Mindkét oldalra, hogy a cull ne tüntesse el.
		vertex(consumer, pose, matrix, x0, y0, z, 0F, 1F);
		vertex(consumer, pose, matrix, x1, y0, z, 1F, 1F);
		vertex(consumer, pose, matrix, x1, y1, z, 1F, 0F);
		vertex(consumer, pose, matrix, x0, y1, z, 0F, 0F);

		vertex(consumer, pose, matrix, x0, y1, z, 0F, 0F);
		vertex(consumer, pose, matrix, x1, y1, z, 1F, 0F);
		vertex(consumer, pose, matrix, x1, y0, z, 1F, 1F);
		vertex(consumer, pose, matrix, x0, y0, z, 0F, 1F);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, Matrix4f matrix,
							   float x, float y, float z, float u, float v) {
		consumer.addVertex(matrix, x, y, z)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(LightTexture.FULL_BRIGHT)
				.setNormal(pose, 0F, 0F, 1F);
	}

	private WhiteEyesRenderer() {
	}
}
