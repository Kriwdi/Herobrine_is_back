package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.Shapes.Frame;
import hu.kriwdi.herobrine.world.Shapes.L;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Rejtett kamra a mélyben: bejárat nélküli, boltíves terem, csak bányászás közben lehet rábukkanni.
 * Az északi falon egy hatalmas, kirakott Herobrine-arc világító szemekkel, előtte trónus.
 * Középen arany oltár örök tűzzel (alatta egy rejtett láda), négy oszlop lélek-lámpásokkal,
 * könyvespolcok, és egy kalandor maradványai, aki valahogy mégis bejutott.
 */
public class ChamberFeature extends HeroFeature {
	private static final int R = 6;
	private static final int H = 9;

	/** 8x8-as arc: H = haj, S = bőr, E = szem (világít), N = orr, M = száj/szakáll. */
	private static final String[] FACE = {
			"HHHHHHHH",
			"HHHHHHHH",
			"HSSSSSSH",
			"SSSSSSSS",
			"SEESSEES",
			"SSSNNSSS",
			"SSMMMMSS",
			"SSMSSMSS"
	};

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		// Csak tömör kőbe épül, víz és barlang mellé nem.
		for (int dx = -R; dx <= R; dx += R) {
			for (int dy = -1; dy <= H; dy += H + 1) {
				for (int dz = -R; dz <= R; dz += R) {
					BlockPos pos = origin.offset(dx, dy, dz);
					if (!Build.solid(level, pos)) return false;
				}
			}
		}
		boolean deep = origin.getY() < 0;
		BlockState pillarCap = deep ? s(Blocks.CHISELED_DEEPSLATE) : s(Blocks.CHISELED_STONE_BRICKS);

