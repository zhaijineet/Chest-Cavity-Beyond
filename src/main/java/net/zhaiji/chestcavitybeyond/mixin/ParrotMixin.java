package net.zhaiji.chestcavitybeyond.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.ShoulderRidingEntity;
import net.minecraft.world.level.Level;
import net.zhaiji.chestcavitybeyond.client.util.MixinClientUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Parrot.class)
public abstract class ParrotMixin extends ShoulderRidingEntity {
    public ParrotMixin(EntityType<? extends ShoulderRidingEntity> entityType, Level level) {
        super(entityType, level);
    }

    // 补充非方块播放源的判定，避免鹦鹉立刻停止跳舞。
    @ModifyExpressionValue(
        method = "aiStep",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"
        )
    )
    public boolean chestCavityBeyond$aiStep$is(boolean original) {
        return original || MixinClientUtil.hasAudiblePortableJukeboxNearby(this);
    }

    // 复用宿主实时位置判定，避免鹦鹉使用失效的唱片机方块位置。
    @ModifyExpressionValue(
        method = "aiStep",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"
        )
    )
    public boolean chestCavityBeyond$aiStep$closerToCenterThan(boolean original) {
        return original || MixinClientUtil.hasAudiblePortableJukeboxNearby(this);
    }
}
