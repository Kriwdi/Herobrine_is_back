package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

/**
 * Közös renderer Herobrine szolgáinak: emberalakú modell saját textúrával,
 * méretezéssel, áttetszőséggel, világító szemmel, vagy kúszó testtartással.
 */
public class MinionRenderer<T extends Mob> extends HumanoidMobRenderer<T, PlayerModel<T>> {
	private static final RenderType EYES = RenderType.eyes(HerobrineMod.id("textures/entity/herobrine_eyes.png"));

	public record Style(String texture, float width, float height, boolean translucent, boolean eyes, boolean crawling) {
		public static Style of(String texture, float scale) {
			return new Style(texture, scale, scale, false, true, false);
		}
	}

	private final ResourceLocation texture;
	private final Style style;

	public MinionRenderer(EntityRendererProvider.Context context, Style style) {
		super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F * style.width());
		this.style = style;
		this.texture = HerobrineMod.id("textures/entity/" + style.texture() + ".png");
		if (style.eyes()) {
			this.addLayer(new Eyes<>(this));
		}
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		return texture;
	}

	@Override
	protected void scale(T entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(style.width(), style.height(), style.width());
	}

	@Override
	protected void setupRotations(T entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
		super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
		if (style.crawling()) {
			poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
			poseStack.translate(0.0F, -1.0F, 0.3F);
		}
	}

	@Nullable
	@Override
	protected RenderType getRenderType(T entity, boolean bodyVisible, boolean translucent, boolean glowing) {
		if (style.translucent() && bodyVisible) {
			return RenderType.entityTranslucent(texture);
		}
		return super.getRenderType(entity, bodyVisible, translucent, glowing);
	}

	private static final class Eyes<T extends Mob> extends EyesLayer<T, PlayerModel<T>> {
		Eyes(RenderLayerParent<T, PlayerModel<T>> parent) {
			super(parent);
		}

		@Override
		public RenderType renderType() {
			return EYES;
		}
	}
}
