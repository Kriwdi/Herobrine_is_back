package hu.kriwdi.herobrine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

/**
 * Közös renderer Herobrine szolgáinak: emberalakú modell saját textúrával,
 * méretezéssel, áttetszőséggel, világító szemmel, vagy kúszó testtartással.
 */
public class MinionRenderer<T extends Mob> extends HeroHumanoidRenderer<T> {
	public record Style(String texture, float width, float height, boolean translucent, boolean eyes, boolean crawling) {
		public static Style of(String texture, float scale) {
			return new Style(texture, scale, scale, false, true, false);
		}
	}

	private final Style style;

	public MinionRenderer(EntityRendererProvider.Context context, Style style) {
		super(context, HerobrineMod.id("textures/entity/" + style.texture() + ".png"), 0.5F * style.width(), style.eyes());
		this.style = style;
	}

	@Override
	protected void scale(HeroRenderState state, PoseStack poseStack) {
		poseStack.scale(style.width(), style.height(), style.width());
	}

	@Override
	protected void setupRotations(HeroRenderState state, PoseStack poseStack, float bodyRot, float entityScale) {
		super.setupRotations(state, poseStack, bodyRot, entityScale);
		if (style.crawling()) {
			poseStack.rotateDegrees(Axis.XP, -90.0F);
			poseStack.translate(0.0F, -1.0F, 0.3F);
		}
	}

	@Override
	protected @Nullable RenderType getRenderType(HeroRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
		if (style.translucent() && bodyVisible) {
			return RenderTypes.entityTranslucent(texture);
		}
		return super.getRenderType(state, bodyVisible, translucent, glowing);
	}
}
