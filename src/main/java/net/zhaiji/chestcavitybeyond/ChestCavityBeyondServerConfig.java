package net.zhaiji.chestcavitybeyond;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.zhaiji.chestcavitybeyond.api.JukeboxEffectFilterMode;
import net.zhaiji.chestcavitybeyond.manager.JukeboxSongEffectManager;

import java.util.List;

public class ChestCavityBeyondServerConfig {
    // 配置同步在网络线程与游戏线程之间共享，字段需保证可见性
    public static volatile JukeboxEffectFilterMode portableJukeboxEffectFilterMode;

    public static volatile List<String> portableJukeboxEffectFilter;

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.EnumValue<JukeboxEffectFilterMode> PORTABLE_JUKEBOX_EFFECT_FILTER_MODE = BUILDER
        .push("PortableJukebox")
        .comment("Filter mode for effects a music disc can grant: BLACKLIST excludes listed effects, WHITELIST allows only listed effects")
        .defineEnum(
            "portableJukeboxEffectFilterMode",
            JukeboxEffectFilterMode.BLACKLIST
        );

    private static final ModConfigSpec.ConfigValue<List<? extends String>> PORTABLE_JUKEBOX_EFFECT_FILTER = BUILDER
        .comment(
            "Effect ids for the filter, e.g. \"minecraft:wither\"",
            "An empty whitelist disables the jukebox effect entirely",
            "Changing this reshuffles which effect each disc grants"
        )
        .defineListAllowEmpty(
            "portableJukeboxEffectFilter",
            List.of(),
            () -> "minecraft:wither",
            entry -> entry instanceof String value && ResourceLocation.tryParse(value) != null
        );

    public static final ModConfigSpec SPEC = BUILDER.pop().build();

    public static void handlerModConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC || !SPEC.isLoaded()) return;
        JukeboxEffectFilterMode mode = PORTABLE_JUKEBOX_EFFECT_FILTER_MODE.get();
        List<String> filter = List.copyOf(PORTABLE_JUKEBOX_EFFECT_FILTER.get());
        // 配置未变时保留已有映射。
        boolean changed = mode != portableJukeboxEffectFilterMode || !filter.equals(portableJukeboxEffectFilter);
        portableJukeboxEffectFilterMode = mode;
        portableJukeboxEffectFilter = filter;
        if (changed) {
            JukeboxSongEffectManager.invalidate();
        }
    }
}
