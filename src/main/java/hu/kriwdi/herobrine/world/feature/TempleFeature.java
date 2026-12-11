package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.haunt.Books;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.Shapes;
import hu.kriwdi.herobrine.world.Shapes.L;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndRodBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Herobrine temploma: gótikus kápolna sötét mélypalából, fehér kvarc díszítéssel. Két tornyos homlokzat
 * gúlasisakkal, csúcsíves kapu, fölötte rózsaablak; a hajó oldalán támpillérek és magas csúcsíves ablakok,
 * meredek palatető. Bent padsorok, kvarc oszlopok, láncon lógó lélek-csillárok, emelt szentély oltárral,
 * a hátsó falon a hatalmas, fehéren izzó szempár. Az oltáron a szentség köve: a 48 blokkos körzetében
 * Herobrine nem jelenhet meg, a teremtményei nem támadnak, és a düh csillapodik. Nincs benne kincs, csak egy lore könyv.
 */
public class TempleFeature extends HeroFeature {
	// Hajó belseje: x -4..4, z -8..8. Falak: x = ±5, z = ±9. A bejárat a +z (front) oldalon.
	private static final int HX = 5;
	private static final int HZ = 9;
	private static final int WALL = 9;

	@Override
	protected boolean ignoresSpawnDistance() {
		return true;
	}

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, c, 10, 4)) {
			return false;
		}
		Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		Shapes.Frame f = new Shapes.Frame(level, c, front, random);
		BlockState plinth = s(Blocks.POLISHED_DEEPSLATE);
		BlockState quartz = s(Blocks.QUARTZ_BRICKS);
		BlockState chiseled = s(Blocks.CHISELED_QUARTZ_BLOCK);
		BlockState obsidian = s(Blocks.OBSIDIAN);
		BlockState crying = s(Blocks.CRYING_OBSIDIAN);

		// 1) Terep: talapzat és tisztítás
		for (int x = -9; x <= 9; x++)
			for (int z = -11; z <= 14; z++) {
				Build.foundation(level, f.at(x, -1, z), s(Blocks.DEEPSLATE_TILES));
				f.clear(x, 0, z, x, 26, z);
			}
		for (int x = -8; x <= 8; x++)
			for (int z = -11; z <= 11; z++) {
				boolean rim = Math.abs(x) == 8 || z == -11 || z == 11;
				f.set(x, -1, z, rim ? s(Blocks.POLISHED_DEEPSLATE) : Build.deepslateBricks(random));
			}
		// lépcső a kapu elé
		for (int x = -2; x <= 2; x++) f.set(x, 0, 11, f.stair(Blocks.DEEPSLATE_BRICK_STAIRS, L.BACK, false));
		for (int x = -2; x <= 2; x++) f.set(x, 0, 10, s(Blocks.POLISHED_DEEPSLATE));

		// 2) Hajó falai: lábazat, falmező, kvarc párkány a tető alatt
		for (int y = 0; y < WALL; y++) {
			final int yy = y;
			f.walls(-HX, y, -HZ, HX, y, HZ, () -> yy == 0 ? plinth : yy == WALL - 1 ? quartz : Build.deepslateBricks(random));
		}
		f.fill(-HX + 1, -1, -HZ + 1, HX - 1, -1, HZ - 1, () -> Build.mix(random, s(Blocks.POLISHED_DEEPSLATE), 3, s(Blocks.DEEPSLATE_TILES), 2));
		// sakktábla-padló a középső folyosón
		for (int z = -HZ + 1; z <= HZ - 1; z++) f.set(0, -1, z, (z & 1) == 0 ? s(Blocks.POLISHED_BLACKSTONE) : s(Blocks.SMOOTH_QUARTZ));

		// 3) Támpillérek és magas csúcsíves ablakok a két hosszanti falon
		for (int z : new int[]{-7, -3, 1, 5}) {
			f.buttress(-HX, 0, z, L.LEFT, 6, () -> Build.deepslateBricks(random), Blocks.DEEPSLATE_BRICK_STAIRS);
			f.buttress(HX, 0, z, L.RIGHT, 6, () -> Build.deepslateBricks(random), Blocks.DEEPSLATE_BRICK_STAIRS);
		}
		for (int z : new int[]{-5, -1, 3}) {
			for (int side = -1; side <= 1; side += 2) {
				int x = side * HX;
				for (int y = 2; y <= 5; y++) f.set(x, y, z, s(Blocks.TINTED_GLASS));
				f.set(x, 6, z, quartz);
				f.set(x, 1, z, f.stair(Blocks.QUARTZ_STAIRS, side < 0 ? L.RIGHT : L.LEFT, true));
			}
		}

		// 4) Tető: meredek palatető, oromfalakkal, a gerincen kvarc
		int ridge = f.gableRoof(-HX, HX, -HZ, HZ, WALL, true, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, s(Blocks.DEEPSLATE_TILES), 1);
		for (int z = -HZ - 1; z <= HZ + 1; z++) f.set(0, ridge, z, Shapes.slabBottom(Blocks.QUARTZ_SLAB));

		// 5) Homlokzat: csúcsíves kapu, rózsaablak, két torony gúlasisakkal
		f.arch(-1, 1, 0, HZ, 4, Blocks.QUARTZ_STAIRS, chiseled, true);
		for (int y = 0; y <= 4; y++) {
			f.set(-2, y, HZ, y == 4 ? chiseled : s(Blocks.QUARTZ_PILLAR));
			f.set(2, y, HZ, y == 4 ? chiseled : s(Blocks.QUARTZ_PILLAR));
		}
		// rózsaablak (függőleges kör a homlokzat síkjában)
		for (int x = -2; x <= 2; x++)
			for (int y = 6; y <= 10; y++) {
				double d = Math.sqrt(x * x + (y - 8) * (y - 8));
				if (d <= 1.2) f.set(x, y, HZ, x == 0 && y == 8 ? s(Blocks.SEA_LANTERN) : Build.id("white_stained_glass"));
				else if (d <= 2.4) f.set(x, y, HZ, quartz);
			}
		for (int side = -1; side <= 1; side += 2) {
			int tx = side * 6;
			for (int y = 0; y <= 14; y++)
				for (int x = tx - 1; x <= tx + 1; x++)
					for (int z = HZ - 1; z <= HZ + 1; z++) {
						boolean corner = x != tx && z != HZ;
						f.set(x, y, z, y == 0 ? plinth : y % 5 == 4 ? quartz : corner ? s(Blocks.POLISHED_DEEPSLATE) : Build.deepslateBricks(random));
					}
			f.set(tx, 7, HZ + 1, s(Blocks.IRON_BARS));
			f.set(tx, 11, HZ + 1, s(Blocks.IRON_BARS));
			f.set(tx, 12, HZ + 1, s(Blocks.IRON_BARS));
			f.set(tx + side * 1, 11, HZ, s(Blocks.IRON_BARS));
			f.hipRoof(tx - 2, tx + 2, HZ - 2, HZ + 2, 15, Blocks.DEEPSLATE_TILE_STAIRS, s(Blocks.DEEPSLATE_TILES));
			f.set(tx, 18, HZ, s(Blocks.QUARTZ_PILLAR));
			f.set(tx, 19, HZ, Blocks.END_ROD.defaultBlockState().setValue(EndRodBlock.FACING, Direction.UP));
		}

		// 6) Belső: kvarc falpillérek fejezettel, padsorok, csillárok, szőnyeg
		for (int z : new int[]{-7, -3, 1, 5}) {
			for (int side = -1; side <= 1; side += 2) {
				int x = side * (HX - 1);
				for (int y = 0; y < WALL - 1; y++) f.set(x, y, z, s(Blocks.QUARTZ_PILLAR));
				f.set(x, WALL - 2, z + 1, f.stair(Blocks.QUARTZ_STAIRS, L.BACK, true));
				f.set(x, WALL - 2, z - 1, f.stair(Blocks.QUARTZ_STAIRS, L.FRONT, true));
			}
		}
		for (int z = -2; z <= 6; z += 2) {
			for (int x : new int[]{-3, -2, 2, 3}) {
				f.set(x, 0, z, f.stair(Blocks.DARK_OAK_STAIRS, L.FRONT, false));
			}
		}
		for (int z = -4; z <= HZ - 1; z++) f.set(0, 0, z, Build.id("black_carpet"));
		for (int z : new int[]{-1, 4}) {
			BlockPos hang = f.at(0, WALL + 2, z);
			Build.hangingLantern(level, hang.below(4), 4, true);
			for (L l : L.values()) {
				int[] o = Shapes.Frame.offset(l);
				f.set(o[0] * 2, WALL - 2, z + o[1] * 2, Build.lantern(true, true));
				f.set(o[0] * 2, WALL - 1, z + o[1] * 2, hu.kriwdi.herobrine.compat.Compat.CHAIN);
			}
		}

		// 7) Szentély: emelt kvarc emelvény, oltár a szentség kövével, gyertyák
		for (int x = -3; x <= 3; x++) {
			f.set(x, 0, -5, f.stair(Blocks.QUARTZ_STAIRS, L.BACK, false));
			for (int z = -8; z <= -6; z++) {
				f.set(x, 0, z, quartz);
				f.set(x, 1, z, Math.abs(x) <= 1 && z <= -7 ? chiseled : Shapes.slabBottom(Blocks.QUARTZ_SLAB));
			}
		}
		f.set(0, 2, -7, ModBlocks.SANCTITY_STONE.defaultBlockState());
		f.set(-2, 2, -7, Build.candles("black", 1 + random.nextInt(4), true));
		f.set(2, 2, -7, Build.candles("black", 1 + random.nextInt(4), true));
		f.set(-3, 1, -8, Build.candles("white", 3, true));
		f.set(3, 1, -8, Build.candles("white", 3, true));
		// a hátsó fal: obszidián keret, fehéren izzó szemek
		for (int x = -3; x <= 3; x++)
			for (int y = 3; y <= 8; y++) {
				f.set(x, y, -HZ, y == 3 || y == 8 || Math.abs(x) == 3 ? crying : obsidian);
			}
		for (int x : new int[]{-2, -1, 1, 2}) f.set(x, 6, -HZ, s(Blocks.SEA_LANTERN));
		f.set(-2, 5, -HZ + 1, f.stair(Blocks.QUARTZ_STAIRS, L.BACK, true));
		f.set(2, 5, -HZ + 1, f.stair(Blocks.QUARTZ_STAIRS, L.BACK, true));

		// 8) Pulpitus a lore könyvvel
		BlockPos lecternPos = f.at(0, 0, -3);
		set(level, lecternPos, Blocks.LECTERN.defaultBlockState()
				.setValue(LecternBlock.FACING, front)
				.setValue(LecternBlock.HAS_BOOK, true));
		if (level.getBlockEntity(lecternPos) instanceof LecternBlockEntity lectern) {
			lectern.setBook(Books.lore());
		}

		// 9) Tér a templom előtt: kvarc út, két angyalszobor, lámpaoszlopok, fehér virágok
		for (int x = -7; x <= 7; x++)
			for (int z = 12; z <= 14; z++) {
				Build.foundation(level, f.at(x, -1, z), s(Blocks.STONE));
				f.set(x, -1, z, Math.abs(x) <= 1 ? s(Blocks.SMOOTH_QUARTZ)
						: Math.abs(x) == 7 || z == 14 ? s(Blocks.POLISHED_DIORITE) : Build.mix(random, s(Blocks.CALCITE), 3, quartz, 1));
			}
		for (int side = -1; side <= 1; side += 2) {
			int sx = side * 4;
			f.set(sx, 0, 13, chiseled);
			f.set(sx, 1, 13, s(Blocks.QUARTZ_PILLAR));
			f.set(sx, 2, 13, s(Blocks.QUARTZ_PILLAR));
			f.set(sx, 3, 13, s(Blocks.SMOOTH_QUARTZ));
			f.set(sx, 4, 13, Shapes.slabBottom(Blocks.QUARTZ_SLAB));
			f.set(sx - 1, 2, 13, Build.facing(Blocks.END_ROD, f.dir(L.LEFT)));
			f.set(sx + 1, 2, 13, Build.facing(Blocks.END_ROD, f.dir(L.RIGHT)));
			f.set(sx - 1, 3, 13, Build.facing(Blocks.END_ROD, Direction.UP));
			f.set(sx + 1, 3, 13, Build.facing(Blocks.END_ROD, Direction.UP));
			int px = side * 7;
			f.set(px, 0, 13, s(Blocks.DIORITE_WALL));
			f.set(px, 1, 13, s(Blocks.DIORITE_WALL));
			f.set(px, 2, 13, Build.lantern(false, false));
		}
		for (int i = 0; i < 8; i++) {
			int x = random.nextInt(17) - 8, z = 10 + random.nextInt(2);
			if (Math.abs(x) <= 3 || !f.air(x, 0, z)) continue;
			f.set(x, -1, z, s(Blocks.GRASS_BLOCK));
			f.set(x, 0, z, random.nextBoolean() ? s(Blocks.LILY_OF_THE_VALLEY) : s(Blocks.WHITE_TULIP));
		}
		return true;
	}
}
