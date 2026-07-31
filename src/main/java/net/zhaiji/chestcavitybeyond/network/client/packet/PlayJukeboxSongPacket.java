package net.zhaiji.chestcavitybeyond.network.client.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.network.client.ClientPacketHandler;

/**
 * 通知客户端某实体的便携唱片机开始播放。
 */
public record PlayJukeboxSongPacket(int entityId, int slot, int songId, int totalTicks) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PlayJukeboxSongPacket> TYPE = new CustomPacketPayload.Type<>(ChestCavityBeyond.of("play_jukebox_song"));

    public static final StreamCodec<ByteBuf, PlayJukeboxSongPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        PlayJukeboxSongPacket::entityId,
        ByteBufCodecs.INT,
        PlayJukeboxSongPacket::slot,
        ByteBufCodecs.INT,
        PlayJukeboxSongPacket::songId,
        ByteBufCodecs.INT,
        PlayJukeboxSongPacket::totalTicks,
        PlayJukeboxSongPacket::new
    );

    public static void handler(PlayJukeboxSongPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandler.handlerPlayJukeboxSongPacket(context.player(), packet));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
