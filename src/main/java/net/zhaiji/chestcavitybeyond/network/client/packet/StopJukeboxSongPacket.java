package net.zhaiji.chestcavitybeyond.network.client.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.network.client.ClientPacketHandler;

/**
 * 通知客户端停止指定槽位的便携唱片机播放。
 */
public record StopJukeboxSongPacket(int entityId, int slot) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StopJukeboxSongPacket> TYPE = new CustomPacketPayload.Type<>(ChestCavityBeyond.of("stop_jukebox_song"));

    public static final StreamCodec<ByteBuf, StopJukeboxSongPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        StopJukeboxSongPacket::entityId,
        ByteBufCodecs.INT,
        StopJukeboxSongPacket::slot,
        StopJukeboxSongPacket::new
    );

    public static void handler(StopJukeboxSongPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandler.handlerStopJukeboxSongPacket(packet));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
