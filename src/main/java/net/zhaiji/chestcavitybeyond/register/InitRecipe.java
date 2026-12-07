package net.zhaiji.chestcavitybeyond.register;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.recipe.AlchemistGlandRecipe;
import net.zhaiji.chestcavitybeyond.recipe.VenomGlandRecipe;

import java.util.function.Supplier;

public class InitRecipe {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, ChestCavityBeyond.MOD_ID);

    public static final Supplier<RecipeSerializer<VenomGlandRecipe>> VENOM_GLAND = RECIPE_SERIALIZERS.register(
            "venom_gland",
            () -> unitSerializer(new VenomGlandRecipe())
    );

    public static final Supplier<RecipeSerializer<AlchemistGlandRecipe>> ALCHEMIST_GLAND = RECIPE_SERIALIZERS.register(
            "alchemist_gland",
            () -> unitSerializer(new AlchemistGlandRecipe())
    );

    private static <T extends Recipe<?>> RecipeSerializer<T> unitSerializer(T recipe) {
        return new RecipeSerializer<>(MapCodec.unit(recipe), StreamCodec.unit(recipe));
    }
}
