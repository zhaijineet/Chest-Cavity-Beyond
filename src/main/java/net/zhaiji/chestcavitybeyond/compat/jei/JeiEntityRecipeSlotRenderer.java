package net.zhaiji.chestcavitybeyond.compat.jei;

import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.rendering.IIngredientRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import org.jspecify.annotations.Nullable;

import java.util.List;

public final class JeiEntityRecipeSlotRenderer implements IIngredientRenderer<JeiEntityIngredient> {
    private final IDrawableStatic slotBackground;
    private double mouseX = ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE / 2.0;
    private double mouseY = ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE / 2.0;

    public JeiEntityRecipeSlotRenderer(IDrawableStatic slotBackground) {
        this.slotBackground = slotBackground;
    }

    public void setMousePosition(double mouseX, double mouseY) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    public void clearMousePosition() {
        mouseX = ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE / 2.0;
        mouseY = ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE / 2.0;
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, JeiEntityIngredient ingredient, int posX, int posY, IIngredientRenderContext context) {
        renderAt(guiGraphics, ingredient, posX, posY);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, JeiEntityIngredient ingredient) {
        renderAt(guiGraphics, ingredient, 0, 0);
    }

    private void renderAt(GuiGraphicsExtractor guiGraphics, JeiEntityIngredient ingredient, int x, int y) {
        JeiEntityCache.getOrCreate(ingredient.entityType())
            .ifPresentOrElse(
                livingEntity -> JeiEntitySlotRenderer.render(
                    livingEntity,
                    x,
                    y,
                    ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE,
                    ChestCavityPageScrollWidget.ENTITY_RENDER_MARGIN,
                    guiGraphics,
                    x + mouseX,
                    y + mouseY
                ),
                () -> renderFallback(guiGraphics, ingredient, x, y)
            );
    }

    private void renderFallback(GuiGraphicsExtractor guiGraphics, JeiEntityIngredient ingredient, int x, int y) {
        int slotSize = ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE;
        int itemSlotSize = ChestCavityPageScrollWidget.SLOT_SIZE;
        int backgroundOffset = (slotSize - itemSlotSize) / 2 - 1;
        slotBackground.draw(guiGraphics, x + backgroundOffset, y + backgroundOffset);

        Component entityName = ingredient.entityType().getDescription();
        Font font = Minecraft.getInstance().font;
        int textWidth = font.width(entityName);
        int textX = (slotSize - textWidth) / 2;
        int textY = (slotSize - font.lineHeight) / 2;
        guiGraphics.text(font, entityName, x + textX, y + textY, 0xFFFFFFFF, false);
    }


    @Override
    public List<Component> getTooltip(JeiEntityIngredient ingredient, Item.TooltipContext tooltipContext, @Nullable Player player, TooltipFlag tooltipFlag) {
        return JeiEntityIngredientRenderer.createTooltip(ingredient);
    }

    @Override
    public List<Component> getTooltip(JeiEntityIngredient ingredient, TooltipFlag tooltipFlag) {
        return JeiEntityIngredientRenderer.createTooltip(ingredient);
    }

    @Override
    public int getWidth() {
        return ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE;
    }

    @Override
    public int getHeight() {
        return ChestCavityPageScrollWidget.ENTITY_SLOT_SIZE;
    }
}
