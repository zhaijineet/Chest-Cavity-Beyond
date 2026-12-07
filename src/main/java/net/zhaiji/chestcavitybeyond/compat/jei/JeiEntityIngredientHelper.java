package net.zhaiji.chestcavitybeyond.compat.jei;

import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class JeiEntityIngredientHelper implements IIngredientHelper<JeiEntityIngredient> {
    public static final JeiEntityIngredientHelper INSTANCE = new JeiEntityIngredientHelper();

    private JeiEntityIngredientHelper() {
    }

    @Override
    public IIngredientType<JeiEntityIngredient> getIngredientType() {
        return JeiEntityIngredient.TYPE;
    }

    @Override
    public String getDisplayName(JeiEntityIngredient ingredient) {
        return ingredient.entityType().getDescription().getString();
    }

    @Override
    public Object getUid(JeiEntityIngredient ingredient, UidContext context) {
        return createUid(ingredient);
    }

    @Override
    public Object getGroupingUid(JeiEntityIngredient ingredient) {
        return createUid(ingredient);
    }

    private static JeiEntityIngredientUid createUid(JeiEntityIngredient ingredient) {
        return new JeiEntityIngredientUid(
            JeiEntityIngredient.TYPE.getUid(),
            ingredient.entityTypeIdentifier()
        );
    }

    @Override
    public Identifier getIdentifier(JeiEntityIngredient ingredient) {
        return ingredient.entityTypeIdentifier();
    }

    @Override
    public JeiEntityIngredient copyIngredient(JeiEntityIngredient ingredient) {
        return ingredient;
    }

    @Override
    public String getErrorInfo(@Nullable JeiEntityIngredient ingredient) {
        if (ingredient == null) {
            return "entity ingredient: null";
        }
        return "entity ingredient: " + ingredient.entityTypeIdentifier();
    }
}
