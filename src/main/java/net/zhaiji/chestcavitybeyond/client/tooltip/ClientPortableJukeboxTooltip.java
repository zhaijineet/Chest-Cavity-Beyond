package net.zhaiji.chestcavitybeyond.client.tooltip;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;

/**
 * 渲染便携唱片机的固定双槽位 Tooltip。
 */
public class ClientPortableJukeboxTooltip implements ClientTooltipComponent {
    private static final Identifier BACKGROUND_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_background");

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_background");

    private static final int GRID_SIZE_X = 2;

    private static final int SLOT_SIZE_X = 24;

    private static final int SLOT_SIZE_Y = 24;

    private static final int MARGIN_Y = 4;

    private static final int BORDER_WIDTH = 1;

    private final BundleContents contents;

    public ClientPortableJukeboxTooltip(BundleContents contents) {
        this.contents = contents;
    }

    @Override
    public int getHeight(Font font) {
        return backgroundHeight() + MARGIN_Y;
    }

    @Override
    public int getWidth(Font font) {
        return backgroundWidth();
    }

    private int backgroundWidth() {
        return GRID_SIZE_X * SLOT_SIZE_X + BORDER_WIDTH * 2;
    }

    private int backgroundHeight() {
        return SLOT_SIZE_Y + BORDER_WIDTH * 2;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor guiGraphics) {
        //guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, BACKGROUND_SPRITE, x, y, backgroundWidth(), backgroundHeight());

        for (int i = 0; i < GRID_SIZE_X; i++) {
            int slotX = x + i * SLOT_SIZE_X + BORDER_WIDTH;
            int slotY = y + BORDER_WIDTH;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, slotX, slotY, SLOT_SIZE_X, SLOT_SIZE_Y);

            if (i >= contents.size()) continue;
            ItemStack itemStack = contents.items().get(i).create();
            if (i == 0) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("container/bundle/slot_highlight_back"), slotX, slotY, 24, 24);
            }
            guiGraphics.item(itemStack, slotX + 4, slotY + 4, i);
            guiGraphics.itemDecorations(font, itemStack, slotX + 4, slotY + 4);
            if (i == 0) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, Identifier.withDefaultNamespace("container/bundle/slot_highlight_front"), slotX, slotY, 24, 24);
            }
        }
    }
}
