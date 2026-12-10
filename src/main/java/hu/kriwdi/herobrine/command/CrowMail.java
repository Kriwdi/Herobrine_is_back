package hu.kriwdi.herobrine.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.ShadowCrowEntity;
import hu.kriwdi.herobrine.haunt.Friendship;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.Scheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Árnyék-varjú posta (barátság II-től): /crow &lt;játékos&gt; &lt;üzenet&gt;. Egy varjú felszáll melletted,
 * és pár másodperc múlva a címzettnél leszáll az üzenettel (meg egy tollal).
 */
public final class CrowMail {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(CrowMail::reset);
	}

	private static final Map<UUID, Long> COOLDOWN = new HashMap<>();

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("crow")
				.then(Commands.argument("player", EntityArgument.player())
						.then(Commands.argument("message", StringArgumentType.greedyString())
								.executes(CrowMail::send))));
	}

	private static int send(CommandContext<CommandSourceStack> ctx) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer sender = ctx.getSource().getPlayerOrException();
		ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
		String message = StringArgumentType.getString(ctx, "message");
		var server = ctx.getSource().getServer();
		var haunt = HauntData.get(server).player(sender.getUUID());
		if (!haunt.appeased || Friendship.tier(haunt) < 2) {
			ctx.getSource().sendFailure(Component.translatable("crow.herobrine.not_friend"));
			return 0;
		}
		if (target == sender) {
			ctx.getSource().sendFailure(Component.translatable("crow.herobrine.self"));
			return 0;
		}
		long now = server.getTickCount();
		Long last = COOLDOWN.get(sender.getUUID());
		if (last != null && now - last < 20L * 60) {
			ctx.getSource().sendFailure(Component.translatable("crow.herobrine.cooldown"));
			return 0;
		}
		COOLDOWN.put(sender.getUUID(), now);
		if (message.length() > 200) message = message.substring(0, 200);
		final String text = message;
		// Elrepül a feladótól…
		ShadowCrowEntity.omen(sender, 1);
		sender.level().playSound(null, sender.blockPosition(), SoundEvents.PARROT_FLY, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 0.6F);
		Compat.actionBar(sender, Component.translatable("crow.herobrine.sent", target.getDisplayName()).withStyle(ChatFormatting.DARK_GRAY));
		// …és a címzettnél száll le, a távolsággal arányos késéssel.
		double dist = sender.level() == target.level() ? Math.sqrt(sender.distanceToSqr(target)) : 600;
		int delay = (int) Math.min(20 * 20, 40 + dist / 4);
		String from = sender.getScoreboardName();
		UUID targetId = target.getUUID();
		Scheduler.later(delay, () -> {
			ServerPlayer to = server.getPlayerList().getPlayer(targetId);
			if (to == null) return;
			ShadowCrowEntity.omen(to, 1);
			to.level().playSound(null, to.blockPosition(), SoundEvents.PARROT_AMBIENT, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 0.5F);
			to.sendSystemMessage(Component.translatable("crow.herobrine.delivered", from).withStyle(ChatFormatting.DARK_GRAY)
					.append(Component.literal(" " + text).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)));
			ItemStack feather = new ItemStack(Items.FEATHER);
			if (!to.getInventory().add(feather)) Compat.drop(to, feather);
		});
		return 1;
	}

	public static void reset() {
		COOLDOWN.clear();
	}

	private CrowMail() {
	}
}
