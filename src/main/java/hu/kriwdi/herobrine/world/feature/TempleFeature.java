package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.haunt.Books;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Herobrine temploma: magasztos, sötét kőből és fehér kvarcból emelt szentély, két tornyos
 * homlokzattal és nyeregtetővel. A hátsó falról egy hatalmas, fehéren izzó szempár néz le.
 * Az oltáron a szentség köve: a 48 blokkos körzetében Herobrine nem jelenhet meg,
 * a teremtményei nem támadnak, és a düh csillapodik. Nincs benne kincs, csak egy lore könyv.
 */
public class TempleFeature extends HeroFeature {
	// Belső tér: x -5..5, z -9..9. Falak: x = ±6, z = ±10.
	private static final int HALF_X = 6;
	private static final int HALF_Z = 10;
	private static final int WALL_HEIGHT = 10;

	@Override
	protected boolean ignoresSpawnDistance() {
		return true;
	}

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, c, 11, 4)) {
			return false;
		}
		BlockState deepBricks = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
		BlockState bricks = Blocks.DEEPSLATE_BRICKS.defaultBlockState();
		BlockState tiles = Blocks.DEEPSLATE_TILES.defaultBlockState();
		BlockState quartzPillar = Blocks.QUARTZ_PILLAR.defaultBlockState();
		BlockState quartzBricks = Blocks.QUARTZ_BRICKS.defaultBlockState();
		BlockState chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
		BlockState blackstone = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
		BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
		BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState();
		BlockState glass = Blocks.TINTED_GLASS.defaultBlockState();

		// 1) Terep: kitisztítás és talapzat (lépcsőzetes perem)
		for (int dx = -HALF_X - 4; dx <= HALF_X + 4; dx++) {
			for (int dz = -HALF_Z - 4; dz <= HALF_Z + 3; dz++) {
				BlockPos ground = c.offset(dx, -1, dz);
				foundation(level, ground, tiles);
				clear(level, ground.above(), ground.above(24));
				boolean rim = Math.abs(dx) >= HALF_X + 3 || dz <= -HALF_Z - 3 || dz >= HALF_Z + 3;
				set(level, ground, rim ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : tiles);
			}
		}

		// 2) Falak, oszlopok, ablakok
		for (int dz = -HALF_Z; dz <= HALF_Z; dz++) {
			for (int dx = -HALF_X; dx <= HALF_X; dx++) {
				boolean sideWall = Math.abs(dx) == HALF_X;
				boolean endWall = Math.abs(dz) == HALF_Z;
				for (int h = 0; h < WALL_HEIGHT; h++) {
					BlockPos pos = c.offset(dx, h, dz);
					if (sideWall || endWall) {
						boolean pillar = (sideWall && Math.floorMod(dz, 4) == 2) || (sideWall && endWall);
						boolean window = sideWall && !pillar && Math.floorMod(dz, 4) == 0 && h >= 2 && h <= 7;
						if (pillar) {
							set(level, pos, quartzPillar);
						} else if (window) {
							set(level, pos, glass);
						} else {
							set(level, pos, h == 0 || h == WALL_HEIGHT - 1 ? deepBricks : bricks);
						}
					} else {
						set(level, pos, Blocks.AIR.defaultBlockState());
					}
				}
				// Padló: fekete kő, középen kvarc folyosó
				BlockPos floor = c.offset(dx, -1, dz);
				if (!sideWall && !endWall) {
					set(level, floor, Math.abs(dx) <= 1 ? quartzBricks : blackstone);
				}
			}
		}

		// 3) Nyeregtető mélypala lapokból, a két végén telített oromzattal
		for (int k = 0; k <= HALF_X; k++) {
			int y = WALL_HEIGHT + k;
			for (int dz = -HALF_Z - 1; dz <= HALF_Z + 1; dz++) {
				set(level, c.offset(-HALF_X + k, y, dz), tiles);
				set(level, c.offset(HALF_X - k, y, dz), tiles);
				if (Math.abs(dz) >= HALF_Z) {
					for (int dx = -HALF_X + k + 1; dx < HALF_X - k; dx++) {
						set(level, c.offset(dx, y, dz), bricks);
					}
				}
			}
		}
		for (int dz = -HALF_Z - 1; dz <= HALF_Z + 1; dz++) {
			set(level, c.offset(0, WALL_HEIGHT + HALF_X + 1, dz), Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
		}

		// 4) Homlokzat: boltíves bejárat és rózsaablak
		for (int dx = -1; dx <= 1; dx++) {
			for (int h = 0; h < 4; h++) {
				set(level, c.offset(dx, h, -HALF_Z), Blocks.AIR.defaultBlockState());
			}
		}
		set(level, c.offset(0, 4, -HALF_Z), chiseledQuartz);
		set(level, c.offset(-1, 4, -HALF_Z), quartzBricks);
		set(level, c.offset(1, 4, -HALF_Z), quartzBricks);
		for (int dx = -2; dx <= 2; dx++) {
			for (int dy = -2; dy <= 2; dy++) {
				double d = Math.sqrt(dx * dx + dy * dy);
				if (d <= 2.3) {
					set(level, c.offset(dx, 8 + dy, -HALF_Z), d >= 1.6 ? quartzBricks : glass);
				}
			}
		}
		// Bejárati lépcső
		for (int dx = -2; dx <= 2; dx++) {
			set(level, c.offset(dx, -1, -HALF_Z - 1), quartzBricks);
			set(level, c.offset(dx, -1, -HALF_Z - 2), Blocks.QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
		}

		// 5) Két torony a homlokzat sarkainál, obszidián csúccsal és fehér fénnyel
		for (int side = -1; side <= 1; side += 2) {
			BlockPos base = c.offset(side * (HALF_X + 2), 0, -HALF_Z);
			int height = 16;
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					boolean corner = dx != 0 && dz != 0;
					for (int h = 0; h < height; h++) {
						set(level, base.offset(dx, h, dz), corner ? quartzPillar : (h % 5 == 4 ? deepBricks : bricks));
					}
				}
			}
			for (int h = 0; h < 5; h++) {
				set(level, base.above(height + h), h == 2 ? crying : obsidian);
			}
			set(level, base.above(height + 5), Blocks.END_ROD.defaultBlockState());
			// tornyok ablakai
			set(level, base.offset(0, 11, -1), glass);
			set(level, base.offset(0, 12, -1), glass);
		}

		// 6) Padsorok, gyertyák, fénypálcák
		BlockState pew = Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
		for (int dz = -7; dz <= 3; dz += 2) {
			for (int dx = 2; dx <= 4; dx++) {
				set(level, c.offset(dx, 0, dz), pew);
				set(level, c.offset(-dx, 0, dz), pew);
			}
		}
		for (int dz = -8; dz <= 4; dz += 4) {
			set(level, c.offset(-5, 0, dz), candle(random));
			set(level, c.offset(5, 0, dz), candle(random));
		}
		for (int dz = -8; dz <= 8; dz += 4) {
			set(level, c.offset(-5, 6, dz), Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.EAST));
			set(level, c.offset(5, 6, dz), Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.WEST));
		}

		// 7) Szentély: emelvény, oltár a szentség kövével, és a hatalmas fehér szempár a hátsó falon
		for (int dx = -3; dx <= 3; dx++) {
			set(level, c.offset(dx, 0, 6), Blocks.QUARTZ_SLAB.defaultBlockState());
			for (int dz = 7; dz <= 9; dz++) {
				set(level, c.offset(dx, 0, dz), quartzBricks);
				set(level, c.offset(dx, 1, dz), Math.abs(dx) <= 1 && dz >= 8 ? chiseledQuartz : Blocks.QUARTZ_SLAB.defaultBlockState());
			}
		}
		set(level, c.offset(0, 2, 8), ModBlocks.SANCTITY_STONE.defaultBlockState());
		set(level, c.offset(-2, 2, 8), candle(random));
		set(level, c.offset(2, 2, 8), candle(random));
		// Hátsó fal: obszidián arc, fehéren izzó szemekkel
		for (int dx = -4; dx <= 4; dx++) {
			for (int h = 3; h <= 9; h++) {
				set(level, c.offset(dx, h, HALF_Z), h == 3 || h == 9 || Math.abs(dx) == 4 ? crying : obsidian);
			}
		}
		for (int dx : new int[]{-3, -2, 2, 3}) {
			set(level, c.offset(dx, 6, HALF_Z), Blocks.SEA_LANTERN.defaultBlockState());
		}

		// 8) Pulpitus a lore könyvvel
		BlockPos lecternPos = c.offset(0, 0, 4);
		set(level, lecternPos, Blocks.LECTERN.defaultBlockState()
				.setValue(LecternBlock.FACING, Direction.NORTH)
				.setValue(LecternBlock.HAS_BOOK, true));
		if (level.getBlockEntity(lecternPos) instanceof LecternBlockEntity lectern) {
			lectern.setBook(Books.lore());
		}

		// 9) Fehér virágok a bejárat előtt
		for (int i = 0; i < 6; i++) {
			int dx = random.nextInt(2 * HALF_X + 5) - HALF_X - 2;
			BlockPos flower = c.offset(dx, 0, -HALF_Z - 3);
			if (Math.abs(dx) > 2 && level.isEmptyBlock(flower)) {
				set(level, flower.below(), Blocks.GRASS_BLOCK.defaultBlockState());
				set(level, flower, random.nextBoolean() ? Blocks.LILY_OF_THE_VALLEY.defaultBlockState() : Blocks.WHITE_TULIP.defaultBlockState());
			}
		}
		plaza(level, c, random);
		return true;
	}

	/** Kvarc tér a templom előtt (a jellemző 16 blokkos határon belül): két angyalszobor, lámpaoszlopok. */
	private static void plaza(WorldGenLevel level, BlockPos c, RandomSource random) {
		int z0 = -HALF_Z - 4, z1 = -HALF_Z - 6;
		for (int dx = -7; dx <= 7; dx++) {
			for (int dz = z1; dz <= z0; dz++) {
				BlockPos floor = c.offset(dx, -1, dz);
				foundation(level, floor, Blocks.STONE.defaultBlockState());
				boolean edge = Math.abs(dx) == 7 || dz == z1;
				set(level, floor, edge ? Blocks.POLISHED_DIORITE.defaultBlockState() : Math.abs(dx) <= 1 ? Blocks.SMOOTH_QUARTZ.defaultBlockState()
						: hu.kriwdi.herobrine.world.Build.mix(random, Blocks.CALCITE.defaultBlockState(), 3, Blocks.QUARTZ_BRICKS.defaultBlockState(), 1));
				clear(level, floor.above(), floor.above(5));
			}
		}
		// Két angyalszobor a templom felé fordulva, végrúd-szárnyakkal
		for (int side = -1; side <= 1; side += 2) {
			BlockPos statue = c.offset(side * 4, 0, z0 - 1);
			set(level, statue, Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
			set(level, statue.above(), Blocks.QUARTZ_PILLAR.defaultBlockState());
			set(level, statue.above(2), Blocks.QUARTZ_PILLAR.defaultBlockState());
			set(level, statue.above(3), Blocks.SMOOTH_QUARTZ.defaultBlockState());
			set(level, statue.above(2).east(), Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.EAST));
			set(level, statue.above(2).west(), Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.WEST));
			set(level, statue.above(3).east(), Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.UP));
			set(level, statue.above(3).west(), Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.UP));
			set(level, statue.above(4), Blocks.QUARTZ_SLAB.defaultBlockState());
			// Lámpaoszlop a tér sarkán
			BlockPos post = c.offset(side * 7, 0, z0 - 1);
			set(level, post, Blocks.DIORITE_WALL.defaultBlockState());
			set(level, post.above(), Blocks.DIORITE_WALL.defaultBlockState());
			set(level, post.above(2), hu.kriwdi.herobrine.world.Build.lantern(false, false));
		}
	}

	private static BlockState candle(RandomSource random) {
		return hu.kriwdi.herobrine.world.Build.candles("black", 1 + random.nextInt(4), true);
	}
}
