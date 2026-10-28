package hu.kriwdi.herobrine.entity.dark;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A Sötétség ellenséges lényeinek közös alapja (nem Herobrine szolgái: a kiengesztelés itt nem véd). */
public abstract class DarkMonster extends Monster {
	protected DarkMonster(EntityType<? extends Monster> type, Level level) {
		super(type, level);
	}

	/** Sikeres közelharci találat után. */
	protected void onMeleeHit(LivingEntity target) {
	}

	@Override
	public boolean doHurtTarget(net.minecraft.server.level.ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof LivingEntity living) onMeleeHit(living);
		return hit;
	}

	protected double attackSpeed() {
		return 1.15;
	}

	/** Kit vehet célba magától (alapból bármelyik játékost). */
	protected boolean canTarget(LivingEntity target) {
		return true;
	}

	/** Magától támad-e (vagy csak ha megütik). */
	protected boolean hunts() {
		return true;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, attackSpeed(), false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		if (hunts()) this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (t, lvl) -> canTarget(t)));
	}

	/** Megmerevedik, amíg egy játékos ránéz (csak néhány lénynél). */
	protected boolean freezesWhenWatched() {
		return false;
	}

	private int frozen;

	public boolean frozen() {
		return frozen > 0;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (freezesWhenWatched() && !this.level().isClientSide() && this.tickCount % 2 == 0) {
			boolean seen = false;
			for (Player p : this.level().players()) {
				if (p.isSpectator() || p.isCreative()) continue;
				net.minecraft.world.phys.Vec3 to = this.getEyePosition().subtract(p.getEyePosition());
				double d = to.length();
				if (d > 1.5 && d < 32 && p.getViewVector(1.0F).dot(to.normalize()) > 0.95 && p.hasLineOfSight(this)) {
					seen = true;
					break;
				}
			}
			frozen = seen ? 6 : Math.max(0, frozen - 2);
		}
		if (frozen > 0) {
			this.getNavigation().stop();
			this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
		}
	}

	/** A Sötétség lényei a sötétben is teljes erővel élnek. */
	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 96.0 * 96.0;
	}
}
