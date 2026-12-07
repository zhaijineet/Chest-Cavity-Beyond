package net.zhaiji.chestcavitybeyond.client.overlay;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;

public class OrganSelectedOverlay {
    public static final Identifier ORGAN_SELECTED = ChestCavityBeyond.of("organ_selected");

    /**
     * 渲染选择器官
     */
    public static void render(GuiGraphicsExtractor guiGraphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui) return;
        Player player = minecraft.player;
        ChestCavityData data = ChestCavityUtil.getData(player);
        int selectedSlot = data.getSelectedSlot();
        if (selectedSlot < 0 || selectedSlot >= data.getSlots()) return;
        ItemStack organ = data.getStackInSlot(selectedSlot);
        if (!ChestCavityUtil.getOrganCap(organ).hasSkill()) return;
        boolean isRightHand = player.getMainArm().getOpposite() == HumanoidArm.RIGHT;
        int x = guiGraphics.guiWidth() / 2 + (isRightHand ? -120 : 98);
        int y = guiGraphics.guiHeight() - 22;
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ChestCavityBeyond.of("textures/gui/organ_selected.png"), x, y, 0, 0, 22, 22, 22, 22);
        guiGraphics.item(organ, x + 3, y + 3);
        guiGraphics.itemDecorations(minecraft.font, organ, x + 3, y + 3);
    }
}
