package hu.kriwdi.herobrine.network;

import hu.kriwdi.herobrine.HerobrineMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Szerver -> kliens: mennyire bámulod Herobrine-t (0-1). A kliens ebből rajzolja a lassan bekúszó sötét peremet. */
public record StarePayload(float amount) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<StarePayload> TYPE = new CustomPacketPayload.Type<>(HerobrineMod.id("stare"));

	public static final StreamCodec<ByteBuf, StarePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, StarePayload::amount,
			StarePayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
