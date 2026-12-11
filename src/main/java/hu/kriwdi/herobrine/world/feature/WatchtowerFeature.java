package hu.kriwdi.herobrine.world.feature;

import hu.kriwdi.herobrine.world.Build;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.Shapes;
import hu.kriwdi.herobrine.world.Shapes.L;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import static hu.kriwdi.herobrine.world.Build.s;

/**
 * Figyelőtorony: kerek kőtorony kiszélesedő, lépcsős lábazattal, csúcsíves kapuval, lőrésekkel és fa
 * közbülső szintekkel (létra köti össze őket). Fent kőkonzolokon kiugró, pártázatos kilátó, közepén
 * örök tűz egy feketekő serpenyőben, mellette zászlórúd. A kilátó alatt két fehéren izzó "szem" nézi a vidéket.
 */
public class WatchtowerFeature extends HeroFeature {
	private static final int TOP = 18;

	@Override
	public boolean generate(WorldGenLevel level, BlockPos origin, RandomSource random) {
		BlockPos base = new BlockPos(origin.getX(), surface(level, origin.getX(), origin.getZ()), origin.getZ());
		if (!flatEnough(level, base, 4, 3)) {
			return false;
		}
		Direction door = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		Shapes.Frame f = new Shapes.Frame(level, base, door, random);

		// 1) Lábazat: lépcsős szoknya (r=5), kiszélesedő tömör alap (r=4), alapozás a talajig
		for (int dx = -5; dx <= 5; dx++)
			for (int dz = -5; dz <= 5; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d > 5.4) continue;
				Build.foundation(level, f.at(dx, -1, dz), Build.cobble(random));
				f.clear(dx, 0, dz, dx, TOP + 6, dz);
			}
		f.ring(0, 0, 0, 5, () -> Build.mix(random, s(Blocks.COBBLESTONE_SLAB), 3, s(Blocks.MOSSY_COBBLESTONE_SLAB), 1));
		f.ring(0, 0, 0, 4, () -> Build.cobble(random));
		f.ring(0, 1, 0, 4, () -> Build.mix(random, s(Blocks.STONE_BRICK_SLAB), 3, s(Blocks.MOSSY_STONE_BRICK_SLAB), 1));

		// 2) A torony teste (r=3), sötét kősávokkal, belül üres
		for (int y = 0; y < TOP; y++) {
			final boolean band = y % 6 == 5;
			f.ring(0, y, 0, 3, () -> band ? s(Blocks.POLISHED_ANDESITE) : Build.stoneBricks(random));
			f.disc(0, y, 0, 2.2, () -> s(Blocks.AIR));
		}
		f.disc(0, -1, 0, 2.2, () -> s(Blocks.SPRUCE_PLANKS));

		// 3) Közbülső fa szintek (létranyílással), a létra a hátsó falon fut végig
		for (int y : new int[]{6, 12}) {
			f.disc(0, y, 0, 2.2, () -> s(Blocks.SPRUCE_PLANKS));
			f.set(-2, y, 0, Shapes.slabTop(Blocks.SPRUCE_SLAB));
			f.set(2, y, 0, Shapes.slabTop(Blocks.SPRUCE_SLAB));
			Build.hangingLantern(level, f.at(1, y - 1, 1), 0, false);
		}
		for (int y = 0; y <= TOP; y++) {
			f.set(0, y, -2, f.facing(Blocks.LADDER, L.FRONT));
		}
		// gerendák a szintek alatt
		for (int y : new int[]{5, 11}) {
			f.set(-2, y, 1, f.stair(Blocks.SPRUCE_STAIRS, L.LEFT, true));
			f.set(2, y, 1, f.stair(Blocks.SPRUCE_STAIRS, L.RIGHT, true));
		}

