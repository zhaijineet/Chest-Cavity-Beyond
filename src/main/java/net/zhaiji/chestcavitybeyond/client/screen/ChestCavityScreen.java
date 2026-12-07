package net.zhaiji.chestcavitybeyond.client.screen;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.zhaiji.chestcavitybeyond.menu.ChestCavityMenu;

import java.util.List;

public class ChestCavityScreen extends AbstractContainerScreen<ChestCavityMenu> {
    private final Identifier texture;

    public ChestCavityScreen(ChestCavityMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, menu.getChestCavitySize().getImageWidth(), menu.getChestCavitySize().getImageHeight());
        this.inventoryLabelY = this.imageHeight - 99;
        this.texture = menu.getChestCavitySize().getTextureLocation();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        if (hoveredSlot instanceof ResourceHandlerSlot slot && slot.getResourceHandler() == menu.getData()) {
            return super.getTooltipFromContainerItem(menu.getData().getStackInSlot(slot.getSlotIndex()));
        }
        return super.getTooltipFromContainerItem(stack);
    }
}