		// Héj: padló, falak, boltozat
		for (int dx = -R; dx <= R; dx++) {
			for (int dz = -R; dz <= R; dz++) {
				for (int dy = -1; dy <= H; dy++) {
					BlockPos pos = origin.offset(dx, dy, dz);
					boolean shell = Math.abs(dx) == R || Math.abs(dz) == R || dy == -1 || dy == H;
					// Boltív: a mennyezet szélein beljebb húzódik a fal
					int edge = Math.max(Math.abs(dx), Math.abs(dz));
					boolean vault = dy >= H - 2 && edge >= R - (H - dy);
					if (dy == -1) {
						boolean ring = Build.inCircle(dx, dz, 3) && !Build.inCircle(dx, dz, 2);
						set(level, pos, ring ? (deep ? s(Blocks.CHISELED_DEEPSLATE) : s(Blocks.CHISELED_STONE_BRICKS))
								: deep ? Build.mix(random, s(Blocks.POLISHED_DEEPSLATE), 3, s(Blocks.DEEPSLATE_TILES), 2, s(Blocks.CRACKED_DEEPSLATE_TILES), 1)
								: Build.mix(random, s(Blocks.POLISHED_ANDESITE), 3, s(Blocks.STONE_BRICKS), 2, s(Blocks.CRACKED_STONE_BRICKS), 1));
					} else if (shell || vault) {
						set(level, pos, deep ? Build.deepslateBricks(random) : Build.stoneBricks(random));
					} else {
						set(level, pos, s(Blocks.AIR));
					}
				}
			}
		}
		// Bordás boltívek az oszlopok között (csúcsíves, kőlépcsőkből), a zárókő vésett
		Frame f = new Frame(level, origin, Direction.SOUTH, random);
		Block ribStairs = deep ? Blocks.DEEPSLATE_BRICK_STAIRS : Blocks.STONE_BRICK_STAIRS;
		for (int k = -1; k <= 1; k += 2) {
			f.arch(-3, 3, 0, k * 4, 5, ribStairs, pillarCap, true);
			Frame g = new Frame(level, origin, Direction.EAST, random); // elforgatva: x = észak
			g.arch(-3, 3, 0, k * 4, 5, ribStairs, pillarCap, true);
		}
		// Oszlopok lélek-lámpásokkal
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				BlockPos pillar = origin.offset(sx * 4, 0, sz * 4);
				set(level, pillar, pillarCap);
				for (int h = 1; h < H - 2; h++) {
					set(level, pillar.above(h), deep ? Build.axis(Blocks.POLISHED_BASALT, Direction.Axis.Y) : s(Blocks.QUARTZ_PILLAR));
				}
				set(level, pillar.above(H - 2), pillarCap);
				set(level, pillar.above(2).relative(sx > 0 ? Direction.WEST : Direction.EAST), Build.lantern(true, false));
			}
		}
		// Oszlopfők: fordított lépcsők a pillérek körül a boltívek indításánál
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				for (L l : L.values()) {
					int[] o = Frame.offset(l);
					int x = sx * 4 + o[0], z = sz * 4 + o[1];
					if (f.air(x, H - 3, z)) f.set(x, H - 3, z, f.stair(ribStairs, Frame.opposite(l), true));
					if (f.air(x, 0, z)) f.set(x, 0, z, f.stair(ribStairs, Frame.opposite(l), false));
				}
			}
		}
		// Falfülkék a nyugati falon, gyertyával és koponyával
		for (int dz = -3; dz <= 3; dz += 3) {
			BlockPos niche = origin.offset(-R, 2, dz);
			set(level, niche, s(Blocks.AIR));
			set(level, niche.above(), Build.stair(ribStairs, Direction.EAST, true));
			set(level, niche, dz == 0 ? Build.skull(false, 12) : Build.candles("black", 1 + random.nextInt(3), true));
		}
		// A kirakott arc az északi falon, középen
		for (int row = 0; row < 8; row++) {
			for (int col = 0; col < 8; col++) {
				char c = FACE[row].charAt(col);
				BlockState state = switch (c) {
					case 'H' -> Build.id("brown_concrete");
					case 'S' -> Build.id("white_terracotta");
					case 'E' -> s(Blocks.SEA_LANTERN);
					case 'N' -> Build.id("brown_terracotta");
					default -> Build.id("brown_terracotta");
				};
				set(level, origin.offset(col - 4, 7 - row, -R), state);
			}
		}
		// Trónus a kép előtt
		BlockPos throne = origin.offset(0, 0, -R + 2);
		set(level, throne, Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.NORTH, false));
		set(level, throne.east(), s(Blocks.POLISHED_BLACKSTONE_WALL));
		set(level, throne.west(), s(Blocks.POLISHED_BLACKSTONE_WALL));
		set(level, throne.north(), s(Blocks.POLISHED_BLACKSTONE_BRICKS));
		set(level, throne.north().above(), s(Blocks.POLISHED_BLACKSTONE_BRICKS));
		set(level, throne.east().above(), Build.candles("black", 2, true));
		set(level, throne.west().above(), Build.candles("black", 2, true));
		// Arany oltár örök tűzzel, alatta rejtett láda
		set(level, origin, s(Blocks.NETHERRACK));
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (dx == 0 && dz == 0) continue;
				boolean corner = dx != 0 && dz != 0;
				set(level, origin.offset(dx, 0, dz), corner ? s(Blocks.GOLD_BLOCK)
						: Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, dx > 0 ? Direction.WEST : dx < 0 ? Direction.EAST
						: dz > 0 ? Direction.NORTH : Direction.SOUTH, false));
				if (corner) redstoneTorch(level, origin.offset(dx, 1, dz));
			}
		}
		fire(level, origin.above());
		chest(level, origin.below(), Direction.NORTH, loot("chamber"), random, 0.5F);
		// Könyvespolcok a keleti falon
		for (int dz = -3; dz <= 3; dz++) {
			if (dz == 0) continue;
			for (int h = 0; h < 3; h++) {
				set(level, origin.offset(R - 1, h, dz), random.nextFloat() < 0.8F ? s(Blocks.BOOKSHELF) : s(Blocks.COBWEB));
			}
		}
		set(level, origin.offset(R - 1, 0, 0), s(Blocks.LECTERN));
		// A kalandor maradványai
		BlockPos corpse = origin.offset(-3, 0, 3);
		Build.armorStand(level, corpse, 225F, new ItemStack(Items.LEATHER_HELMET), new ItemStack(Items.LEATHER_CHESTPLATE), null,
				new ItemStack(Items.LEATHER_BOOTS), new ItemStack(Items.STONE_PICKAXE));
		set(level, corpse.east(), Build.skull(false, 6));
		set(level, corpse.south(), s(Blocks.TORCH));
		set(level, origin.offset(-R + 1, 0, R - 1), s(Blocks.BONE_BLOCK));
		// Ágy a sarokban — valaki itt aludt
		Build.bed(level, origin.offset(-R + 1, 0, -2), Direction.NORTH, "black");
		chest(level, origin.offset(0, 0, R - 1), Direction.NORTH, loot("chamber"), random, 1.0F);
		Build.webs(level, origin.offset(-R + 1, H - 4, -R + 1), origin.offset(R - 1, H - 2, R - 1), random, 0.06F);
		sign(level, origin.offset(-3, 0, -3), 2, "sign.herobrine.deep.1", "sign.herobrine.deep.2");
		return true;
	}
}
