package net.zhaiji.chestcavitybeyond.network.client.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.network.client.ClientPacketHandler;

/**
 * 同步混淆后的世界种子，使双方生成一致的唱片效果映射。
 */
public record SyncWorldSeedPacket(long seed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncWorldSeedPacket> TYPE = new CustomPacketPayload.Type<>(ChestCavityBeyond.of("sync_world_seed"));

    public static final StreamCodec<ByteBuf, SyncWorldSeedPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_LONG,
        SyncWorldSeedPacket::seed,
        SyncWorldSeedPacket::new
    );

    public static void handler(SyncWorldSeedPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandler.handlerSyncWorldSeedPacket(packet));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
