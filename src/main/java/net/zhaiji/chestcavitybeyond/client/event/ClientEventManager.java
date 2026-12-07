package net.zhaiji.chestcavitybeyond.client.event;

import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.zhaiji.chestcavitybeyond.network.client.ClientPacketHandler;
import net.zhaiji.chestcavitybeyond.network.common.packet.SyncSelectedSlotPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.AddGuardianLaserRenderTaskPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncOrganSlotPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.ChestOpenerMessagePacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.UnopenableChestCavityMessagePacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncChestCavityFlagsPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncWorldSeedPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.PlayJukeboxSongPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.StopJukeboxSongPacket;
import net.neoforged.bus.api.IEventBus;
import net.zhaiji.chestcavitybeyond.compat.CompatManager;
import net.zhaiji.chestcavitybeyond.compat.jei.JeiCompat;

public class ClientEventManager {
    public static void init(IEventBus modBus, IEventBus gameBus) {
        ClientEventManager.modBusListener(modBus);
        ClientEventManager.gameBusListener(gameBus);
        if (CompatManager.JEI_LOADED) {
            JeiCompat.init(modBus, gameBus);
        }
    }

    public static void modBusListener(IEventBus modBus) {
        modBus.addListener(ClientEventManager::registerPayloadHandlers);
        modBus.addListener(ClientEventHandler::handlerRegisterMenuScreensEvent);
        modBus.addListener(ClientEventHandler::handlerRegisterKeyMappingsEvent);
        modBus.addListener(ClientEventHandler::handlerEntityRenderersEvent$RegisterRenderers);
        modBus.addListener(ClientEventHandler::handlerRegisterClientTooltipComponentFactoriesEvent);
        modBus.addListener(ClientEventHandler::handlerRegisterGuiLayersEvent);
    }

    public static void gameBusListener(IEventBus gameBus) {
        gameBus.addListener(ClientEventHandler::handlerRenderLevelStageEvent);
        gameBus.addListener(ClientEventHandler::handlerItemTooltipEvent);
        gameBus.addListener(ClientEventHandler::handlerInputEvent$MouseButton$Pre);
        gameBus.addListener(ClientEventHandler::handlerInputEvent$Key);
        gameBus.addListener(ClientEventHandler::handlerRenderGuiLayerEvent$Pre);
        gameBus.addListener(ClientEventHandler::handlerMovementInputUpdateEvent);
        gameBus.addListener(ClientEventHandler::handlerClientPlayerNetworkEvent$LoggingOut);
        gameBus.addListener(ClientEventHandler::handlerLevelEvent$Unload);
    }

    private static void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(SyncSelectedSlotPacket.TYPE, (packet, context) ->
                context.enqueueWork(() -> ClientPacketHandler.handlerSyncSelectedSlotPacket(context.player(), packet)));
        event.register(AddGuardianLaserRenderTaskPacket.TYPE, AddGuardianLaserRenderTaskPacket::handler);
        event.register(SyncOrganSlotPacket.TYPE, SyncOrganSlotPacket::handler);
        event.register(ChestOpenerMessagePacket.TYPE, ChestOpenerMessagePacket::handler);
        event.register(UnopenableChestCavityMessagePacket.TYPE, UnopenableChestCavityMessagePacket::handler);
        event.register(SyncChestCavityFlagsPacket.TYPE, SyncChestCavityFlagsPacket::handler);
        event.register(SyncWorldSeedPacket.TYPE, SyncWorldSeedPacket::handler);
        event.register(PlayJukeboxSongPacket.TYPE, PlayJukeboxSongPacket::handler);
        event.register(StopJukeboxSongPacket.TYPE, StopJukeboxSongPacket::handler);
    }
}
