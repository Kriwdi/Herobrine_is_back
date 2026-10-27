package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.entity.HerobrineEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * A játék saját Steve skinjét használja (így resource packkel is működik),
 * erre kerül a világító fehér szem réteg. Sötétben csak a szeme látszik.
 */
public class HerobrineRenderer extends HeroHumanoidRenderer<HerobrineEntity> {
	public static final Identifier STEVE = Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png");

	public HerobrineRenderer(EntityRendererProvider.Context context) {
		super(context, STEVE, 0.5F, true);
	}

	@Override
	public void extractRenderState(HerobrineEntity entity, HeroRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.eyesOnly = entity.isEyesOnly();
		state.skin = skinOf(entity.getSkinOwner());
	}

	/** A doppelgänger a megadott játékos bőrét viseli. */
	static Identifier skinOf(String owner) {
		if (owner == null || owner.isEmpty()) return null;
		try {
			var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
			var info = connection == null ? null : connection.getPlayerInfo(java.util.UUID.fromString(owner));
			return info == null ? null : info.getSkin().body().texturePath();
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	@Override
	public Identifier getTextureLocation(HeroRenderState state) {
		return state.skin != null ? state.skin : super.getTextureLocation(state);
	}

	@Override
	protected float getShadowRadius(HeroRenderState state) {
		return state.eyesOnly ? 0.0F : 0.5F;
	}

	@Override
	protected @Nullable RenderType getRenderType(HeroRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
		if (state.eyesOnly) {
			// A test nem renderelődik, csak a rétegek (a szem).
			return null;
		}
		return super.getRenderType(state, bodyVisible, translucent, glowing);
	}
}
