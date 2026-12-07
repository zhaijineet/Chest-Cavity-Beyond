package net.zhaiji.chestcavitybeyond.client.screen;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.util.ARGB;
import org.joml.Matrix3x2f;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.zhaiji.chestcavitybeyond.api.capability.Organ;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.client.key.KeyMappings;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;

import java.util.ArrayList;
import java.util.List;

/*
Note: This code has been modified from David Quintana's solution.
Below is the required copyright notice.
Copyright (c) 2015, David Quintana <gigaherz@gmail.com>
All rights reserved.
Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:
    * Redistributions of source code must retain the above copyright
        notice, this list of conditions and the following disclaimer.
    * Redistributions in binary form must reproduce the above copyright
        notice, this list of conditions and the following disclaimer in the
        documentation and/or other materials provided with the distribution.
    * Neither the name of the author nor the
        names of the contributors may be used to endorse or promote products
        derived from this software without specific prior written permission.
THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY
DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
(INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
*/
public class OrganSkillScreen extends Screen {
    public static int selected = -1;
    private final List<Integer> indices = new ArrayList<>();
    private final List<ItemStack> organs = new ArrayList<>();
    private int focusedIndex = -1;
    private int centerX;
    private int centerY;
    private double dvdX = 0;
    private double dvdY = 0;
    private double dvdXSpeed = 1.5;
    private double dvdYSpeed = 1.5;

    public OrganSkillScreen() {
        super(Component.literal(""));
    }

