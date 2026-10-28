package hu.kriwdi.herobrine.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.HauntDirector;
import hu.kriwdi.herobrine.haunt.Oddities;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.haunt.PlayerHaunt;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import hu.kriwdi.herobrine.world.HeroFeature;
import hu.kriwdi.herobrine.world.ModFeatures;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Locale;

/**
 * /herobrine level [player]
 * /herobrine level <player> set <0-100>
 * /herobrine summon <player> [stalk|attack|jumpscare]
 * /herobrine event <player> <type>
 * /herobrine minions <player> [count]
 * /herobrine build <structure>
 * /herobrine arena
 * /herobrine appease <player>
 * /herobrine calm <player>
 * /herobrine vanish
 */
public final class HerobrineCommand {

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("herobrine")
				.requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
				.then(Commands.literal("level")
						.executes(ctx -> showLevel(ctx, ctx.getSource().getPlayerOrException()))
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> showLevel(ctx, EntityArgument.getPlayer(ctx, "player")))
								.then(Commands.literal("set")
										.then(Commands.argument("value", FloatArgumentType.floatArg(0, 100))
												.executes(ctx -> setLevel(ctx, EntityArgument.getPlayer(ctx, "player"),
														FloatArgumentType.getFloat(ctx, "value")))))))
				.then(Commands.literal("summon")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> summon(ctx, EntityArgument.getPlayer(ctx, "player"), "stalk"))
								.then(Commands.argument("mode", StringArgumentType.word())
										.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(new String[]{"stalk", "attack", "jumpscare"}, builder))
										.executes(ctx -> summon(ctx, EntityArgument.getPlayer(ctx, "player"),
												StringArgumentType.getString(ctx, "mode"))))))
				.then(Commands.literal("event")
						.then(Commands.argument("player", EntityArgument.player())
								.then(Commands.argument("type", StringArgumentType.word())
										.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
												java.util.stream.Stream.concat(Arrays.stream(Oddities.Type.values()).map(Oddities.Type::id),
												java.util.stream.Stream.concat(Arrays.stream(hu.kriwdi.herobrine.haunt.Phenomena.Type.values()).map(t -> t.name().toLowerCase(Locale.ROOT)), java.util.stream.Stream.of("siege", "null", "null_omen", "null_altar", "null_boss", "blood_moon", "crows", "companion"))), builder))
										.executes(ctx -> oddity(ctx, EntityArgument.getPlayer(ctx, "player"),
												StringArgumentType.getString(ctx, "type"))))))
				.then(Commands.literal("minions")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> minions(ctx, EntityArgument.getPlayer(ctx, "player"), 3))
								.then(Commands.argument("count", IntegerArgumentType.integer(1, 10))
										.executes(ctx -> minions(ctx, EntityArgument.getPlayer(ctx, "player"),
												IntegerArgumentType.getInteger(ctx, "count"))))))
				.then(Commands.literal("build")
						.then(Commands.argument("structure", StringArgumentType.word())
								.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(ModFeatures.ALL.keySet(), builder))
								.executes(ctx -> build(ctx, StringArgumentType.getString(ctx, "structure")))))
				.then(Commands.literal("arena")
						.executes(HerobrineCommand::arena))
				.then(Commands.literal("boss")
						.executes(HerobrineCommand::boss))
				.then(Commands.literal("vanish")
						.executes(HerobrineCommand::vanish))
				.then(Commands.literal("appease")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> {
									hu.kriwdi.herobrine.haunt.Appeasement.appease(EntityArgument.getPlayer(ctx, "player"));
									return 1;
								})))
				.then(Commands.literal("calm")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> calm(ctx, EntityArgument.getPlayer(ctx, "player"))))));
	}

	private static int showLevel(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
		PlayerHaunt haunt = HauntData.get(ctx.getSource().getServer()).player(player.getUUID());
		Phase phase = haunt.phase();
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.level",
				player.getDisplayName(), String.format(Locale.ROOT, "%.1f", haunt.level()),
				Component.translatable(phase.translationKey()),
				Component.translatable(haunt.angry ? "commands.herobrine_visszateres.angry" : "commands.herobrine_visszateres.calm")), false);
		return (int) haunt.level();
	}

	private static int setLevel(CommandContext<CommandSourceStack> ctx, ServerPlayer player, float value) {
		HauntData data = HauntData.get(ctx.getSource().getServer());
		data.player(player.getUUID()).setLevel(value);
		data.setDirty();
		return showLevel(ctx, player);
	}

	private static int calm(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
		HauntData data = HauntData.get(ctx.getSource().getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		haunt.setLevel(0);
		haunt.angry = false;
		data.setDirty();
		return showLevel(ctx, player);
	}

	private static int summon(CommandContext<CommandSourceStack> ctx, ServerPlayer player, String modeName) throws CommandSyntaxException {
		ServerLevel level = player.level();
		PlayerHaunt haunt = HauntData.get(ctx.getSource().getServer()).player(player.getUUID());
		Phase phase = haunt.phase() == Phase.NONE ? Phase.WATCHING : haunt.phase();
		HerobrineEntity.Mode mode = switch (modeName) {
			case "attack" -> HerobrineEntity.Mode.ATTACK;
			case "jumpscare" -> HerobrineEntity.Mode.JUMPSCARE;
			default -> HerobrineEntity.Mode.STALK;
		};
		BlockPos pos = switch (mode) {
			case JUMPSCARE -> WorldUtil.inFront(level, player, 2.0);
			case ATTACK -> WorldUtil.findStandPos(level, player, 8, 14, false, false);
			default -> WorldUtil.findStandPos(level, player, 14, 26, true, false);
		};
		int life = mode == HerobrineEntity.Mode.JUMPSCARE ? 40 : 20 * 60;
		if (pos == null || !HauntDirector.spawnAt(level, player, pos, mode, phase, life)) {
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.no_place"));
			return 0;
		}
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.summoned", player.getDisplayName()), true);
		return 1;
	}

	private static int oddity(CommandContext<CommandSourceStack> ctx, ServerPlayer player, String typeName) {
		if (typeName.equalsIgnoreCase("blood_moon") || typeName.equalsIgnoreCase("crows") || typeName.equalsIgnoreCase("companion")) {
			net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
			if (typeName.equalsIgnoreCase("blood_moon")) hu.kriwdi.herobrine.haunt.BloodMoon.force(level.getServer().overworld());
			else if (typeName.equalsIgnoreCase("crows")) hu.kriwdi.herobrine.entity.ShadowCrowEntity.omen(player, 5);
			else hu.kriwdi.herobrine.entity.SoulCompanionEntity.summon(level, player.blockPosition());
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.oddity_ok", typeName), false);
			return 1;
		}
		if (typeName.equalsIgnoreCase("null_altar") || typeName.equalsIgnoreCase("null_boss")) {
			net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
			hu.kriwdi.herobrine.haunt.HauntData data = hu.kriwdi.herobrine.haunt.HauntData.get(level.getServer());
			data.nullAwakened = true;
			data.setDirty();
			net.minecraft.core.BlockPos at = player.blockPosition().relative(player.getDirection(), 4).below();
			if (typeName.equalsIgnoreCase("null_altar")) hu.kriwdi.herobrine.haunt.NullAltar.build(level, at);
			else hu.kriwdi.herobrine.haunt.NullFight.start(level, player.blockPosition().below());
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.oddity_ok", typeName), false);
			return 1;
		}
		if (typeName.equalsIgnoreCase("null_omen")) {
			boolean ok = hu.kriwdi.herobrine.haunt.NullPresence.omen((net.minecraft.server.level.ServerLevel) player.level(), player);
			if (ok) ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.oddity_ok", typeName), false);
			else ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.oddity_failed", typeName));
			return ok ? 1 : 0;
		}
		if (typeName.equalsIgnoreCase("null")) {
			if (hu.kriwdi.herobrine.haunt.NullPresence.summonWatcher(player)) {
				ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.oddity_ok", typeName), false);
				return 1;
			}
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.oddity_failed", typeName));
			return 0;
		}
		if (typeName.equalsIgnoreCase("siege")) {
			if (hu.kriwdi.herobrine.haunt.Siege.start(player)) {
				ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.oddity_ok", typeName), false);
				return 1;
			}
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.oddity_failed", typeName));
			return 0;
		}
		Oddities.Type type;
		try {
			type = Oddities.Type.valueOf(typeName.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			try {
				var phenomenon = hu.kriwdi.herobrine.haunt.Phenomena.Type.valueOf(typeName.toUpperCase(Locale.ROOT));
				if (hu.kriwdi.herobrine.haunt.Phenomena.run(player.level(), player, phenomenon, player.getRandom())) {
					ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.oddity_ok", typeName), false);
					return 1;
				}
				ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.oddity_failed", typeName));
				return 0;
			} catch (IllegalArgumentException ignored) {
			}
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.unknown_oddity", typeName));
			return 0;
		}
		boolean ok = Oddities.run(player.level(), player, type, player.getRandom());
		if (ok) {
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.oddity_ok", typeName), false);
			return 1;
		}
		ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.oddity_failed", typeName));
		return 0;
	}

	private static int minions(CommandContext<CommandSourceStack> ctx, ServerPlayer player, int count) {
		int spawned = Corruption.summonMinions(player.level(), player, count);
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.minions", spawned), false);
		return spawned;
	}

	private static int build(CommandContext<CommandSourceStack> ctx, String name) {
		HeroFeature feature = ModFeatures.ALL.get(name);
		if (feature == null) {
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.build_failed", name));
			return 0;
		}
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos pos = BlockPos.containing(ctx.getSource().getPosition());
		// A kamra a parancs helyén épül, a többi a felszínt / padlót maga keresi.
		BlockPos origin = name.startsWith("nether") || name.equals("sacrifice_circle") ? pos.above(4) : pos;
		if (feature.generate(level, origin, level.getRandom())) {
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.built", name), true);
			return 1;
		}
		ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.build_failed", name));
		return 0;
	}

	private static int arena(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		if (level.dimension() != net.minecraft.world.level.Level.NETHER) {
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.arena_nether"));
			return 0;
		}
		BlockPos pos = BlockPos.containing(ctx.getSource().getPosition());
		HauntData data = HauntData.get(ctx.getSource().getServer());
		if (hu.kriwdi.herobrine.world.Arena.isBusy()) {
			return 0;
		}
		hu.kriwdi.herobrine.world.Arena.buildHere(level, data, pos);
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.arena_built"), true);
		return 1;
	}

	/** A boss harc azonnali indítása a kastély oltáránál (teszteléshez). */
	private static int boss(CommandContext<CommandSourceStack> ctx) {
		HauntData data = HauntData.get(ctx.getSource().getServer());
		ServerLevel nether = ctx.getSource().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
		if (nether == null || !data.hasArena || !data.arenaBuilt || hu.kriwdi.herobrine.world.Arena.isBusy()) {
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.no_castle"));
			return 0;
		}
		if (!hu.kriwdi.herobrine.entity.HerobrineBossEntity.summon(nether, hu.kriwdi.herobrine.world.Arena.center(data))) {
			return 0;
		}
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.boss_started"), true);
		return 1;
	}

	private static int vanish(CommandContext<CommandSourceStack> ctx) {
		if (HauntDirector.getActive(ctx.getSource().getServer()) instanceof HerobrineEntity herobrine) {
			herobrine.vanish();
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine_visszateres.vanished"), false);
			return 1;
		}
		ctx.getSource().sendFailure(Component.translatable("commands.herobrine_visszateres.none_active"));
		return 0;
	}

	private HerobrineCommand() {
	}
}
