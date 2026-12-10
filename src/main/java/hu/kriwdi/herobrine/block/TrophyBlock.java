package hu.kriwdi.herobrine.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Boss-trófea: talapzat a legyőzött boss jelképével. Díszítőelem, halk részecskékkel. */
public class TrophyBlock extends HorizontalDirectionalBlock {
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);
	private final net.minecraft.core.particles.SimpleParticleType particle;

	public TrophyBlock(Properties properties, net.minecraft.core.particles.SimpleParticleType particle) {
		super(properties);
		this.particle = particle;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	public static TrophyBlock herobrine(Properties p) {
		return new TrophyBlock(p, ParticleTypes.SOUL_FIRE_FLAME);
	}

	public static TrophyBlock nullBoss(Properties p) {
		return new TrophyBlock(p, ParticleTypes.REVERSE_PORTAL);
	}

	public static TrophyBlock darkness(Properties p) {
		return new TrophyBlock(p, ParticleTypes.SQUID_INK);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(4) == 0) {
			level.addParticle(particle, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.5, pos.getY() + 1.05,
					pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.5, 0, 0.01, 0);
		}
	}

	/** Boss halálakor: minden közeli résztvevő kap egyet. */
	public static void award(ServerLevel level, net.minecraft.world.phys.Vec3 at, double radius, net.minecraft.world.item.Item trophy, String bossKey) {
		for (Player player : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(at, at).inflate(radius),
				p -> !p.isSpectator())) {
			if (player instanceof net.minecraft.server.level.ServerPlayer sp) hu.kriwdi.herobrine.haunt.Chronicle.note(sp, "boss", bossKey, false);
			ItemStack stack = new ItemStack(trophy);
			if (!player.getInventory().add(stack)) hu.kriwdi.herobrine.compat.Compat.drop(player, stack);
		}
	}
}
