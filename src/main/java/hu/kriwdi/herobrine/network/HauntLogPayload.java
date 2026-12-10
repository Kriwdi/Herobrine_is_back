package hu.kriwdi.herobrine.network;

import hu.kriwdi.herobrine.HerobrineMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Szerver -> kliens: mi változtatott a kísértés-szinten (a HUD alatti naplóhoz). key: hauntlog.herobrine.&lt;key&gt; */
public record HauntLogPayload(float delta, String key) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<HauntLogPayload> TYPE = new CustomPacketPayload.Type<>(HerobrineMod.id("haunt_log"));

	public static final StreamCodec<ByteBuf, HauntLogPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, HauntLogPayload::delta,
			ByteBufCodecs.STRING_UTF8, HauntLogPayload::key,
			HauntLogPayload::new);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
