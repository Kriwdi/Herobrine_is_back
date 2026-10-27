package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A játék saját Steve skinjét használja (így resource packkel is működik),
 * erre kerül a világító fehér szem réteg. Sötétben csak a szeme látszik.
 */
public class HerobrineRenderer extends HumanoidMobRenderer<HerobrineEntity, PlayerModel<HerobrineEntity>> {
	private static final ResourceLocation STEVE = ResourceLocation.withDefaultNamespace("textures/entity/player/wide/steve.png");

	public HerobrineRenderer(EntityRendererProvider.Context context) {
		super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
		this.addLayer(new HerobrineEyesLayer(this));
	}

	@Override
	public ResourceLocation getTextureLocation(HerobrineEntity entity) {
		ResourceLocation skin = skinOf(entity.getSkinOwner());
		return skin != null ? skin : STEVE;
	}

	/** Doppelgänger: a megadott játékos bőrét viseli. */
	static ResourceLocation skinOf(String owner) {
		if (owner == null || owner.isEmpty()) return null;
		try {
			var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
			var info = connection == null ? null : connection.getPlayerInfo(java.util.UUID.fromString(owner));
			return info == null ? null : info.getSkin().texture();
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	@Override
	public void render(HerobrineEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
					   MultiBufferSource buffer, int packedLight) {
		this.shadowRadius = entity.isEyesOnly() ? 0.0F : 0.5F;
		super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
	}

	@Nullable
	@Override
	protected RenderType getRenderType(HerobrineEntity entity, boolean bodyVisible, boolean translucent, boolean glowing) {
		if (entity.isEyesOnly()) {
			// A test nem renderelődik, csak a rétegek (a szem).
			return null;
		}
		return super.getRenderType(entity, bodyVisible, translucent, glowing);
	}
}
