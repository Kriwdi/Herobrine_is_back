package hu.kriwdi.herobrine.client.rig;

import hu.kriwdi.herobrine.entity.Animated;
import net.minecraft.world.entity.Mob;

/** Egy képkocka animációs bemenete (verziófüggetlen). */
public final class RigPose {
	public float age;
	public float walkPos;
	public float walkSpeed;
	/** Fej elfordulása és bólintása fokban. */
	public float headYaw;
	public float headPitch;
	/** Ütés folyamata (0..1). */
	public float attack;
	public int anim;
	public boolean airborne;
	public boolean passenger;
	public boolean hurt;
	public int seed;
	/** A helyi játékos épp ránéz-e. */
	public boolean watched;

	public void fill(Mob mob, float attack) {
		this.attack = attack;
		this.anim = mob instanceof Animated animated ? animated.getAnim() : 0;
		this.airborne = !mob.onGround();
		this.passenger = mob.isPassenger();
		this.hurt = mob.hurtTime > 0;
		this.seed = mob.getId();
		this.watched = false;
		var viewer = net.minecraft.client.Minecraft.getInstance().player;
		if (viewer != null) {
			net.minecraft.world.phys.Vec3 to = mob.getEyePosition().subtract(viewer.getEyePosition());
			double d = to.length();
			this.watched = d > 1.0 && d < 40.0 && viewer.getViewVector(1.0F).dot(to.normalize()) > 0.95;
		}
	}
}
