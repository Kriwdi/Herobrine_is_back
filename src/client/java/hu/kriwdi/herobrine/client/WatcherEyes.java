package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import hu.kriwdi.herobrine.network.WatcherPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** A Vízben Leső: két fehér szem a víz felszíne alatt, ami mindig feléd néz. */
public final class WatcherEyes {
	private static Vec3 pos;
	private static long until;

	private WatcherEyes() {
	}

	public static void init() {
		ClientPlayNetworking.registerGlobalReceiver(WatcherPayload.TYPE, (payload, context) -> {
			if (payload.ticks() <= 0) {
				pos = null;
			} else {
				pos = new Vec3(payload.x(), payload.y(), payload.z());
				until = System.currentTimeMillis() + payload.ticks() * 50L;
			}
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> pos = null);
		LevelRenderEvents.COLLECT_SUBMITS.register(WatcherEyes::render);
	}

	private static void render(LevelRenderContext context) {
		if (pos == null) return;
		if (System.currentTimeMillis() > until || Minecraft.getInstance().player == null) {
			pos = null;
			return;
		}
		Vec3 cam = context.levelState().cameraRenderState.pos;
		double dx = cam.x - pos.x, dz = cam.z - pos.z;
		float yaw = (float) (Mth.atan2(dz, dx) * (180F / Math.PI)) - 90F;
		// Lassú "pislogás": néha egy pillanatra eltűnik.
		long t = System.currentTimeMillis() % 4200L;
		if (t > 4000L) return;
		PoseStack poseStack = context.poseStack();
		poseStack.pushPose();
		poseStack.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);
		poseStack.rotateDegrees(Axis.YP, -yaw);
		context.submitNodeCollector().submitCustomGeometry(poseStack, WhiteEyesRenderer.EYES, (pose, consumer) -> {
			WhiteEyesRenderer.quad(consumer, pose, -0.22F, 0F, 0F, 0.18F, 0.09F, 1F);
			WhiteEyesRenderer.quad(consumer, pose, 0.22F, 0F, 0F, 0.18F, 0.09F, 1F);
		});
		poseStack.popPose();
	}
}
