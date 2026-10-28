package hu.kriwdi.herobrine.client.rig;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** GENERÁLT FÁJL (tools: rig/gen.py) – a saját mob-modellek geometriája. Kézzel ne szerkeszd. */
public final class RigMeshes {
	public static LayerDefinition nullLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 18).addBox(-3.5F, 0.0F, -1.5F, 7.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(-5.0F, 1.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(5.0F, 1.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(20, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(-1.8F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(32, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(1.8F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tendril_0 = p_body.addOrReplaceChild("tendril_0", CubeListBuilder.create().texOffs(48, 18).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 1.0F, 1.5F, 0.4363F, 0.0F, -0.1745F));
		PartDefinition p_tendril_1 = p_body.addOrReplaceChild("tendril_1", CubeListBuilder.create().texOffs(52, 18).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 1.0F, 1.5F, 0.4363F, 0.0F, 0.1745F));
		PartDefinition p_tendril_2 = p_body.addOrReplaceChild("tendril_2", CubeListBuilder.create().texOffs(44, 18).addBox(-0.5F, 0.0F, 0.0F, 1.0F, 10.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 1.5F, 0.2618F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition glitchLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(36, 0).addBox(-2.0F, -5.0F, -1.5F, 4.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(50, 0).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(-2.5F, -4.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(54, 0).addBox(0.0F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(2.5F, -4.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(20, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(-1.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(28, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(1.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_bit_0 = root.addOrReplaceChild("bit_0", CubeListBuilder.create().texOffs(0, 10).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_bit_1 = root.addOrReplaceChild("bit_1", CubeListBuilder.create().texOffs(16, 10).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_bit_2 = root.addOrReplaceChild("bit_2", CubeListBuilder.create().texOffs(8, 10).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition voidWalkerLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, 0.0F, -1.5F, 6.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 27).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_halo = p_head.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(0, 41).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 1.0F, 1.0F).texOffs(22, 41).addBox(-5.0F, 4.0F, 0.0F, 10.0F, 1.0F, 1.0F).texOffs(42, 27).addBox(-5.0F, -4.0F, 0.0F, 1.0F, 8.0F, 1.0F).texOffs(46, 27).addBox(4.0F, -4.0F, 0.0F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 4.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 25.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 25.0F, 2.0F), PartPose.offsetAndRotation(4.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F), PartPose.offsetAndRotation(-1.6F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F), PartPose.offsetAndRotation(1.6F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_skirt_front = p_body.addOrReplaceChild("skirt_front", CubeListBuilder.create().texOffs(50, 27).addBox(-3.0F, 0.0F, -0.5F, 6.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 12.0F, -1.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_skirt_back = p_body.addOrReplaceChild("skirt_back", CubeListBuilder.create().texOffs(28, 27).addBox(-3.0F, 0.0F, -0.5F, 6.0F, 9.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 1.5F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition fragmentLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_core = root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.7854F, 0.7854F, 0.0F));
		PartDefinition p_shard_0 = root.addOrReplaceChild("shard_0", CubeListBuilder.create().texOffs(16, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_shard_1 = root.addOrReplaceChild("shard_1", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_shard_2 = root.addOrReplaceChild("shard_2", CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_shard_3 = root.addOrReplaceChild("shard_3", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_shard_4 = root.addOrReplaceChild("shard_4", CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_0 = root.addOrReplaceChild("tail_0", CubeListBuilder.create().texOffs(56, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_1 = root.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition nullSentinelLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, 0.0F, -3.5F, 12.0F, 16.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(38, 0).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_crown = p_head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(58, 23).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 6.0F).texOffs(98, 23).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_0 = p_torso.addOrReplaceChild("tail_0", CubeListBuilder.create().texOffs(0, 23).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_1 = p_tail_0.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(82, 23).addBox(-2.5F, 0.0F, -1.5F, 5.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_hand = root.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(26, 23).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 4.0F).texOffs(70, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(-11.0F, 3.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_hand = root.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(42, 23).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 4.0F).texOffs(90, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(11.0F, 3.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_plate_0 = root.addOrReplaceChild("plate_0", CubeListBuilder.create().texOffs(106, 23).addBox(-3.0F, -1.0F, -0.5F, 6.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_plate_1 = root.addOrReplaceChild("plate_1", CubeListBuilder.create().texOffs(0, 33).addBox(-3.0F, -1.0F, -0.5F, 6.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_plate_2 = root.addOrReplaceChild("plate_2", CubeListBuilder.create().texOffs(14, 33).addBox(-3.0F, -1.0F, -0.5F, 6.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_plate_3 = root.addOrReplaceChild("plate_3", CubeListBuilder.create().texOffs(28, 33).addBox(-3.0F, -1.0F, -0.5F, 6.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition cinderWraithLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F).texOffs(0, 42).addBox(-1.5F, 3.0F, -2.6F, 3.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 18).addBox(-3.5F, -7.0F, -3.5F, 7.0F, 7.0F, 7.0F).texOffs(0, 0).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 9.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_robe_low = p_body.addOrReplaceChild("robe_low", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_wisp_0 = p_robe_low.addOrReplaceChild("wisp_0", CubeListBuilder.create().texOffs(22, 32).addBox(-2.5F, 0.0F, -1.5F, 5.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_wisp_1 = p_wisp_0.addOrReplaceChild("wisp_1", CubeListBuilder.create().texOffs(38, 32).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(28, 18).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offsetAndRotation(-5.0F, 1.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 18).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 11.0F, 3.0F), PartPose.offsetAndRotation(5.0F, 1.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_claw = p_right_arm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(48, 32).addBox(-1.5F, 0.0F, -1.5F, 1.0F, 4.0F, 1.0F).texOffs(52, 32).addBox(0.5F, 0.0F, -1.5F, 1.0F, 4.0F, 1.0F).texOffs(8, 42).addBox(-0.5F, 0.0F, 0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_claw = p_left_arm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(56, 32).addBox(-1.5F, 0.0F, -1.5F, 1.0F, 4.0F, 1.0F).texOffs(60, 32).addBox(0.5F, 0.0F, -1.5F, 1.0F, 4.0F, 1.0F).texOffs(12, 42).addBox(-0.5F, 0.0F, 0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 9.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition ashCrawlerLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_thorax = root.addOrReplaceChild("thorax", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_abdomen = p_thorax.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -2.5F, 0.0F, 7.0F, 5.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -0.5F, 4.0F, 0.2094F, 0.0F, 0.0F));
		PartDefinition p_stinger = p_abdomen.addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(18, 14).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 9.0F, 0.5236F, 0.0F, 0.0F));
		PartDefinition p_head = p_thorax.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 14).addBox(-2.5F, -2.0F, -4.0F, 5.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -0.5F, -4.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_jaw_l = p_head.addOrReplaceChild("jaw_l", CubeListBuilder.create().texOffs(30, 14).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(1.5F, 1.0F, -4.0F, 0.0F, -0.2618F, 0.0F));
		PartDefinition p_jaw_r = p_head.addOrReplaceChild("jaw_r", CubeListBuilder.create().texOffs(38, 14).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(-1.5F, 1.0F, -4.0F, 0.0F, 0.2618F, 0.0F));
		PartDefinition p_leg_l0 = p_thorax.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(46, 14).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(3.0F, 0.0F, -3.0F, 0.0F, 0.4363F, -0.5236F));
		PartDefinition p_shin_l0 = p_leg_l0.addOrReplaceChild("shin_l0", CubeListBuilder.create().texOffs(0, 22).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
		PartDefinition p_leg_l1 = p_thorax.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(20, 22).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition p_shin_l1 = p_leg_l1.addOrReplaceChild("shin_l1", CubeListBuilder.create().texOffs(34, 22).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
		PartDefinition p_leg_l2 = p_thorax.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(0, 24).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(3.0F, 0.0F, 3.0F, 0.0F, -0.4363F, -0.5236F));
		PartDefinition p_shin_l2 = p_leg_l2.addOrReplaceChild("shin_l2", CubeListBuilder.create().texOffs(14, 24).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
		PartDefinition p_leg_r0 = p_thorax.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(34, 24).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -3.0F, 0.0F, -0.4363F, 0.5236F));
		PartDefinition p_shin_r0 = p_leg_r0.addOrReplaceChild("shin_r0", CubeListBuilder.create().texOffs(0, 26).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
		PartDefinition p_leg_r1 = p_thorax.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(20, 26).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition p_shin_r1 = p_leg_r1.addOrReplaceChild("shin_r1", CubeListBuilder.create().texOffs(34, 26).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
		PartDefinition p_leg_r2 = p_thorax.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 28).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, 3.0F, 0.0F, 0.4363F, 0.5236F));
		PartDefinition p_shin_r2 = p_leg_r2.addOrReplaceChild("shin_r2", CubeListBuilder.create().texOffs(14, 28).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition boneRiderLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(40, 43).addBox(0.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(3.5F, -7.0F, -1.0F, 0.0F, 0.0F, -0.6109F));
		PartDefinition p_horn_l2 = p_horn_l.addOrReplaceChild("horn_l2", CubeListBuilder.create().texOffs(0, 48).addBox(0.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.8727F));
		PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(52, 43).addBox(-4.0F, -1.0F, -1.0F, 4.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-3.5F, -7.0F, -1.0F, 0.0F, 0.0F, 0.6109F));
		PartDefinition p_horn_r2 = p_horn_r.addOrReplaceChild("horn_r2", CubeListBuilder.create().texOffs(8, 48).addBox(-3.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.8727F));
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F).texOffs(18, 30).addBox(-4.0F, 1.0F, -2.0F, 8.0F, 1.0F, 4.0F).texOffs(0, 38).addBox(-4.0F, 3.0F, -2.0F, 8.0F, 1.0F, 4.0F).texOffs(24, 38).addBox(-4.0F, 5.0F, -2.0F, 8.0F, 1.0F, 4.0F).texOffs(0, 43).addBox(-3.5F, 7.0F, -2.0F, 7.0F, 1.0F, 4.0F).texOffs(22, 43).addBox(-3.0F, 10.0F, -1.5F, 6.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_pauldron = p_body.addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(26, 16).addBox(-6.0F, -1.0F, -2.5F, 4.0F, 3.0F, 5.0F).texOffs(44, 16).addBox(2.0F, -1.0F, -2.5F, 4.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_cape = p_body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(8, 16).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 10.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 2.2F, 0.1396F, 0.0F, 0.0F));
		PartDefinition p_cape_low = p_cape.addOrReplaceChild("cape_low", CubeListBuilder.create().texOffs(0, 30).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(56, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-2.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(2.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition basaltGolemLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -20.0F, -5.0F, 18.0F, 20.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_belly = p_torso.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(0, 50).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 30).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -19.0F, -2.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_shoulder = p_torso.addOrReplaceChild("right_shoulder", CubeListBuilder.create().texOffs(40, 50).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F).texOffs(104, 50).addBox(-3.0F, -8.0F, -3.0F, 2.0F, 4.0F, 2.0F).texOffs(120, 50).addBox(1.0F, -7.0F, 0.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-11.0F, -18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_shoulder = p_torso.addOrReplaceChild("left_shoulder", CubeListBuilder.create().texOffs(72, 50).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F).texOffs(112, 50).addBox(1.0F, -8.0F, -3.0F, 2.0F, 4.0F, 2.0F).texOffs(0, 62).addBox(-3.0F, -7.0F, 0.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(11.0F, -18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 20.0F, 6.0F), PartPose.offsetAndRotation(-11.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(80, 0).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 20.0F, 6.0F), PartPose.offsetAndRotation(11.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_fist = p_right_arm.addOrReplaceChild("right_fist", CubeListBuilder.create().texOffs(56, 30).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_fist = p_left_arm.addOrReplaceChild("left_fist", CubeListBuilder.create().texOffs(84, 30).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(104, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F), PartPose.offsetAndRotation(-4.5F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 30).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F), PartPose.offsetAndRotation(4.5F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}

	public static LayerDefinition shadowCrowLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 10).addBox(-1.5F, -3.0F, -3.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -1.5F, -3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_beak = p_head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(26, 10).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -1.5F, -3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(20, 0).addBox(0.0F, 0.0F, -1.0F, 1.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(2.0F, -1.5F, -1.5F, 0.0F, 0.0F, -0.1396F));
		PartDefinition p_wingtip_l = p_wing_l.addOrReplaceChild("wingtip_l", CubeListBuilder.create().texOffs(44, 0).addBox(0.0F, 0.0F, -0.5F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(-2.0F, -1.5F, -1.5F, 0.0F, 0.0F, 0.1396F));
		PartDefinition p_wingtip_r = p_wing_r.addOrReplaceChild("wingtip_r", CubeListBuilder.create().texOffs(54, 0).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 10).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 3.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition p_leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(32, 10).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(1.0F, 22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(36, 10).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition soulOwlLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -7.0F, -2.0F, 5.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(18, 0).addBox(-3.0F, -5.0F, -2.5F, 6.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_beak = p_head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(44, 11).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 1.5F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, -2.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tuft_l = p_head.addOrReplaceChild("tuft_l", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(2.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
		PartDefinition p_tuft_r = p_head.addOrReplaceChild("tuft_r", CubeListBuilder.create().texOffs(32, 11).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.3491F));
		PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(40, 0).addBox(0.0F, 0.0F, -1.5F, 1.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(2.5F, -6.5F, 0.0F, 0.0F, 0.0F, -0.0698F));
		PartDefinition p_wingtip_l = p_wing_l.addOrReplaceChild("wingtip_l", CubeListBuilder.create().texOffs(0, 11).addBox(0.0F, 0.0F, -1.0F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(50, 0).addBox(-1.0F, 0.0F, -1.5F, 1.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(-2.5F, -6.5F, 0.0F, 0.0F, 0.0F, 0.0698F));
		PartDefinition p_wingtip_r = p_wing_r.addOrReplaceChild("wingtip_r", CubeListBuilder.create().texOffs(8, 11).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(16, 11).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 2.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition p_leg_l = root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(36, 11).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 1.5F), PartPose.offsetAndRotation(1.0F, 22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_r = root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(40, 11).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 1.5F), PartPose.offsetAndRotation(-1.0F, 22.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition soulCompanionLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_body = p_head.addOrReplaceChild("body", CubeListBuilder.create().texOffs(24, 0).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_0 = p_body.addOrReplaceChild("tail_0", CubeListBuilder.create().texOffs(38, 0).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_1 = p_tail_0.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(54, 0).addBox(0.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(58, 0).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_flame_0 = root.addOrReplaceChild("flame_0", CubeListBuilder.create().texOffs(0, 12).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_flame_1 = root.addOrReplaceChild("flame_1", CubeListBuilder.create().texOffs(4, 12).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_flame_2 = root.addOrReplaceChild("flame_2", CubeListBuilder.create().texOffs(8, 12).addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition shadeLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(40, 0).addBox(-2.5F, 0.0F, -1.5F, 5.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.2094F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -0.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(24, 0).addBox(0.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(2.5F, 0.5F, 0.0F, -0.1745F, 0.0F, -0.1396F));
		PartDefinition p_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(32, 0).addBox(-2.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(-2.5F, 0.5F, 0.0F, -0.1745F, 0.0F, 0.1396F));
		PartDefinition p_wisp_0 = p_body.addOrReplaceChild("wisp_0", CubeListBuilder.create().texOffs(0, 12).addBox(-2.0F, 0.0F, -1.0F, 4.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_wisp_1 = p_wisp_0.addOrReplaceChild("wisp_1", CubeListBuilder.create().texOffs(12, 12).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition crawlerLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(24, 22).addBox(-2.5F, 0.0F, -4.0F, 5.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -1.0F, 0.4363F, 0.0F, 0.0F));
		PartDefinition p_hair = p_head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 22).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_arm_l = p_torso.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(54, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(3.0F, 0.0F, -4.0F, -0.3491F, 0.0F, -0.6109F));
		PartDefinition p_forearm_l = p_arm_l.addOrReplaceChild("forearm_l", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.5236F, 0.0F, 0.9599F));
		PartDefinition p_arm_r = p_torso.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(8, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, 0.0F, -4.0F, -0.3491F, 0.0F, 0.6109F));
		PartDefinition p_forearm_r = p_arm_r.addOrReplaceChild("forearm_r", CubeListBuilder.create().texOffs(16, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.5236F, 0.0F, -0.9599F));
		PartDefinition p_leg_l = p_torso.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(24, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(2.0F, 0.0F, 3.0F, 1.2217F, 0.0F, -0.4363F));
		PartDefinition p_shin_l = p_leg_l.addOrReplaceChild("shin_l", CubeListBuilder.create().texOffs(32, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -1.2566F, 0.0F, 0.4363F));
		PartDefinition p_leg_r = p_torso.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(40, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, 3.0F, 1.2217F, 0.0F, 0.4363F));
		PartDefinition p_shin_r = p_leg_r.addOrReplaceChild("shin_r", CubeListBuilder.create().texOffs(48, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -1.2566F, 0.0F, -0.4363F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition hauntedMinerLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).texOffs(0, 32).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(32, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition knightLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(18, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_plume = p_head.addOrReplaceChild("plume", CubeListBuilder.create().texOffs(46, 33).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 1.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 17).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F).texOffs(32, 33).addBox(-3.0F, 1.0F, -2.6F, 6.0F, 11.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_cape = p_body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 16.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.1047F, 0.0F, 0.0F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(24, 17).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F).texOffs(0, 49).addBox(-3.5F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 17).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F).texOffs(20, 49).addBox(-1.5F, -3.0F, -2.5F, 5.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 33).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition executionerLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 22).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F).texOffs(92, 38).addBox(-2.0F, -1.0F, -4.6F, 4.0F, 2.0F, 1.0F).texOffs(36, 22).addBox(-5.0F, -1.0F, -4.0F, 10.0F, 3.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(48, 0).addBox(-6.0F, -1.0F, -3.5F, 12.0F, 13.0F, 7.0F).texOffs(70, 38).addBox(-5.0F, 6.0F, -4.5F, 10.0F, 6.0F, 1.0F).texOffs(28, 38).addBox(-6.5F, 9.0F, -4.0F, 13.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_chain = p_body.addOrReplaceChild("chain", CubeListBuilder.create().texOffs(32, 22).addBox(-0.5F, -1.0F, -4.2F, 1.0F, 15.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.6109F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -2.0F, -3.0F, 6.0F, 16.0F, 6.0F).texOffs(74, 22).addBox(-4.0F, 8.0F, -3.5F, 7.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(-7.5F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-2.5F, -2.0F, -3.0F, 6.0F, 16.0F, 6.0F).texOffs(0, 38).addBox(-3.0F, 8.0F, -3.5F, 7.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(7.5F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(86, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F), PartPose.offsetAndRotation(-3.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(106, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 12.0F, 5.0F), PartPose.offsetAndRotation(3.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition stalkerLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, 0.0F, -1.5F, 6.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 0.0F, 0.1396F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 23.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 23.0F, 2.0F), PartPose.offsetAndRotation(4.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 20.0F, 2.0F), PartPose.offsetAndRotation(-1.4F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 20.0F, 2.0F), PartPose.offsetAndRotation(1.4F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition lostSoulLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_body = p_head.addOrReplaceChild("body", CubeListBuilder.create().texOffs(24, 0).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_0 = p_body.addOrReplaceChild("tail_0", CubeListBuilder.create().texOffs(42, 0).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail_1 = p_tail_0.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(56, 0).addBox(0.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(2.5F, 0.5F, 0.0F, 0.0F, 0.0F, -0.3491F));
		PartDefinition p_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(60, 0).addBox(-1.0F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(-2.5F, 0.5F, 0.0F, 0.0F, 0.0F, 0.3491F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition cultistLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 34).addBox(-3.5F, -7.5F, -3.5F, 7.0F, 7.0F, 7.0F).texOffs(0, 0).addBox(-4.5F, -8.5F, -4.5F, 9.0F, 9.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(16, 18).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(32, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_skirt_front = root.addOrReplaceChild("skirt_front", CubeListBuilder.create().texOffs(28, 34).addBox(-4.5F, 0.0F, -0.5F, 9.0F, 12.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 11.0F, -2.4F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_skirt_back = root.addOrReplaceChild("skirt_back", CubeListBuilder.create().texOffs(0, 48).addBox(-4.5F, 0.0F, -0.5F, 9.0F, 12.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 11.0F, 2.4F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition lightMothLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(42, 11).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(28, 22).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_antenna_l = p_head.addOrReplaceChild("antenna_l", CubeListBuilder.create().texOffs(60, 11).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.6F, -1.0F, -1.5F, -1.2217F, 0.0F, 0.5236F));
		PartDefinition p_antenna_r = p_head.addOrReplaceChild("antenna_r", CubeListBuilder.create().texOffs(0, 22).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(-0.6F, -1.0F, -1.5F, -1.2217F, 0.0F, -0.5236F));
		PartDefinition p_wing_l = p_body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -3.0F, 11.0F, 1.0F, 10.0F), PartPose.offsetAndRotation(1.5F, -1.5F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_wing_r = p_body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 11).addBox(-11.0F, 0.0F, -3.0F, 11.0F, 1.0F, 10.0F), PartPose.offsetAndRotation(-1.5F, -1.5F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_0 = p_body.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(4, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 1.5F, -1.0F, 0.1745F, 0.0F, -0.2618F));
		PartDefinition p_leg_1 = p_body.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(8, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(1.0F, 1.5F, -1.0F, 0.2443F, 0.0F, 0.2618F));
		PartDefinition p_leg_2 = p_body.addOrReplaceChild("leg_2", CubeListBuilder.create().texOffs(12, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 1.5F, 0.5F, 0.3142F, 0.0F, -0.2618F));
		PartDefinition p_leg_3 = p_body.addOrReplaceChild("leg_3", CubeListBuilder.create().texOffs(16, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(1.0F, 1.5F, 0.5F, 0.384F, 0.0F, 0.2618F));
		PartDefinition p_leg_4 = p_body.addOrReplaceChild("leg_4", CubeListBuilder.create().texOffs(20, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 1.5F, 2.0F, 0.4538F, 0.0F, -0.2618F));
		PartDefinition p_leg_5 = p_body.addOrReplaceChild("leg_5", CubeListBuilder.create().texOffs(24, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(1.0F, 1.5F, 2.0F, 0.5236F, 0.0F, 0.2618F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition lanternFishLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -3.0F, -3.0F, 4.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(22, 0).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, 0.0F, -6.0F, 6.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.4363F, 0.0F, 0.0F));
		PartDefinition p_lure = p_head.addOrReplaceChild("lure", CubeListBuilder.create().texOffs(24, 13).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -3.0F, -0.6109F, 0.0F, 0.0F));
		PartDefinition p_lure_tip = p_lure.addOrReplaceChild("lure_tip", CubeListBuilder.create().texOffs(28, 13).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 1.0472F, 0.0F, 0.0F));
		PartDefinition p_bulb = p_lure_tip.addOrReplaceChild("bulb", CubeListBuilder.create().texOffs(32, 13).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(44, 0).addBox(-0.5F, -3.0F, 0.0F, 1.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_fin_l = p_body.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(40, 13).addBox(0.0F, 0.0F, -1.0F, 4.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(2.0F, 1.0F, -1.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition p_fin_r = p_body.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(0, 21).addBox(-4.0F, 0.0F, -1.0F, 4.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, 1.0F, -1.0F, 0.0F, 0.0F, 0.5236F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition shadowWolfLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3.0F, -6.0F, 5.0F, 5.0F, 13.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, -0.1047F, 0.0F, 0.0F));
		PartDefinition p_spine = p_body.addOrReplaceChild("spine", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 13.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.5236F, 0.0F, 0.0F));
		PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 18).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, -0.2618F, 0.0F, 0.0F));
		PartDefinition p_snout = p_head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(14, 32).addBox(-1.5F, -1.0F, -5.0F, 3.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(30, 32).addBox(-1.5F, 0.0F, -5.0F, 3.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 1.5F, -3.5F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_ear_l = p_head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(46, 32).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(1.5F, -2.0F, -1.0F, -0.5236F, 0.0F, 0.3491F));
		PartDefinition p_ear_r = p_head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(50, 32).addBox(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-1.5F, -2.0F, -1.0F, -0.5236F, 0.0F, -0.3491F));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 18).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 7.0F, 1.0472F, 0.0F, 0.0F));
		PartDefinition p_leg_fl = root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(0, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(1.8F, 12.0F, -4.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_fr = root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(8, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-1.8F, 12.0F, -4.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_bl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(16, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(1.8F, 12.0F, 5.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_br = root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(24, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-1.8F, 12.0F, 5.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition watchingEyeLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_base = root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 16).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_stalk = root.addOrReplaceChild("stalk", CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 21.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_neck = p_stalk.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(40, 40).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition p_eye = p_neck.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_nub_0 = p_base.addOrReplaceChild("nub_0", CubeListBuilder.create().texOffs(52, 40).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(3.0F, -4.0F, 3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_nub_1 = p_base.addOrReplaceChild("nub_1", CubeListBuilder.create().texOffs(0, 50).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, -4.0F, 2.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_nub_2 = p_base.addOrReplaceChild("nub_2", CubeListBuilder.create().texOffs(8, 50).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(2.0F, -4.0F, -3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_nub_3 = p_base.addOrReplaceChild("nub_3", CubeListBuilder.create().texOffs(16, 50).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, -4.0F, -3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tendril_0 = root.addOrReplaceChild("tendril_0", CubeListBuilder.create().texOffs(0, 30).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 23.5F, 0.0F, 0.0F, 0.1745F, 0.0F));
		PartDefinition p_tendril_1 = root.addOrReplaceChild("tendril_1", CubeListBuilder.create().texOffs(20, 30).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 23.5F, 0.0F, 0.0F, 1.4312F, 0.0F));
		PartDefinition p_tendril_2 = root.addOrReplaceChild("tendril_2", CubeListBuilder.create().texOffs(40, 30).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 23.5F, 0.0F, 0.0F, 2.6878F, 0.0F));
		PartDefinition p_tendril_3 = root.addOrReplaceChild("tendril_3", CubeListBuilder.create().texOffs(0, 40).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 23.5F, 0.0F, 0.0F, 3.9444F, 0.0F));
		PartDefinition p_tendril_4 = root.addOrReplaceChild("tendril_4", CubeListBuilder.create().texOffs(20, 40).addBox(-0.5F, -0.5F, 4.0F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 23.5F, 0.0F, 0.0F, 5.2011F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition ashWandererLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, 0.384F, 0.0F, 0.0F));
		PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(40, 35).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -0.5F, -0.1745F, 0.0F, 0.0F));
		PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 35).addBox(-3.0F, -7.0F, -3.5F, 6.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.2094F, 0.0F, 0.0F));
		PartDefinition p_hood = p_head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(0, 20).addBox(-3.5F, -7.5F, -3.0F, 7.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 18.0F, 2.0F), PartPose.offsetAndRotation(-4.5F, 1.0F, 0.0F, -0.2618F, 0.0F, 0.1047F));
		PartDefinition p_right_hand = p_right_arm.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(32, 35).addBox(-1.5F, 0.0F, -1.5F, 1.0F, 5.0F, 1.0F).texOffs(24, 35).addBox(0.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F).texOffs(48, 35).addBox(-1.5F, 0.0F, 0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 18.0F, 2.0F), PartPose.offsetAndRotation(4.5F, 1.0F, 0.0F, -0.2618F, 0.0F, -0.1047F));
		PartDefinition p_left_hand = p_left_arm.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(36, 35).addBox(0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 1.0F).texOffs(28, 35).addBox(-1.0F, 0.0F, -1.5F, 1.0F, 6.0F, 1.0F).texOffs(52, 35).addBox(0.5F, 0.0F, 0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 17.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(28, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-1.7F, 12.0F, 1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(36, 20).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(1.7F, 12.0F, 1.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition glassSpiderLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-2.5F, -2.0F, -3.0F, 5.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_abdomen = p_body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4.0F, 0.0F, 7.0F, 6.0F, 9.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 2.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 15).addBox(-2.0F, -1.5F, -3.0F, 4.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_fang_l = p_head.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(14, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(1.0F, 1.5F, -3.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_fang_r = p_head.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(18, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 1.5F, -3.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_leg_0 = p_body.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(22, 15).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(2.5F, 0.0F, -2.0F, 0.0F, -0.6981F, -0.6981F));
		PartDefinition p_leg_0_tip = p_leg_0.addOrReplaceChild("leg_0_tip", CubeListBuilder.create().texOffs(0, 21).addBox(0.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
		PartDefinition p_leg_1 = p_body.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(26, 21).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(2.5F, 0.0F, -0.6F, 0.0F, -0.2618F, -0.6981F));
		PartDefinition p_leg_1_tip = p_leg_1.addOrReplaceChild("leg_1_tip", CubeListBuilder.create().texOffs(0, 23).addBox(0.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
		PartDefinition p_leg_2 = p_body.addOrReplaceChild("leg_2", CubeListBuilder.create().texOffs(26, 23).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(2.5F, 0.0F, 0.8F, 0.0F, 0.1745F, -0.6981F));
		PartDefinition p_leg_2_tip = p_leg_2.addOrReplaceChild("leg_2_tip", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
		PartDefinition p_leg_3 = p_body.addOrReplaceChild("leg_3", CubeListBuilder.create().texOffs(26, 25).addBox(0.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(2.5F, 0.0F, 2.2F, 0.0F, 0.6109F, -0.6981F));
		PartDefinition p_leg_3_tip = p_leg_3.addOrReplaceChild("leg_3_tip", CubeListBuilder.create().texOffs(0, 27).addBox(0.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8326F));
		PartDefinition p_leg_4 = p_body.addOrReplaceChild("leg_4", CubeListBuilder.create().texOffs(26, 27).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-2.5F, 0.0F, -2.0F, 0.0F, 0.6981F, 0.6981F));
		PartDefinition p_leg_4_tip = p_leg_4.addOrReplaceChild("leg_4_tip", CubeListBuilder.create().texOffs(0, 29).addBox(-12.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
		PartDefinition p_leg_5 = p_body.addOrReplaceChild("leg_5", CubeListBuilder.create().texOffs(26, 29).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-2.5F, 0.0F, -0.6F, 0.0F, 0.2618F, 0.6981F));
		PartDefinition p_leg_5_tip = p_leg_5.addOrReplaceChild("leg_5_tip", CubeListBuilder.create().texOffs(0, 31).addBox(-12.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
		PartDefinition p_leg_6 = p_body.addOrReplaceChild("leg_6", CubeListBuilder.create().texOffs(26, 31).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.8F, 0.0F, -0.1745F, 0.6981F));
		PartDefinition p_leg_6_tip = p_leg_6.addOrReplaceChild("leg_6_tip", CubeListBuilder.create().texOffs(0, 33).addBox(-12.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
		PartDefinition p_leg_7 = p_body.addOrReplaceChild("leg_7", CubeListBuilder.create().texOffs(26, 33).addBox(-9.0F, -0.5F, -0.5F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-2.5F, 0.0F, 2.2F, 0.0F, -0.6109F, 0.6981F));
		PartDefinition p_leg_7_tip = p_leg_7.addOrReplaceChild("leg_7_tip", CubeListBuilder.create().texOffs(0, 35).addBox(-12.0F, -0.5F, -0.5F, 12.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8326F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition heartLeechLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_seg_0 = root.addOrReplaceChild("seg_0", CubeListBuilder.create().texOffs(16, 0).addBox(-2.0F, -2.0F, -3.0F, 4.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 22.0F, -4.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_1 = p_seg_0.addOrReplaceChild("seg_1", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -3.0F, 0.0F, 5.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_2 = p_seg_1.addOrReplaceChild("seg_2", CubeListBuilder.create().texOffs(30, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_3 = p_seg_2.addOrReplaceChild("seg_3", CubeListBuilder.create().texOffs(44, 0).addBox(-1.5F, -2.0F, 0.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_4 = p_seg_3.addOrReplaceChild("seg_4", CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition ghostCitizenLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(24, 19).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2094F));
		PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 19).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 17.0F, 2.0F), PartPose.offsetAndRotation(-4.5F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 17.0F, 2.0F), PartPose.offsetAndRotation(4.5F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_robe = p_body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(38, 0).addBox(-4.0F, 0.0F, -2.5F, 8.0F, 10.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition boneScorpionLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -3.0F, -5.0F, 7.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 23).addBox(-3.0F, -2.5F, -3.0F, 6.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_mandible_l = p_head.addOrReplaceChild("mandible_l", CubeListBuilder.create().texOffs(52, 23).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(1.5F, 0.5F, -3.0F, 0.0F, -0.3491F, 0.0F));
		PartDefinition p_mandible_r = p_head.addOrReplaceChild("mandible_r", CubeListBuilder.create().texOffs(0, 29).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(-1.5F, 0.5F, -3.0F, 0.0F, 0.3491F, 0.0F));
		PartDefinition p_claw_l = p_body.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(34, 0).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 7.0F).texOffs(18, 23).addBox(-1.5F, -1.5F, -10.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(3.5F, 0.0F, -4.0F, 0.0F, -0.5236F, 0.0F));
		PartDefinition p_claw_r = p_body.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 7.0F).texOffs(30, 23).addBox(-1.5F, -1.5F, -10.0F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.5F, 0.0F, -4.0F, 0.0F, 0.5236F, 0.0F));
		PartDefinition p_tail_0 = p_body.addOrReplaceChild("tail_0", CubeListBuilder.create().texOffs(18, 14).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 5.0F, 0.9599F, 0.0F, 0.0F));
		PartDefinition p_tail_1 = p_tail_0.addOrReplaceChild("tail_1", CubeListBuilder.create().texOffs(34, 14).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition p_tail_2 = p_tail_1.addOrReplaceChild("tail_2", CubeListBuilder.create().texOffs(48, 14).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition p_stinger = p_tail_2.addOrReplaceChild("stinger", CubeListBuilder.create().texOffs(42, 23).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.8727F, 0.0F, 0.0F));
		PartDefinition p_leg_0 = p_body.addOrReplaceChild("leg_0", CubeListBuilder.create().texOffs(8, 29).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(3.5F, 0.0F, -2.5F, 0.0F, -0.5236F, -0.5236F));
		PartDefinition p_leg_0_tip = p_leg_0.addOrReplaceChild("leg_0_tip", CubeListBuilder.create().texOffs(22, 29).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6581F));
		PartDefinition p_leg_1 = p_body.addOrReplaceChild("leg_1", CubeListBuilder.create().texOffs(40, 29).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(3.5F, 0.0F, 0.5F, 0.0F, 0.0F, -0.5236F));
		PartDefinition p_leg_1_tip = p_leg_1.addOrReplaceChild("leg_1_tip", CubeListBuilder.create().texOffs(0, 33).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6581F));
		PartDefinition p_leg_2 = p_body.addOrReplaceChild("leg_2", CubeListBuilder.create().texOffs(18, 33).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(3.5F, 0.0F, 3.5F, 0.0F, 0.5236F, -0.5236F));
		PartDefinition p_leg_2_tip = p_leg_2.addOrReplaceChild("leg_2_tip", CubeListBuilder.create().texOffs(32, 33).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6581F));
		PartDefinition p_leg_3 = p_body.addOrReplaceChild("leg_3", CubeListBuilder.create().texOffs(50, 33).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-3.5F, 0.0F, -2.5F, 0.0F, 0.5236F, 0.5236F));
		PartDefinition p_leg_3_tip = p_leg_3.addOrReplaceChild("leg_3_tip", CubeListBuilder.create().texOffs(0, 35).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6581F));
		PartDefinition p_leg_4 = p_body.addOrReplaceChild("leg_4", CubeListBuilder.create().texOffs(18, 35).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-3.5F, 0.0F, 0.5F, 0.0F, 0.0F, 0.5236F));
		PartDefinition p_leg_4_tip = p_leg_4.addOrReplaceChild("leg_4_tip", CubeListBuilder.create().texOffs(32, 35).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6581F));
		PartDefinition p_leg_5 = p_body.addOrReplaceChild("leg_5", CubeListBuilder.create().texOffs(50, 35).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-3.5F, 0.0F, 3.5F, 0.0F, -0.5236F, 0.5236F));
		PartDefinition p_leg_5_tip = p_leg_5.addOrReplaceChild("leg_5_tip", CubeListBuilder.create().texOffs(0, 37).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6581F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition abyssEelLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(8, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 19.0F, -9.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(26, 9).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -0.5F, 0.2618F, 0.0F, 0.0F));
		PartDefinition p_seg_0 = p_head.addOrReplaceChild("seg_0", CubeListBuilder.create().texOffs(26, 0).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_1 = p_seg_0.addOrReplaceChild("seg_1", CubeListBuilder.create().texOffs(42, 0).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_2 = p_seg_1.addOrReplaceChild("seg_2", CubeListBuilder.create().texOffs(0, 9).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_3 = p_seg_2.addOrReplaceChild("seg_3", CubeListBuilder.create().texOffs(14, 9).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 5.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_4 = p_seg_3.addOrReplaceChild("seg_4", CubeListBuilder.create().texOffs(42, 9).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 4.0F).texOffs(0, 0).addBox(-0.5F, -3.0F, 1.0F, 1.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	public static LayerDefinition muteLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-3.0F, 0.0F, -1.5F, 6.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(24, 29).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 29).addBox(-3.0F, -7.0F, -3.0F, 6.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 27.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_hand = p_right_arm.addOrReplaceChild("right_hand", CubeListBuilder.create().texOffs(40, 29).addBox(-1.5F, 0.0F, -1.0F, 1.0F, 5.0F, 1.0F).texOffs(32, 29).addBox(0.5F, 0.0F, -1.0F, 1.0F, 6.0F, 1.0F).texOffs(48, 29).addBox(-0.5F, 0.0F, 0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 26.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 27.0F, 2.0F), PartPose.offsetAndRotation(4.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_hand = p_left_arm.addOrReplaceChild("left_hand", CubeListBuilder.create().texOffs(44, 29).addBox(-1.5F, 0.0F, -1.0F, 1.0F, 5.0F, 1.0F).texOffs(36, 29).addBox(0.5F, 0.0F, -1.0F, 1.0F, 6.0F, 1.0F).texOffs(52, 29).addBox(-0.5F, 0.0F, 0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 26.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 20.0F, 2.0F), PartPose.offsetAndRotation(-1.5F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 20.0F, 2.0F), PartPose.offsetAndRotation(1.5F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition barkguardLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -16.0F, -3.5F, 10.0F, 18.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.1396F, 0.0F, 0.0698F));
		PartDefinition p_crown_0 = p_body.addOrReplaceChild("crown_0", CubeListBuilder.create().texOffs(98, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, -16.0F, 0.0F, 0.0F, 0.0F, -0.4363F));
		PartDefinition p_crown_0b = p_crown_0.addOrReplaceChild("crown_0b", CubeListBuilder.create().texOffs(8, 25).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
		PartDefinition p_crown_1 = p_body.addOrReplaceChild("crown_1", CubeListBuilder.create().texOffs(106, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(3.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.4363F));
		PartDefinition p_crown_1b = p_crown_1.addOrReplaceChild("crown_1b", CubeListBuilder.create().texOffs(12, 25).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.7854F));
		PartDefinition p_crown_2 = p_body.addOrReplaceChild("crown_2", CubeListBuilder.create().texOffs(90, 0).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -16.0F, 2.0F, 0.4363F, 0.0F, 0.0F));
		PartDefinition p_crown_2b = p_crown_2.addOrReplaceChild("crown_2b", CubeListBuilder.create().texOffs(122, 0).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -11.0F, 0.0F, -0.8727F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(66, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F), PartPose.offsetAndRotation(-6.0F, -14.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
		PartDefinition p_right_claw = p_right_arm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, 0.0F, -1.0F, 1.0F, 7.0F, 1.0F).texOffs(114, 0).addBox(0.0F, 0.0F, -1.0F, 1.0F, 8.0F, 1.0F).texOffs(16, 25).addBox(1.0F, 0.0F, 0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(78, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F), PartPose.offsetAndRotation(6.0F, -14.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
		PartDefinition p_left_claw = p_left_arm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(4, 25).addBox(1.0F, 0.0F, -1.0F, 1.0F, 7.0F, 1.0F).texOffs(118, 0).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 8.0F, 1.0F).texOffs(20, 25).addBox(-2.0F, 0.0F, 0.5F, 1.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(34, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(-3.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(50, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(3.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_root_r = p_right_leg.addOrReplaceChild("root_r", CubeListBuilder.create().texOffs(24, 25).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(-1.0F, 19.0F, 0.0F, 0.0F, 0.0F, 1.2217F));
		PartDefinition p_root_l = p_left_leg.addOrReplaceChild("root_l", CubeListBuilder.create().texOffs(28, 25).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(1.0F, 19.0F, 0.0F, 0.0F, 0.0F, -1.2217F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition spikedFloaterLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_core = root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_spike_0 = p_core.addOrReplaceChild("spike_0", CubeListBuilder.create().texOffs(56, 0).addBox(-1.0F, -13.0F, -1.0F, 2.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_spike_1 = p_core.addOrReplaceChild("spike_1", CubeListBuilder.create().texOffs(24, 16).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 3.1416F, 0.0F, 0.0F));
		PartDefinition p_spike_2 = p_core.addOrReplaceChild("spike_2", CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -15.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5708F, 0.0F, 0.0F));
		PartDefinition p_spike_3 = p_core.addOrReplaceChild("spike_3", CubeListBuilder.create().texOffs(8, 16).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
		PartDefinition p_spike_4 = p_core.addOrReplaceChild("spike_4", CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, -14.0F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
		PartDefinition p_spike_5 = p_core.addOrReplaceChild("spike_5", CubeListBuilder.create().texOffs(40, 16).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));
		PartDefinition p_spike_6 = p_core.addOrReplaceChild("spike_6", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 8.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.7854F, 0.0F));
		PartDefinition p_spike_7 = p_core.addOrReplaceChild("spike_7", CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.7854F, -0.7854F, 0.0F));
		PartDefinition p_spike_8 = p_core.addOrReplaceChild("spike_8", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -15.0F, -1.0F, 2.0F, 11.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, -2.0944F, 0.0F));
		PartDefinition p_spike_9 = p_core.addOrReplaceChild("spike_9", CubeListBuilder.create().texOffs(16, 16).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.0472F, 1.7453F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition lightEaterLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -5.0F, -4.5F, 9.0F, 6.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 21.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_maw = p_body.addOrReplaceChild("maw", CubeListBuilder.create().texOffs(28, 15).addBox(-3.0F, 0.0F, -1.0F, 6.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -4.5F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_blob_0 = p_body.addOrReplaceChild("blob_0", CubeListBuilder.create().texOffs(44, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(3.0F, -5.0F, 2.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_blob_1 = p_body.addOrReplaceChild("blob_1", CubeListBuilder.create().texOffs(0, 15).addBox(-1.5F, -2.0F, -1.5F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, -4.0F, -2.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_arm_l = p_body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F), PartPose.offsetAndRotation(3.5F, -2.0F, -3.0F, -1.0472F, -0.3491F, 0.0F));
		PartDefinition p_arm_r = p_body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F), PartPose.offsetAndRotation(-3.5F, -2.0F, -3.0F, -1.0472F, 0.3491F, 0.0F));
		PartDefinition p_drip_0 = p_body.addOrReplaceChild("drip_0", CubeListBuilder.create().texOffs(12, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(3.0F, 1.0F, -3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_drip_1 = p_body.addOrReplaceChild("drip_1", CubeListBuilder.create().texOffs(16, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, 1.0F, 3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_drip_2 = p_body.addOrReplaceChild("drip_2", CubeListBuilder.create().texOffs(20, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(2.0F, 1.0F, 3.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_drip_3 = p_body.addOrReplaceChild("drip_3", CubeListBuilder.create().texOffs(24, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, 1.0F, -2.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition lightHunterLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 0).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 1.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 30).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 18).addBox(-2.5F, -5.0F, -6.0F, 5.0F, 5.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(24, 18).addBox(-2.0F, 0.0F, -5.0F, 4.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.2618F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 16.0F, 2.0F), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
		PartDefinition p_right_claw = p_right_arm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(42, 18).addBox(-1.5F, 0.0F, -1.5F, 1.0F, 5.0F, 1.0F).texOffs(46, 18).addBox(0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 16.0F, 2.0F), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));
		PartDefinition p_left_claw = p_left_arm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(50, 18).addBox(-1.5F, 0.0F, -1.5F, 1.0F, 5.0F, 1.0F).texOffs(54, 18).addBox(0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 15.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(36, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(-2.0F, 13.0F, 3.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(44, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(2.0F, 13.0F, 3.0F, -0.3491F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition echoLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(24, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 18).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(12, 0).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 15.0F, 3.0F), PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(32, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(48, 18).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offsetAndRotation(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition nightStriderLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -4.0F, -8.0F, 8.0F, 7.0F, 16.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_neck = p_body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(80, 0).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -7.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition p_head = p_neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(96, 0).addBox(-2.5F, -3.0F, -7.0F, 5.0F, 4.0F, 8.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.6981F, 0.0F, 0.0F));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(4, 24).addBox(-2.0F, 0.0F, -6.0F, 4.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -1.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition p_antler_l = p_head.addOrReplaceChild("antler_l", CubeListBuilder.create().texOffs(122, 0).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(2.0F, -3.0F, 0.0F, -0.4363F, 0.0F, 0.5236F));
		PartDefinition p_antler_l2 = p_antler_l.addOrReplaceChild("antler_l2", CubeListBuilder.create().texOffs(24, 24).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, -1.0472F));
		PartDefinition p_antler_l3 = p_antler_l.addOrReplaceChild("antler_l3", CubeListBuilder.create().texOffs(28, 24).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.6981F));
		PartDefinition p_antler_r = p_head.addOrReplaceChild("antler_r", CubeListBuilder.create().texOffs(0, 24).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, -3.0F, 0.0F, -0.4363F, 0.0F, -0.5236F));
		PartDefinition p_antler_r2 = p_antler_r.addOrReplaceChild("antler_r2", CubeListBuilder.create().texOffs(32, 24).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition p_antler_r3 = p_antler_r.addOrReplaceChild("antler_r3", CubeListBuilder.create().texOffs(36, 24).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.6981F));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(92, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 12.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 8.0F, 0.6981F, 0.0F, 0.0F));
		PartDefinition p_leg_fl = root.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F), PartPose.offsetAndRotation(2.8F, 2.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_fr = root.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(8, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F), PartPose.offsetAndRotation(-2.8F, 2.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_bl = root.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(16, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F), PartPose.offsetAndRotation(2.8F, 2.0F, 6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_leg_br = root.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 22.0F, 2.0F), PartPose.offsetAndRotation(-2.8F, 2.0F, 6.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition ashShepherdLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(76, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 16.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 36).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_antler_l = p_head.addOrReplaceChild("antler_l", CubeListBuilder.create().texOffs(32, 36).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 10.0F, 2.0F).texOffs(72, 36).addBox(0.0F, -8.0F, -0.5F, 5.0F, 1.0F, 1.0F).texOffs(64, 36).addBox(-1.0F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(3.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.6109F));
		PartDefinition p_antler_r = p_head.addOrReplaceChild("antler_r", CubeListBuilder.create().texOffs(40, 36).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 10.0F, 2.0F).texOffs(84, 36).addBox(-5.0F, -8.0F, -0.5F, 5.0F, 1.0F, 1.0F).texOffs(68, 36).addBox(0.0F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-3.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.6109F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(48, 0).addBox(-2.0F, -1.0F, -2.0F, 3.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(-6.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(62, 0).addBox(-1.0F, -1.0F, -2.0F, 3.0F, 20.0F, 4.0F), PartPose.offsetAndRotation(6.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_staff = p_right_arm.addOrReplaceChild("staff", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -24.0F, -1.0F, 2.0F, 34.0F, 2.0F).texOffs(48, 36).addBox(-2.0F, -28.0F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(-0.5F, 18.0F, 0.0F, -1.3963F, 0.0F, 0.0F));
		PartDefinition p_robe = root.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(8, 0).addBox(-6.0F, 0.0F, -4.0F, 12.0F, 20.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition thousandEyedLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_core = root.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_eye_0 = p_core.addOrReplaceChild("eye_0", CubeListBuilder.create().texOffs(88, 0).addBox(-2.5F, -2.5F, -15.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_eye_1 = p_core.addOrReplaceChild("eye_1", CubeListBuilder.create().texOffs(108, 0).addBox(-2.5F, -2.5F, -15.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_eye_2 = p_core.addOrReplaceChild("eye_2", CubeListBuilder.create().texOffs(0, 28).addBox(-2.5F, -2.5F, -15.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_eye_3 = p_core.addOrReplaceChild("eye_3", CubeListBuilder.create().texOffs(20, 28).addBox(-2.5F, -2.5F, -15.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_eye_4 = p_core.addOrReplaceChild("eye_4", CubeListBuilder.create().texOffs(40, 28).addBox(-2.5F, -2.5F, -15.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_eye_5 = p_core.addOrReplaceChild("eye_5", CubeListBuilder.create().texOffs(60, 28).addBox(-2.5F, -2.5F, -15.0F, 5.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tendril_0 = p_core.addOrReplaceChild("tendril_0", CubeListBuilder.create().texOffs(56, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tendril_1 = p_core.addOrReplaceChild("tendril_1", CubeListBuilder.create().texOffs(64, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.3491F, 1.5708F, 0.0F));
		PartDefinition p_tendril_2 = p_core.addOrReplaceChild("tendril_2", CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.3491F, 3.1416F, 0.0F));
		PartDefinition p_tendril_3 = p_core.addOrReplaceChild("tendril_3", CubeListBuilder.create().texOffs(80, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.3491F, 4.7124F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition glassColossusLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 30).addBox(-8.0F, 0.0F, -5.0F, 16.0F, 16.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(52, 30).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_spike_l = p_body.addOrReplaceChild("spike_l", CubeListBuilder.create().texOffs(84, 30).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition p_spike_r = p_body.addOrReplaceChild("spike_r", CubeListBuilder.create().texOffs(96, 30).addBox(-1.5F, -9.0F, -1.5F, 3.0F, 9.0F, 3.0F), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 24.0F, 6.0F), PartPose.offsetAndRotation(-10.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 24.0F, 6.0F), PartPose.offsetAndRotation(10.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(48, 0).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 22.0F, 7.0F), PartPose.offsetAndRotation(-4.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(76, 0).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 22.0F, 7.0F), PartPose.offsetAndRotation(4.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}

	public static LayerDefinition beatingHeartLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_heart = root.addOrReplaceChild("heart", CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -10.0F, -6.0F, 16.0F, 16.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_atrium_l = p_heart.addOrReplaceChild("atrium_l", CubeListBuilder.create().texOffs(0, 28).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 5.0F, 6.0F), PartPose.offsetAndRotation(4.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_atrium_r = p_heart.addOrReplaceChild("atrium_r", CubeListBuilder.create().texOffs(24, 28).addBox(-3.0F, -4.0F, -3.0F, 6.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(-4.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_aorta = p_heart.addOrReplaceChild("aorta", CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 9.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 2.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition p_vessel_0 = p_heart.addOrReplaceChild("vessel_0", CubeListBuilder.create().texOffs(56, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.6109F, 0.7854F, 0.0F));
		PartDefinition p_vessel_1 = p_heart.addOrReplaceChild("vessel_1", CubeListBuilder.create().texOffs(68, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.6109F, 2.3562F, 0.0F));
		PartDefinition p_vessel_2 = p_heart.addOrReplaceChild("vessel_2", CubeListBuilder.create().texOffs(80, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.6109F, 3.927F, 0.0F));
		PartDefinition p_vessel_3 = p_heart.addOrReplaceChild("vessel_3", CubeListBuilder.create().texOffs(92, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.6109F, 5.4978F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition lastKingLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(28, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 14.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 24).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_crown = p_head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(32, 24).addBox(-4.5F, -3.0F, -4.5F, 9.0F, 3.0F, 9.0F).texOffs(76, 24).addBox(-0.5F, -5.0F, -4.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_cape = p_body.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(6, 0).addBox(-5.0F, 0.0F, 0.0F, 10.0F, 22.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(60, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(-6.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(76, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(6.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_sword = p_right_arm.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(68, 24).addBox(-0.5F, -2.0F, -1.5F, 1.0F, 4.0F, 3.0F).texOffs(0, 0).addBox(-0.5F, -24.0F, -1.0F, 1.0F, 22.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, -1.5708F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(-2.5F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(108, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F), PartPose.offsetAndRotation(2.5F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition boneWormLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, -10.0F, 12.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 12.0F, -10.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_mandible_l = p_head.addOrReplaceChild("mandible_l", CubeListBuilder.create().texOffs(78, 22).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(5.0F, 4.0F, -10.0F, 0.0F, -0.3491F, 0.0F));
		PartDefinition p_mandible_r = p_head.addOrReplaceChild("mandible_r", CubeListBuilder.create().texOffs(94, 22).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F), PartPose.offsetAndRotation(-5.0F, 4.0F, -10.0F, 0.0F, 0.3491F, 0.0F));
		PartDefinition p_seg_0 = p_head.addOrReplaceChild("seg_0", CubeListBuilder.create().texOffs(44, 0).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_1 = p_seg_0.addOrReplaceChild("seg_1", CubeListBuilder.create().texOffs(80, 0).addBox(-4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 8.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_2 = p_seg_1.addOrReplaceChild("seg_2", CubeListBuilder.create().texOffs(0, 22).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 8.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_3 = p_seg_2.addOrReplaceChild("seg_3", CubeListBuilder.create().texOffs(32, 22).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 8.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_seg_4 = p_seg_3.addOrReplaceChild("seg_4", CubeListBuilder.create().texOffs(58, 22).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition abyssalLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -8.0F, -8.0F, 18.0F, 14.0F, 22.0F), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 36).addBox(-10.0F, -9.0F, -12.0F, 20.0F, 10.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_jaw = p_head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(64, 36).addBox(-10.0F, 0.0F, -11.0F, 20.0F, 6.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 1.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_lure = p_head.addOrReplaceChild("lure", CubeListBuilder.create().texOffs(0, 58).addBox(-1.0F, -16.0F, -1.0F, 2.0F, 16.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -9.0F, -6.0F, -0.6981F, 0.0F, 0.0F));
		PartDefinition p_bulb = p_lure.addOrReplaceChild("bulb", CubeListBuilder.create().texOffs(8, 58).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tail = p_body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(80, 0).addBox(-1.0F, -10.0F, 0.0F, 2.0F, 18.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 14.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_fin_l = p_body.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(32, 58).addBox(0.0F, 0.0F, -4.0F, 10.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition p_fin_r = p_body.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(68, 58).addBox(-10.0F, 0.0F, -4.0F, 10.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		return LayerDefinition.create(mesh, 128, 128);
	}

	public static LayerDefinition theDarknessLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(48, 0).addBox(-8.0F, 0.0F, -5.0F, 16.0F, 18.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 32).addBox(-6.0F, -12.0F, -6.0F, 12.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_brow_eye = p_head.addOrReplaceChild("brow_eye", CubeListBuilder.create().texOffs(62, 75).addBox(-1.5F, -1.5F, -0.6F, 3.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, -10.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_cheek_eye_l = p_head.addOrReplaceChild("cheek_eye_l", CubeListBuilder.create().texOffs(70, 75).addBox(-1.0F, -1.0F, -0.6F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(4.0F, -3.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_cheek_eye_r = p_head.addOrReplaceChild("cheek_eye_r", CubeListBuilder.create().texOffs(76, 75).addBox(-1.0F, -1.0F, -0.6F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-4.0F, -3.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_horn_l = p_head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(0, 75).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(5.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.4363F));
		PartDefinition p_horn_r = p_head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(12, 75).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(-5.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.4363F));
		PartDefinition p_jaw_eye_l = p_head.addOrReplaceChild("jaw_eye_l", CubeListBuilder.create().texOffs(82, 75).addBox(-0.5F, -0.5F, -0.6F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(2.0F, -6.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_jaw_eye_r = p_head.addOrReplaceChild("jaw_eye_r", CubeListBuilder.create().texOffs(86, 75).addBox(-0.5F, -0.5F, -0.6F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-2.0F, -7.0F, -6.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_chest_eye = p_body.addOrReplaceChild("chest_eye", CubeListBuilder.create().texOffs(48, 75).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 7.0F, -5.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 26.0F, 6.0F), PartPose.offsetAndRotation(-10.0F, 2.0F, 0.0F, -0.2618F, 0.0F, 0.4363F));
		PartDefinition p_right_claw = p_right_arm.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(32, 75).addBox(-3.5F, 0.0F, -3.0F, 1.5F, 8.0F, 1.5F).texOffs(24, 75).addBox(-0.75F, 0.0F, -3.0F, 1.5F, 9.0F, 1.5F).texOffs(36, 75).addBox(2.0F, 0.0F, -3.0F, 1.5F, 8.0F, 1.5F), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(24, 0).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 26.0F, 6.0F), PartPose.offsetAndRotation(10.0F, 2.0F, 0.0F, -0.2618F, 0.0F, -0.4363F));
		PartDefinition p_left_claw = p_left_arm.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(40, 75).addBox(-3.5F, 0.0F, -3.0F, 1.5F, 8.0F, 1.5F).texOffs(28, 75).addBox(-0.75F, 0.0F, -3.0F, 1.5F, 9.0F, 1.5F).texOffs(44, 75).addBox(2.0F, 0.0F, -3.0F, 1.5F, 8.0F, 1.5F), PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_skirt = p_body.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(48, 32).addBox(-7.0F, 0.0F, -4.0F, 14.0F, 12.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_tendril_0 = p_body.addOrReplaceChild("tendril_0", CubeListBuilder.create().texOffs(92, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(-5.6F, 6.0F, 5.0F, 2.4435F, 0.0F, -0.9774F));
		PartDefinition p_tendril_1 = p_body.addOrReplaceChild("tendril_1", CubeListBuilder.create().texOffs(104, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(-4.0F, 6.0F, 5.0F, 2.7053F, 0.0F, -0.6981F));
		PartDefinition p_tendril_2 = p_body.addOrReplaceChild("tendril_2", CubeListBuilder.create().texOffs(116, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(-2.4F, 6.0F, 5.0F, 2.4435F, 0.0F, -0.4189F));
		PartDefinition p_tendril_3 = p_body.addOrReplaceChild("tendril_3", CubeListBuilder.create().texOffs(0, 56).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(-0.8F, 6.0F, 5.0F, 2.7053F, 0.0F, -0.1396F));
		PartDefinition p_tendril_4 = p_body.addOrReplaceChild("tendril_4", CubeListBuilder.create().texOffs(12, 56).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(0.8F, 6.0F, 5.0F, 2.4435F, 0.0F, 0.1396F));
		PartDefinition p_tendril_5 = p_body.addOrReplaceChild("tendril_5", CubeListBuilder.create().texOffs(24, 56).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(2.4F, 6.0F, 5.0F, 2.7053F, 0.0F, 0.4189F));
		PartDefinition p_tendril_6 = p_body.addOrReplaceChild("tendril_6", CubeListBuilder.create().texOffs(36, 56).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(4.0F, 6.0F, 5.0F, 2.4435F, 0.0F, 0.6981F));
		PartDefinition p_tendril_7 = p_body.addOrReplaceChild("tendril_7", CubeListBuilder.create().texOffs(48, 56).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(5.6F, 6.0F, 5.0F, 2.7053F, 0.0F, 0.9774F));
		PartDefinition p_tip_0 = p_tendril_0.addOrReplaceChild("tip_0", CubeListBuilder.create().texOffs(60, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tip_1 = p_tendril_1.addOrReplaceChild("tip_1", CubeListBuilder.create().texOffs(68, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tip_2 = p_tendril_2.addOrReplaceChild("tip_2", CubeListBuilder.create().texOffs(76, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tip_3 = p_tendril_3.addOrReplaceChild("tip_3", CubeListBuilder.create().texOffs(84, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tip_4 = p_tendril_4.addOrReplaceChild("tip_4", CubeListBuilder.create().texOffs(92, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tip_5 = p_tendril_5.addOrReplaceChild("tip_5", CubeListBuilder.create().texOffs(100, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tip_6 = p_tendril_6.addOrReplaceChild("tip_6", CubeListBuilder.create().texOffs(108, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition p_tip_7 = p_tendril_7.addOrReplaceChild("tip_7", CubeListBuilder.create().texOffs(116, 56).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 16.0F, 0.0F, 0.3491F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 128);
	}

	public static LayerDefinition silentOneLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition p_body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(88, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 18.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -18.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_head = p_body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 33).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_veil = p_head.addOrReplaceChild("veil", CubeListBuilder.create().texOffs(48, 0).addBox(-5.0F, 0.0F, -5.0F, 10.0F, 16.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_arm = p_body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 30.0F, 3.0F).texOffs(32, 33).addBox(-2.0F, 28.0F, -2.0F, 4.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(-5.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_arm = p_body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(12, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 30.0F, 3.0F).texOffs(42, 33).addBox(-2.0F, 28.0F, -2.0F, 4.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(5.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(24, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 24.0F, 3.0F), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		PartDefinition p_left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(36, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 24.0F, 3.0F), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	private RigMeshes() {
	}
}
