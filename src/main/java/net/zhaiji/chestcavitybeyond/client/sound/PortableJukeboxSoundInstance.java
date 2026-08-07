package net.zhaiji.chestcavitybeyond.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.phys.AABB;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.client.manager.ClientJukeboxManager;
import net.zhaiji.chestcavitybeyond.item.PortableJukeboxItem;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;
import org.jetbrains.annotations.Nullable;

/**
 * 维护随实体移动并可按距离静音的便携唱片机客户端音效。
 */
public class PortableJukeboxSoundInstance extends AbstractTickableSoundInstance {
    // 复用原版唱片机音量，线性衰减范围约为 64 格。
    private static final float JUKEBOX_VOLUME = 4.0F;

    /**
     * 鹦鹉起舞通知范围，必须与继续跳舞判定保持一致。
     */
    public static final double PARROT_NOTIFY_RANGE = 3.46;

    private static final int PARROT_NOTIFY_INTERVAL = 20;

    // 超出范围时静音，避免移除音效实例。
    private static final double AUDIBLE_RANGE = 64.0;

    private final int entityId;

    private final int slot;

    private final ResourceKey<JukeboxSong> songKey;

    private final int totalTicks;

    private int elapsedTicks;

    private boolean parrotsNotified;

    public PortableJukeboxSoundInstance(
        SoundEvent soundEvent,
        int entityId,
        int slot,
        ResourceKey<JukeboxSong> songKey,
        int totalTicks
    ) {
        super(soundEvent, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
        this.entityId = entityId;
        this.slot = slot;
        this.songKey = songKey;
        this.totalTicks = totalTicks;
        volume = JUKEBOX_VOLUME;
        pitch = 1.0F;
        attenuation = Attenuation.LINEAR;
        if (getOwner() instanceof LivingEntity owner) {
            updatePosition(owner);
        }
    }

    // 允许零音量起播，使宿主不可见或已装羊毛时也能占住音频通道。
    @Override
    public boolean canStartSilent() {
        return true;
    }

    // 宿主为本地玩家时音源固定于 listener 原点，移动时不受插值差异影响。
    @Override
    public boolean isRelative() {
        return getOwner() == Minecraft.getInstance().player;
    }

    public boolean matches(int entityId, int slot) {
        return this.entityId == entityId && this.slot == slot;
    }

    public boolean isAudible() {
        return !isStopped() && volume > 0;
    }

    public int getEntityId() {
        return entityId;
    }

    public int getSlot() {
        return slot;
    }

    // 未被本客户端追踪或不在当前维度时返回 null，音效仍继续计时。
    @Nullable
    public LivingEntity getOwner() {
        return Minecraft.getInstance().level.getEntity(entityId) instanceof LivingEntity owner ? owner : null;
    }

    @Override
    public void tick() {
        if (elapsedTicks++ >= totalTicks) {
            stopAndNotify();
            return;
        }

        LivingEntity owner = getOwner();
        // 宿主已被本客户端移除时胸腔数据是过期缓存，不能据此判断播放是否该结束
        if (owner == null || owner.isRemoved()) {
            silence();
            return;
        }

        ChestCavityData data = ChestCavityUtil.getData(owner);
        if (slot < 0 || slot >= data.getSlots()) {
            stopAndNotify();
            return;
        }

        ItemStack stack = data.getStackInSlot(slot);
        if (!PortableJukeboxItem.canKeepPlaying(owner.level().registryAccess(), stack, songKey)) {
            stopAndNotify();
            return;
        }

        updatePosition(owner);
        boolean audible = shouldBeAudible(owner, stack);
        volume = audible ? JUKEBOX_VOLUME : 0.0F;
        if (audible) {
            if (elapsedTicks % PARROT_NOTIFY_INTERVAL == 0) {
                notifyParrots(owner);
            }
        } else if (parrotsNotified) {
            stopParrots(owner);
        }
    }

    private boolean shouldBeAudible(LivingEntity owner, ItemStack stack) {
        if (PortableJukeboxItem.hasWool(stack)) return false;
        Player player = Minecraft.getInstance().player;
        return player != null && owner.distanceTo(player) <= AUDIBLE_RANGE;
    }

    // 宿主不可见时保持实例存活并静音，等宿主重新出现后自行恢复。
    private void silence() {
        volume = 0.0F;
        parrotsNotified = false;
    }

    private void updatePosition(LivingEntity owner) {
        // 宿主为本地玩家时音源固定于 listener 原点，避免移动时插值差异造成的偏移。
        if (owner == Minecraft.getInstance().player) {
            x = 0.0;
            y = 0.0;
            z = 0.0;
        } else {
            x = owner.getX();
            y = owner.getEyeY();
            z = owner.getZ();
        }
    }

    // 停止播放、通知附近鹦鹉并从客户端登记表中注销。
    public void stopAndNotify() {
        if (getOwner() instanceof LivingEntity owner && parrotsNotified) {
            stopParrots(owner);
        }
        stop();
        ClientJukeboxManager.remove(this);
    }

    // 周期性通知附近鹦鹉，使播放开始后才靠近的鹦鹉也能收到事件。
    private void notifyParrots(LivingEntity owner) {
        parrotsNotified = true;
        setRecordPlayingNearby(owner, true);
    }

    private void stopParrots(LivingEntity owner) {
        parrotsNotified = false;
        setRecordPlayingNearby(owner, false);
    }

    private void setRecordPlayingNearby(LivingEntity owner, boolean playing) {
        BlockPos pos = owner.blockPosition();
        AABB searchBox = new AABB(pos).inflate(PARROT_NOTIFY_RANGE);
        for (LivingEntity entity : owner.level().getEntitiesOfClass(LivingEntity.class, searchBox)) {
            entity.setRecordPlayingNearby(pos, playing);
        }
    }
}
