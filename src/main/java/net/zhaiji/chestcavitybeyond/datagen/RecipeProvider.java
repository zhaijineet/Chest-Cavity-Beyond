package net.zhaiji.chestcavitybeyond.datagen;

import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.DifferenceIngredient;
import net.neoforged.neoforge.common.crafting.IntersectionIngredient;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.manager.ItemTagManager;
import net.zhaiji.chestcavitybeyond.recipe.AlchemistGlandRecipe;
import net.zhaiji.chestcavitybeyond.recipe.VenomGlandRecipe;
import net.zhaiji.chestcavitybeyond.register.InitItem;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RecipeProvider extends net.minecraft.data.recipes.RecipeProvider {
    public RecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.MISC, InitItem.CHEST_OPENER.get())
                .pattern(" AB")
                .pattern("  C")
                .define('A', Items.LEVER)
                .define('B', Items.IRON_INGOT)
                .define('C', Items.STICK)
                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(output);

        shaped(RecipeCategory.MISC, InitItem.BIOLOGICAL_ANALYZER.get())
                .pattern("AG ")
                .pattern("IIR")
                .pattern(" S ")
                .define('A', Items.GLASS)
                .define('G', Items.EMERALD)
                .define('I', Items.IRON_INGOT)
                .define('R', Items.REDSTONE)
                .define('S', Items.STICK)
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .save(output);

        SpecialRecipeBuilder.special(VenomGlandRecipe::new).save(output, recipeKey("venom_gland_recipe"));

        SpecialRecipeBuilder.special(AlchemistGlandRecipe::new).save(output, recipeKey("alchemist_gland_recipe"));

        shapeless(RecipeCategory.MISC, Items.BLAZE_ROD)
                .requires(InitItem.ACTIVE_BLAZE_ROD.get())
                .unlockedBy(getHasName(InitItem.ACTIVE_BLAZE_ROD.get()), has(InitItem.ACTIVE_BLAZE_ROD.get()))
                .save(output, recipeKey(getItemName(Items.BLAZE_ROD)));

        shapeless(RecipeCategory.MISC, Items.BREEZE_ROD)
                .requires(InitItem.ACTIVE_BREEZE_ROD.get())
                .unlockedBy(getHasName(InitItem.ACTIVE_BREEZE_ROD.get()), has(InitItem.ACTIVE_BREEZE_ROD.get()))
                .save(output, recipeKey(getItemName(Items.BREEZE_ROD)));

        shaped(RecipeCategory.MISC, InitItem.SLIME_STOMACH.get())
                .pattern(" A ")
                .pattern("CBC")
                .pattern(" A ")
                .define('A', InitItem.SLIME_CORE.get())
                .define('B', InitItem.STOMACH.get())
                .define('C', Items.SLIME_BALL)
                .unlockedBy(getHasName(InitItem.SLIME_CORE.get()), has(InitItem.SLIME_CORE.get()))
                .save(output);

        shaped(RecipeCategory.MISC, InitItem.MAGMA_STOMACH.get())
                .pattern(" A ")
                .pattern("CBC")
                .pattern(" A ")
                .define('A', InitItem.MAGMA_CUBE_CORE.get())
                .define('B', InitItem.STOMACH.get())
                .define('C', Items.MAGMA_CREAM)
                .unlockedBy(getHasName(InitItem.MAGMA_CUBE_CORE.get()), has(InitItem.MAGMA_CUBE_CORE.get()))
                .save(output);

        shapeless(RecipeCategory.MISC, Items.SLIME_BALL, 2)
                .requires(InitItem.SLIME_CORE.get())
                .unlockedBy(getHasName(InitItem.SLIME_CORE.get()), has(InitItem.SLIME_CORE.get()))
                .save(output, recipeKey(getItemName(Items.SLIME_BALL)));

        shapeless(RecipeCategory.MISC, Items.MAGMA_CREAM, 2)
                .requires(InitItem.MAGMA_CUBE_CORE.get())
                .unlockedBy(getHasName(InitItem.MAGMA_CUBE_CORE.get()), has(InitItem.MAGMA_CUBE_CORE.get()))
                .save(output, recipeKey(getItemName(Items.MAGMA_CREAM)));

        shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 8)
                .requires(
                        new Ingredient(
                                new IntersectionIngredient(
                                        List.of(
                                                tag(ItemTagManager.SPINE),
                                                tag(ItemTagManager.BONE)
                                        )
                                )
                        )
                )
                .unlockedBy("has_spine", has(ItemTagManager.SPINE))
                .save(output, recipeKey("bone_meal_spine"));

        shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 2)
                .requires(
                        new Ingredient(
                                new IntersectionIngredient(
                                        List.of(
                                                tag(ItemTagManager.RIB),
                                                tag(ItemTagManager.BONE)
                                        )
                                )
                        )
                )
                .unlockedBy("has_rib", has(ItemTagManager.RIB))
                .save(output, recipeKey("bone_meal_rib"));

        shapeless(RecipeCategory.MISC, Items.ROTTEN_FLESH)
                .requires(
                        new Ingredient(
                                new DifferenceIngredient(
                                        tag(ItemTagManager.ROTTEN),
                                        tag(ItemTagManager.BONE)
                                )
                        )
                )
                .unlockedBy("has_rotten", has(ItemTagManager.ROTTEN))
                .save(output, recipeKey("rotten"));

        SimpleCookingRecipeBuilder.smelting(tag(ItemTagManager.IRON), RecipeCategory.MISC, CookingBookCategory.MISC, Items.IRON_INGOT, 0.1F, 200)
                .unlockedBy("has_iron_organ", has(ItemTagManager.IRON))
                .save(output, recipeKey("iron_organ"));

        shapeless(RecipeCategory.MISC, InitItem.PORTABLE_JUKEBOX.get())
                .requires(Items.JUKEBOX)
                .unlockedBy(getHasName(Items.JUKEBOX), has(Items.JUKEBOX))
                .save(output);

        shapeless(RecipeCategory.MISC, Items.JUKEBOX)
                .requires(InitItem.PORTABLE_JUKEBOX.get())
                .unlockedBy(getHasName(InitItem.PORTABLE_JUKEBOX.get()), has(InitItem.PORTABLE_JUKEBOX.get()))
                .save(output, recipeKey("jukebox_from_portable_jukebox"));
    }

    private static ResourceKey<Recipe<?>> recipeKey(String name) {
        return ResourceKey.create(Registries.RECIPE, ChestCavityBeyond.of(name));
    }

    public static class Runner extends net.minecraft.data.recipes.RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new RecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Chest Cavity Beyond recipes";
        }
    }
}
