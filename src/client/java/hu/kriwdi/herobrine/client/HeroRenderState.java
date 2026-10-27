package hu.kriwdi.herobrine.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

/** Herobrine és szolgái renderállapota. */
public class HeroRenderState extends HumanoidRenderState {
	/** Sötétben csak a szeme látszik. */
	public boolean eyesOnly;
	/** A boss animációja (HerobrineBossEntity.ANIM_*). */
	public int anim;
	/** Doppelgänger: egy játékos bőre (null = alapértelmezett). */
	public net.minecraft.resources.Identifier skin;
}
