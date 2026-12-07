package net.zhaiji.chestcavitybeyond.compat.jei;

import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;

public final class OrganAttributeDescriptions {
    private static final String PREFIX = "jei." + ChestCavityBeyond.MOD_ID + ".organ_attributes.";

    private OrganAttributeDescriptions() {
    }

    public static String subtitleKey(String path) {
        return PREFIX + path + ".subtitle";
    }

    public static String detailsKey(String path) {
        return PREFIX + path + ".details";
    }
}
