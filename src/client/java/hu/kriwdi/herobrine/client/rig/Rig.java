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

	public static final Rig[] ALL = {NULL, NULL_BOSS, GLITCH, VOID_WALKER, FRAGMENT, NULL_SENTINEL, CINDER_WRAITH, ASH_CRAWLER, BONE_RIDER, BASALT_GOLEM, SHADOW_CROW, SOUL_OWL, SOUL_COMPANION, SHADE, CRAWLER, HAUNTED_MINER, KNIGHT, EXECUTIONER, STALKER, LOST_SOUL, CULTIST};
}
