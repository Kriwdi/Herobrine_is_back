package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;

/** A Csontgyűjtő: sötét, megbarnult csontváz, halványkék szemekkel. */
public class BoneCollectorRenderer extends SkeletonRenderer {
	private static final Identifier TEXTURE = HerobrineMod.id("textures/entity/bone_collector/bone_collector.png");

	public BoneCollectorRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public Identifier getTextureLocation(SkeletonRenderState state) {
		return TEXTURE;
	}
}
