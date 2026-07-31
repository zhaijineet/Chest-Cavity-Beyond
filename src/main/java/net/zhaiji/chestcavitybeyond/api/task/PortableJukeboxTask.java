package net.zhaiji.chestcavitybeyond.api.task;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.item.PortableJukeboxItem;
import net.zhaiji.chestcavitybeyond.network.client.packet.PlayJukeboxSongPacket;
import net.zhaiji.chestcavitybeyond.network.client.packet.StopJukeboxSongPacket;
import org.jetbrains.annotations.Nullable;

/**
 * 维护便携唱片机的播放状态、效果和同步事件。
 */
public class PortableJukeboxTask implements IChestCavityTask {
    // 效果持续时间需长于施加间隔，避免续期出现空档。
    private static final int EFFECT_DURATION = 200;
    private static final int EFFECT_APPLY_INTERVAL = 100;
    // 范围修改后需同步 active_skill 本地化文案。
    private static final double EFFECT_RANGE = 15;
    // 与原版唱片机的游戏事件周期一致。
    private static final int GAME_EVENT_INTERVAL = 20;
    private final ChestCavityData data;
    private final int slot;
    private final ResourceKey<JukeboxSong> songKey;
    // 为空时仅播放音乐，不施加效果。
    @Nullable
    private final Holder<MobEffect> effect;
    private final int totalTicks;
    // 用于识别器官是否被替换。
    private final ItemStack startStack;
    private int elapsedTicks;
    private boolean shouldRemove;

    public PortableJukeboxTask(
        ChestCavityData data,
        int slot,
        ResourceKey<JukeboxSong> songKey,
        @Nullable Holder<MobEffect> effect,
        int totalTicks
    ) {
        this.data = data;
        this.slot = slot;
        this.songKey = songKey;
        this.effect = effect;
        this.totalTicks = totalTicks;
        startStack = data.getStackInSlot(slot);
    }

    public int getSlot() {
        return slot;
    }

    @Override
    public void onAdded(LivingEntity entity) {
        sendPlayPacket(entity);
    }

    @Override
    public void tick(LivingEntity entity) {
        ItemStack stack = currentStack();
        if (stack.isEmpty() || !PortableJukeboxItem.canKeepPlaying(entity.level().registryAccess(), stack, songKey)) {
            shouldRemove = true;
            return;
        }

        if (elapsedTicks % GAME_EVENT_INTERVAL == 0 && !PortableJukeboxItem.hasWool(stack)) {
            spawnMusicParticles(entity);
            entity.level().gameEvent(entity, GameEvent.JUKEBOX_PLAY, entity.blockPosition());
        }
        if (elapsedTicks % EFFECT_APPLY_INTERVAL == 0) {
            applyEffect(entity);
        }

        elapsedTicks++;
    }

    @Override
    public void onRemoved(LivingEntity entity) {
        Level level = entity.level();
        level.gameEvent(entity, GameEvent.JUKEBOX_STOP_PLAY, entity.blockPosition());
        // 槽位仍存在时客户端无法自检中断，需主动通知停止。
        if (!(level instanceof ServerLevel serverLevel)) return;
        PacketDistributor.sendToPlayersInDimension(
            serverLevel,
            new StopJukeboxSongPacket(entity.getId(), slot)
        );
    }

    @Override
    public boolean canRemove(LivingEntity entity) {
        return shouldRemove || elapsedTicks >= totalTicks || entity.isRemoved();
    }

    // 槽位越界或器官引用被替换时返回空栈。
    private ItemStack currentStack() {
        if (slot < 0 || slot >= data.getSlots()) return ItemStack.EMPTY;
        ItemStack stack = data.getStackInSlot(slot);
        return stack == startStack ? stack : ItemStack.EMPTY;
    }

    // 向宿主所在维度广播，使未追踪宿主的玩家走近后也能听到并保持播放进度。
    private void sendPlayPacket(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;
        Registry<JukeboxSong> registry = serverLevel.registryAccess().registryOrThrow(Registries.JUKEBOX_SONG);
        if (!(registry.get(songKey) instanceof JukeboxSong song)) return;
        PacketDistributor.sendToPlayersInDimension(
            serverLevel,
            new PlayJukeboxSongPacket(entity.getId(), slot, registry.getId(song), totalTicks)
        );
    }

    private void spawnMusicParticles(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel serverLevel)) return;
        float color = (float) serverLevel.getRandom().nextInt(4) / 24.0F;
        serverLevel.sendParticles(
            ParticleTypes.NOTE,
            entity.getX(),
            entity.getEyeY() + 0.5,
            entity.getZ(),
            0,
            color,
            0.0,
            0.0,
            1.0
        );
    }

    // 为范围内生物续期效果，播放结束后保留最后一次施加的剩余时间。
    private void applyEffect(LivingEntity entity) {
        if (effect == null) return;
        AABB searchBox = AABB.ofSize(entity.getBoundingBox().getCenter(), EFFECT_RANGE, EFFECT_RANGE, EFFECT_RANGE);
        for (LivingEntity target : entity.level().getEntitiesOfClass(LivingEntity.class, searchBox)) {
            target.addEffect(new MobEffectInstance(effect, EFFECT_DURATION, 0, false, false, true));
        }
    }
}
