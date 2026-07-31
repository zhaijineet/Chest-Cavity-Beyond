package net.zhaiji.chestcavitybeyond.api;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;

import java.util.Locale;

/**
 * 便携唱片机的效果过滤模式。
 */
public enum JukeboxEffectFilterMode implements TranslatableEnum {
    BLACKLIST,
    WHITELIST;

    @Override
    public Component getTranslatedName() {
        return Component.translatable(
            ChestCavityBeyond.MOD_ID + ".configuration.portableJukeboxEffectFilterMode." + name().toLowerCase(Locale.ROOT)
        );
    }
}
