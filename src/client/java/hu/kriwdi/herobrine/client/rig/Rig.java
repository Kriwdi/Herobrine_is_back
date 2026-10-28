package hu.kriwdi.herobrine.client.rig;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.entity.NullBossEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.Mth;

import java.util.function.Supplier;

/**
 * A saját modellű mobok leírása (geometria: RigMeshes, textúra: textures/entity/rig/) és az animációik.
 * Minden itt verziófüggetlen; a renderer és a modell-osztály ágonként vékony burkoló.
 */
public abstract class Rig {
	private static final float PI = (float) Math.PI;
	private static final float DEG = PI / 180F;

	public final String mesh;
	public final ModelLayerLocation layer;
	public final Supplier<LayerDefinition> definition;
	public final float scale;
	public final float shadow;
	public final boolean translucent;
	public final boolean glow;

	protected Rig(String mesh, Supplier<LayerDefinition> definition, float scale, float shadow, boolean translucent, boolean glow) {
		this.mesh = mesh;
		this.layer = new ModelLayerLocation(HerobrineMod.id(mesh), "main");
		this.definition = definition;
		this.scale = scale;
		this.shadow = shadow;
		this.translucent = translucent;
		this.glow = glow;
	}

	/** Kézben tartott tárgy: a karok útvonala és a kéz távolsága a vanilla karhoz képest (pixel). */
	public String rightHand;
	public String leftHand;
	public float handOffset;

	public Rig armed(String right, String left, float offset) {
		this.rightHand = right;
		this.leftHand = left;
		this.handOffset = offset;
		return this;
	}

	public boolean isArmed() {
		return rightHand != null;
	}

	/** A pose-stacket a kéz pozíciójába viszi (a modell gyökerétől a karig). */
	public void translateToHand(ModelPart root, RigParts parts, boolean right, com.mojang.blaze3d.vertex.PoseStack poseStack) {
		root.translateAndRotate(poseStack);
		String path = right ? rightHand : leftHand;
		StringBuilder sofar = new StringBuilder();
		for (String name : path.split("/")) {
			if (sofar.length() > 0) sofar.append('/');
			sofar.append(name);
			parts.get(sofar.toString()).translateAndRotate(poseStack);
		}
		poseStack.translate(0F, handOffset / 16F, 0F);
	}

	/** A részek a kiinduló pózban vannak; az animáció ehhez képest mozgat. */
	public abstract void animate(RigParts p, RigPose s);

	// ---------------- Segédek ----------------

	protected static float sin(float f) {
		return Mth.sin(f);
	}

	protected static float cos(float f) {
		return Mth.cos(f);
	}

	protected static void look(ModelPart head, RigPose s, float factor) {
		head.yRot += s.headYaw * DEG * factor;
		head.xRot += s.headPitch * DEG * factor;
	}

	protected static void walk(ModelPart left, ModelPart right, RigPose s, float freq, float amp) {
		float swing = cos(s.walkPos * freq) * amp * s.walkSpeed;
		left.xRot += swing;
		right.xRot -= swing;
	}

	/** Determinisztikus "véletlen" egy időszelethez (rángásokhoz). */
	protected static int hash(int a, int b) {
		int h = a * 0x45d9f3b ^ b * 0x119de1f3;
		h = (h ^ (h >>> 16)) * 0x45d9f3b;
		return (h ^ (h >>> 16)) & 0x7fffffff;
	}

	/** Lépcsőzetes ("szaggatott") idő. */
	protected static float jerky(RigPose s, float step) {
		return (float) Math.floor(s.age / step) * step;
	}

	/** Ritka, hirtelen rándulás (-1..1): időszeletenként (every tick) chance% eséllyel. */
	protected static float twitch(RigPose s, int salt, int every, int chance) {
		int h = hash(s.seed * 31 + salt, (int) (s.age / every));
		return h % 100 < chance ? ((h >> 8) % 200 - 100) / 100F : 0F;
	}

	/** 0, ha egy játékos épp ránéz (megmerevedik), különben 1. */
	protected static float alive(RigPose s) {
		return s.watched ? 0F : 1F;
	}

	// ---------------- A mobok ----------------

