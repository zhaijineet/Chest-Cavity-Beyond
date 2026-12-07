package net.zhaiji.chestcavitybeyond.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.zhaiji.chestcavitybeyond.event.CommonEventHandler;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;
import net.zhaiji.chestcavitybeyond.util.TeleportUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderMan.class)
public abstract class EnderManMixin extends Monster {
    public EnderManMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    /**
     * 随机传送距离应该受末影属性影响
     */
    @Inject(
            method = "teleport()Z",
            at = @At("HEAD"),
            cancellable = true
    )
    public void chestCavityBeyond$teleport(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(TeleportUtil.randomTeleport(this, getAttributeValue(InitAttribute.ENDER)));
    }

    /**
     * 改变传送条件，检测是否能够传送
     */
    @ModifyExpressionValue(
            method = "customServerAiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;isBrightOutside()Z"
            )
    )
    public boolean chestCavityBeyond$customServerAiStep(boolean original) {
        return original && getAttributeValue(InitAttribute.ENDER) > 0;
    }

    /**
     * 换回父类逻辑，传送处理交给事件{@link CommonEventHandler#handlerLivingIncomingDamageEvent}
     */
    @Inject(
            method = "hurtServer",
            at = @At("HEAD"),
            cancellable = true
    )
    public void chestCavityBeyond$hurt(net.minecraft.server.level.ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(super.hurtServer(level, source, amount));
    }

    @Mixin(EnderMan.EndermanLookForPlayerGoal.class)
    public abstract static class EndermanLookForPlayerGoalMixin {
        @Shadow
        @Final
        private EnderMan enderman;

        @ModifyExpressionValue(
                method = "tick",
                at = @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/world/entity/monster/EnderMan;isPassenger()Z"
                )
        )
        public boolean chestCavityBeyond$tick(boolean original) {
            return original && enderman.getAttributeValue(InitAttribute.ENDER) > 0;
        }
    }
}
