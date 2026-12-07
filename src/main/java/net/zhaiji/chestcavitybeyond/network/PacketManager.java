package net.zhaiji.chestcavitybeyond.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.zhaiji.chestcavitybeyond.network.client.packet.AddGuardianLaserRenderTaskPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.ChestOpenerMessagePacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.PlayJukeboxSongPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.StopJukeboxSongPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncChestCavityFlagsPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncOrganSlotPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncWorldSeedPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.UnopenableChestCavityMessagePacket;
import net.zhaiji.chestcavitybeyond.network.common.packet.SyncSelectedSlotPacket;
import net.zhaiji.chestcavitybeyond.network.server.packet.UseSkillPacket;

public class PacketManager {
    public static final String VERSION = "1.0";

    /**
     * @param event 注册网络包事件
     */
    public static void handlerRegisterPayloadHandlersEvent(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToServer(
                UseSkillPacket.TYPE,
                UseSkillPacket.STREAM_CODEC,
                UseSkillPacket::handler
        );

        registrar.playBidirectional(
                SyncSelectedSlotPacket.TYPE,
                SyncSelectedSlotPacket.STREAM_CODEC,
                SyncSelectedSlotPacket::handleServer
        );

        registrar.playToClient(
                AddGuardianLaserRenderTaskPacket.TYPE,
                AddGuardianLaserRenderTaskPacket.STREAM_CODEC
        );

        registrar.playToClient(
                SyncOrganSlotPacket.TYPE,
                SyncOrganSlotPacket.STREAM_CODEC
        );

        registrar.playToClient(
                ChestOpenerMessagePacket.TYPE,
                ChestOpenerMessagePacket.STREAM_CODEC
        );

        registrar.playToClient(
                UnopenableChestCavityMessagePacket.TYPE,
                UnopenableChestCavityMessagePacket.STREAM_CODEC
        );

        registrar.playToClient(
                SyncChestCavityFlagsPacket.TYPE,
                SyncChestCavityFlagsPacket.STREAM_CODEC
        );

        registrar.playToClient(
                SyncWorldSeedPacket.TYPE,
                SyncWorldSeedPacket.STREAM_CODEC
        );

        registrar.playToClient(
                PlayJukeboxSongPacket.TYPE,
                PlayJukeboxSongPacket.STREAM_CODEC
        );

        registrar.playToClient(
                StopJukeboxSongPacket.TYPE,
                StopJukeboxSongPacket.STREAM_CODEC
        );
    }
}
