package net.zhaiji.chestcavitybeyond.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.register.InitItem;

import java.util.function.Supplier;

public class ItemModelProvider extends ModelProvider {
    public ItemModelProvider(PackOutput output) {
        super(output, ChestCavityBeyond.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        InitItem.ITEM.getEntries().stream().map(Supplier::get).forEach(item -> itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM));
    }
}
