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

	/** A Sötétség lényei a sötétben is teljes erővel élnek. */
	@Override
	public boolean removeWhenFarAway(double distance) {
		return distance > 96.0 * 96.0;
	}
}
