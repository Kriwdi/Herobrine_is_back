package hu.kriwdi.herobrine.entity.mob;

import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.haunt.Appeasement;
import net.minecraft.world.entity.EntityType;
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

/**
 * Közös alap Herobrine ellenséges szolgáinak: közelharc, és a kiengesztelt játékost nem bántják.
 */
public abstract class HeroMonster extends Monster implements HeroMob {
	protected HeroMonster(EntityType<? extends Monster> type, Level level) {
		super(type, level);
	}

	/** Sikeres közelharci találat után (pl. vakítás, lassítás). */
	protected void onMeleeHit(net.minecraft.world.entity.LivingEntity target) {
	}

	@Override
	public boolean doHurtTarget(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof net.minecraft.world.entity.LivingEntity living) {
			onMeleeHit(living);
		}
		return hit;
	}

	@Override
	public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level,
			net.minecraft.world.DifficultyInstance difficulty, net.minecraft.world.entity.EntitySpawnReason reason,
			net.minecraft.world.entity.SpawnGroupData data) {
		data = super.finalizeSpawn(level, difficulty, reason, data);
		Elites.roll(this, reason, level.getRandom());
		return data;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		Elites.tick(this);
	}

	@Override
	protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, net.minecraft.world.damagesource.DamageSource source, boolean playerKill) {
		super.dropCustomDeathLoot(level, source, playerKill);
		if (playerKill) Elites.drops(this, level);
	}

	protected double attackSpeed() {
		return 1.15;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, attackSpeed(), false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, lvl) -> Appeasement.NOT_APPEASED.test(target)));
	}
}
