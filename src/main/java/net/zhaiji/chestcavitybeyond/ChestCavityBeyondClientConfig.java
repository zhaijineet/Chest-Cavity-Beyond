package net.zhaiji.chestcavitybeyond;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * 客户端配置
 */
public class ChestCavityBeyondClientConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DETAILED_TOOLTIPS = BUILDER
        .comment("Default mode shows detailed descriptions. When disabled, hold SHIFT to view details.")
        .define(
            "detailedTooltips",
            false
        );

    public static final ModConfigSpec SPEC = BUILDER.build();
}
