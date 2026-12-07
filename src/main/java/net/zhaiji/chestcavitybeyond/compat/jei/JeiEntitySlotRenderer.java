package net.zhaiji.chestcavitybeyond.compat.jei;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * 在 JEI 页面槽位内渲染生物 3D 模型，尺寸按碰撞箱统一基准缩放，头部跟随鼠标转动
 */
public class JeiEntitySlotRenderer {
    /**
     * 在指定槽位区域内渲染生物模型。
     *
     * @param livingEntity 要渲染的生物
     * @param slotX        槽位左上角 X（相对 widget）
     * @param slotY        槽位左上角 Y（相对 widget）
     * @param slotSize     槽位边长
     * @param margin       槽位内边距
     * @param guiGraphics  绘图上下文
     * @param mouseX       鼠标 X（相对 widget，控制头部跟随转动）
     * @param mouseY       鼠标 Y（相对 widget）
     */
    public static void render(
        LivingEntity livingEntity,
        int slotX,
        int slotY,
        int slotSize,
        int margin,
        GuiGraphicsExtractor guiGraphics,
        double mouseX,
        double mouseY
    ) {
        EntityType<?> entityType = livingEntity.getType();
        EntityDimensions dimensions = entityType.getDimensions();
        float scale = calculateScale(dimensions, slotSize, margin);
        if (entityType == EntityType.ENDER_DRAGON) {
            scale *= 2F;
        }

        // GuiGraphicsExtractor.entity expects screen coordinates, including when JEI translates the GUI pose.
        ScreenRectangle bounds = new ScreenRectangle(slotX, slotY, slotSize, slotSize)
                .transformAxisAligned(guiGraphics.pose());
        float xAngle = (float) Math.atan((slotX + slotSize / 2.0 - mouseX) / 40.0);
        float yAngle = (float) Math.atan((slotY + slotSize / 2.0 - mouseY) / 40.0);
        scale *= Math.min(bounds.width(), bounds.height()) / (float) slotSize;

        boolean wasTouchingWater = livingEntity.wasTouchingWater;
        livingEntity.wasTouchingWater = true;
        try {
            InventoryScreen.renderEntityInInventoryFollowsAngle(guiGraphics,
                    bounds.left(), bounds.top(), bounds.right(), bounds.bottom(),
                    Math.max(1, Math.round(scale)), 0.0625F, xAngle, yAngle, livingEntity);
        } finally {
            livingEntity.wasTouchingWater = wasTouchingWater;
        }
    }

    /**
     * 计算实体的统一基准缩放倍数，使渲染大小与碰撞箱成正比，保留实体间相对大小差异。
     * <p>
     * 以玩家高度 1.8 米为参考占槽位可用空间的 75%，使用 0.8 次方指数曲线压缩大小范围，
     * 让小实体不至于太小、大实体不至于缩太狠，最小实体至少占 35%。
     */
    private static float calculateScale(EntityDimensions dimensions, int slotSize, int margin) {
        int available = slotSize - margin * 2;

        float entityMaxDim = Math.max(dimensions.height(), dimensions.width());
        float normalizedSize = entityMaxDim / 1.8F;
        float compressed = (float) Math.pow(normalizedSize, 0.8);
        float targetRenderSize = compressed * (available * 0.75F);

        float minSize = available * 0.35F;
        float clampedSize = Math.clamp(targetRenderSize, minSize, available);
        return clampedSize / entityMaxDim;
    }
}