    @Override
    protected void init() {
        super.init();
        centerX = width / 2;
        centerY = height / 2;

        ChestCavityData data = ChestCavityUtil.getData(minecraft.player);
        for (int i = 0; i < data.getSlots(); i++) {
            ItemStack stack = data.getStackInSlot(i);
            Organ organ = ChestCavityUtil.getOrganCap(stack);
            if (organ.hasSkill() && organs.stream().noneMatch(itemStack -> itemStack.is(stack.getItem()))) {
                indices.add(i);
                organs.add(stack);
            }
        }

        // 默认选中当前已选的技能
        int selectedSlot = data.getSelectedSlot();
        if (selectedSlot >= 0 && selectedSlot < data.getSlots()) {
            ItemStack currentStack = data.getStackInSlot(selectedSlot);
            if (!currentStack.isEmpty() && ChestCavityUtil.getOrganCap(currentStack).hasSkill()) {
                for (int i = 0; i < indices.size(); i++) {
                    if (indices.get(i) == selectedSlot) {
                        focusedIndex = i;
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        float radiusIn = 50;
        float radiusOut = radiusIn * 1.8F;
        float itemRadius = (radiusIn + radiusOut) * 0.5f;
        // 鼠标相对于中心的角度
        double mouseAngle = Math.toDegrees(Math.atan2(mouseY - centerY, mouseX - centerX));
        // 鼠标相对于中心的距离
        double mouseDistance = Math.sqrt(Math.pow(mouseX - centerX, 2) + Math.pow(mouseY - centerY, 2));
        int count = organs.size();
        if (count == 0) {
            DVDRender(guiGraphics, partialTick);
            return;
        }
        float slot0 = (((0 - 0.5f) / count) - 0.25f) * 360;
        if (mouseAngle < slot0) {
            mouseAngle += 360;
        }
        selected = -1;
        // 检测鼠标在哪个扇形区域
        for (int i = 0; i < count; i++) {
            float sliceLeft = (((i - 0.5f) / count) - 0.25f) * 360;
            float sliceRight = (((i + 0.5f) / count) - 0.25f) * 360;
            if (mouseAngle >= sliceLeft && mouseAngle < sliceRight &&
                    mouseDistance >= radiusIn && mouseDistance < radiusOut) {
                selected = i;
                break;
            }
        }
        // 鼠标悬停在扇形上时，切回鼠标模式
        if (selected != -1) {
            focusedIndex = -1;
        }
        // 键盘/滚轮焦点优先
        if (focusedIndex != -1) {
            selected = focusedIndex;
        }
        Matrix3x2f pose = new Matrix3x2f(guiGraphics.pose());
        int radius = Mth.ceil(radiusOut);
        ScreenRectangle bounds = new ScreenRectangle(centerX - radius, centerY - radius, 2 * radius, 2 * radius)
                .transformMaxBounds(pose);
        for (int i = 0; i < count; i++) {
            float sliceLeft = (((i - 0.5f) / count) - 0.25f) * 360;
            float sliceRight = (((i + 0.5f) / count) - 0.25f) * 360;
            int color = selected == i ? ARGB.color(60, 63, 161, 191) : ARGB.color(64, 0, 0, 0);
            guiGraphics.submitGuiElementRenderState(new SkillSlice(
                    pose, bounds, centerX, centerY, radiusIn, radiusOut, sliceLeft, sliceRight, color));
        }
        if (selected != -1) {
            guiGraphics.centeredText(font, organs.get(selected).getHoverName(), centerX, (height - font.lineHeight) / 2, -1);
        }

        for (int i = 0; i < count; i++) {
            float angle1 = ((i / (float) count) - 0.25f) * 2 * (float) Math.PI;
            float posX = centerX - 8 + itemRadius * (float) Math.cos(angle1);
            float posY = centerY - 8 + itemRadius * (float) Math.sin(angle1);
            ItemStack itemStack = organs.get(i);
            if (itemStack != null) {
                guiGraphics.item(itemStack, (int) posX, (int) posY);
                guiGraphics.itemDecorations(font, itemStack, (int) posX, (int) posY);
            }
        }
    }

    private record SkillSlice(Matrix3x2f pose, ScreenRectangle bounds, float x, float y,
                              float innerRadius, float outerRadius, float startAngle, float endAngle,
                              int color) implements GuiElementRenderState {
        @Override
        public void buildVertices(VertexConsumer vertices) {
            int sections = Math.max(1, Mth.ceil((endAngle - startAngle) / 5.0F));
            float start = (float) Math.toRadians(startAngle);
            float step = (float) Math.toRadians(endAngle - startAngle) / sections;
            for (int i = 0; i < sections; i++) {
                vertex(vertices, start + i * step, outerRadius);
                vertex(vertices, start + i * step, innerRadius);
                vertex(vertices, start + (i + 1) * step, innerRadius);
                vertex(vertices, start + (i + 1) * step, outerRadius);
            }
        }

        private void vertex(VertexConsumer vertices, float angle, float radius) {
            vertices.addVertexWith2DPose(pose, x + radius * (float) Math.cos(angle),
                    y + radius * (float) Math.sin(angle)).setColor(color);
        }

        @Override
        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        @Override
        public TextureSetup textureSetup() {
            return TextureSetup.noTexture();
        }

        @Override
        public ScreenRectangle scissorArea() {
            return null;
        }
    }

    /**
     * meme
     */
    public void DVDRender(GuiGraphicsExtractor guiGraphics, float partialTick) {
        var poseStack = guiGraphics.pose();
        String DVD = "DVD";
        poseStack.pushMatrix();
        int textWidth = font.width(DVD) * 3;
        int textHeight = font.lineHeight * 3;
        if (dvdX + textWidth > width || dvdX < 0) {
            dvdXSpeed *= -1;
            dvdX = Math.max(0, Math.min(dvdX, width - textWidth));
        }
        if (dvdY + textHeight > height || dvdY < 0) {
            dvdYSpeed *= -1;
            dvdY = Math.max(0, Math.min(dvdY, height - textHeight));
        }
        dvdX += dvdXSpeed * partialTick;
        dvdY += dvdYSpeed * partialTick;
        poseStack.translate((float) dvdX, (float) dvdY);
        poseStack.scale(3, 3);
        guiGraphics.text(font, DVD, 0, 0, -1);
        poseStack.popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            changeSelectedSlot();
            onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int count = organs.size();
        if (count == 0) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        if (verticalAmount > 0) {
            focusedIndex = focusedIndex <= 0 ? count - 1 : focusedIndex - 1;
        } else if (verticalAmount < 0) {
            focusedIndex = focusedIndex >= count - 1 ? 0 : focusedIndex + 1;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        InputConstants.Key key = InputConstants.getKey(event);
        int count = organs.size();
        // 个人习惯，按e键也会关闭此界面
        if (minecraft.options.keyInventory.isActiveAndMatches(key)) {
            onClose();
            return true;
        }
        // 切换上一个技能
        if (KeyMappings.SKILL_PREV.isActiveAndMatches(key)) {
            if (count > 0) focusedIndex = focusedIndex <= 0 ? count - 1 : focusedIndex - 1;
            return true;
        }
        // 切换下一个技能
        if (KeyMappings.SKILL_NEXT.isActiveAndMatches(key)) {
            if (count > 0) focusedIndex = focusedIndex >= count - 1 ? 0 : focusedIndex + 1;
            return true;
        }
        // 确认选择
        if (KeyMappings.SKILL_CONFIRM.isActiveAndMatches(key)) {
            if (focusedIndex != -1) {
                selected = focusedIndex;
            }
            changeSelectedSlot();
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    /**
     * 根据选择区域，设置对应槽位索引
     */
    public void changeSelectedSlot() {
        if (selected != -1) {
            int slot = indices.get(selected);
            ChestCavityUtil.getData(minecraft.player).setSelectedSlot(slot);
        }
    }

    @Override
    public boolean isPauseScreen() {
        // 不暂停游戏
        return false;
    }
}
