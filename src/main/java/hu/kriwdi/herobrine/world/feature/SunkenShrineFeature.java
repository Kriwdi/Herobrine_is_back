package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Víz alatti szentély az óceán fenekén: prizmarin oszlopcsarnok (néhány oszlop kidőlt), középen félig beomlott,
 * sötét prizmarin csarnok. A hátsó falon prizmarinból kirakott Herobrine-arc tengeri lámpás szemekkel, középen
 * oltár egy kondenzátorral, mellette láda. A bejáratnál magmacsapdák húznak le a mélybe, és fehér szemű
 * vízbefúltak őrzik.
 */
public class SunkenShrineFeature extends HeroFeature {
	private static final int R = 7;
	private static final int HALL = 4;
	private static final int HEIGHT = 9;
	private static final String[] FACE = {
			"HHHHHHHH", "HHHHHHHH", "HSSSSSSH", "SSSSSSSS", "SEESSEES", "SSSNNSSS", "SSMMMMSS", "SSMSSMSS"
	};

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = origin;
		if (!level.getFluidState(c.above(HEIGHT + 3)).isSource() || !level.getFluidState(c.above(2)).isSource()) {
			return false;
		}
		BlockState water = s(Blocks.WATER);
		Direction door = Direction.Plane.HORIZONTAL.getRandomDirection(random);

