package net.zhaiji.chestcavitybeyond.datagen;

import net.minecraft.tags.TagEntry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.manager.EntityTypeTagManager;

import java.util.concurrent.CompletableFuture;

public class EntityTypeTagProvider extends EntityTypeTagsProvider {
    public EntityTypeTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, ChestCavityBeyond.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        TagAppender<EntityType<?>, EntityType<?>> amphibious = tag(EntityTypeTagManager.AMPHIBIOUS);

        amphibious.add(
                EntityType.FROG,
                EntityType.TURTLE
        );
        // 第三方mod实体必须用可选形式，缺失的必需条目会导致整个tag加载失败
        amphibious.add(TagEntry.optionalElement(Identifier.fromNamespaceAndPath("ribbits", "ribbit")));
    }
}
