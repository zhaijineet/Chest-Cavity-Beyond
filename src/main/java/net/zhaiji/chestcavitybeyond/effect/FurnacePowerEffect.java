package net.zhaiji.chestcavitybeyond.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;

public class FurnacePowerEffect extends MobEffect {
    public FurnacePowerEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF8C00);
    }

    @Override
    public boolean applyEffectTick(net.minecraft.server.level.ServerLevel level, LivingEntity livingEntity, int amplifier) {
        if (!livingEntity.level().isClientSide() && livingEntity instanceof Player player) {
            player.getFoodData().eat(1, 0.5F);
        }
        return livingEntity.getAttributeValue(InitAttribute.FURNACE_POWER) > 0;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % (200 / (amplifier + 1)) == 0;
    }
}