		// Talapzat és a csarnok körüli víztér
		for (int dx = -R; dx <= R; dx++) {
			for (int dz = -R; dz <= R; dz++) {
				BlockPos floor = c.offset(dx, -1, dz);
				foundation(level, floor, s(Blocks.PRISMARINE));
				set(level, floor, Build.mix(random, s(Blocks.PRISMARINE_BRICKS), 4, s(Blocks.PRISMARINE), 3, s(Blocks.DARK_PRISMARINE), 2));
				for (int h = 0; h <= HEIGHT + 1; h++) set(level, floor.above(h + 1), water);
				boolean edge = Math.abs(dx) == R || Math.abs(dz) == R;
				if (!edge && random.nextFloat() < 0.07F) set(level, floor.above(), s(Blocks.SEAGRASS));
			}
		}
		// Oszlopcsarnok a peremen
		for (int dx = -R + 1; dx <= R - 1; dx += 3) {
			for (int dz = -R + 1; dz <= R - 1; dz += 3) {
				if (Math.abs(dx) != R - 1 && Math.abs(dz) != R - 1) continue;
				BlockPos pillar = c.offset(dx, 0, dz);
				if (random.nextFloat() < 0.25F) {
					// Kidőlt oszlop
					Direction fall = Direction.Plane.HORIZONTAL.getRandomDirection(random);
					for (int k = 0; k < 3; k++) {
						BlockPos pos = pillar.relative(fall, k);
						if (Math.abs(pos.getX() - c.getX()) <= R && Math.abs(pos.getZ() - c.getZ()) <= R) set(level, pos, s(Blocks.PRISMARINE_BRICKS));
					}
					continue;
				}
				int height = 4 + random.nextInt(3);
				for (int h = 0; h < height; h++) set(level, pillar.above(h), h == height - 1 ? s(Blocks.SEA_LANTERN) : s(Blocks.PRISMARINE_BRICKS));
			}
		}
		// A csarnok: sötét prizmarin falak, felül omladozó perem, nyitott tető
		for (int dx = -HALL; dx <= HALL; dx++) {
			for (int dz = -HALL; dz <= HALL; dz++) {
				boolean wall = Math.abs(dx) == HALL || Math.abs(dz) == HALL;
				set(level, c.offset(dx, -1, dz), (Math.abs(dx) + Math.abs(dz)) % 2 == 0 ? s(Blocks.DARK_PRISMARINE) : s(Blocks.PRISMARINE_BRICKS));
				if (!wall) continue;
				int top = HEIGHT - (random.nextFloat() < 0.35F ? 1 + random.nextInt(3) : 0);
				for (int h = 0; h < top; h++) {
					boolean window = h == 3 && (dx == 0 || dz == 0);
					set(level, c.offset(dx, h, dz), window ? s(Blocks.SEA_LANTERN) : Build.mix(random, s(Blocks.DARK_PRISMARINE), 4, s(Blocks.PRISMARINE_BRICKS), 1));
				}
				if (top == HEIGHT) set(level, c.offset(dx, HEIGHT, dz), Build.slab(Blocks.DARK_PRISMARINE_SLAB, false));
			}
		}
		// Bejárat
		BlockPos entry = c.relative(door, HALL);
		for (int w = -1; w <= 1; w++) {
			for (int h = 0; h < 3; h++) set(level, entry.relative(door.getClockWise(), w).above(h), water);
		}
		set(level, entry.above(3), s(Blocks.SEA_LANTERN));
		// Magmacsapdák a bejárat előtt: lefelé húzó buborékoszlopok
		for (int k = 1; k <= 3; k++) {
			for (int w = -1; w <= 1; w++) {
				if (random.nextFloat() < 0.35F) continue;
				BlockPos trap = entry.relative(door, k).relative(door.getClockWise(), w);
				set(level, trap.below(), s(Blocks.MAGMA_BLOCK));
				for (int h = 0; h < 6; h++) {
					set(level, trap.above(h), Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, true));
				}
			}
		}
		// Az arc a bejárattal szemközti falon
		Direction back = door.getOpposite();
		Direction across = back.getClockWise();
		for (int row = 0; row < 8; row++) {
			for (int col = 0; col < 8; col++) {
				BlockState state = switch (FACE[row].charAt(col)) {
					case 'H' -> s(Blocks.DARK_PRISMARINE);
					case 'S' -> s(Blocks.PRISMARINE_BRICKS);
					case 'E' -> s(Blocks.SEA_LANTERN);
					default -> s(Blocks.PRISMARINE);
				};
				set(level, c.relative(back, HALL).relative(across, col - 4).above(8 - row), state);
			}
		}
		// Oltár kondenzátorral, mellette láda
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			set(level, c.relative(dir), Build.stair(Blocks.DARK_PRISMARINE_STAIRS, dir.getOpposite(), false)
					.setValue(BlockStateProperties.WATERLOGGED, true));
		}
		set(level, c, s(Blocks.DARK_PRISMARINE));
		set(level, c.above(), s(Blocks.CONDUIT));
		BlockPos chestPos = c.relative(back, 2).relative(across, 2);
		chest(level, chestPos, door, loot("sunken"), random, 0.2F);
		BlockState chest = level.getBlockState(chestPos);
		if (chest.hasProperty(BlockStateProperties.WATERLOGGED)) set(level, chestPos, chest.setValue(BlockStateProperties.WATERLOGGED, true));
		for (int i = 0; i < 4; i++) {
			BlockPos pickle = c.offset(random.nextInt(2 * HALL - 1) - HALL + 1, 0, random.nextInt(2 * HALL - 1) - HALL + 1);
			if (level.getBlockState(pickle).is(Blocks.WATER)) set(level, pickle, s(Blocks.SEA_PICKLE));
		}
		// Fehér szemű vízbefúltak
		@SuppressWarnings("unchecked")
		EntityType<Mob> drowned = (EntityType<Mob>) Compat.vanillaEntity("drowned");
		for (int i = 0; i < 2 + random.nextInt(2); i++) {
			Mob mob = Compat.createForStructure(drowned, level.getLevel());
			if (mob == null) continue;
			BlockPos pos = c.offset(random.nextInt(5) - 2, 1, random.nextInt(5) - 2);
			Compat.snap(mob, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
			if (random.nextFloat() < 0.4F) mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
			mob.setPersistenceRequired();
			mob.addTag("hb_corrupt");
			level.addFreshEntity(mob);
		}
		// Levegő: két sarokban felfelé szálló buborékoszlop (lélekhomok), ahol a felfedező levegőhöz juthat.
		for (int corner = 0; corner < 2; corner++) {
			BlockPos air = c.relative(across, corner == 0 ? -(HALL - 1) : HALL - 1).relative(door, HALL - 1);
			set(level, air.below(), s(Blocks.SOUL_SAND));
			for (int h = 0; h <= HEIGHT; h++) {
				if (!level.getBlockState(air.above(h)).is(Blocks.WATER)) break;
				set(level, air.above(h), Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BubbleColumnBlock.DRAG_DOWN, false));
			}
		}
		// Víz alatti őrök: őrhalak a peremen, kint köröznek.
		@SuppressWarnings("unchecked")
		EntityType<Mob> guardian = (EntityType<Mob>) Compat.vanillaEntity("guardian");
		for (int i = 0; i < 2; i++) {
			Mob mob = Compat.createForStructure(guardian, level.getLevel());
			if (mob == null) continue;
			BlockPos pos = c.offset(i == 0 ? -R + 2 : R - 2, 3 + random.nextInt(3), random.nextInt(2 * R - 3) - R + 2);
			if (!level.getBlockState(pos).is(Blocks.WATER)) continue;
			Compat.snap(mob, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
			mob.setPersistenceRequired();
			level.addFreshEntity(mob);
		}
		return true;
	}
}
