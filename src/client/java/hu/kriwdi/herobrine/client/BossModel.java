package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.entity.HerobrineBossEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Herobrine boss-alakjának animációi: varázslás (karok az ég felé), lebegés (széttárt karok),
 * lecsapás (karok a feje fölött) és mutatás (egyik kar előre).
 */
public class BossModel extends PlayerModel<HerobrineBossEntity> {
	public BossModel(ModelPart root) {
		super(root, false);
	}

	@Override
	public void setupAnim(HerobrineBossEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		float t = ageInTicks;
		switch (entity.getAnim()) {
			case HerobrineBossEntity.ANIM_CAST -> {
				this.rightArm.xRot = -2.9F + Mth.sin(t * 0.6F) * 0.08F;
				this.leftArm.xRot = -2.9F - Mth.sin(t * 0.6F) * 0.08F;
				this.rightArm.zRot = 0.35F;
				this.leftArm.zRot = -0.35F;
				this.head.xRot = -0.45F;
			}
			case HerobrineBossEntity.ANIM_FLOAT -> {
				this.rightArm.xRot = -0.2F;
				this.leftArm.xRot = -0.2F;
				this.rightArm.zRot = 1.25F + Mth.sin(t * 0.15F) * 0.06F;
				this.leftArm.zRot = -1.25F - Mth.sin(t * 0.15F) * 0.06F;
				this.rightLeg.xRot = 0.15F;
				this.leftLeg.xRot = 0.05F;
				this.rightLeg.zRot = 0.06F;
				this.leftLeg.zRot = -0.06F;
				this.head.xRot = 0.25F;
			}
			case HerobrineBossEntity.ANIM_SLAM -> {
				this.rightArm.xRot = -3.1F;
				this.leftArm.xRot = -3.1F;
				this.rightArm.zRot = -0.15F;
				this.leftArm.zRot = 0.15F;
			}
			case HerobrineBossEntity.ANIM_POINT -> {
				this.rightArm.xRot = -1.55F + this.head.xRot;
				this.rightArm.yRot = this.head.yRot;
				this.rightArm.zRot = 0F;
			}
			default -> {
				return;
			}
		}
		// a ruha rétegei kövessék a módosított végtagokat
		this.hat.copyFrom(this.head);
		this.leftSleeve.copyFrom(this.leftArm);
		this.rightSleeve.copyFrom(this.rightArm);
		this.leftPants.copyFrom(this.leftLeg);
		this.rightPants.copyFrom(this.rightLeg);
	}
}
