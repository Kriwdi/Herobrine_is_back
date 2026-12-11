package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Kísértett bánya: elhagyott, ácsolt fő tárna sínekkel és gerendákon lógó lámpásokkal, kibukkanó érctelérekkel,
 * egy beomlott szakasszal és egy oldaltárnával. Az oldaltárna végén akna vezet le a "bányász utolsó termébe":
 * kísértet bányász spawner, láda, TNT-s ládák, csákányok, és a bányász maradványai.
 */
public class HauntedMineFeature extends HeroFeature {
	private static final int HALF = 12;
	private static final int HEIGHT = 4;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		Direction side = random.nextBoolean() ? dir.getClockWise() : dir.getCounterClockWise();
		BlockPos branchStart = origin.relative(dir, -4);
		BlockPos shaftTop = branchStart.relative(side, 9);
		BlockPos room = shaftTop.below(7);
		// Csak tömör kőbe (a tárna, az oldaltárna és a terem környéke)
		for (int i = -HALF; i <= HALF; i += 6) {
			if (!Build.solid(level, origin.relative(dir, i).above(HEIGHT + 1)) || !level.getFluidState(origin.relative(dir, i)).isEmpty()) {
				return false;
			}
		}
		if (!Build.solid(level, shaftTop.above(HEIGHT + 1)) || !Build.solid(level, room.below(2)) || !Build.solid(level, room.relative(side.getOpposite(), 7))) {
			return false;
		}
		boolean deep = origin.getY() < 0;

		tunnel(level, origin, dir, -HALF, HALF, random, deep, true);
		tunnel(level, branchStart, side, 2, 9, random, deep, false);
		// Beomlott szakasz a fő tárna végén
		for (int i = HALF - 3; i <= HALF; i++) {
			for (int w = -1; w <= 1; w++) {
				int pile = (i - (HALF - 3)) + (w == 0 ? 0 : 1);
				for (int h = 0; h < Math.min(HEIGHT, pile); h++) {
					set(level, origin.relative(dir, i).relative(dir.getClockWise(), w).above(h),
							Build.mix(random, s(Blocks.GRAVEL), 3, s(Blocks.COBBLESTONE), 2, deep ? s(Blocks.COBBLED_DEEPSLATE) : s(Blocks.STONE), 1));
				}
			}
		}
		set(level, origin.relative(dir, HALF - 4).above(), s(Blocks.COBWEB));

		// Fülke a fő tárnában: láda és pihenő
		BlockPos alcove = origin.relative(dir, 3).relative(side.getOpposite(), 2);
		clear(level, alcove, alcove.above(2));
		set(level, alcove.below(), s(Blocks.OAK_PLANKS));
		chest(level, alcove, side, loot("mine"), random, 0.5F);
		set(level, alcove.relative(dir), s(Blocks.CRAFTING_TABLE));
		set(level, alcove.relative(dir).above(), Build.lantern(false, false));

		shaft(level, shaftTop, room, side, random, deep);
		lastRoom(level, room, side, random, deep);