		// 4) Kapu: csúcsíves nyílás faajtóval, fölötte zárókő és fali lámpás
		for (int y = 0; y <= 1; y++) f.set(0, y, 3, s(Blocks.AIR));
		f.set(-1, 2, 3, f.stair(Blocks.STONE_BRICK_STAIRS, L.LEFT, true));
		f.set(1, 2, 3, f.stair(Blocks.STONE_BRICK_STAIRS, L.RIGHT, true));
		f.set(0, 2, 3, s(Blocks.CHISELED_STONE_BRICKS));
		BlockState doorState = Build.facing(Blocks.SPRUCE_DOOR, door.getOpposite());
		f.set(0, 0, 3, doorState.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
		f.set(0, 1, 3, doorState.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		f.set(0, 0, 4, f.stair(Blocks.STONE_BRICK_STAIRS, L.BACK, false));
		wallTorch(level, f.at(1, 2, 4), door);
		wallTorch(level, f.at(-1, 2, 4), door);

		// 5) Lőrések (vasrács) a négy égtáj felé, szintenként elcsúsztatva
		int[][] slits = {{3, 0}, {-3, 0}, {0, -3}};
		for (int y : new int[]{3, 9, 15}) {
			for (int[] s : slits) {
				f.set(s[0], y, s[1], s(Blocks.IRON_BARS));
				f.set(s[0], y + 1, s[1], s(Blocks.IRON_BARS));
			}
		}
		f.set(0, 8, 3, s(Blocks.IRON_BARS));
		f.set(0, 9, 3, s(Blocks.IRON_BARS));
		// A két "szem": fehéren izzik a kilátó alatt, a kapu fölött
		f.set(-1, 15, 3, s(Blocks.SEA_LANTERN));
		f.set(1, 15, 3, s(Blocks.SEA_LANTERN));
		f.set(-1, 14, 3, f.stair(Blocks.STONE_BRICK_STAIRS, L.BACK, true));
		f.set(1, 14, 3, f.stair(Blocks.STONE_BRICK_STAIRS, L.BACK, true));

		// 6) Konzolok (fordított lépcsők) és kiugró kilátó r=4, pártázattal
		for (int dx = -4; dx <= 4; dx++)
			for (int dz = -4; dz <= 4; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d <= 3.5 || d > 4.5) continue;
				L out = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? L.RIGHT : L.LEFT) : (dz > 0 ? L.FRONT : L.BACK);
				f.set(dx, TOP - 1, dz, f.stair(Blocks.STONE_BRICK_STAIRS, Shapes.Frame.opposite(out), true));
			}
		f.disc(0, TOP, 0, 4, () -> Build.mix(random, s(Blocks.STONE_BRICKS), 5, s(Blocks.CRACKED_STONE_BRICKS), 1));
		f.set(0, TOP, -2, Blocks.SPRUCE_TRAPDOOR.defaultBlockState()
				.setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP)
				.setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, f.dir(L.FRONT)));
		for (int dx = -4; dx <= 4; dx++)
			for (int dz = -4; dz <= 4; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d <= 3.5 || d > 4.5) continue;
				boolean merlon = Math.floorMod(dx + dz, 2) == 0;
				f.set(dx, TOP + 1, dz, merlon ? s(Blocks.STONE_BRICK_WALL) : Shapes.slabBottom(Blocks.STONE_BRICK_SLAB));
				if (merlon && Math.abs(dx) == Math.abs(dz)) f.set(dx, TOP + 2, dz, s(Blocks.STONE_BRICK_WALL));
			}
		// sarok-őrtüzek a pártázaton
		f.set(3, TOP + 3, 3, Build.lantern(true, false));
		f.set(-3, TOP + 3, -3, Build.lantern(true, false));

		// 7) Örök tűz feketekő serpenyőben, mellette zászlórúd fekete lobogóval
		f.set(0, TOP + 1, 1, s(Blocks.POLISHED_BLACKSTONE));
		for (L l : L.values()) {
			int[] o = Shapes.Frame.offset(l);
			f.set(o[0], TOP + 1, 1 + o[1], f.stair(Blocks.POLISHED_BLACKSTONE_STAIRS, Shapes.Frame.opposite(l), false));
		}
		f.set(0, TOP + 2, 1, s(Blocks.NETHERRACK));
		fire(level, f.at(0, TOP + 3, 1));
		for (int y = 1; y <= 6; y++) f.set(-2, TOP + y, -2, s(Blocks.DARK_OAK_FENCE));
		f.set(-2, TOP + 6, -3, s(Blocks.DARK_OAK_FENCE));
		f.set(-2, TOP + 5, -3, Build.id("black_wool"));
		f.set(-2, TOP + 4, -3, Build.id("black_wool"));
		f.set(-2, TOP + 5, -4, Build.id("black_wool"));
		f.set(-2, TOP + 6, -4, Build.id("black_wool"));

		// 8) Kincs a kilátón, tábla a kapu előtt, törmelék a lábánál
		if (random.nextFloat() < 0.7F) {
			chest(level, f.at(2, TOP + 1, -1), f.dir(L.LEFT), loot("shrine"), random, 0.5F);
		}
		for (int i = 0; i < 5; i++) {
			int dx = random.nextInt(11) - 5, dz = random.nextInt(11) - 5;
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d < 4.6 || d > 6) continue;
			BlockPos ground = f.at(dx, 0, dz);
			if (level.isEmptyBlock(ground)) set(level, ground, random.nextBoolean() ? s(Blocks.MOSSY_COBBLESTONE) : s(Blocks.COBBLESTONE_WALL));
		}
		sign(level, f.at(2, 0, 6), door.get2DDataValue() * 4, "sign.herobrine.guard.1", "sign.herobrine.guard.2");
		return true;
	}
}
