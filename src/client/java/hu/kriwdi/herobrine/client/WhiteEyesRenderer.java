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
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * Bármely mobra világító fehér szemet rajzol (a szerver jelzi, melyikre).
 * Elsődlegesen a mob saját fejére (WhiteEyesLayer); ha a modellnek nincs fej-része,
 * a szem helyét a mob szemmagasságából és fejirányából becsüli.
 */
public final class WhiteEyesRenderer {
	static final RenderType EYES = RenderTypes.eyes(HerobrineMod.id("textures/misc/white.png"));
	private static final IntSet IDS = new IntOpenHashSet();
	/** Mobtípusok, amelyeknél a fejre rajzolás működik (ezeknél nem kell tartalék). */
	private static final Set<EntityType<?>> HEADED = new HashSet<>();
	private static final Set<EntityType<?>> HEADLESS = new HashSet<>();

	/** Fehér szemű-e a renderállapothoz tartozó mob (és nincs saját világító szeme). */
	static boolean hasWhiteEyes(EntityRenderState state) {
		if (IDS.isEmpty()) {
			return false;
		}
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return false;
		}
		for (int id : IDS) {
			Entity entity = level.getEntity(id);
			if (entity instanceof LivingEntity living && entity.getType() == state.entityType && !hasOwnEyes(living)
					&& near(state.x, entity.xOld, entity.getX()) && near(state.y, entity.yOld, entity.getY())
					&& near(state.z, entity.zOld, entity.getZ())) {
				return true;
			}
		}
		return false;
	}

	private static boolean near(double value, double from, double to) {
		return value >= Math.min(from, to) - 0.01 && value <= Math.max(from, to) + 0.01;
	}

	static void markHeaded(EntityType<?> type) {
		HEADED.add(type);
	}

	static void markHeadless(EntityType<?> type) {
		HEADLESS.add(type);
	}

	private static boolean hasOwnEyes(LivingEntity entity) {
		return entity instanceof Spider || entity instanceof Enderman || entity instanceof HerobrineEntity
				|| entity instanceof CultistEntity || entity instanceof hu.kriwdi.herobrine.entity.HeroMob
				|| entity instanceof hu.kriwdi.herobrine.entity.HerobrineBossEntity;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void addLayer(LivingEntityRenderer renderer, LivingEntityRenderLayerRegistrationCallback.RegistrationHelper helper) {
		helper.register(new WhiteEyesLayer(renderer));
	}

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
		LivingEntityRenderLayerRegistrationCallback.EVENT.register(
				(entityType, renderer, helper, context) -> addLayer(renderer, helper));
		LevelRenderEvents.COLLECT_SUBMITS.register(WhiteEyesRenderer::render);
	}

	/** Tartalék: világ-térbeli becslés azokra a mobokra, amelyeknek a modelljén nincs fej. */
	private static void render(LevelRenderContext context) {
		if (IDS.isEmpty()) {
			return;
		}
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		Vec3 cam = context.levelState().cameraRenderState.pos;
		float partialTick = context.levelState().worldPartialTicks;
		PoseStack poseStack = context.poseStack();

		for (int id : IDS) {
			Entity entity = level.getEntity(id);
			if (!(entity instanceof LivingEntity living) || living.isInvisible() || !living.isAlive()
					|| hasOwnEyes(living) || HEADED.contains(entity.getType())) {
				continue;
			}
			if (!HEADLESS.contains(entity.getType()) || entity.distanceToSqr(cam) > 64 * 64) {
				continue;
			}
			drawEyes(context, living, poseStack, cam, partialTick);
		}
	}

	private static void drawEyes(LevelRenderContext context, LivingEntity entity, PoseStack poseStack, Vec3 cam, float partialTick) {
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
		poseStack.rotateDegrees(Axis.YP, -yaw);
		poseStack.rotateDegrees(Axis.XP, pitch);
		context.submitNodeCollector().submitCustomGeometry(poseStack, EYES, (pose, consumer) -> {
			quad(consumer, pose, -spacing, 0F, forward, eyeW, eyeH, 1F);
			quad(consumer, pose, spacing, 0F, forward, eyeW, eyeH, 1F);
		});
		poseStack.popPose();
	}

	/** Kétoldalas téglalap (hogy a cull ne tüntesse el). */
	static void quad(VertexConsumer consumer, PoseStack.Pose pose, float cx, float cy, float z, float w, float h, float normalZ) {
		float x0 = cx - w / 2F, x1 = cx + w / 2F;
		float y0 = cy - h / 2F, y1 = cy + h / 2F;
		vertex(consumer, pose, x0, y0, z, 0F, 1F, normalZ);
		vertex(consumer, pose, x1, y0, z, 1F, 1F, normalZ);
		vertex(consumer, pose, x1, y1, z, 1F, 0F, normalZ);
		vertex(consumer, pose, x0, y1, z, 0F, 0F, normalZ);

		vertex(consumer, pose, x0, y1, z, 0F, 0F, normalZ);
		vertex(consumer, pose, x1, y1, z, 1F, 0F, normalZ);
		vertex(consumer, pose, x1, y0, z, 1F, 1F, normalZ);
		vertex(consumer, pose, x0, y0, z, 0F, 1F, normalZ);
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, float normalZ) {
		consumer.addVertex(pose, x, y, z)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(LightCoordsUtil.FULL_BRIGHT)
				.setNormal(pose, 0F, 0F, normalZ);
	}

	private WhiteEyesRenderer() {
	}
}
