package net.zhaiji.chestcavitybeyond.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.register.InitEnchantment;

import java.util.concurrent.CompletableFuture;

public class EnchantmentTagProvider extends EnchantmentTagsProvider {
    public EnchantmentTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, ChestCavityBeyond.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(EnchantmentTags.IN_ENCHANTING_TABLE)
                .add(
                        InitEnchantment.TELEOPERATION,
                        InitEnchantment.ADVANCED_SURGERY,
                        InitEnchantment.SAFE_SURGERY,
                        InitEnchantment.PRUDENT_SURGERY,
                        InitEnchantment.HYDRAULIC_CLAMP,
                        InitEnchantment.ANESTHESIA_SURGERY,
                        InitEnchantment.POSTOPERATIVE_SUTURE
                );
        tag(EnchantmentTags.TREASURE)
                .add(InitEnchantment.PRIMAL_REVERSION);
    }
}
