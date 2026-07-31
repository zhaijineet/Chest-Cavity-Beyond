package net.zhaiji.chestcavitybeyond.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.zhaiji.chestcavitybeyond.util.MixinUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Allay.class)
public abstract class AllayMixin extends PathfinderMob {
    public AllayMixin(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    // 补充便携唱片机的实时距离判定，避免悦灵离开起跳位置后停止跳舞。
    @ModifyExpressionValue(
        method = "shouldStopDancing",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"
        )
    )
    public boolean chestCavityBeyond$shouldStopDancing$closerToCenterThan(boolean original) {
        return original || MixinUtil.hasPortableJukeboxPlayingAloudNearby(
            this,
            GameEvent.JUKEBOX_PLAY.value().notificationRadius()
        );
    }

    // 补充非方块播放源的判定，避免悦灵立刻停止跳舞。
    @ModifyExpressionValue(
        method = "shouldStopDancing",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"
        )
    )
    public boolean chestCavityBeyond$shouldStopDancing$is(boolean original) {
        return original || MixinUtil.hasPortableJukeboxPlayingAloudNearby(
            this,
            GameEvent.JUKEBOX_PLAY.value().notificationRadius()
        );
    }
}