	/** Null, a figyelő: mozdulatlan, csak a feje rándul néha, a hátán az indák lassan hullámzanak. */
	public static final Rig NULL = new Rig("null", RigMeshes::nullLayer, 1.0F, 0.4F, false, false) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("head");
			look(head, s, 1F);
			int slice = (int) (s.age / 37F);
			if (s.age % 37F < 3F && hash(slice, s.seed) % 3 == 0) {
				head.zRot += (hash(slice, 7) % 2 == 0 ? 0.45F : -0.45F);
				head.yRot += 0.25F;
			}
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.6662F, 1.0F);
			walk(p.get("right_arm"), p.get("left_arm"), s, 0.6662F, 0.5F);
			float sway = sin(s.age * 0.05F) * 0.04F;
			p.get("right_arm").zRot += 0.08F + sway;
			p.get("left_arm").zRot -= 0.08F + sway;
			tendrils(p, s, 1F);
		}
	};

	static void tendrils(RigParts p, RigPose s, float strength) {
		for (int i = 0; i < 3; i++) {
			ModelPart t = p.get("body/tendril_" + i);
			t.xRot += (sin(s.age * 0.09F + i * 1.7F) * 0.22F + s.walkSpeed * 0.5F) * strength;
			t.zRot += sin(s.age * 0.06F + i * 2.3F) * 0.15F * strength;
		}
	}

	/** Null harci alakja: lebeg, lógó lábak, varázslás / csapás / valóságszakítás pózok. */
	public static final Rig NULL_BOSS = new Rig("null", RigMeshes::nullLayer, 1.2F, 0.6F, false, false) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("head"), body = p.get("body");
			ModelPart ra = p.get("right_arm"), la = p.get("left_arm"), rl = p.get("right_leg"), ll = p.get("left_leg");
			look(head, s, 1F);
			// Lebegés: lógó, lassan himbálózó lábak
			rl.xRot += 0.25F + sin(s.age * 0.07F) * 0.08F;
			ll.xRot += 0.1F + sin(s.age * 0.07F + 1.3F) * 0.08F;
			rl.zRot += 0.05F;
			ll.zRot -= 0.05F;
			ra.zRot += 0.12F + sin(s.age * 0.05F) * 0.05F;
			la.zRot -= 0.12F + sin(s.age * 0.05F) * 0.05F;
			body.xRot += 0.08F;
			float tremble = sin(s.age * 2.1F) * 0.04F;
			switch (s.anim) {
				case NullBossEntity.ANIM_CAST -> {
					ra.xRot = -2.5F + tremble;
					la.xRot = -2.5F - tremble;
					ra.zRot = 0.3F;
					la.zRot = -0.3F;
					head.xRot = -0.5F;
					tendrils(p, s, 2.5F);
				}
				case NullBossEntity.ANIM_TEAR -> {
					ra.zRot = 1.45F + tremble;
					la.zRot = -1.45F - tremble;
					ra.xRot = -0.3F;
					la.xRot = -0.3F;
					head.xRot = -0.7F;
					head.zRot += tremble * 4F;
					for (int i = 0; i < 3; i++) p.get("body/tendril_" + i).xRot = 1.3F + sin(s.age * 0.3F + i) * 0.2F;
				}
				default -> tendrils(p, s, 1.4F);
			}
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot = -2.2F + s.attack * 2.6F;
				ra.yRot = -0.3F * a;
				body.yRot = -0.3F * a;
			}
		}
	};

	/** Glitch: rángatózó, néha elcsúszó, körülötte keringő "pixelek". */
	public static final Rig GLITCH = new Rig("glitch", RigMeshes::glitchLayer, 1.0F, 0.3F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body"), head = p.get("body/head");
			look(head, s, 1F);
			walk(p.get("left_leg"), p.get("right_leg"), s, 1.1F, 1.2F);
			walk(p.get("body/right_arm"), p.get("body/left_arm"), s, 1.1F, 0.9F);
			int frame = (int) (s.age / 3F);
			int h = hash(frame, s.seed);
			if (h % 6 == 0) {
				body.x += (h % 2 == 0 ? 1F : -1F);
				head.yRot += PI / 2F;
			}
			if (h % 11 == 0) head.y -= 1F;
			if (h % 9 == 0) p.get("body/right_arm").zRot += 0.9F;
			body.zRot += sin(s.age * 0.9F) * 0.03F;
			for (int i = 0; i < 3; i++) {
				ModelPart bit = p.get("bit_" + i);
				float angle = s.age * (0.18F + i * 0.05F) + i * 2.1F;
				float r = 5F + sin(s.age * 0.2F + i) * 1F;
				bit.x = cos(angle) * r;
				bit.z = sin(angle) * r;
				bit.y = 9F + sin(s.age * 0.31F + i * 1.9F) * 2.5F;
				bit.xRot = s.age * 0.2F;
				bit.yRot = s.age * 0.15F;
				bit.visible = hash(frame + i * 13, s.seed) % 8 != 0;
			}
		}
	};

	/** Üresség-járó: lassú, hosszú léptek, lógó karok, forgó glória, lengő ruharongyok. */
	public static final Rig VOID_WALKER = new Rig("void_walker", RigMeshes::voidWalkerLayer, 1.0F, 0.4F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("head");
			look(head, s, 1F);
			head.zRot += sin(s.age * 0.03F) * 0.15F;
			float stride = cos(s.walkPos * 0.4F) * 0.7F * s.walkSpeed;
			p.get("left_leg").xRot += stride;
			p.get("right_leg").xRot -= stride;
			ModelPart ra = p.get("right_arm"), la = p.get("left_arm");
			ra.xRot += stride * 0.6F + sin(s.age * 0.04F) * 0.05F;
			la.xRot -= stride * 0.6F - sin(s.age * 0.04F + 1F) * 0.05F;
			ra.zRot += 0.06F;
			la.zRot -= 0.06F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= 1.7F * a;
				la.xRot -= 1.7F * a;
			}
			ModelPart halo = p.get("head/halo");
			halo.zRot = s.age * 0.05F;
			halo.xScale = halo.yScale = 1F + sin(s.age * 0.1F) * 0.05F;
			p.get("body/skirt_front").xRot -= Math.abs(stride) * 0.5F + 0.05F;
			p.get("body/skirt_back").xRot += Math.abs(stride) * 0.5F + 0.05F + sin(s.age * 0.08F) * 0.06F;
		}
	};

	/** Töredék: forgó mag, körülötte keringő szilánkok; támadáskor összehúzódik, majd szétlövell. */
	public static final Rig FRAGMENT = new Rig("fragment", RigMeshes::fragmentLayer, 1.0F, 0.3F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float bob = sin(s.age * 0.1F) * 1F;
			ModelPart core = p.get("core");
			core.y += bob;
			core.xRot += s.age * 0.05F;
			core.yRot += s.age * 0.08F;
			float pulse = 1F + sin(s.age * 0.25F) * 0.08F;
			core.xScale = core.yScale = core.zScale = pulse;
			float squeeze = s.attack > 0F ? (s.attack < 0.4F ? -s.attack * 6F : (s.attack - 0.4F) * 5F - 2.4F) : 0F;
			for (int i = 0; i < 5; i++) {
				ModelPart shard = p.get("shard_" + i);
				float angle = s.age * 0.06F + i * PI * 2F / 5F;
				float r = 4.5F + sin(s.age * 0.1F + i) * 0.6F + squeeze;
				shard.x = cos(angle) * r;
				shard.z = sin(angle) * r;
				shard.y = 11F + bob + sin(s.age * 0.13F + i * 1.3F) * 1.5F;
				shard.yRot = -angle;
				shard.zRot = 0.35F;
			}
			ModelPart t0 = p.get("tail_0"), t1 = p.get("tail_1");
			t0.y += bob * 1.2F;
			t0.xRot += sin(s.age * 0.12F) * 0.2F;
			t0.yRot += s.age * 0.04F;
			t1.y += bob * 1.4F + sin(s.age * 0.2F) * 0.5F;
			t1.xRot += sin(s.age * 0.12F - 0.6F) * 0.3F;
		}
	};

	/** Null-őrszem: lebegő monolit, a levált kezek külön himbálóznak, körülötte lapok keringenek. */
	public static final Rig NULL_SENTINEL = new Rig("null_sentinel", RigMeshes::nullSentinelLayer, 1.0F, 0.7F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float bob = sin(s.age * 0.06F) * 1.0F;
			ModelPart torso = p.get("torso");
			torso.y += bob;
			torso.xRot += s.walkSpeed * 0.15F;
			look(p.get("torso/head"), s, 0.8F);
			p.get("torso/head/crown").yRot += s.age * 0.04F;
			p.get("torso/tail_0").xRot += sin(s.age * 0.07F) * 0.08F + s.walkSpeed * 0.3F;
			p.get("torso/tail_0/tail_1").xRot += sin(s.age * 0.07F - 0.8F) * 0.15F + s.walkSpeed * 0.3F;
			for (int side = 0; side < 2; side++) {
				ModelPart hand = p.get(side == 0 ? "right_hand" : "left_hand");
				float phase = side * 1.6F;
				hand.y += bob + sin(s.age * 0.07F + phase) * 1.2F;
				hand.xRot += sin(s.age * 0.05F + phase) * 0.12F - s.walkSpeed * 0.4F;
				hand.zRot += (side == 0 ? 1 : -1) * (0.1F + sin(s.age * 0.04F + phase) * 0.05F);
				if (s.attack > 0F) {
					float a = sin(s.attack * PI);
					hand.z -= a * 8F;
					hand.y -= a * 2F;
					hand.x += (side == 0 ? 1 : -1) * a * 4F;
					hand.xRot -= a * 1.3F;
				}
			}
			for (int i = 0; i < 4; i++) {
				ModelPart plate = p.get("plate_" + i);
				float angle = s.age * 0.05F + i * PI / 2F;
				plate.x = cos(angle) * 9.5F;
				plate.z = sin(angle) * 9.5F;
				plate.y = 6F + bob + sin(s.age * 0.1F + i) * 0.8F;
				plate.yRot = -angle + PI / 2F;
				plate.xRot = sin(s.age * 0.08F + i) * 0.2F;
			}
		}
	};

	/** Hamvadt lélek: lebeg, a ruhája alja füstként hullámzik és lemarad mozgás közben, karmai rángnak. */
	public static final Rig CINDER_WRAITH = new Rig("cinder_wraith", RigMeshes::cinderWraithLayer, 1.0F, 0.4F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float bob = sin(s.age * 0.08F) * 1.0F - 2F;
			for (String part : new String[]{"head", "body", "right_arm", "left_arm"}) p.get(part).y += bob;
			look(p.get("head"), s, 1F);
			p.get("body").xRot += s.walkSpeed * 0.25F;
			p.get("body/robe_low").xRot += sin(s.age * 0.1F) * 0.08F + s.walkSpeed * 0.3F;
			ModelPart w0 = p.get("body/robe_low/wisp_0"), w1 = p.get("body/robe_low/wisp_0/wisp_1");
			w0.xRot += sin(s.age * 0.1F - 0.8F) * 0.15F + s.walkSpeed * 0.4F;
			w0.zRot += sin(s.age * 0.07F) * 0.12F;
			w1.xRot += sin(s.age * 0.1F - 1.6F) * 0.25F + s.walkSpeed * 0.5F;
			w1.zRot += sin(s.age * 0.07F - 1F) * 0.2F;
			ModelPart ra = p.get("right_arm"), la = p.get("left_arm");
			ra.xRot += -0.25F + sin(s.age * 0.07F) * 0.1F;
			la.xRot += -0.25F + sin(s.age * 0.07F + 1.4F) * 0.1F;
			ra.zRot += 0.18F + sin(s.age * 0.05F) * 0.05F;
			la.zRot -= 0.18F + sin(s.age * 0.05F) * 0.05F;
			float curl = 0.25F + sin(s.age * 0.15F) * 0.15F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= 1.3F * a;
				la.xRot -= 1.3F * a;
				curl -= a * 0.6F;
			}
			p.get("right_arm/right_claw").xRot += curl;
			p.get("left_arm/left_claw").xRot += curl;
		}
	};

	/** Hamu-mászó: hármas lábú járás (tripod), rágók csattognak, a potroh ring. */
	public static final Rig ASH_CRAWLER = new Rig("ash_crawler", RigMeshes::ashCrawlerLayer, 1.0F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float phase = s.walkPos * 0.9F;
			float amp = Math.min(1F, s.walkSpeed * 1.6F);
			String[] sides = {"l", "r"};
			for (int si = 0; si < 2; si++) {
				float sx = si == 0 ? 1F : -1F;
				for (int i = 0; i < 3; i++) {
					boolean groupA = (i + si) % 2 == 0;
					float ph = phase + (groupA ? 0F : PI);
					ModelPart leg = p.get("thorax/leg_" + sides[si] + i);
					leg.yRot += sin(ph) * 0.4F * amp * sx;
					leg.zRot -= Math.max(0F, cos(ph)) * 0.4F * amp * sx;
					leg.zRot += sin(s.age * 0.2F + i + si * 3) * 0.03F * sx;
					p.get("thorax/leg_" + sides[si] + i + "/shin_" + sides[si] + i).zRot += Math.max(0F, cos(ph)) * 0.2F * amp * sx;
				}
			}
			ModelPart head = p.get("thorax/head");
			head.yRot += s.headYaw * DEG * 0.5F;
			head.xRot += s.headPitch * DEG * 0.5F;
			float snap = 0.12F + Math.max(0F, sin(s.age * 0.35F)) * 0.2F + (s.attack > 0F ? sin(s.attack * PI) * 0.5F : 0F);
			p.get("thorax/head/jaw_l").yRot -= snap;
			p.get("thorax/head/jaw_r").yRot += snap;
			ModelPart abdomen = p.get("thorax/abdomen");
			abdomen.yRot += sin(phase) * 0.1F * amp;
			abdomen.xRot += sin(s.age * 0.08F) * 0.05F;
			p.get("thorax/abdomen/stinger").xRot += sin(s.age * 0.1F) * 0.12F - (s.attack > 0F ? sin(s.attack * PI) * 0.8F : 0F);
			p.get("thorax").y -= Math.abs(sin(phase)) * 0.4F * amp;
		}
	};

	/** Csontlovas: lovagló testtartás, a köpeny lobog, a tempóval együtt csapkod. */
	public static final Rig BONE_RIDER = new Rig("bone_rider", RigMeshes::boneRiderLayer, 1.0F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("head"), ra = p.get("right_arm"), la = p.get("left_arm"), rl = p.get("right_leg"), ll = p.get("left_leg");
			look(head, s, 1F);
			float flap;
			if (s.passenger) {
				rl.xRot = -1.4F;
				rl.yRot = 0.31F;
				ll.xRot = -1.4F;
				ll.yRot = -0.31F;
				ra.xRot = -0.65F + sin(s.age * 0.3F) * 0.05F;
				la.xRot = -0.5F;
				flap = 0.6F + sin(s.age * 0.35F) * 0.15F;
			} else {
				walk(ll, rl, s, 0.6662F, 1.2F);
				walk(ra, la, s, 0.6662F, 0.8F);
				flap = s.walkSpeed * 0.7F + sin(s.age * 0.1F) * 0.05F;
			}
			ra.zRot += 0.05F;
			la.zRot -= 0.05F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot = -2.0F + s.attack * 2.2F;
				p.get("body").yRot += -0.25F * a;
			}
			p.get("body/cape").xRot += flap;
			p.get("body/cape/cape_low").xRot += flap * 0.5F + sin(s.age * 0.18F - 1F) * 0.12F;
		}
	};

	/** Bazaltgólem: nehéz, ringó járás; támadáskor két karral a feje fölé emel, majd lecsap. */
	public static final Rig BASALT_GOLEM = new Rig("basalt_golem", RigMeshes::basaltGolemLayer, 1.2F, 1.0F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float step = s.walkPos * 0.5F;
			ModelPart torso = p.get("torso");
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.5F, 0.7F);
			torso.zRot += sin(step) * 0.07F * s.walkSpeed;
			torso.yRot += cos(step) * 0.06F * s.walkSpeed;
			torso.y -= Math.abs(sin(step)) * 1.2F * s.walkSpeed;
			torso.xRot += sin(s.age * 0.05F) * 0.02F + 0.06F;
			ModelPart head = p.get("torso/head");
			head.yRot += s.headYaw * DEG * 0.6F;
			head.xRot += s.headPitch * DEG * 0.4F;
			ModelPart ra = p.get("torso/right_arm"), la = p.get("torso/left_arm");
			float armSwing = cos(step) * 0.4F * s.walkSpeed;
			ra.xRot += armSwing;
			la.xRot -= armSwing;
			ra.zRot += 0.08F + sin(s.age * 0.05F) * 0.02F;
			la.zRot -= 0.08F + sin(s.age * 0.05F) * 0.02F;
			if (s.attack > 0F) {
				float arm = s.attack < 0.5F ? -2.8F * (s.attack / 0.5F) : -2.8F + (s.attack - 0.5F) / 0.5F * 3.0F;
				ra.xRot = arm;
				la.xRot = arm;
				ra.zRot = -0.2F;
				la.zRot = 0.2F;
				torso.xRot += s.attack < 0.5F ? -0.15F * s.attack * 2F : 0.35F * (s.attack - 0.5F) * 2F;
			}
		}
	};

	/** Árnyékvarjú: repüléskor csapkodó, kétrészes szárnyak; a földön összecsukja őket, és néha a földbe csíp. */
	// ================= A Sötétség lényei =================
	// Hátborzongató mozgás: szaggatott idő, ritka rándulások, és ha nézed őket, megmerevednek (s.watched).

	/** Fénymoly: szabálytalan szárnycsapás, ami néha megakad; a lábai lógnak, a csápjai tapogatóznak. */
	public static final Rig LIGHT_MOTH = new Rig("light_moth", RigMeshes::lightMothLayer, 1.0F, 0.15F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			boolean pause = hash(s.seed, (int) (s.age / 9F)) % 5 == 0;
			float flap = pause ? 0.1F : sin(s.age * 1.9F + s.seed);
			p.get("body/wing_l").zRot -= 0.3F + flap * 0.9F;
			p.get("body/wing_r").zRot += 0.3F + flap * 0.9F;
			ModelPart body = p.get("body");
			body.y += sin(s.age * 0.3F + s.seed) * 1.2F + twitch(s, 3, 7, 25) * 1.5F;
			body.xRot += 0.15F;
			p.get("body/head/antenna_l").xRot += sin(s.age * 0.2F) * 0.15F + twitch(s, 5, 5, 30) * 0.4F;
			p.get("body/head/antenna_r").xRot += sin(s.age * 0.23F + 1F) * 0.15F + twitch(s, 6, 5, 30) * 0.4F;
			for (int i = 0; i < 6; i++) p.get("body/leg_" + i).xRot += sin(s.age * 0.15F + i) * 0.25F;
		}
	};

	/** Lámpáshal: lassú, lebegő úszás; az állkapcsa tátva, a csali ingaként leng; néha hirtelen összecsattan. */
	public static final Rig LANTERN_FISH = new Rig("lantern_fish", RigMeshes::lanternFishLayer, 1.0F, 0.3F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float wave = sin(s.age * 0.18F + s.seed);
			p.get("body").yRot += wave * 0.08F;
			p.get("body/tail").yRot += sin(s.age * 0.18F + s.seed - 1F) * 0.4F;
			p.get("body/fin_l").zRot -= sin(s.age * 0.3F) * 0.25F;
			p.get("body/fin_r").zRot += sin(s.age * 0.3F) * 0.25F;
			p.get("body/head/lure").xRot += sin(s.age * 0.08F) * 0.3F;
			p.get("body/head/lure/lure_tip").xRot += sin(s.age * 0.08F - 0.8F) * 0.4F;
			ModelPart jaw = p.get("body/head/jaw");
			int slice = (int) (s.age / 60F);
			float t = s.age % 60F;
			if (hash(slice, s.seed) % 3 == 0 && t < 4F) jaw.xRot -= 0.45F * (1F - t / 4F);
			if (s.attack > 0F) jaw.xRot -= sin(s.attack * PI) * 0.45F;
		}
	};

	/** Árnyfarkas: lesunyt fej, ide-oda ránduló nyak; szaggatott, túl gyors vágta; a pofája kitátva marad. */
	public static final Rig SHADOW_WOLF = new Rig("shadow_wolf", RigMeshes::shadowWolfLayer, 1.0F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body"), neck = p.get("body/neck"), head = p.get("body/neck/head");
			float life = alive(s);
			head.yRot += s.headYaw * DEG * 0.6F + twitch(s, 1, 6, 30) * 0.5F * life;
			head.xRot += s.headPitch * DEG * 0.4F;
			neck.xRot += sin(s.age * 0.05F) * 0.05F * life;
			float run = s.walkPos * 0.9F;
			float amp = 1.15F * s.walkSpeed;
			p.get("leg_fl").xRot += cos(run) * amp;
			p.get("leg_br").xRot += cos(run) * amp;
			p.get("leg_fr").xRot += cos(run + PI) * amp;
			p.get("leg_bl").xRot += cos(run + PI) * amp;
			body.y += sin(run * 2F) * 0.6F * s.walkSpeed;
			p.get("body/tail").yRot += sin(s.age * 0.12F) * 0.15F * life;
			p.get("body/neck/head/jaw").xRot += 0.15F + Math.max(0F, sin(s.age * 0.07F)) * 0.15F * life;
			if (s.watched) head.zRot += 0.35F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				neck.xRot -= a * 0.4F;
				p.get("body/neck/head/jaw").xRot += a * 0.6F;
				body.z -= a * 2F;
			}
		}
	};

	/** Leselkedő szem: a szár lassan ring, a szem mindig téged követ; ritkán lassan lehunyja, a csápok rángatóznak. */
	public static final Rig WATCHING_EYE = new Rig("watching_eye", RigMeshes::watchingEyeLayer, 1.0F, 0.4F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart stalk = p.get("stalk"), neck = p.get("stalk/neck"), eye = p.get("stalk/neck/eye");
			stalk.zRot += sin(s.age * 0.03F + s.seed) * 0.05F;
			neck.xRot += sin(s.age * 0.04F) * 0.06F;
			eye.yRot += s.headYaw * DEG;
			eye.xRot += s.headPitch * DEG * 0.8F;
			eye.zRot += twitch(s, 2, 8, 15) * 0.25F;
			if (s.watched) {
				// Ha visszanézel: közelebb hajol
				neck.xRot -= 0.25F;
				eye.xScale = eye.yScale = eye.zScale = 1.08F;
			}
			for (int i = 0; i < 5; i++) p.get("tendril_" + i).yRot += sin(s.age * 0.06F + i * 1.7F) * 0.08F + twitch(s, 10 + i, 5, 20) * 0.2F;
			if (s.hurt) eye.zRot += sin(s.age * 2F) * 0.2F;
		}
	};

	/** Hamvas vándor: görnyedt, egyenetlen, vonszolódó lépések; a fej félrebillen és rándul; a hosszú karok lógnak. */
	public static final Rig ASH_WANDERER = new Rig("ash_wanderer", RigMeshes::ashWandererLayer, 1.0F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("body/neck/head");
			float life = alive(s);
			look(head, s, 0.5F);
			head.zRot += 0.25F + twitch(s, 1, 6, 35) * 0.6F * life;
			float w = s.walkPos * 0.5F;
			p.get("left_leg").xRot += cos(w) * 0.6F * s.walkSpeed;
			p.get("right_leg").xRot -= cos(w) * 0.35F * s.walkSpeed; // a jobb lábát húzza
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.xRot += sin(w) * 0.15F * s.walkSpeed + sin(s.age * 0.04F) * 0.05F * life;
			la.xRot -= sin(w + 0.7F) * 0.12F * s.walkSpeed;
			p.get("body").zRot += sin(w) * 0.1F * s.walkSpeed;
			p.get("body/right_arm/right_hand").xRot += twitch(s, 4, 4, 25) * 0.5F * life;
			p.get("body/left_arm/left_hand").xRot += twitch(s, 5, 4, 25) * 0.5F * life;
			if (s.watched) head.yRot += s.headYaw * DEG * 0.5F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 1.9F;
				la.xRot -= a * 1.6F;
			}
		}
	};

	/** Üvegpók: térdben tört lábak, rángatózó, kihagyó lépések; a potroh lüktet. */
	public static final Rig GLASS_SPIDER = new Rig("glass_spider", RigMeshes::glassSpiderLayer, 1.0F, 0.6F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			look(p.get("body/head"), s, 0.5F);
			float w = jerky(s, 2F) * 0.3F + s.walkPos * 1.4F;
			for (int i = 0; i < 8; i++) {
				ModelPart leg = p.get("body/leg_" + i);
				float phase = (i % 2 == 0 ? 0F : PI) + (i >= 4 ? PI : 0F);
				leg.yRot += cos(w + phase) * 0.35F * s.walkSpeed;
				leg.zRot += Math.abs(sin(w + phase)) * 0.35F * s.walkSpeed * (i < 4 ? -1F : 1F);
				leg.zRot += twitch(s, 20 + i, 4, 10) * 0.25F * alive(s);
			}
			float pulse = 1F + sin(s.age * 0.12F) * 0.04F;
			p.get("body/abdomen").xScale = pulse;
			p.get("body/abdomen").zScale = pulse;
			p.get("body/head/fang_l").xRot += Math.max(0F, sin(s.age * 0.3F)) * 0.2F;
			p.get("body/head/fang_r").xRot += Math.max(0F, sin(s.age * 0.3F + 0.5F)) * 0.2F;
			if (s.attack > 0F) p.get("body/head").xRot += sin(s.attack * PI) * 0.5F;
		}
	};

	/** Szívpióca: nedves hullámzás, a szívókája tátog. */
	public static final Rig HEART_LEECH = new Rig("heart_leech", RigMeshes::heartLeechLayer, 1.0F, 0.25F, false, false) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float w = s.walkPos * 1.4F + s.age * 0.1F;
			float amp = 0.2F + 0.35F * s.walkSpeed;
			String path = "seg_0";
			p.get(path).yRot += sin(w) * amp * 0.5F + s.headYaw * DEG * 0.4F;
			for (int i = 1; i < 5; i++) {
				path += "/seg_" + i;
				p.get(path).yRot += sin(w - i * 0.9F) * amp;
				p.get(path).y -= Math.max(0F, sin(w - i * 0.9F)) * 0.8F * s.walkSpeed;
			}
			float gape = Math.max(0F, sin(s.age * 0.25F + s.seed)) * 0.08F;
			p.get("seg_0").xScale = 1F + gape;
			p.get("seg_0").yScale = 1F + gape;
			if (s.attack > 0F) p.get("seg_0").xRot -= sin(s.attack * PI) * 0.7F;
		}
	};

	/** Kísértetpolgár: lebeg, a feje oldalra bicsaklik, a karjai mozdulatlanul lógnak; ha nézed, lassan feléd fordul. */
	public static final Rig GHOST_CITIZEN = new Rig("ghost_citizen", RigMeshes::ghostCitizenLayer, 1.0F, 0.0F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body"), neck = p.get("body/neck"), head = p.get("body/neck/head");
			body.y += sin(s.age * 0.06F + s.seed) * 1.0F - 1.5F;
			float life = alive(s);
			neck.zRot += sin(s.age * 0.03F) * 0.06F * life + twitch(s, 2, 9, 20) * 0.3F * life;
			if (s.watched) {
				head.yRot += s.headYaw * DEG;
				neck.zRot -= 0.25F;
			}
			p.get("body/right_arm").xRot += s.walkSpeed * 0.15F;
			p.get("body/left_arm").xRot += s.walkSpeed * 0.15F;
			p.get("body/robe").xRot += s.walkSpeed * 0.4F + sin(s.age * 0.07F) * 0.05F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				p.get("body/right_arm").xRot -= a * 1.8F;
				p.get("body/left_arm").xRot -= a * 1.8F;
			}
		}
	};

	/** Csontskorpió: kattogó, szaggatott futás; a fullánk folyton remeg; a rágók csattognak. */
	public static final Rig BONE_SCORPION = new Rig("bone_scorpion", RigMeshes::boneScorpionLayer, 1.0F, 0.6F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float w = s.walkPos * 1.5F;
			for (int i = 0; i < 6; i++) {
				ModelPart leg = p.get("body/leg_" + i);
				float phase = (i % 2 == 0 ? 0F : PI) + (i >= 3 ? PI : 0F);
				leg.yRot += cos(w + phase) * 0.35F * s.walkSpeed;
				leg.zRot += Math.abs(sin(w + phase)) * 0.3F * s.walkSpeed * (i < 3 ? -1F : 1F);
			}
			float snap = Math.max(0F, sin(s.age * 0.5F + s.seed)) * 0.25F;
			p.get("body/head/mandible_l").yRot += snap;
			p.get("body/head/mandible_r").yRot -= snap;
			p.get("body/claw_l").yRot += sin(s.age * 0.06F) * 0.1F;
			p.get("body/claw_r").yRot -= sin(s.age * 0.06F) * 0.1F;
			ModelPart t0 = p.get("body/tail_0"), t2 = p.get("body/tail_0/tail_1/tail_2");
			t0.xRot += sin(s.age * 0.05F) * 0.05F;
			t2.xRot += sin(s.age * 1.3F) * 0.03F; // remegés
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				t0.xRot += a * 0.5F;
				p.get("body/tail_0/tail_1").xRot += a * 0.6F;
				t2.xRot += a * 0.6F;
			}
		}
	};

	/** Mélységi angolna: kígyózó úszás, tátott, tűfogú száj. */
	public static final Rig ABYSS_EEL = new Rig("abyss_eel", RigMeshes::abyssEelLayer, 1.0F, 0.3F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float w = s.age * 0.35F + s.seed;
			p.get("head").yRot += sin(w) * 0.12F;
			String path = "head";
			for (int i = 0; i < 5; i++) {
				path += "/seg_" + i;
				p.get(path).yRot += sin(w - (i + 1) * 0.8F) * (0.3F + i * 0.05F);
			}
			p.get("head/jaw").xRot += 0.2F + Math.max(0F, sin(s.age * 0.1F)) * 0.15F + (s.attack > 0F ? sin(s.attack * PI) * 0.7F : 0F);
		}
	};

	/** A Néma: vak, lassú keresés; a fejét túl messzire billenti, hallgatózik; a hosszú ujjak rángatóznak. */
	public static final Rig MUTE = new Rig("mute", RigMeshes::muteLayer, 1.0F, 0.6F, false, false) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("body/neck/head");
			head.zRot += sin(s.age * 0.04F + s.seed) * 0.3F;
			head.yRot += sin(s.age * 0.03F) * 0.5F;
			int slice = (int) (s.age / 45F);
			float t = s.age % 45F;
			if (hash(slice, s.seed) % 3 == 0 && t < 6F) head.zRot += 0.8F; // hirtelen, hallgatózó billenés
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.4F, 0.7F);
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.xRot += sin(s.walkPos * 0.4F) * 0.2F * s.walkSpeed;
			la.xRot -= sin(s.walkPos * 0.4F) * 0.2F * s.walkSpeed;
			ra.zRot += 0.05F;
			la.zRot -= 0.05F;
			p.get("body/right_arm/right_hand").xRot += twitch(s, 3, 3, 40) * 0.6F;
			p.get("body/left_arm/left_hand").xRot += twitch(s, 4, 3, 40) * 0.6F;
			p.get("body").xRot += 0.12F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 2.5F;
				la.xRot -= a * 2.5F;
			}
		}
	};

	/** Kéregőr: nehéz, recsegő léptek; az ágai rándulnak; ha nézed, megdermed, mint egy közönséges fa. */
	public static final Rig BARKGUARD = new Rig("barkguard", RigMeshes::barkguardLayer, 1.0F, 1.0F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float life = alive(s);
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.35F, 0.5F);
			ModelPart body = p.get("body");
			body.zRot += sin(s.walkPos * 0.18F) * 0.06F * s.walkSpeed;
			for (String c : new String[]{"crown_0", "crown_1", "crown_2"}) {
				p.get("body/" + c).zRot += sin(s.age * 0.04F + c.hashCode()) * 0.03F * life + twitch(s, c.hashCode(), 7, 15) * 0.2F * life;
			}
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.xRot += sin(s.walkPos * 0.35F) * 0.35F * s.walkSpeed;
			la.xRot -= sin(s.walkPos * 0.35F) * 0.35F * s.walkSpeed;
			p.get("body/right_arm/right_claw").xRot += twitch(s, 7, 5, 25) * 0.4F * life;
			p.get("body/left_arm/left_claw").xRot += twitch(s, 8, 5, 25) * 0.4F * life;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 2.0F;
				la.xRot -= a * 2.0F;
				body.xRot += a * 0.2F;
			}
		}
	};

	/** Tüskés lebegő: lassan forog, a szeme követ; a tüskék rángva nyúlnak; lövés előtt összehúzódik. */
	public static final Rig SPIKED_FLOATER = new Rig("spiked_floater", RigMeshes::spikedFloaterLayer, 1.0F, 0.4F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart core = p.get("core");
			core.y += sin(s.age * 0.06F + s.seed) * 1.2F;
			core.yRot += s.headYaw * DEG + twitch(s, 1, 6, 20) * 0.3F;
			core.xRot += s.headPitch * DEG * 0.6F;
			for (int i = 0; i < 10; i++) {
				ModelPart spike = p.get("core/spike_" + i);
				float pulse = 1F + sin(s.age * 0.15F + i) * 0.06F + twitch(s, 30 + i, 5, 15) * 0.2F - (s.attack > 0F ? sin(s.attack * PI) * 0.3F : 0F);
				spike.yScale = Math.max(0.4F, pulse);
			}
			if (s.hurt) core.zRot += sin(s.age * 3F) * 0.3F;
		}
	};

	/** Fényfaló: rángatózó, bugyborékoló kátránytest, tapogatózó nyúlványok, csepegés. */
	public static final Rig LIGHT_EATER = new Rig("light_eater", RigMeshes::lightEaterLayer, 1.0F, 0.5F, false, false) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body");
			float squash = sin(s.age * 0.2F + s.seed) * 0.07F + sin(s.walkPos * 0.8F) * 0.12F * s.walkSpeed + twitch(s, 1, 4, 25) * 0.06F;
			body.yScale = 1F + squash;
			body.xScale = 1F - squash * 0.5F;
			body.zScale = 1F - squash * 0.5F;
			p.get("body/maw").y += Math.max(0F, sin(s.age * 0.35F)) * 1.0F;
			p.get("body/blob_0").y += sin(s.age * 0.18F) * 0.6F;
			p.get("body/blob_1").y += sin(s.age * 0.18F + 1.5F) * 0.6F;
			p.get("body/arm_l").xRot += sin(s.age * 0.1F) * 0.3F + twitch(s, 2, 5, 30) * 0.4F;
			p.get("body/arm_r").xRot += sin(s.age * 0.1F + 2F) * 0.3F + twitch(s, 3, 5, 30) * 0.4F;
			for (int i = 0; i < 4; i++) p.get("body/drip_" + i).yScale = 1F + ((s.age * 0.05F + i * 0.3F) % 1F) * 1.5F;
		}
	};

	/** Fényvadász: lapul, a koponyafeje szimatolva rángatózik; vadászatkor négykézláb ront előre. */
	public static final Rig LIGHT_HUNTER = new Rig("light_hunter", RigMeshes::lightHunterLayer, 1.0F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("body/neck/head");
			look(head, s, 0.6F);
			head.yRot += twitch(s, 1, 3, 40) * 0.3F * alive(s);
			head.zRot += twitch(s, 2, 5, 25) * 0.3F * alive(s);
			p.get("body/neck/head/jaw").xRot += 0.1F + Math.max(0F, sin(s.age * 0.2F)) * 0.15F;
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.9F, 1.1F);
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.xRot += cos(s.walkPos * 0.9F) * 1.0F * s.walkSpeed;
			la.xRot -= cos(s.walkPos * 0.9F) * 1.0F * s.walkSpeed;
			p.get("body").xRot += s.walkSpeed * 0.25F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 1.6F;
				la.xRot -= a * 1.6F;
				p.get("body/neck/head/jaw").xRot += a * 0.6F;
			}
		}
	};

	/** Visszhang: arctalan mása a játékosnak; mozdulatai késve, kihagyva követik egymást, néha egy pillanatra széthúzódik. */
	public static final Rig ECHO = new Rig("echo", RigMeshes::echoLayer, 1.0F, 0.0F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("body/head");
			look(head, s, 1F);
			float w = (float) Math.floor(s.walkPos * 2F) / 2F; // szaggatott lépések
			p.get("left_leg").xRot += cos(w * 0.6662F) * 1.2F * s.walkSpeed;
			p.get("right_leg").xRot -= cos(w * 0.6662F) * 1.2F * s.walkSpeed;
			p.get("body/right_arm").xRot -= cos(w * 0.6662F) * 0.8F * s.walkSpeed;
			p.get("body/left_arm").xRot += cos(w * 0.6662F) * 0.8F * s.walkSpeed;
			int slice = (int) (s.age / 11F);
			if (hash(slice, s.seed) % 4 == 0) {
				head.zRot += 0.35F;
				p.get("body").x += 0.6F;
				p.get("body").yScale = 1.08F;
			}
		}
	};

	/** Éji vándor: hosszú, lassú, ingó lépések; a koponyafej néha túl gyorsan fordul. */
	public static final Rig NIGHT_STRIDER = new Rig("night_strider", RigMeshes::nightStriderLayer, 1.0F, 1.0F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float w = s.walkPos * 0.55F;
			float amp = 0.7F * s.walkSpeed;
			p.get("leg_fl").xRot += cos(w) * amp;
			p.get("leg_br").xRot += cos(w) * amp;
			p.get("leg_fr").xRot += cos(w + PI) * amp;
			p.get("leg_bl").xRot += cos(w + PI) * amp;
			ModelPart body = p.get("body"), neck = p.get("body/neck"), head = p.get("body/neck/head");
			body.y += sin(w * 2F) * 0.7F * s.walkSpeed;
			neck.xRot += sin(w * 2F) * 0.08F * s.walkSpeed + sin(s.age * 0.04F) * 0.04F;
			head.yRot += s.headYaw * DEG * 0.6F + (s.passenger ? 0F : twitch(s, 1, 8, 15) * 0.5F);
			head.xRot += s.headPitch * DEG * 0.4F;
			p.get("body/neck/head/jaw").xRot += Math.max(0F, sin(s.age * 0.05F)) * 0.1F;
			p.get("body/tail").zRot += sin(s.age * 0.1F + s.seed) * 0.2F;
			if (!s.passenger && s.walkSpeed < 0.05F) {
				int slice = (int) (s.age / 80F);
				float t = s.age % 80F;
				if (hash(slice, s.seed) % 3 == 0 && t < 30F) neck.xRot += sin(t / 30F * PI) * 0.6F;
			}
		}
	};

	// ================= A biom-őrzők =================

	public static final Rig ASH_SHEPHERD = new Rig("ash_shepherd", RigMeshes::ashShepherdLayer, 1.25F, 1.00F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			look(p.get("body/head"), s, 0.6F);
			ModelPart body = p.get("body"), robe = p.get("robe");
			body.zRot += sin(s.walkPos * 0.3F) * 0.05F * s.walkSpeed;
			robe.xRot += s.walkSpeed * 0.2F + sin(s.age * 0.06F) * 0.03F;
			body.y += sin(s.age * 0.05F) * 0.4F;
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.xRot += -0.4F + sin(s.walkPos * 0.4F) * 0.3F * s.walkSpeed;
			la.xRot += sin(s.walkPos * 0.4F + PI) * 0.3F * s.walkSpeed + sin(s.age * 0.04F) * 0.05F;
			p.get("body/head/antler_l").zRot += sin(s.age * 0.05F) * 0.03F;
			p.get("body/head/antler_r").zRot -= sin(s.age * 0.05F) * 0.03F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 1.8F;
				body.xRot += a * 0.25F;
			}
		}
	};

	public static final Rig THOUSAND_EYED = new Rig("thousand_eyed", RigMeshes::thousandEyedLayer, 1.7F, 0.00F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart core = p.get("core");
			core.y += sin(s.age * 0.06F + s.seed) * 1.5F;
			core.yRot += s.headYaw * DEG * 0.5F;
			core.xRot += s.headPitch * DEG * 0.5F;
			for (int i = 0; i < 6; i++) {
				ModelPart eye = p.get("core/eye_" + i);
				eye.yRot += i * (PI / 3F) + s.age * 0.03F;
				eye.xRot += sin(s.age * 0.05F + i) * 0.5F;
			}
			for (int i = 0; i < 4; i++) p.get("core/tendril_" + i).xRot += sin(s.age * 0.1F + i) * 0.3F;
			if (s.hurt) core.zRot += sin(s.age * 2.5F) * 0.15F;
		}
	};

	public static final Rig GLASS_COLOSSUS = new Rig("glass_colossus", RigMeshes::glassColossusLayer, 1.35F, 1.62F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			look(p.get("body/head"), s, 0.5F);
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.35F, 0.6F);
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.xRot += sin(s.walkPos * 0.35F) * 0.4F * s.walkSpeed;
			la.xRot -= sin(s.walkPos * 0.35F) * 0.4F * s.walkSpeed;
			p.get("body").y += Math.abs(sin(s.walkPos * 0.35F)) * 1.0F * s.walkSpeed;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 2.2F;
				la.xRot -= a * 2.2F;
			}
		}
	};

	public static final Rig BEATING_HEART = new Rig("beating_heart", RigMeshes::beatingHeartLayer, 1.5F, 1.50F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart heart = p.get("heart");
			float t = (s.age % 40F) / 40F;
			float beat = t < 0.1F ? sin(t / 0.1F * PI) : t > 0.2F && t < 0.3F ? sin((t - 0.2F) / 0.1F * PI) * 0.6F : 0F;
			float scale = 1F + beat * 0.08F;
			heart.xScale = scale;
			heart.yScale = scale;
			heart.zScale = scale;
			for (int i = 0; i < 4; i++) p.get("heart/vessel_" + i).xRot += beat * 0.15F + sin(s.age * 0.05F + i) * 0.04F;
			p.get("heart/aorta").xRot += beat * 0.1F;
		}
	};

	public static final Rig LAST_KING = new Rig("last_king", RigMeshes::lastKingLayer, 1.25F, 0.88F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			look(p.get("body/head"), s, 0.8F);
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.6662F, 0.8F);
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.xRot += -0.2F + sin(s.walkPos * 0.6662F) * 0.4F * s.walkSpeed;
			la.xRot -= sin(s.walkPos * 0.6662F) * 0.5F * s.walkSpeed;
			p.get("body/cape").xRot += 0.1F + s.walkSpeed * 0.5F + sin(s.age * 0.08F) * 0.05F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 2.0F;
				ra.yRot += a * 0.5F;
			}
		}
	};

	public static final Rig BONE_WORM = new Rig("bone_worm", RigMeshes::boneWormLayer, 1.8F, 1.80F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float w = s.age * 0.25F + s.walkPos * 0.5F;
			ModelPart head = p.get("head");
			head.yRot += s.headYaw * DEG * 0.5F + sin(w) * 0.1F;
			head.xRot += s.headPitch * DEG * 0.3F;
			String path = "head";
			for (int i = 0; i < 5; i++) {
				path += "/seg_" + i;
				p.get(path).yRot += sin(w - (i + 1) * 0.8F) * 0.25F;
				p.get(path).xRot += sin(w * 0.5F - i) * 0.05F;
			}
			float bite = s.attack > 0F ? sin(s.attack * PI) * 0.6F : Math.max(0F, sin(s.age * 0.2F)) * 0.15F;
			p.get("head/mandible_l").yRot -= bite;
			p.get("head/mandible_r").yRot += bite;
		}
	};

	public static final Rig ABYSSAL = new Rig("abyssal", RigMeshes::abyssalLayer, 1.6F, 1.92F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float wave = sin(s.age * 0.15F + s.seed);
			p.get("body").yRot += wave * 0.06F;
			p.get("body/tail").yRot += sin(s.age * 0.15F + s.seed - 1F) * 0.4F;
			p.get("body/fin_l").zRot -= sin(s.age * 0.2F) * 0.25F;
			p.get("body/fin_r").zRot += sin(s.age * 0.2F) * 0.25F;
			p.get("body/head/lure").xRot += sin(s.age * 0.07F) * 0.2F;
			p.get("body/head/lure").zRot += sin(s.age * 0.05F) * 0.15F;
			float open = s.attack > 0F ? sin(s.attack * PI) * 0.7F : Math.max(0F, sin(s.age * 0.04F)) * 0.25F;
			p.get("body/head/jaw").xRot += open;
		}
	};

	public static final Rig SILENT_ONE = new Rig("silent_one", RigMeshes::silentOneLayer, 1.0F, 0.0F, true, false) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("body/head");
			head.zRot += sin(s.age * 0.03F + s.seed) * 0.2F;
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.4F, 0.6F);
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.zRot += 0.05F + sin(s.age * 0.04F) * 0.04F;
			la.zRot -= 0.05F + sin(s.age * 0.04F) * 0.04F;
			ra.xRot += sin(s.walkPos * 0.4F) * 0.2F * s.walkSpeed;
			la.xRot -= sin(s.walkPos * 0.4F) * 0.2F * s.walkSpeed;
			p.get("body/head/veil").xRot += s.walkSpeed * 0.2F + sin(s.age * 0.05F) * 0.03F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 2.6F;
				la.xRot -= a * 2.6F;
			}
		}
	};

	public static final Rig THE_DARKNESS = new Rig("the_darkness", RigMeshes::theDarknessLayer, 3.0F, 0.0F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body");
			body.y += sin(s.age * 0.05F + s.seed) * 1.2F;
			body.xRot += 0.08F + sin(s.age * 0.04F) * 0.03F;
			look(p.get("body/head"), s, 0.7F);
			p.get("body/head/brow_eye").xScale = p.get("body/head/brow_eye").yScale = 1F + Math.max(0F, sin(s.age * 0.13F)) * 0.25F;
			ModelPart ra = p.get("body/right_arm"), la = p.get("body/left_arm");
			ra.zRot += sin(s.age * 0.06F) * 0.08F;
			la.zRot -= sin(s.age * 0.06F + 1F) * 0.08F;
			ra.xRot += sin(s.age * 0.05F) * 0.1F;
			la.xRot += sin(s.age * 0.05F + PI) * 0.1F;
			p.get("body/right_arm/right_claw").xRot += sin(s.age * 0.1F) * 0.15F;
			p.get("body/left_arm/left_claw").xRot += sin(s.age * 0.1F + 1F) * 0.15F;
			p.get("body/skirt").xRot += sin(s.age * 0.07F) * 0.06F;
			for (int i = 0; i < 8; i++) {
				ModelPart t = p.get("body/tendril_" + i);
				t.xRot += sin(s.age * 0.08F + i * 0.9F) * 0.18F;
				t.zRot += sin(s.age * 0.06F + i * 1.3F) * 0.1F;
				p.get("body/tendril_" + i + "/tip_" + i).xRot += sin(s.age * 0.12F + i) * 0.35F;
			}
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				ra.xRot -= a * 2.4F;
				la.xRot -= a * 2.4F;
				body.xRot += a * 0.3F;
				for (int i = 0; i < 8; i++) p.get("body/tendril_" + i).xRot -= a * 0.5F;
			}
		}
	};

	public static final Rig SOUL_OWL = new Rig("soul_owl", RigMeshes::soulOwlLayer, 1.0F, 0.3F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body"), head = p.get("body/head");
			ModelPart wl = p.get("body/wing_l"), wr = p.get("body/wing_r");
			ModelPart tl = p.get("body/wing_l/wingtip_l"), tr = p.get("body/wing_r/wingtip_r");
			look(head, s, 1.0F);
			if (s.airborne) {
				// Széles, lassú, néma szárnycsapások
				float flap = sin(s.age * 0.75F + s.seed);
				wl.zRot -= 1.45F + flap * 1.05F;
				wr.zRot += 1.45F + flap * 1.05F;
				tl.zRot -= sin(s.age * 0.75F + s.seed - 0.8F) * 0.6F;
				tr.zRot += sin(s.age * 0.75F + s.seed - 0.8F) * 0.6F;
				body.xRot += 0.55F;
				head.xRot -= 0.45F;
				p.get("leg_l").xRot += 0.9F;
				p.get("leg_r").xRot += 0.9F;
				p.get("leg_l").y -= 1.5F;
				p.get("leg_r").y -= 1.5F;
			} else {
				wl.zRot += sin(s.age * 0.06F) * 0.03F;
				wr.zRot -= sin(s.age * 0.06F) * 0.03F;
				walk(p.get("leg_l"), p.get("leg_r"), s, 1.2F, 1.0F);
				// Bagoly-fejforgatás: néha szinte teljesen hátrafordítja a fejét
				int slice = (int) (s.age / 60F);
				float t = s.age % 60F;
				if (hash(slice, s.seed) % 3 == 0) {
					float turn = t < 10F ? t / 10F : t < 40F ? 1F : Math.max(0F, 1F - (t - 40F) / 10F);
					head.yRot += turn * (hash(slice, s.seed + 3) % 2 == 0 ? 2.6F : -2.6F);
				}
				if (hash(slice, s.seed + 1) % 4 == 0 && t < 12F) head.zRot += sin(t / 12F * PI) * 0.5F;
				p.get("body/tail").xRot += sin(s.age * 0.1F) * 0.05F;
				body.y += sin(s.age * 0.07F) * 0.15F;
			}
		}
	};

	public static final Rig SHADOW_CROW = new Rig("shadow_crow", RigMeshes::shadowCrowLayer, 1.0F, 0.25F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body"), head = p.get("body/head");
			ModelPart wl = p.get("body/wing_l"), wr = p.get("body/wing_r");
			ModelPart tl = p.get("body/wing_l/wingtip_l"), tr = p.get("body/wing_r/wingtip_r");
			look(head, s, 0.8F);
			if (s.airborne) {
				float flap = sin(s.age * 1.15F + s.seed);
				wl.zRot -= 1.35F + flap * 0.95F;
				wr.zRot += 1.35F + flap * 0.95F;
				tl.zRot -= sin(s.age * 1.15F + s.seed - 0.7F) * 0.55F;
				tr.zRot += sin(s.age * 1.15F + s.seed - 0.7F) * 0.55F;
				body.xRot -= 0.1F;
				p.get("leg_l").xRot += 1.2F;
				p.get("leg_r").xRot += 1.2F;
				p.get("leg_l").y -= 1F;
				p.get("leg_r").y -= 1F;
				p.get("body/tail").xRot += sin(s.age * 0.3F) * 0.1F;
			} else {
				wl.zRot += sin(s.age * 0.08F) * 0.04F;
				wr.zRot -= sin(s.age * 0.08F) * 0.04F;
				walk(p.get("leg_l"), p.get("leg_r"), s, 1.5F, 1.2F);
				int slice = (int) (s.age / 25F);
				float t = s.age % 25F;
				if (hash(slice, s.seed) % 4 == 0 && t < 8F) head.xRot += sin(t / 8F * PI) * 1.0F;
				if (hash(slice, s.seed + 1) % 5 == 0) head.yRot += sin(t * 0.8F) * 0.4F;
				p.get("body/tail").xRot += sin(s.age * 0.12F) * 0.08F;
			}
			if (s.attack > 0F) head.xRot += sin(s.attack * PI) * 0.9F;
		}
	};

	/** Lélektárs: lebeg és ring, a farka füstként hullámzik, kis lángok keringenek körülötte. */
	public static final Rig SOUL_COMPANION = new Rig("soul_companion", RigMeshes::soulCompanionLayer, 1.0F, 0.2F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("head");
			float bob = sin(s.age * 0.1F) * 1.2F;
			head.y += bob;
			look(head, s, 1F);
			head.zRot += sin(s.age * 0.05F) * 0.08F;
			p.get("head/body").xRot += s.walkSpeed * 0.5F;
			p.get("head/body/tail_0").xRot += sin(s.age * 0.12F) * 0.25F + s.walkSpeed * 0.5F;
			p.get("head/body/tail_0").zRot += sin(s.age * 0.09F) * 0.2F;
			p.get("head/body/tail_0/tail_1").xRot += sin(s.age * 0.12F - 1F) * 0.35F + s.walkSpeed * 0.4F;
			p.get("head/body/arm_l").zRot -= 0.3F + sin(s.age * 0.15F) * 0.25F;
			p.get("head/body/arm_r").zRot += 0.3F + sin(s.age * 0.15F + 1F) * 0.25F;
			float pulse = 1F + sin(s.age * 0.2F) * 0.04F;
			head.xScale = head.yScale = head.zScale = pulse;
			for (int i = 0; i < 3; i++) {
				ModelPart f = p.get("flame_" + i);
				float a = s.age * 0.12F + i * PI * 2F / 3F;
				f.x = cos(a) * 6F;
				f.z = sin(a) * 6F;
				f.y = 10F + bob + sin(s.age * 0.2F + i * 2F) * 2F;
				f.xRot = s.age * 0.2F;
				f.yRot = s.age * 0.3F;
			}
		}
	};

	// ---------------- A régi mobok ----------------

	/** Emberalakú járás és ütés (a vanilla mozgásához hasonló, de saját részekkel). */
	static void humanoid(RigParts p, RigPose s, String prefix, float legAmp, float armAmp) {
		ModelPart ra = p.get(prefix + "right_arm"), la = p.get(prefix + "left_arm");
		walk(p.get("left_leg"), p.get("right_leg"), s, 0.6662F, legAmp);
		walk(ra, la, s, 0.6662F, armAmp);
		ra.zRot += cos(s.age * 0.09F) * 0.05F + 0.05F;
		la.zRot -= cos(s.age * 0.09F) * 0.05F + 0.05F;
		ra.xRot += sin(s.age * 0.067F) * 0.05F;
		la.xRot -= sin(s.age * 0.067F) * 0.05F;
		if (s.attack > 0F) {
			float a = sin(s.attack * PI);
			ra.xRot -= 2.0F * a + sin((1F - s.attack) * PI) * 0.4F * a;
			ra.yRot += sin((float) Math.sqrt(s.attack) * PI * 2F) * 0.25F;
		}
	}

	/** Árny: lebeg, a karjai előrenyúlnak, a füstös alja hullámzik. */
	public static final Rig SHADE = new Rig("shade", RigMeshes::shadeLayer, 1.0F, 0.3F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart body = p.get("body");
			body.y += sin(s.age * 0.1F) * 0.8F - 1F;
			body.xRot += s.walkSpeed * 0.4F;
			look(p.get("body/head"), s, 1F);
			float reach = 0.3F + s.walkSpeed * 0.6F + (s.attack > 0F ? sin(s.attack * PI) * 0.9F : 0F);
			p.get("body/arm_l").xRot -= reach + sin(s.age * 0.13F) * 0.1F;
			p.get("body/arm_r").xRot -= reach + sin(s.age * 0.13F + 1F) * 0.1F;
			p.get("body/wisp_0").xRot += sin(s.age * 0.12F) * 0.2F + s.walkSpeed * 0.5F;
			p.get("body/wisp_0/wisp_1").xRot += sin(s.age * 0.12F - 1F) * 0.3F + s.walkSpeed * 0.4F;
			p.get("body/wisp_0").zRot += sin(s.age * 0.08F) * 0.15F;
		}
	};

	/** Mászó: négykézláb, átlós lábpárokkal; a feje rángatózik, az állkapcsa lóg. */
	public static final Rig CRAWLER = new Rig("crawler", RigMeshes::crawlerLayer, 1.0F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			float ph = s.walkPos * 0.8F, amp = Math.min(1F, s.walkSpeed * 1.5F);
			ModelPart torso = p.get("torso");
			torso.y -= Math.abs(sin(ph)) * 0.6F * amp;
			torso.zRot += sin(ph) * 0.06F * amp;
			ModelPart head = p.get("torso/head");
			head.yRot += s.headYaw * DEG * 0.7F;
			head.xRot += s.headPitch * DEG * 0.5F;
			int slice = (int) (s.age / 20F);
			if (s.age % 20F < 3F && hash(slice, s.seed) % 3 == 0) head.zRot += 0.5F;
			p.get("torso/head/jaw").xRot += sin(s.age * 0.2F) * 0.1F + (s.attack > 0F ? sin(s.attack * PI) * 0.6F : 0F);
			float a = sin(ph) * 0.6F * amp, b = sin(ph + PI) * 0.6F * amp;
			p.get("torso/arm_l").xRot += a;
			p.get("torso/leg_r").xRot += a;
			p.get("torso/arm_r").xRot += b;
			p.get("torso/leg_l").xRot += b;
			if (s.attack > 0F) {
				p.get("torso/arm_l").xRot -= sin(s.attack * PI) * 1.0F;
				p.get("torso/arm_r").xRot -= sin(s.attack * PI) * 1.0F;
			}
		}
	};

	/** Kísértet-bányász: fáradt, lassú járás, csákánnyal üt. */
	public static final Rig HAUNTED_MINER = new Rig("haunted_miner", RigMeshes::hauntedMinerLayer, 1.0F, 0.5F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("head");
			look(head, s, 1F);
			head.xRot += 0.15F;
			head.zRot += sin(s.age * 0.04F) * 0.06F;
			p.get("body").xRot += 0.08F;
			humanoid(p, s, "", 1.0F, 0.6F);
			p.get("right_arm").xRot -= 0.2F;
		}
	}.armed("right_arm", "left_arm", 0F);

	/** Lovag: nehéz, páncélos léptek; a köpeny és a tollforgó leng, karddal üt. */
	public static final Rig KNIGHT = new Rig("knight", RigMeshes::knightLayer, 1.05F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			look(p.get("head"), s, 1F);
			humanoid(p, s, "", 1.1F, 0.7F);
			p.get("right_arm").xRot -= 0.25F;
			p.get("head/plume").xRot += s.walkSpeed * 0.5F + sin(s.age * 0.1F) * 0.06F;
			p.get("body/cape").xRot += s.walkSpeed * 0.8F + sin(s.age * 0.08F) * 0.05F;
		}
	}.armed("right_arm", "left_arm", 0F);

	/** Hóhér: hatalmas, lassan ringó léptek; a balta a feje fölül zuhan le. */
	public static final Rig EXECUTIONER = new Rig("executioner", RigMeshes::executionerLayer, 1.6F, 0.9F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			look(p.get("head"), s, 0.8F);
			ModelPart body = p.get("body"), ra = p.get("right_arm"), la = p.get("left_arm");
			walk(p.get("left_leg"), p.get("right_leg"), s, 0.5F, 0.9F);
			float sway = sin(s.walkPos * 0.5F) * 0.08F * s.walkSpeed;
			body.zRot += sway;
			p.get("head").zRot += sway;
			body.xRot += 0.1F + sin(s.age * 0.05F) * 0.02F;
			p.get("body/chain").zRot += sin(s.walkPos * 0.5F) * 0.15F * s.walkSpeed;
			ra.xRot += cos(s.walkPos * 0.5F) * 0.4F * s.walkSpeed - 0.3F;
			la.xRot -= cos(s.walkPos * 0.5F) * 0.4F * s.walkSpeed;
			ra.zRot += 0.1F;
			la.zRot -= 0.1F;
			if (s.attack > 0F) {
				float raise = s.attack < 0.45F ? s.attack / 0.45F : 1F - (s.attack - 0.45F) / 0.55F;
				ra.xRot = -0.3F - 2.6F * raise + (s.attack > 0.45F ? (s.attack - 0.45F) * 2.5F : 0F);
				body.xRot += s.attack > 0.45F ? 0.3F * (s.attack - 0.45F) * 2F : -0.15F * raise;
			}
		}
	}.armed("right_arm", "left_arm", 2.5F);

	/** Leskelődő: lassú, hosszú léptek, görnyedt, a feje oldalra billen és néha hirtelen kiegyenesedik. */
	public static final Rig STALKER = new Rig("stalker", RigMeshes::stalkerLayer, 1.0F, 0.4F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("body/head");
			look(head, s, 1F);
			int slice = (int) (s.age / 60F);
			if (hash(slice, s.seed) % 4 == 0) head.zRot -= 0.35F;
			float stride = cos(s.walkPos * 0.35F) * 0.55F * s.walkSpeed;
			p.get("left_leg").xRot += stride;
			p.get("right_leg").xRot -= stride;
			p.get("body/right_arm").xRot -= stride * 0.4F - sin(s.age * 0.03F) * 0.05F;
			p.get("body/left_arm").xRot += stride * 0.4F + sin(s.age * 0.03F) * 0.05F;
			p.get("body/right_arm").zRot += 0.04F;
			p.get("body/left_arm").zRot -= 0.04F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				p.get("body/right_arm").xRot -= 1.8F * a;
				p.get("body/left_arm").xRot -= 1.8F * a;
				p.get("body").xRot += 0.2F * a;
			}
		}
	};

	/** Elveszett lélek: lassan lebeg és ring, a farka füstként hullámzik, a karjai lógnak. */
	public static final Rig LOST_SOUL = new Rig("lost_soul", RigMeshes::lostSoulLayer, 1.0F, 0.2F, true, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			ModelPart head = p.get("head");
			head.y += sin(s.age * 0.07F + s.seed) * 1.0F - 0.5F;
			look(head, s, 0.6F);
			head.xRot += 0.2F;
			head.zRot += sin(s.age * 0.04F) * 0.1F;
			p.get("head/body/tail_0").xRot += sin(s.age * 0.1F) * 0.25F + s.walkSpeed * 0.5F;
			p.get("head/body/tail_0/tail_1").xRot += sin(s.age * 0.1F - 1F) * 0.35F + s.walkSpeed * 0.4F;
			p.get("head/body/arm_l").xRot += sin(s.age * 0.06F) * 0.15F;
			p.get("head/body/arm_r").xRot += sin(s.age * 0.06F + 1.5F) * 0.15F;
		}
	};

	/** Kultista: a köpeny alja lépésenként leng; támadáskor mindkét kezét az ég felé emeli. */
	public static final Rig CULTIST = new Rig("cultist", RigMeshes::cultistLayer, 1.0F, 0.5F, false, true) {
		@Override
		public void animate(RigParts p, RigPose s) {
			look(p.get("head"), s, 1F);
			humanoid(p, s, "", 0.9F, 0.5F);
			float swing = Math.abs(cos(s.walkPos * 0.6662F)) * 0.3F * s.walkSpeed;
			p.get("skirt_front").xRot -= swing + 0.03F;
			p.get("skirt_back").xRot += swing + 0.03F;
			if (s.attack > 0F) {
				float a = sin(s.attack * PI);
				p.get("right_arm").xRot = -2.6F * a;
				p.get("left_arm").xRot = -2.6F * a;
				p.get("right_arm").zRot = 0.3F * a;
				p.get("left_arm").zRot = -0.3F * a;
			}
		}
	};

	public static final Rig[] ALL = {NULL, NULL_BOSS, GLITCH, VOID_WALKER, FRAGMENT, NULL_SENTINEL, CINDER_WRAITH, ASH_CRAWLER, BONE_RIDER, BASALT_GOLEM, SHADOW_CROW, SOUL_OWL, SOUL_COMPANION, THE_DARKNESS, ASH_SHEPHERD, THOUSAND_EYED, GLASS_COLOSSUS, BEATING_HEART, LAST_KING, BONE_WORM, ABYSSAL, SILENT_ONE, LIGHT_MOTH, LANTERN_FISH, SHADOW_WOLF, WATCHING_EYE, ASH_WANDERER, GLASS_SPIDER, HEART_LEECH, GHOST_CITIZEN, BONE_SCORPION, ABYSS_EEL, MUTE, BARKGUARD, SPIKED_FLOATER, LIGHT_EATER, LIGHT_HUNTER, ECHO, NIGHT_STRIDER, SHADE, CRAWLER, HAUNTED_MINER, KNIGHT, EXECUTIONER, STALKER, LOST_SOUL, CULTIST};
}
