package net.zhaiji.chestcavitybeyond.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.register.InitDamageType;

import java.util.concurrent.CompletableFuture;

public class DamageTypeTagsProvider extends KeyTagProvider<DamageType> {
    public DamageTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.DAMAGE_TYPE, lookupProvider, ChestCavityBeyond.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(DamageTypeTags.BYPASSES_ARMOR)
                .add(InitDamageType.ORGAN_LOSS, InitDamageType.OPEN_CHEST);
        tag(DamageTypeTags.BYPASSES_SHIELD)
                .add(InitDamageType.ORGAN_LOSS, InitDamageType.OPEN_CHEST);
        tag(DamageTypeTags.BYPASSES_WOLF_ARMOR)
                .add(InitDamageType.ORGAN_LOSS, InitDamageType.OPEN_CHEST);
        tag(DamageTypeTags.BYPASSES_RESISTANCE)
                .add(InitDamageType.ORGAN_LOSS);
        tag(DamageTypeTags.NO_KNOCKBACK)
                .add(InitDamageType.ORGAN_LOSS, InitDamageType.OPEN_CHEST);
    }
}
