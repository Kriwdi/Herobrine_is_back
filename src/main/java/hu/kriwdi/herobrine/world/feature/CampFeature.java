package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.haunt.Books;
import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Elhagyott tábor: valaki itt vert sátrat, mielőtt eltűnt. Szétszaggatott sátor hálózsákkal,
 * kialudt tábortűz farönk-ülésekkel, felborult felszerelés, egy ládányi holmi, és egy olvasóállvány
 * az előző áldozat naplójával, nyomokkal a többi helyhez. A tábortól egy vércsík vezet be a fák közé,
 * a végén egy koponyával.
 */
public class CampFeature extends HeroFeature {

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos c = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, c, 5, 2) || !level.getFluidState(c.below()).isEmpty()) {
			return false;
		}
		Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		Direction right = facing.getClockWise();
		// Kitaposott tisztás
		for (int dx = -5; dx <= 5; dx++) {
			for (int dz = -5; dz <= 5; dz++) {
				if (!Build.inCircle(dx, dz, 5)) continue;
				BlockPos ground = new BlockPos(c.getX() + dx, surface(level, c.getX() + dx, c.getZ() + dz) - 1, c.getZ() + dz);
				if (Math.abs(ground.getY() - (c.getY() - 1)) > 2 || !level.getFluidState(ground).isEmpty()) continue;
				if (random.nextFloat() < 0.7F) set(level, ground, Build.mix(random, s(Blocks.COARSE_DIRT), 3, s(Blocks.DIRT_PATH), 2, s(Blocks.PODZOL), 2));
				BlockState above = level.getBlockState(ground.above());
				if (!above.isAir() && !Build.solid(level, ground.above())) set(level, ground.above(), s(Blocks.AIR));
			}
		}
		// Sátor (A alak), szétszaggatva
		String color = random.nextBoolean() ? "white" : random.nextBoolean() ? "light_gray" : "brown";
		BlockPos tent = c.relative(facing.getOpposite(), 2);
		for (int b = -1; b <= 1; b++) {
			for (int a = -2; a <= 2; a++) {
				int h = 2 - Math.abs(a);
				BlockPos pos = tent.relative(right, a).relative(facing, b).above(h);
				if (random.nextFloat() < 0.18F) continue; // szakadás
				set(level, pos, random.nextFloat() < 0.06F ? Build.id("red_wool") : Build.id(color + "_wool"));
			}
		}
		for (int a = -1; a <= 1; a++) {
			for (int h = 0; h <= 1 - Math.abs(a); h++) {
				set(level, tent.relative(right, a).relative(facing, -2).above(h), Build.id(color + "_wool"));
			}
		}
		// Bejárat elöl (a hálózsák feje felé nyílik), behajtott ponyvaszárnyakkal
		set(level, tent.relative(facing, 1), s(Blocks.AIR));
		set(level, tent.relative(facing, 1).above(), s(Blocks.AIR));
		for (int a = -1; a <= 1; a += 2) set(level, tent.relative(right, a).relative(facing, 2), Build.id(color + "_carpet"));
		// Gerincrúd a ponyva fölött, elöl-hátul villás tartórúddal
		for (int b = -3; b <= 2; b++) set(level, tent.relative(facing, b).above(3), Build.axis(Blocks.STRIPPED_SPRUCE_LOG, facing.getAxis()));
		for (int h = 0; h <= 2; h++) {
			set(level, tent.relative(facing, 2).above(h), s(Blocks.SPRUCE_FENCE));
			set(level, tent.relative(facing, -3).above(h), s(Blocks.SPRUCE_FENCE));
		}
		set(level, tent.relative(facing, 2).above(3), Build.lantern(false, false));
		set(level, tent.relative(right, -2).relative(facing, 2), s(Blocks.DARK_OAK_FENCE)); // cövek
		set(level, tent.relative(right, 2).relative(facing, 2), s(Blocks.DARK_OAK_FENCE));
		Build.bed(level, tent.relative(facing, 0), facing.getOpposite(), color.equals("brown") ? "brown" : "gray");
		set(level, tent.relative(right, 1).relative(facing, -1), s(Blocks.BARREL));
		// Kialudt tábortűz farönk-ülésekkel
		BlockPos fire = c.relative(facing, 2);
		set(level, fire, Build.campfire(false, false));
		set(level, fire.relative(right, 2), Build.axis(Blocks.STRIPPED_SPRUCE_LOG, facing.getAxis()));
		set(level, fire.relative(right, -2), Build.axis(Blocks.STRIPPED_SPRUCE_LOG, facing.getAxis()));
		set(level, fire.relative(facing, 2), Build.axis(Blocks.STRIPPED_SPRUCE_LOG, right.getAxis()));
		set(level, fire.relative(right, 1).relative(facing, 1), s(Blocks.CAULDRON));
		// Nyárs: két villás rúd, keresztrúd, rajta lánc
		for (int a = -1; a <= 1; a += 2) {
			set(level, fire.relative(right, a), s(Blocks.SPRUCE_FENCE));
			set(level, fire.relative(right, a).above(), s(Blocks.SPRUCE_FENCE));
		}
		for (int a = -1; a <= 1; a++) set(level, fire.relative(right, a).above(2), Build.axis(Blocks.STRIPPED_SPRUCE_LOG, right.getAxis()));
		if (hu.kriwdi.herobrine.compat.Compat.CHAIN != null) set(level, fire.above(1), hu.kriwdi.herobrine.compat.Compat.CHAIN);
		// Kőkör a tűz körül
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos ring = fire.relative(d).relative(d.getClockWise());
			if (level.isEmptyBlock(ring)) set(level, ring, Build.slab(Blocks.COBBLESTONE_SLAB, false));
		}
		// Farakás a sátor mellett: fekvő rönkök két sorban, tetején egy félbevágott rönk
		BlockPos pile = tent.relative(right, -3).relative(facing, -1);
		for (int b = 0; b <= 1; b++) {
			set(level, pile.relative(facing, -b), Build.axis(Blocks.SPRUCE_LOG, right.getAxis()));
			set(level, pile.relative(facing, -b).above(), b == 0 ? Build.axis(Blocks.SPRUCE_LOG, right.getAxis()) : Build.slab(Blocks.SPRUCE_SLAB, false));
		}
		// Szárítóállvány: kerítés és csapóajtó, felhajtott tetővel
		BlockPos rack = c.relative(right, 3).relative(facing.getOpposite(), 3);
		set(level, rack, s(Blocks.SPRUCE_FENCE));
		set(level, rack.above(), s(Blocks.SPRUCE_TRAPDOOR));
		// Felszerelés: láda, munkapad, lámpás egy póznán
		chest(level, c.relative(right, -3), right, loot("camp"), random, 0.0F);
		set(level, c.relative(right, -3).relative(facing, 1), s(Blocks.CRAFTING_TABLE));
		BlockPos pole = c.relative(right, 3).relative(facing.getOpposite(), 1);
		set(level, pole, s(Blocks.SPRUCE_FENCE));
		set(level, pole.above(), s(Blocks.SPRUCE_FENCE));
		set(level, pole.above(2), Build.lantern(false, false));
		// A napló az olvasóállványon
		BlockPos lecternPos = c.relative(right, 3).relative(facing, 1);
		set(level, lecternPos, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, right.getOpposite())
				.setValue(LecternBlock.HAS_BOOK, true));
		if (level.getBlockEntity(lecternPos) instanceof LecternBlockEntity lectern) {
			lectern.setBook(Books.diary(random.nextInt(Books.DIARIES)));
		}
		// Elhagyott fegyver
		Build.armorStand(level, c.relative(facing, 4).relative(right, 2), random.nextFloat() * 360F, null, null, null, null,
				new ItemStack(random.nextBoolean() ? Items.IRON_SWORD : Items.IRON_AXE));
		// Vércsík az erdőbe, a végén koponya
		Direction away = random.nextBoolean() ? right : right.getOpposite();
		BlockPos trail = c.relative(away, 2);
		for (int i = 0; i < 11; i++) {
			trail = trail.relative(away);
			if (random.nextFloat() < 0.3F) trail = trail.relative(random.nextBoolean() ? facing : facing.getOpposite());
			BlockPos spot = new BlockPos(trail.getX(), surface(level, trail.getX(), trail.getZ()), trail.getZ());
			if (Math.abs(spot.getX() - c.getX()) > 14 || Math.abs(spot.getZ() - c.getZ()) > 14) break;
			if (!level.isEmptyBlock(spot) || !Build.solid(level, spot.below())) continue;
			if (i == 10) {
				set(level, spot, Build.skull(false, random.nextInt(16)));
			} else if (random.nextFloat() < 0.75F) {
				set(level, spot, s(Blocks.REDSTONE_WIRE));
			}
		}
		sign(level, c.relative(facing, 5), facing.get2DDataValue() * 4, "sign.herobrine.camp.1", "sign.herobrine.camp.2");
		// Néha egy régi játékos időkapszulája is itt van elásva, a tábor szélén.
		if (random.nextFloat() < 0.35F) {
			BlockPos spot = c.relative(facing.getClockWise(), 9);
			BlockPos top = new BlockPos(spot.getX(), surface(level, spot.getX(), spot.getZ()), spot.getZ());
			if (level.isEmptyBlock(top) && Build.solid(level, top.below()) && Build.solid(level, top.below(3))) timeCapsule(level, top, random);
		}
		return true;
	}
}
