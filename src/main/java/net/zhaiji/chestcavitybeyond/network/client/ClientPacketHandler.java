package net.zhaiji.chestcavitybeyond.network.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.api.ChestCavityType;
import net.zhaiji.chestcavitybeyond.api.client.task.GuardianLaserRenderTask;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.client.manager.ClientJukeboxManager;
import net.zhaiji.chestcavitybeyond.client.sound.PortableJukeboxSoundInstance;
import net.zhaiji.chestcavitybeyond.manager.ChestCavityTypeManager;
import net.zhaiji.chestcavitybeyond.manager.JukeboxSongEffectManager;
import net.zhaiji.chestcavitybeyond.network.client.packet.AddGuardianLaserRenderTaskPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.ChestOpenerMessagePacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.PlayJukeboxSongPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.StopJukeboxSongPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncChestCavityFlagsPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncOrganSlotPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncWorldSeedPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.UnopenableChestCavityMessagePacket;
import net.zhaiji.chestcavitybeyond.network.common.packet.SyncSelectedSlotPacket;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;

public class ClientPacketHandler {
    public static void handlerSyncWorldSeedPacket(SyncWorldSeedPacket packet) {
        JukeboxSongEffectManager.setSeed(packet.seed());
    }

    public static void handlerStopJukeboxSongPacket(StopJukeboxSongPacket packet) {
        ClientJukeboxManager.stop(packet.entityId(), packet.slot());
    }

    public static void handlerPlayJukeboxSongPacket(Player player, PlayJukeboxSongPacket packet) {
        Level level = player.level();
        Registry<JukeboxSong> registry = level.registryAccess().lookupOrThrow(Registries.JUKEBOX_SONG);
        if (!(registry.byId(packet.songId()) instanceof JukeboxSong song)) return;
        registry.getResourceKey(song).ifPresent(songKey -> {
            // 未追踪宿主时仍创建实例，由音效自身惰性解析宿主并继续计时。
            ClientJukeboxManager.play(
                new PortableJukeboxSoundInstance(
                    song.soundEvent().value(),
                    packet.entityId(),
                    packet.slot(),
                    songKey,
                    packet.totalTicks()
                )
            );

            if (packet.entityId() == player.getId()) {
                Minecraft.getInstance().gui.setNowPlaying(song.description());
            }
        });
    }

    public static void handlerAddGuardianLaserRenderTaskPacket(Player player, AddGuardianLaserRenderTaskPacket packet) {
        Level level = player.level();
        if (
            level.getEntity(packet.attackerId()) instanceof LivingEntity attacker
            && level.getEntity(packet.targetId()) instanceof LivingEntity target
        ) {
            ChestCavityUtil.getData(player).addTask(new GuardianLaserRenderTask(attacker, target, packet.elder()));
        }
    }

    public static void handlerChestOpenerMessagePacket(ChestOpenerMessagePacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        Component component;
        if (packet.isEquipChestPlate()) {
            component = Component.translatable("message." + ChestCavityBeyond.MOD_ID + ".obstructed");
        } else {
            component = Component.translatable("message." + ChestCavityBeyond.MOD_ID + ".healthy");
        }
        minecraft.gui.setOverlayMessage(component, false);
        minecraft.getNarrator().saySystemNow(component);
    }

    public static void handlerUnopenableCavityMessagePacket(UnopenableChestCavityMessagePacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        // 默认消息
        Component component = Component.translatable("message." + ChestCavityBeyond.MOD_ID + ".unopenable");

        if (minecraft.level instanceof Level level && level.getEntity(packet.entityId()) instanceof LivingEntity entity) {
            ChestCavityType cavityType = ChestCavityTypeManager.getType(entity);
            String customMessageKey = cavityType.getUnopenableMessage();
            if (customMessageKey != null && !customMessageKey.isEmpty()) {
                // 使用自定义消息键
                component = Component.translatable(customMessageKey);
            }
        }
        minecraft.gui.setOverlayMessage(component, false);
        minecraft.getNarrator().saySystemNow(component);
    }

    /**
     * 更新客户端胸腔数据的单个器官缓存
     */
    public static void handlerSyncOrganSlotPacket(Player player, SyncOrganSlotPacket packet) {
        Level level = player.level();
        if (level.getEntity(packet.entityId()) instanceof LivingEntity entity) {
            ChestCavityData data = ChestCavityUtil.getData(entity);
            int slot = packet.slot();
            if (slot >= 0 && slot < data.getSlots()) {
                data.setStackInSlot(slot, packet.stack(), false);
            }
        }
    }

    /**
     * 更新客户端胸腔数据的是否需要呼吸/健康
     */
    public static void handlerSyncChestCavityFlagsPacket(Player player, SyncChestCavityFlagsPacket packet) {
        Level level = player.level();
        if (level.getEntity(packet.entityId()) instanceof LivingEntity entity) {
            ChestCavityData data = ChestCavityUtil.getData(entity);
            data.setNeedBreath(packet.needBreath());
            data.setNeedHealth(packet.needHealth());
        }
    }

    /**
     * 更新客户端胸腔数据的当前选择的技能槽位
     */
    public static void handlerSyncSelectedSlotPacket(Player player, SyncSelectedSlotPacket packet) {
        ChestCavityUtil.getData(player).setSelectedSlot(packet.slot(), false);
    }
}
