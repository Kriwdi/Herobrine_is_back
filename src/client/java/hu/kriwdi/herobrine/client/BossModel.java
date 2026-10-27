package hu.kriwdi.herobrine.client;

import hu.kriwdi.herobrine.entity.HerobrineBossEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * Herobrine boss-alakjának animációi: varázslás (karok az ég felé), lebegés (széttárt karok),
 * lecsapás (karok a feje fölött) és mutatás (egyik kar előre).
 */
public class BossModel extends HumanoidModel<HeroRenderState> {
	public BossModel(ModelPart root) {
		super(root);
	}

	@Override
	public void setupAnim(HeroRenderState state) {
		super.setupAnim(state);
		float t = state.ageInTicks;
		switch (state.anim) {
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
			}
		}
	}
}
