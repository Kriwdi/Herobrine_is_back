package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.compat.Compat;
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
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Fekete obeliszk: lépcsőzetes feketekő téren álló obszidián tű, rúnákkal (vésett és aranyozott kövek),
 * lefelé csorgó "könnyekkel" (síró obszidián) és arany koronával. Négy kisebb obeliszk-őr lélektűzzel
 * veszi körül. A tér alatt rejtett kincseskamra – a bejárata egy elmozdítható kő mögött.
 * (A csúcs: obszidián, rajta aranyblokk, rajta redstone fáklya – ebből ismeri fel a megszentségtelenítést.)
 */
public class ObeliskFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, base, 6, 3)) {
			return false;
		}
		BlockState obsidian = s(Blocks.OBSIDIAN);
		BlockState crying = s(Blocks.CRYING_OBSIDIAN);

		// 1) Lépcsőzetes tér: 13x13 alsó szint, 9x9 felső szint
		for (int dx = -6; dx <= 6; dx++) {
			for (int dz = -6; dz <= 6; dz++) {
				BlockPos pos = base.offset(dx, -1, dz);
				Build.foundation(level, pos, s(Blocks.BLACKSTONE));
				int ring = Math.max(Math.abs(dx), Math.abs(dz));
				set(level, pos, ring == 6 ? s(Blocks.POLISHED_BLACKSTONE) : (dx + dz) % 2 == 0
						? s(Blocks.POLISHED_BLACKSTONE_BRICKS) : s(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS));
				clear(level, pos.above(), pos.above(6));
				if (ring == 4) {
					boolean corner = Math.abs(dx) == 4 && Math.abs(dz) == 4;
					Direction out = Math.abs(dx) == 4 && !corner ? (dx > 0 ? Direction.EAST : Direction.WEST)
							: (dz > 0 ? Direction.SOUTH : Direction.NORTH);
					set(level, pos.above(), corner ? s(Blocks.POLISHED_BLACKSTONE) : Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, out.getOpposite(), false));
				} else if (ring < 4) {
					set(level, pos.above(), (dx == 0 || dz == 0) && ring >= 2 ? s(Blocks.GILDED_BLACKSTONE) : s(Blocks.POLISHED_BLACKSTONE));
				}
			}
		}
		BlockPos top = base.above(); // a felső szint járófelülete fölött

		// 2) A tű: 3x3 alap vésett rúnákkal, felfelé vékonyodik, síró obszidián "könnyek"
		int height = 16 + random.nextInt(7);
		int thick = (int) (height * 0.6);
		for (int h = 0; h < height; h++) {
			int r = h < thick ? 1 : 0;
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					BlockState state = obsidian;
					boolean face = r == 1 && (dx == 0 || dz == 0) && !(dx == 0 && dz == 0);
					if (face && h % 4 == 1) state = s(Blocks.CHISELED_POLISHED_BLACKSTONE); // rúnák
					if (face && h % 4 == 2 && random.nextFloat() < 0.4F) state = s(Blocks.GILDED_BLACKSTONE);
					if (face && h > thick - 5 && random.nextFloat() < 0.35F) state = crying; // könnyek
					set(level, top.offset(dx, h, dz), state);
				}
			}
			if (h == thick) {
				// "gallér" a vékonyodásnál
				for (Direction dir : Direction.Plane.HORIZONTAL) {
					set(level, top.above(h).relative(dir), Build.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, dir.getOpposite(), false));
				}
			}
		}
		// Korona: obszidián -> arany -> redstone fáklya (a megszentségtelenítés-érzékelés ezt keresi)
		set(level, top.above(height - 1), obsidian);
		set(level, top.above(height), s(Blocks.GOLD_BLOCK));
		redstoneTorch(level, top.above(height + 1));

		// 3) Négy kisebb obeliszk-őr a sarkokban: lábazat, fejezet, lélektűz-tál, fali fáklya a tér felé
		Frame f = new Frame(level, base, Direction.SOUTH, random);
		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				int gx = sx * 5, gz = sz * 5;
				int gh = 5 + random.nextInt(2);
				f.column(gx, 0, gz, gh, s(Blocks.CHISELED_POLISHED_BLACKSTONE), () -> random.nextFloat() < 0.2F ? crying : obsidian, Blocks.POLISHED_BLACKSTONE_STAIRS);
				f.set(gx, gh, gz, s(Blocks.SOUL_SOIL));
				f.set(gx, gh + 1, gz, s(Blocks.SOUL_FIRE));
				Direction toCenter = sx > 0 ? Direction.WEST : Direction.EAST;
				set(level, f.at(gx, gh - 3, gz).relative(toCenter), Build.facing(Blocks.SOUL_WALL_TORCH, toCenter));
			}
		}

		// A tű lábazata: lépcsőzetes talapzat, négy támpillér a tű oldalain, a pillérek tetején koponya
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				if (Math.max(Math.abs(dx), Math.abs(dz)) != 2) continue;
				boolean axisFace = dx == 0 || dz == 0;
				if (axisFace) {
					f.fill(dx, 1, dz, dx, 3, dz, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
					f.set(dx, 1, dz, s(Blocks.CHISELED_POLISHED_BLACKSTONE));
					L in = dx > 0 ? L.LEFT : dx < 0 ? L.RIGHT : dz > 0 ? L.BACK : L.FRONT;
					f.set(dx, 4, dz, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, in, false));
					int ox = Integer.signum(dx), oz = Integer.signum(dz);
					f.set(dx + ox, 1, dz + oz, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, in, false));
				} else if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
					f.set(dx, 1, dz, s(Blocks.POLISHED_BLACKSTONE_BRICKS));
					f.set(dx, 2, dz, Build.slab(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB, false));
				} else {
					L in = Math.abs(dx) == 2 ? (dx > 0 ? L.LEFT : L.RIGHT) : (dz > 0 ? L.BACK : L.FRONT);
					f.set(dx, 1, dz, f.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, in, false));
				}
			}
		}
		// Csúcsgúla-gallér a vékonyodás alatt: fordított lépcsők minden oldalon
		for (int dx = -1; dx <= 1; dx++) {
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				if (dx == 0 && Compat.CHAIN != null) continue;
				BlockPos p0 = top.above(thick - 1).relative(dir, 2).relative(dir.getClockWise(), dx);
				if (level.isEmptyBlock(p0)) set(level, p0, Build.stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, dir.getOpposite(), true));
			}
		}

		// 4) Gyertyák és koponyák a felső szint peremén
		for (int i = 0; i < 6; i++) {
			int dx = random.nextInt(7) - 3, dz = random.nextInt(7) - 3;
			if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) continue;
			BlockPos pos = top.offset(dx, 0, dz);
			if (level.isEmptyBlock(pos)) {
				set(level, pos, random.nextFloat() < 0.7F ? Build.candles("black", 1 + random.nextInt(4), true) : Build.skull(true, random.nextInt(16)));
			}
		}

		// 5) Rejtett kincseskamra a tér alatt; a bejárat egy ládaszerű kő mögött, létrával
		BlockPos vault = base.offset(0, -6, 0);
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = -1; dy <= 3; dy++) {
					BlockPos pos = vault.offset(dx, dy, dz);
					boolean shell = Math.abs(dx) == 3 || Math.abs(dz) == 3 || dy == -1 || dy == 3;
					set(level, pos, shell ? Build.blackstoneBricks(random) : s(Blocks.AIR));
				}
			}
		}
		set(level, vault.offset(0, 0, 0), s(Blocks.GOLD_BLOCK));
		set(level, vault.offset(0, 1, 0), Build.candles("black", 4, true));
		chest(level, vault.offset(0, 0, -2), Direction.SOUTH, loot("obelisk"), random, 0.8F);
		if (random.nextBoolean()) chest(level, vault.offset(-2, 0, 0), Direction.EAST, loot("obelisk"), random, 0.3F);
		set(level, vault.offset(2, 0, -2), Build.skull(true, 6));
		set(level, vault.offset(-2, 0, 2), s(Blocks.BONE_BLOCK));
		Build.webs(level, vault.offset(-2, 2, -2), vault.offset(2, 2, 2), random, 0.25F);
		Build.hangingLantern(level, vault.offset(0, 2, 1), 0, true);
		// Lejárat: létra a kamrától a tér széléig, felül egy (bányászható) repedt kő takarja
		BlockPos shaft = base.offset(5, -1, 0);
		for (int y = vault.getY(); y < base.getY() - 1; y++) {
			set(level, new BlockPos(shaft.getX(), y, shaft.getZ()), Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
			set(level, new BlockPos(shaft.getX() + 1, y, shaft.getZ()), Build.blackstoneBricks(random));
		}
		for (int x = 3; x <= 5; x++) set(level, vault.offset(x, 0, 0), s(Blocks.AIR));
		for (int x = 3; x <= 5; x++) set(level, vault.offset(x, 1, 0), s(Blocks.AIR));
		set(level, shaft, s(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS));

		// 6) Őrök és felirat
		spawn(level, ModEntities.KNIGHT, top.offset(2, 0, -3), random);
		spawn(level, ModEntities.CULTIST, top.offset(-3, 0, 2), random);
		if (random.nextFloat() < 0.4F) spawn(level, ModEntities.CULTIST, top.offset(3, 0, 3), random);
		sign(level, base.offset(0, 0, 6), 0, "sign.herobrine.obelisk.1", "sign.herobrine.obelisk.2");
		if (Compat.CHAIN != null) {
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				set(level, top.above(thick - 1).relative(dir, 2), Compat.CHAIN);
				set(level, top.above(thick - 2).relative(dir, 2), Build.lantern(true, true));
			}
		}
		return true;
	}
}
