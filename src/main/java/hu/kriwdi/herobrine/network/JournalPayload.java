package hu.kriwdi.herobrine.network;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

/**
 * Szerver -> kliens: a Journal oldalai és illusztrációi (oldalanként: "" = nincs, "mob:<id>", "place:<id>", "fragment:<n>").
 * A kliens ebből nyitja meg az illusztrált napló-képernyőt.
 */
public record JournalPayload(List<Component> pages, List<String> art) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<JournalPayload> TYPE = new CustomPacketPayload.Type<>(HerobrineMod.id("journal"));

	public static final StreamCodec<RegistryFriendlyByteBuf, JournalPayload> CODEC = StreamCodec.composite(
			ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list(256)), JournalPayload::pages,
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(256)), JournalPayload::art,
			JournalPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
