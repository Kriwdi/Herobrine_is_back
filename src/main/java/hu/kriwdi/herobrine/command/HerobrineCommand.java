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
												java.util.stream.Stream.concat(Arrays.stream(hu.kriwdi.herobrine.haunt.Phenomena.Type.values()).map(t -> t.name().toLowerCase(Locale.ROOT)), java.util.stream.Stream.of("siege", "null", "null_omen", "null_altar", "null_boss", "blood_moon", "crows", "companion", "white_fog", "silent_night", "eclipse", "pale_trader", "dream"))), builder))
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
								.suggests((ctx, builder) -> SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(ModFeatures.ALL.keySet().stream(), hu.kriwdi.herobrine.world.MegaStructures.BLUEPRINTS.keySet().stream()), builder))
								.executes(ctx -> build(ctx, StringArgumentType.getString(ctx, "structure")))))
				.then(Commands.literal("throne")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(ctx -> throne(ctx, EntityArgument.getPlayer(ctx, "player")))))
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
								.executes(ctx -> calm(ctx, EntityArgument.getPlayer(ctx, "player")))))
				.then(Commands.literal("haunting")
						.then(Commands.argument("player", EntityArgument.player())
								.then(Commands.literal("on").executes(ctx -> setHaunting(ctx, EntityArgument.getPlayer(ctx, "player"), true)))
								.then(Commands.literal("off").executes(ctx -> setHaunting(ctx, EntityArgument.getPlayer(ctx, "player"), false)))))
				.then(Commands.literal("lightning")
						.executes(HerobrineCommand::lightningStatus)
						.then(Commands.literal("on").executes(ctx -> lightning(ctx, "on")))
						.then(Commands.literal("harmless").executes(ctx -> lightning(ctx, "harmless")))
						.then(Commands.literal("off").executes(ctx -> lightning(ctx, "off"))))
				.then(Commands.literal("preset")
						.then(Commands.literal("quiet").executes(ctx -> preset(ctx, "quiet")))
						.then(Commands.literal("easy").executes(ctx -> preset(ctx, "easy")))
						.then(Commands.literal("normal").executes(ctx -> preset(ctx, "normal")))
						.then(Commands.literal("nightmare").executes(ctx -> preset(ctx, "nightmare")))));
		// Bárki használhatja (ha a szerver engedi): a kísértés ki- és bekapcsolása saját magán.
		dispatcher.register(Commands.literal("herobrine_vote")
				.then(Commands.argument("choice", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 3))
						.executes(ctx -> {
							int choice = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "choice");
							if (!hu.kriwdi.herobrine.haunt.Streamer.vote(ctx.getSource().getPlayerOrException(), choice)) {
								ctx.getSource().sendFailure(Component.translatable("streamer.herobrine.no_vote"));
								return 0;
							}
							ctx.getSource().sendSuccess(() -> Component.translatable("streamer.herobrine.voted", choice), false);
							return 1;
						})));
		dispatcher.register(Commands.literal("herobrine_haunting")
				.then(Commands.literal("on").executes(ctx -> selfHaunting(ctx, true)))
				.then(Commands.literal("off").executes(ctx -> selfHaunting(ctx, false))));
	}

	private static int setHaunting(CommandContext<CommandSourceStack> ctx, ServerPlayer player, boolean on) {
		HauntData data = HauntData.get(ctx.getSource().getServer());
		data.player(player.getUUID()).optOut = !on;
		data.setDirty();
		ctx.getSource().sendSuccess(() -> Component.translatable(on ? "command.herobrine.haunting.on" : "command.herobrine.haunting.off", player.getDisplayName()), true);
		return 1;
	}

	private static int selfHaunting(CommandContext<CommandSourceStack> ctx, boolean on) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = ctx.getSource().getPlayerOrException();
		if (!on && !hu.kriwdi.herobrine.config.HerobrineConfig.get().allowPlayerOptOut) {
			ctx.getSource().sendFailure(Component.translatable("command.herobrine.haunting.not_allowed"));
			return 0;
		}
		return setHaunting(ctx, player, on);
	}

	private static int lightning(CommandContext<CommandSourceStack> ctx, String mode) {
		hu.kriwdi.herobrine.config.HerobrineConfig.get().lightning = mode;
		hu.kriwdi.herobrine.config.HerobrineConfig.save();
		ctx.getSource().sendSuccess(() -> Component.translatable("command.herobrine.lightning", Component.translatable("config.herobrine.lightning." + mode)), true);
		return 1;
	}

	private static int lightningStatus(CommandContext<CommandSourceStack> ctx) {
		String mode = hu.kriwdi.herobrine.config.HerobrineConfig.get().lightning;
		ctx.getSource().sendSuccess(() -> Component.translatable("command.herobrine.lightning", Component.translatable("config.herobrine.lightning." + mode)), false);
		return 1;
	}

	private static int preset(CommandContext<CommandSourceStack> ctx, String preset) {
		hu.kriwdi.herobrine.config.HerobrineConfig.get().difficultyPreset = preset;
		hu.kriwdi.herobrine.config.HerobrineConfig.save();
		ctx.getSource().sendSuccess(() -> Component.translatable("command.herobrine.preset", Component.translatable("config.herobrine.difficultyPreset." + preset)), true);
		return 1;
	}

	private static int showLevel(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
		PlayerHaunt haunt = HauntData.get(ctx.getSource().getServer()).player(player.getUUID());
		Phase phase = haunt.phase();
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.level",
				player.getDisplayName(), String.format(Locale.ROOT, "%.1f", haunt.level()),
				Component.translatable(phase.translationKey()),
				Component.translatable(haunt.angry ? "commands.herobrine.angry" : "commands.herobrine.calm")), false);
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
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine.no_place"));
			return 0;
		}
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.summoned", player.getDisplayName()), true);
		return 1;
	}

	private static int oddity(CommandContext<CommandSourceStack> ctx, ServerPlayer player, String typeName) {
		if (typeName.equalsIgnoreCase("dream")) {
			boolean ok = hu.kriwdi.herobrine.haunt.Dreams.enter(player, player.blockPosition());
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
			return ok ? 1 : 0;
		}
		if (typeName.equalsIgnoreCase("white_fog") || typeName.equalsIgnoreCase("silent_night") || typeName.equalsIgnoreCase("eclipse") || typeName.equalsIgnoreCase("pale_trader")) {
			net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
			if (typeName.equalsIgnoreCase("pale_trader")) hu.kriwdi.herobrine.entity.PaleTraderEntity.spawnAt(level, player.blockPosition().offset(3, 0, 3));
			else hu.kriwdi.herobrine.haunt.Omens.start(level.getServer().overworld(), hu.kriwdi.herobrine.haunt.Omens.Kind.valueOf(typeName.toUpperCase(java.util.Locale.ROOT)));
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
			return 1;
		}
		if (typeName.equalsIgnoreCase("blood_moon") || typeName.equalsIgnoreCase("crows") || typeName.equalsIgnoreCase("companion")) {
			net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
			if (typeName.equalsIgnoreCase("blood_moon")) hu.kriwdi.herobrine.haunt.BloodMoon.force(level.getServer().overworld());
			else if (typeName.equalsIgnoreCase("crows")) hu.kriwdi.herobrine.entity.ShadowCrowEntity.omen(player, 5);
			else hu.kriwdi.herobrine.entity.SoulCompanionEntity.summon(level, player.blockPosition());
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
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
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
			return 1;
		}
		if (typeName.equalsIgnoreCase("null_omen")) {
			boolean ok = hu.kriwdi.herobrine.haunt.NullPresence.omen((net.minecraft.server.level.ServerLevel) player.level(), player);
			if (ok) ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
			else ctx.getSource().sendFailure(Component.translatable("commands.herobrine.oddity_failed", typeName));
			return ok ? 1 : 0;
		}
		if (typeName.equalsIgnoreCase("null")) {
			if (hu.kriwdi.herobrine.haunt.NullPresence.summonWatcher(player)) {
				ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
				return 1;
			}
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine.oddity_failed", typeName));
			return 0;
		}
		if (typeName.equalsIgnoreCase("siege")) {
			if (hu.kriwdi.herobrine.haunt.Siege.start(player)) {
				ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
				return 1;
			}
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine.oddity_failed", typeName));
			return 0;
		}
		Oddities.Type type;
		try {
			type = Oddities.Type.valueOf(typeName.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			try {
				var phenomenon = hu.kriwdi.herobrine.haunt.Phenomena.Type.valueOf(typeName.toUpperCase(Locale.ROOT));
				if (hu.kriwdi.herobrine.haunt.Phenomena.run(player.level(), player, phenomenon, player.getRandom())) {
					ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
					return 1;
				}
				ctx.getSource().sendFailure(Component.translatable("commands.herobrine.oddity_failed", typeName));
				return 0;
			} catch (IllegalArgumentException ignored) {
			}
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine.unknown_oddity", typeName));
			return 0;
		}
		boolean ok = Oddities.run(player.level(), player, type, player.getRandom());
		if (ok) {
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.oddity_ok", typeName), false);
			return 1;
		}
		ctx.getSource().sendFailure(Component.translatable("commands.herobrine.oddity_failed", typeName));
		return 0;
	}

	private static int minions(CommandContext<CommandSourceStack> ctx, ServerPlayer player, int count) {
		int spawned = Corruption.summonMinions(player.level(), player, count);
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.minions", spawned), false);
		return spawned;
	}

	private static int build(CommandContext<CommandSourceStack> ctx, String name) {
		HeroFeature feature = ModFeatures.ALL.get(name);
		if (feature == null && hu.kriwdi.herobrine.world.MegaStructures.BLUEPRINTS.containsKey(name)) {
			if (hu.kriwdi.herobrine.world.MegaStructures.build(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition()), name)) {
				ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.built", name), true);
				return 1;
			}
		}
		if (feature == null) {
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine.build_failed", name));
			return 0;
		}
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos pos = BlockPos.containing(ctx.getSource().getPosition());
		// A kamra a parancs helyén épül, a többi a felszínt / padlót maga keresi.
		BlockPos origin = name.startsWith("nether") || name.equals("sacrifice_circle") ? pos.above(4) : pos;
		if (feature.generate(level, origin, level.getRandom())) {
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.built", name), true);
			return 1;
		}
		ctx.getSource().sendFailure(Component.translatable("commands.herobrine.build_failed", name));
		return 0;
	}

	/** A legközelebbi trónterem-pecsét kinyitása (teszteléshez, kreatív módban pecsétek nélkül is). */
	private static int throne(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		BlockPos me = player.blockPosition();
		BlockPos best = null;
		for (BlockPos p : BlockPos.betweenClosed(me.offset(-48, -16, -48), me.offset(48, 24, 48))) {
			if (level.getBlockState(p).is(hu.kriwdi.herobrine.darkness.DarkBlocks.THRONE_SEAL) && (best == null || p.distSqr(me) < best.distSqr(me))) best = p.immutable();
		}
		if (best == null) {
			ctx.getSource().sendFailure(Component.literal("No throne seal nearby"));
			return 0;
		}
		hu.kriwdi.herobrine.entity.dark.TheDarkness.openThrone(level, best, player);
		BlockPos at = best;
		ctx.getSource().sendSuccess(() -> Component.literal("Throne opened at " + at.toShortString()), true);
		return 1;
	}

	private static int arena(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		if (level.dimension() != net.minecraft.world.level.Level.NETHER) {
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine.arena_nether"));
			return 0;
		}
		BlockPos pos = BlockPos.containing(ctx.getSource().getPosition());
		HauntData data = HauntData.get(ctx.getSource().getServer());
		if (hu.kriwdi.herobrine.world.Arena.isBusy()) {
			return 0;
		}
		hu.kriwdi.herobrine.world.Arena.buildHere(level, data, pos);
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.arena_built"), true);
		return 1;
	}

	/** A boss harc azonnali indítása a kastély oltáránál (teszteléshez). */
	private static int boss(CommandContext<CommandSourceStack> ctx) {
		HauntData data = HauntData.get(ctx.getSource().getServer());
		ServerLevel nether = ctx.getSource().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
		if (nether == null || !data.hasArena || !data.arenaBuilt || hu.kriwdi.herobrine.world.Arena.isBusy()) {
			ctx.getSource().sendFailure(Component.translatable("commands.herobrine.no_castle"));
			return 0;
		}
		if (!hu.kriwdi.herobrine.entity.HerobrineBossEntity.summon(nether, hu.kriwdi.herobrine.world.Arena.center(data))) {
			return 0;
		}
		ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.boss_started"), true);
		return 1;
	}

	private static int vanish(CommandContext<CommandSourceStack> ctx) {
		if (HauntDirector.getActive(ctx.getSource().getServer()) instanceof HerobrineEntity herobrine) {
			herobrine.vanish();
			ctx.getSource().sendSuccess(() -> Component.translatable("commands.herobrine.vanished"), false);
			return 1;
		}
		ctx.getSource().sendFailure(Component.translatable("commands.herobrine.none_active"));
		return 0;
	}

	private HerobrineCommand() {
	}
}