		wallSign(level, origin.relative(dir, -3).relative(dir.getClockWise(), -1).above(1), dir.getClockWise(),
				"sign.herobrine.dig.1", "sign.herobrine.dig.2");
		return true;
	}

	/** Ácsolt tárna: 3 széles, 4 magas, 4 blokkonként gerendák lámpással. */
	private void tunnel(WorldGenLevel level, BlockPos start, Direction dir, int from, int to, RandomSource random, boolean deep, boolean rails) {
		Direction side = dir.getClockWise();
		for (int i = from; i <= to; i++) {
			BlockPos base = start.relative(dir, i);
			for (int w = -1; w <= 1; w++) {
				BlockPos col = base.relative(side, w);
				set(level, col.below(), Build.mix(random, s(Blocks.OAK_PLANKS), 4, s(Blocks.GRAVEL), 2, deep ? s(Blocks.COBBLED_DEEPSLATE) : s(Blocks.COBBLESTONE), 1));
				for (int h = 0; h < HEIGHT; h++) {
					BlockPos pos = col.above(h);
					if (!level.getFluidState(pos).isEmpty()) continue;
					set(level, pos, s(Blocks.AIR));
				}
				// Kibukkanó érctelérek a falban
				for (int h = 0; h < HEIGHT; h++) {
					if (Math.abs(w) == 1 && random.nextFloat() < 0.05F) {
						BlockPos wall = col.relative(side, w).above(h);
						if (Build.solid(level, wall)) set(level, wall, ore(random, deep));
					}
				}
			}
			if (Math.floorMod(i, 4) == 0) {
				for (int sw = -1; sw <= 1; sw += 2) {
					for (int h = 0; h < HEIGHT - 1; h++) set(level, base.relative(side, sw).above(h), Build.axis(Blocks.OAK_LOG, Direction.Axis.Y));
				}
				for (int w = -1; w <= 1; w++) set(level, base.relative(side, w).above(HEIGHT - 1), Build.axis(Blocks.STRIPPED_OAK_LOG, side.getAxis()));
				// Könyökmerevítők a gerenda alatt (fordított lépcső a tárna irányában), és a gerendán végigfutó pallók
				for (int sw = -1; sw <= 1; sw += 2) {
					for (int k = -1; k <= 1; k += 2) {
						if (i + k < from || i + k > to) continue;
						BlockPos knee = base.relative(dir, k).relative(side, sw).above(HEIGHT - 1);
						if (level.isEmptyBlock(knee)) set(level, knee, Build.stair(Blocks.OAK_STAIRS, k > 0 ? dir.getOpposite() : dir, true));
					}
				}
				if (i - 2 >= from && random.nextFloat() < 0.4F) set(level, base.relative(dir, -2).relative(side, random.nextBoolean() ? 1 : -1), s(Blocks.BARREL));
				if (random.nextFloat() < 0.6F) set(level, base.above(HEIGHT - 2), Build.lantern(random.nextFloat() < 0.3F, true));
				if (random.nextFloat() < 0.3F) set(level, base.relative(side, random.nextBoolean() ? 1 : -1).above(HEIGHT - 2), s(Blocks.COBWEB));
			} else if (rails && random.nextFloat() < 0.7F) {
				set(level, base, s(Blocks.RAIL));
			}
			if (random.nextFloat() < 0.06F) {
				set(level, base.relative(side, random.nextBoolean() ? 1 : -1).above(HEIGHT - 2), s(Blocks.COBWEB));
			}
		}
	}

	private BlockState ore(RandomSource random, boolean deep) {
		if (deep) {
			return Build.mix(random, s(Blocks.DEEPSLATE_IRON_ORE), 3, s(Blocks.DEEPSLATE_COPPER_ORE), 2, s(Blocks.DEEPSLATE_GOLD_ORE), 1,
					s(Blocks.DEEPSLATE_REDSTONE_ORE), 1);
		}
		return Build.mix(random, s(Blocks.COAL_ORE), 4, s(Blocks.IRON_ORE), 3, s(Blocks.COPPER_ORE), 2, s(Blocks.GOLD_ORE), 0.5F);
	}

	/** Akna létrával le a teremig. */
	private void shaft(WorldGenLevel level, BlockPos top, BlockPos room, Direction side, RandomSource random, boolean deep) {
		Direction ladderFace = side.getOpposite();
		for (int y = top.getY() - 1; y >= room.getY(); y--) {
			BlockPos pos = new BlockPos(top.getX(), y, top.getZ());
			set(level, pos, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, ladderFace));
			set(level, pos.relative(side), Build.axis(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y));
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (d == side) continue;
				BlockPos around = pos.relative(d);
				if (!Build.solid(level, around)) set(level, around, deep ? s(Blocks.COBBLED_DEEPSLATE) : s(Blocks.COBBLESTONE));
			}
		}
		set(level, top, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, ladderFace));
		set(level, top.relative(side), Build.axis(Blocks.STRIPPED_OAK_LOG, Direction.Axis.Y));
	}

	/** A bányász utolsó terme: 7x7, 4 magas. A létra a terem egyik szélén ér le. */
	private void lastRoom(WorldGenLevel level, BlockPos entry, Direction side, RandomSource random, boolean deep) {
		// A terem a létrától befelé (a tárna alá) nyúlik, így a létra a tömör falon fut le.
		BlockPos center = entry.relative(side.getOpposite(), 3);
		Direction across = side.getClockWise();
		for (int a = -3; a <= 3; a++) {
			for (int b = -3; b <= 3; b++) {
				BlockPos col = center.relative(side, a).relative(across, b);
				set(level, col.below(), Build.mix(random, s(Blocks.OAK_PLANKS), 3, s(Blocks.SPRUCE_PLANKS), 2, s(Blocks.GRAVEL), 1));
				for (int h = 0; h < HEIGHT; h++) set(level, col.above(h), s(Blocks.AIR));
				set(level, col.above(HEIGHT), Build.mix(random, s(Blocks.SPRUCE_PLANKS), 2, deep ? s(Blocks.COBBLED_DEEPSLATE) : s(Blocks.STONE), 1));
			}
		}
		// Tartógerendák
		for (int sa = -1; sa <= 1; sa += 2) {
			for (int sb = -1; sb <= 1; sb += 2) {
				BlockPos post = center.relative(side, sa * 2).relative(across, sb * 2);
				for (int h = 0; h < HEIGHT; h++) set(level, post.above(h), Build.axis(Blocks.OAK_LOG, Direction.Axis.Y));
			}
		}
		for (int b = -3; b <= 3; b++) set(level, center.relative(across, b).above(HEIGHT - 1), Build.axis(Blocks.STRIPPED_OAK_LOG, across.getAxis()));
		// A létra lába legyen szabad
		for (int h = 0; h <= HEIGHT; h++) set(level, entry.above(h), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, side.getOpposite()));
		// Spawner középen, kőkörben
		spawner(level, center, ModEntities.HAUNTED_MINER, random);
		for (Direction d : Direction.Plane.HORIZONTAL) {
			set(level, center.relative(d).below(), deep ? s(Blocks.POLISHED_DEEPSLATE) : s(Blocks.POLISHED_ANDESITE));
		}
		// TNT-s ládák, csákányok, maradványok
		BlockPos tnt = center.relative(side, 2).relative(across, -3);
		set(level, tnt, s(Blocks.TNT));
		set(level, tnt.relative(across), s(Blocks.TNT));
		set(level, tnt.above(), s(Blocks.TNT));
		set(level, tnt.relative(side.getOpposite()), s(Blocks.BARREL));
		chest(level, center.relative(side, 3).relative(across, 3), side.getOpposite(), loot("mine"), random, 1.0F);
		Build.armorStand(level, center.relative(side, 2).relative(across, 1), random.nextFloat() * 360F,
				new ItemStack(Items.IRON_HELMET), null, new ItemStack(Items.LEATHER_LEGGINGS), null, new ItemStack(Items.IRON_PICKAXE));
		set(level, center.relative(side, -2).relative(across, 2), Build.skull(false, random.nextInt(16)));
		set(level, center.relative(side, -1).relative(across, -2), s(Blocks.CAMPFIRE).setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
		set(level, center.relative(across, -3).above(HEIGHT - 2), Build.lantern(true, true));
		Build.webs(level, center.relative(side, -3).relative(across, -3).above(2), center.relative(side, 3).relative(across, 3).above(3), random, 0.1F);
		wallSign(level, center.relative(side.getOpposite(), 3).above(1), side, "sign.herobrine.deep.1", "sign.herobrine.deep.2");
	}
}
