package net.zhaiji.chestcavitybeyond.client.manager;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.zhaiji.chestcavitybeyond.client.sound.PortableJukeboxSoundInstance;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理客户端便携唱片机音效实例。
 */
public class ClientJukeboxManager {
    private static final List<PortableJukeboxSoundInstance> INSTANCES = new ArrayList<>();

    /**
     * 登记新的播放音效，先停止同实体同槽位的旧音效以避免叠声
     */
    public static void play(PortableJukeboxSoundInstance instance) {
        stop(instance.getEntityId(), instance.getSlot());
        INSTANCES.add(instance);
        Minecraft.getInstance().getSoundManager().play(instance);
    }

    public static void stop(int entityId, int slot) {
        for (PortableJukeboxSoundInstance instance : List.copyOf(INSTANCES)) {
            if (instance.isStopped() || !instance.matches(entityId, slot)) continue;
            instance.stopAndNotify();
            Minecraft.getInstance().getSoundManager().stop(instance);
            return;
        }
    }

    /**
     * 判断指定半径内是否有正在发声的便携唱片机。
     */
    public static boolean hasAudibleInstanceNearby(LivingEntity entity, double radius) {
        double radiusSqr = radius * radius;
        for (PortableJukeboxSoundInstance instance : INSTANCES) {
            if (!instance.isAudible()) continue;
            LivingEntity owner = instance.getOwner();
            if (owner != null && entity.position().distanceToSqr(owner.position()) <= radiusSqr) return true;
        }
        return false;
    }

    public static void remove(PortableJukeboxSoundInstance instance) {
        INSTANCES.remove(instance);
    }

    /**
     * 停止并清理全部音效实例。
     */
    public static void clear() {
        Minecraft minecraft = Minecraft.getInstance();
        // 先复制列表，避免 stopAndNotify 回调修改登记表。
        List<PortableJukeboxSoundInstance> instances = List.copyOf(INSTANCES);
        INSTANCES.clear();
        for (PortableJukeboxSoundInstance instance : instances) {
            instance.stopAndNotify();
            minecraft.getSoundManager().stop(instance);
        }
    }
}
