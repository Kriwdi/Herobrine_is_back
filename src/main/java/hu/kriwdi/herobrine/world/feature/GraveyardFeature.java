package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.Shapes.Frame;
import hu.kriwdi.herobrine.world.Shapes.L;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Temető: kovácsoltvas kerítéssel körbevett, kerek sírkert kapuval, ötféle síremlékkel (sírkő, fakereszt,
 * oszlopos sír, nyitott sír, kőkoporsó), kopasz fákkal és rajtuk lógó lámpásokkal.
 * Középen lépcsős tetejű mauzóleum; a belőle induló lépcső egy oszlopos csontkamrába vezet:
 * falfülkékben koponyák, kőkoporsók, árnyék-spawner az oltáron, két láda és egy erős őrző.
 */
public class GraveyardFeature extends HeroFeature {
	private static final int R = 12;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos center = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, center, R, 4)) {
			return false;
		}
		ground(level, center, random);
		fence(level, center, random);
		paths(level, center, random);
		int index = 0;
		for (int gx = -9; gx <= 9; gx += 3) {
			for (int gz = -9; gz <= 9; gz += 4) {
				if (Math.abs(gx) <= 4 && Math.abs(gz) <= 5) continue; // mauzóleum
				if (Math.abs(gx) <= 1) continue; // főút
				if (!Build.inCircle(gx, gz + 1, 10)) continue;
				if (random.nextFloat() < 0.15F) continue;
				grave(level, center.offset(gx, 0, gz), random, index++);
			}
		}
		for (int i = 0; i < 2; i++) {
			int side = i == 0 ? -1 : 1;
			deadTree(level, center.offset(side * (6 + random.nextInt(3)), 0, -10 + random.nextInt(3) + i * 14), random);
		}
		mausoleum(level, center, random);
		ossuary(level, center.offset(0, -8, -11), random);
		for (int i = 0; i < 2 + random.nextInt(2); i++) {
			BlockPos pos = center.offset(random.nextInt(15) - 7, 1, random.nextInt(9) + 3);
			if (level.isEmptyBlock(pos)) spawn(level, ModEntities.LOST_SOUL, pos, random);
		}
		return true;
	}

	// ---------------- Felszín ----------------

	private void ground(WorldGenLevel level, BlockPos center, RandomSource random) {
		for (int dx = -R - 1; dx <= R + 1; dx++) {
			for (int dz = -R - 1; dz <= R + 1; dz++) {
				if (!Build.inCircle(dx, dz, R + 1)) continue;
				BlockPos ground = center.offset(dx, -1, dz);
				foundation(level, ground, s(Blocks.DIRT));
				set(level, ground, Build.mix(random, s(Blocks.PODZOL), 4, s(Blocks.COARSE_DIRT), 4, s(Blocks.GRASS_BLOCK), 3,
						s(Blocks.ROOTED_DIRT), 1, s(Blocks.SOUL_SOIL), 0.6F));
				clear(level, ground.above(), ground.above(9));
				if (Build.inCircle(dx, dz, R - 1) && random.nextFloat() < 0.05F) {
					set(level, ground.above(), random.nextBoolean() ? s(Blocks.DEAD_BUSH) : s(Blocks.FERN));
				}
			}
		}
	}

	private void fence(WorldGenLevel level, BlockPos center, RandomSource random) {
		for (int dx = -R; dx <= R; dx++) {
			for (int dz = -R; dz <= R; dz++) {
				if (!Build.inCircle(dx, dz, R) || Build.inCircle(dx, dz, R - 1)) continue;
				if (dz > 0 && Math.abs(dx) <= 1) continue; // kapu
				BlockPos pos = center.offset(dx, 0, dz);
				boolean post = Math.floorMod(dx * 3 + dz * 5, 7) == 0;
				if (post) {
					set(level, pos, Build.stoneBricks(random));
					set(level, pos.above(), s(Blocks.STONE_BRICK_WALL));
					set(level, pos.above(2), random.nextFloat() < 0.5F ? Build.lantern(true, false) : Build.skull(false, random.nextInt(16)));
				} else if (random.nextFloat() < 0.88F) {
					set(level, pos, s(Blocks.IRON_BARS));
					if (random.nextFloat() < 0.7F) set(level, pos.above(), s(Blocks.IRON_BARS));
				}
			}
		}
		// Kapu: két oszlop koponyákkal, fölötte kőív lógó lámpással
		BlockPos gate = center.offset(0, 0, R);
		for (int side = -2; side <= 2; side += 4) {
			BlockPos pillar = gate.offset(side, 0, 0);
			set(level, pillar.below(), s(Blocks.STONE_BRICKS));
			set(level, pillar, s(Blocks.CHISELED_STONE_BRICKS));
			set(level, pillar.above(), Build.stoneBricks(random));
			set(level, pillar.above(2), Build.stoneBricks(random));
			set(level, pillar.above(3), s(Blocks.CHISELED_STONE_BRICKS));
			set(level, pillar.above(4), Build.skull(true, 0));
		}
		for (int dx = -1; dx <= 1; dx++) {
			set(level, gate.offset(dx, 3, 0), dx == 0 ? s(Blocks.CHISELED_STONE_BRICKS)
					: Build.stair(Blocks.STONE_BRICK_STAIRS, dx < 0 ? Direction.EAST : Direction.WEST, true));
		}
		set(level, gate.above(2), Build.lantern(true, true));
		sign(level, gate.offset(3, 0, 1), 0, "sign.herobrine.graveyard.1", "sign.herobrine.graveyard.2");
	}

	private void paths(WorldGenLevel level, BlockPos center, RandomSource random) {
		for (int dz = 4; dz <= R; dz++) {
			for (int dx = -1; dx <= 1; dx++) {
				if (dx != 0 && random.nextFloat() < 0.5F) continue;
				set(level, center.offset(dx, -1, dz), Build.mix(random, s(Blocks.GRAVEL), 4, s(Blocks.COARSE_DIRT), 2, s(Blocks.COBBLESTONE), 1,
						s(Blocks.MOSSY_COBBLESTONE), 1));
			}
		}
		// Keresztút a sírsorok között
		for (int dx = -9; dx <= 9; dx++) {
			if (Math.abs(dx) <= 4) continue;
			if (random.nextFloat() < 0.75F) set(level, center.offset(dx, -1, 0), Build.mix(random, s(Blocks.GRAVEL), 3, s(Blocks.COARSE_DIRT), 2));
		}
	}

	// ---------------- Sírok ----------------

	private void grave(WorldGenLevel level, BlockPos base, RandomSource random, int index) {
		BlockPos head = base.north();
		int type = random.nextInt(10);
		if (type < 3) {
			// Sírkő, gyertyával
			mound(level, base, random);
			set(level, head, Build.mix(random, s(Blocks.STONE_BRICK_WALL), 2, s(Blocks.MOSSY_STONE_BRICK_WALL), 2, s(Blocks.COBBLESTONE_WALL), 1));
			if (random.nextFloat() < 0.4F) set(level, head.above(), Build.candles("", 1 + random.nextInt(3), false));
			epitaph(level, base, random);
		} else if (type < 5) {
			// Fakereszt
			mound(level, base, random);
			for (int h = 0; h < 3; h++) set(level, head.above(h), Build.axis(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Y));
			set(level, head.above().east(), Build.axis(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
			set(level, head.above().west(), Build.axis(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
			if (random.nextFloat() < 0.3F) set(level, head.above(3), s(Blocks.COBWEB));
		} else if (type < 7) {
			// Oszlopos sír
			mound(level, base, random);
			set(level, head, s(Blocks.POLISHED_ANDESITE));
			set(level, head.above(), random.nextBoolean() ? s(Blocks.CHISELED_STONE_BRICKS) : s(Blocks.MOSSY_STONE_BRICKS));
			set(level, head.above(2), random.nextFloat() < 0.5F ? s(Blocks.STONE_BRICK_WALL) : Build.skull(false, 0));
			set(level, head.east(), Build.stair(Blocks.ANDESITE_STAIRS, Direction.WEST, false));
			set(level, head.west(), Build.stair(Blocks.ANDESITE_STAIRS, Direction.EAST, false));
			epitaph(level, base, random);
		} else if (type < 9) {
			// Nyitott sír: kiásva, a föld halomban mellette, lent egy koponya
			set(level, head, Build.mix(random, s(Blocks.CRACKED_STONE_BRICKS), 2, s(Blocks.MOSSY_STONE_BRICKS), 1));
			set(level, base, s(Blocks.AIR));
			set(level, base.south(), s(Blocks.AIR));
			set(level, base.below(), s(Blocks.AIR));
			set(level, base.south().below(), s(Blocks.AIR));
			set(level, base.below(2), s(Blocks.SOUL_SOIL));
			set(level, base.south().below(2), s(Blocks.SOUL_SOIL));
			set(level, base.below(), Build.skull(false, random.nextInt(16)));
			if (random.nextBoolean()) set(level, base.south().below(), s(Blocks.COBWEB));
			BlockPos heap = base.east();
			if (level.isEmptyBlock(heap)) {
				set(level, heap, s(Blocks.COARSE_DIRT));
				set(level, heap.south(), Build.slab(Blocks.MUD_BRICK_SLAB, false));
			}
		} else {
			// Kőkoporsó
			set(level, head, Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH, false));
			set(level, base, Build.slab(Blocks.SMOOTH_STONE_SLAB, true));
			set(level, base.south(), Build.stair(Blocks.STONE_BRICK_STAIRS, Direction.NORTH, false));
			if (random.nextFloat() < 0.5F) set(level, base.above(), Build.candles("black", 1 + random.nextInt(2), false));
		}
	}

	private void mound(WorldGenLevel level, BlockPos base, RandomSource random) {
		set(level, base.below(), s(Blocks.SOUL_SOIL));
		set(level, base.south().below(), s(Blocks.COARSE_DIRT));
		if (random.nextFloat() < 0.15F) {
			set(level, base, s(Blocks.WITHER_ROSE));
		} else if (random.nextFloat() < 0.2F) {
			set(level, base.south(), s(Blocks.DEAD_BUSH));
		}
	}

	private void epitaph(WorldGenLevel level, BlockPos base, RandomSource random) {
		if (random.nextFloat() < 0.6F && level.isEmptyBlock(base)) {
			wallSign(level, base, Direction.SOUTH, "epitaph.herobrine." + random.nextInt(12));
		}
	}

	private void deadTree(WorldGenLevel level, BlockPos pos, RandomSource random) {
		BlockPos base = new BlockPos(pos.getX(), surface(level, pos.getX(), pos.getZ()), pos.getZ());
		if (!level.isEmptyBlock(base)) return;
		int height = 5 + random.nextInt(3);
		for (int h = 0; h < height; h++) set(level, base.above(h), Build.axis(Blocks.DARK_OAK_LOG, Direction.Axis.Y));
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (random.nextFloat() < 0.35F) continue;
			int start = height - 2 - random.nextInt(2);
			int length = 1 + random.nextInt(3);
			BlockPos branch = base.above(start);
			for (int i = 1; i <= length; i++) {
				branch = branch.relative(dir);
				if (i == length && random.nextBoolean()) branch = branch.above();
				set(level, branch, Build.axis(Blocks.DARK_OAK_LOG, dir.getAxis()));
			}
			if (length >= 2 && random.nextFloat() < 0.6F) {
				Build.hangingLantern(level, branch.below(2), 1, true);
			}
		}
		set(level, base.above(height), s(Blocks.DARK_OAK_FENCE));
	}

	// ---------------- Mauzóleum ----------------

	private void mausoleum(WorldGenLevel level, BlockPos c, RandomSource random) {
		// Talapzat
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				boolean rim = Math.abs(dx) == 4 || Math.abs(dz) == 4;
				BlockPos pos = c.offset(dx, -1, dz);
				foundation(level, pos, s(Blocks.STONE_BRICKS));
				set(level, pos, rim ? Build.mix(random, s(Blocks.POLISHED_ANDESITE), 3, s(Blocks.ANDESITE), 1) : s(Blocks.POLISHED_DEEPSLATE));
			}
		}
		// Falak, oszlopokkal a sarkokban
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				boolean wallX = Math.abs(dx) == 3, wallZ = Math.abs(dz) == 3;
				for (int h = 0; h < 4; h++) {
					BlockPos pos = c.offset(dx, h, dz);
					if (wallX && wallZ) {
						set(level, pos, h == 3 ? s(Blocks.CHISELED_DEEPSLATE) : Build.axis(Blocks.BASALT, Direction.Axis.Y));
					} else if (wallX || wallZ) {
						boolean window = h == 2 && (dx == 0 || dz == 0) && dz != 3;
						set(level, pos, window ? s(Blocks.IRON_BARS) : h == 3 ? s(Blocks.POLISHED_DEEPSLATE) : Build.deepslateBricks(random));
					} else {
						set(level, pos, s(Blocks.AIR));
					}
				}
			}
		}
		// Nyeregtető kiugró eresszel, oromfalakkal; a homlokzaton csúcsíves bejárat, fölötte kerek ablak
		Frame f = new Frame(level, c, Direction.SOUTH, random);
		f.gableRoof(-3, 3, -3, 3, 4, true, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Build.deepslateBricks(random), 1);
		f.set(0, 8, 3, s(Blocks.CHISELED_DEEPSLATE));
		f.set(0, 9, 3, Build.skull(true, 0));
		f.set(0, 8, -3, s(Blocks.CHISELED_DEEPSLATE));
		f.set(0, 5, 3, s(Blocks.IRON_BARS));
		f.set(-1, 5, 3, f.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, L.RIGHT, true));
		f.set(1, 5, 3, f.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, L.LEFT, true));
		f.set(0, 5, -3, s(Blocks.IRON_BARS));
		f.arch(-1, 1, 0, 3, 2, Blocks.POLISHED_DEEPSLATE_STAIRS, s(Blocks.CHISELED_DEEPSLATE), true);
		// Portikusz: két oszlop lábazattal és fejezettel az eresz alatt, lógó lélek-lámpásokkal
		for (int side = -1; side <= 1; side += 2) {
			f.column(side * 2, 0, 4, 6, s(Blocks.CHISELED_DEEPSLATE), () -> Build.axis(Blocks.POLISHED_BASALT, Direction.Axis.Y), Blocks.DEEPSLATE_BRICK_STAIRS);
			Build.hangingLantern(level, f.at(side * 3, 3, 4), 1, true);
		}
		// Oldalfalakon pilaszterek (a sarkok bazaltoszlopai mellett)
		for (int side = -1; side <= 1; side += 2) {
			for (int z = -1; z <= 1; z += 2) {
				f.set(side * 4, 0, z * 2, s(Blocks.POLISHED_DEEPSLATE));
				f.set(side * 4, 1, z * 2, s(Blocks.POLISHED_DEEPSLATE_WALL));
				f.set(side * 4, 2, z * 2, f.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, side > 0 ? L.LEFT : L.RIGHT, false));
			}
		}
		// Belül: kőkoporsók, gyertyák, fekete zászló
		for (int side = -1; side <= 1; side += 2) {
			set(level, c.offset(side * 2, 0, 1), Build.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.SOUTH, false));
			set(level, c.offset(side * 2, 0, 0), s(Blocks.POLISHED_DEEPSLATE));
			set(level, c.offset(side * 2, 0, -1), s(Blocks.POLISHED_DEEPSLATE));
			set(level, c.offset(side * 2, 1, -1), Build.candles("black", 2 + random.nextInt(2), true));
		}
		set(level, c.offset(0, 2, -2), Build.wallBanner("black", Direction.SOUTH));
		// Lépcső le a csontkamrába (északra halad, 8 fok)
		for (int i = 1; i <= 8; i++) {
			BlockPos step = c.offset(0, -i, 1 - i);
			clear(level, step.above(), step.above(3));
			set(level, step, Build.stair(Blocks.DEEPSLATE_BRICK_STAIRS, Direction.SOUTH, false));
			set(level, step.east(), Build.deepslateBricks(random));
			set(level, step.west(), Build.deepslateBricks(random));
			for (int h = 1; h <= 3; h++) {
				if (step.getY() + h >= c.getY() - 1) break;
				set(level, step.offset(1, h, 0), Build.deepslateBricks(random));
				set(level, step.offset(-1, h, 0), Build.deepslateBricks(random));
			}
			if (step.getY() + 4 < c.getY() - 1) set(level, step.above(4), Build.deepslateBricks(random));
			if (i % 3 == 0) set(level, step.offset(1, 2, 0), Build.lantern(true, false));
		}
		// Korlát a lépcsőnyílás mellett
		for (int dz = -2; dz <= 0; dz++) {
			set(level, c.offset(1, 0, dz), s(Blocks.POLISHED_BLACKSTONE_WALL));
			set(level, c.offset(-1, 0, dz), s(Blocks.POLISHED_BLACKSTONE_WALL));
		}
	}

	// ---------------- Csontkamra ----------------

	/** A kamra középpontja (padlószint). */
	private void ossuary(WorldGenLevel level, BlockPos room, RandomSource random) {
		int hx = 5, hz = 4;
		for (int dx = -hx; dx <= hx; dx++) {
			for (int dz = -hz; dz <= hz; dz++) {
				for (int dy = -1; dy <= 5; dy++) {
					BlockPos pos = room.offset(dx, dy, dz);
					boolean shell = Math.abs(dx) == hx || Math.abs(dz) == hz || dy == -1 || dy == 5;
					if (dy == -1) {
						set(level, pos, Build.mix(random, s(Blocks.DEEPSLATE_TILES), 4, s(Blocks.CRACKED_DEEPSLATE_TILES), 2,
								s(Blocks.POLISHED_BASALT), 1, s(Blocks.BONE_BLOCK), 0.3F));
					} else if (shell) {
						set(level, pos, Build.mix(random, s(Blocks.DEEPSLATE_BRICKS), 5, s(Blocks.CRACKED_DEEPSLATE_BRICKS), 2,
								s(Blocks.BONE_BLOCK), 0.5F));
					} else {
						set(level, pos, s(Blocks.AIR));
					}
				}
			}
		}
		// Bejárat a déli falon (a lépcső felől)
		clear(level, room.offset(0, 0, hz), room.offset(0, 2, hz));
		// Párkány a mennyezet alatt
		for (int dx = -hx + 1; dx <= hx - 1; dx++) {
			for (int dz = -hz + 1; dz <= hz - 1; dz++) {
				boolean edge = Math.abs(dx) == hx - 1 || Math.abs(dz) == hz - 1;
				if (!edge) continue;
				Direction out = Math.abs(dx) == hx - 1 ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
				if (dz == hz - 1 && dx == 0) continue;
				set(level, room.offset(dx, 4, dz), Build.stair(Blocks.DEEPSLATE_BRICK_STAIRS, out, true));
			}
		}
		// Oszlopok
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				BlockPos pillar = room.offset(sx * 3, 0, sz * 2);
				set(level, pillar, s(Blocks.CHISELED_DEEPSLATE));
				for (int h = 1; h <= 3; h++) set(level, pillar.above(h), Build.axis(Blocks.POLISHED_BASALT, Direction.Axis.Y));
				set(level, pillar.above(4), s(Blocks.CHISELED_DEEPSLATE));
			}
		}
		// Falfülkék koponyákkal (csontkamra)
		for (int dz = -hz + 1; dz <= hz - 1; dz += 2) {
			for (int side = -1; side <= 1; side += 2) {
				for (int h = 1; h <= 2; h++) {
					BlockPos niche = room.offset(side * hx, h, dz);
					set(level, niche, s(Blocks.AIR));
					set(level, niche.below(), s(Blocks.BONE_BLOCK));
					if (random.nextFloat() < 0.75F) {
						set(level, niche, Build.skull(random.nextFloat() < 0.12F, side < 0 ? 12 : 4));
					} else if (random.nextBoolean()) {
						set(level, niche, Build.candles("", 1 + random.nextInt(3), random.nextFloat() < 0.4F));
					}
				}
			}
		}
		// Kőkoporsók
		for (int side = -1; side <= 1; side += 2) {
			BlockPos sarcophagus = room.offset(side * 3, 0, 0);
			set(level, sarcophagus.north(), Build.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.SOUTH, false));
			set(level, sarcophagus, s(Blocks.POLISHED_DEEPSLATE));
			set(level, sarcophagus.south(), Build.stair(Blocks.POLISHED_DEEPSLATE_STAIRS, Direction.NORTH, false));
			if (random.nextBoolean()) set(level, sarcophagus.above(), Build.candles("black", 1 + random.nextInt(3), true));
		}
		// Oltár a spawnerrel, körben gyertyák
		set(level, room.north(3), s(Blocks.POLISHED_BLACKSTONE_BRICKS));
		spawner(level, room.north(3).above(), ModEntities.SHADE, random);
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockPos candle = room.north(3).relative(dir);
			if (level.isEmptyBlock(candle)) set(level, candle, Build.candles("black", 1 + random.nextInt(4), true));
		}
		chest(level, room.offset(-4, 0, -3), Direction.SOUTH, loot("crypt"), random, 1.0F);
		chest(level, room.offset(4, 0, -3), Direction.SOUTH, loot("crypt"), random, 0.4F);
		// Lógó lélek-lámpások, pókháló
		Build.hangingLantern(level, room.offset(0, 4, 2), 0, true);
		Build.hangingLantern(level, room.offset(0, 4, -1), 0, true);
		Build.webs(level, room.offset(-hx + 1, 2, -hz + 1), room.offset(hx - 1, 3, hz - 1), random, 0.04F);
		if (random.nextFloat() < 0.35F) {
			spawn(level, ModEntities.EXECUTIONER, room.offset(0, 0, 2), random);
		} else {
			spawn(level, ModEntities.KNIGHT, room.offset(0, 0, 2), random);
		}
	}
}
