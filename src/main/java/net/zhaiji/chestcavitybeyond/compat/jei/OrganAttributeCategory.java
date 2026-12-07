package net.zhaiji.chestcavitybeyond.compat.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;

import java.util.List;

public class OrganAttributeCategory extends AbstractRecipeCategory<OrganAttributeCategory.Display> {
    private static final int WIDTH = 170;
    private static final int HEIGHT = 125;
    private static final int DESCRIPTION_TOP = 22;

    private final OrganAttributeGuide guide;

    public OrganAttributeCategory(IGuiHelper guiHelper, OrganAttributeGuide guide) {
        super(recipeType(guide), guide.title(), guiHelper.createDrawableItemLike(guide.icon().get()), WIDTH, HEIGHT);
        this.guide = guide;
    }

    public static IRecipeType<Display> recipeType(OrganAttributeGuide guide) {
        return IRecipeType.create(ChestCavityBeyond.of("organ_attributes/" + guide.path()), Display.class);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Display display, IFocusGroup focuses) {
        builder.addInputSlot((WIDTH - 16) / 2, 1)
            .setStandardSlotBackground()
            .addIngredients(VanillaTypes.ITEM_STACK, display.organs());
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Display display, IFocusGroup focuses) {
        String path = guide.path();
        builder.addScrollBoxWidget(WIDTH, HEIGHT - DESCRIPTION_TOP, 0, DESCRIPTION_TOP)
            .setContents(List.of(
                Component.translatable(OrganAttributeDescriptions.subtitleKey(path)).withStyle(ChatFormatting.BOLD),
                Component.empty(),
                Component.translatable(OrganAttributeDescriptions.detailsKey(path))
            ));
    }

    public record Display(List<ItemStack> organs) {
    }
}
