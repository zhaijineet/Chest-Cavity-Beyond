package net.zhaiji.chestcavitybeyond.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyondServerConfig;
import net.zhaiji.chestcavitybeyond.client.manager.ClientJukeboxManager;
import net.zhaiji.chestcavitybeyond.client.sound.PortableJukeboxSoundInstance;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;

import java.util.List;

/**
 * 从客户端 Mixin 中提取的业务逻辑，与服务端代码分离避免类加载崩溃
 */
public class MixinClientUtil {
    public static List<Vec3> extractCrystalBeams(EndCrystal crystal, float partialTicks) {
        Vec3 origin = crystal.getPosition(partialTicks);
        return crystal.level().getEntitiesOfClass(
                LivingEntity.class,
                crystal.getBoundingBox().inflate(ChestCavityBeyondServerConfig.CRYSTAL_EFFECT_SEARCH_RANGE.get()),
                entity -> !(entity instanceof EnderDragon)
                        && entity.getAttributeValue(InitAttribute.CRYSTALLIZATION) > 0
        ).stream().map(entity -> entity.getPosition(partialTicks).add(0, -0.9, 0).subtract(origin)).toList();
    }

    public static void submitCrystalBeams(EndCrystalRenderState state, List<Vec3> offsets, PoseStack pose, SubmitNodeCollector collector) {
        float crystalY = EndCrystalRenderer.getY(state.ageInTicks);
        for (Vec3 offset : offsets) {
            pose.pushPose();
            pose.translate(offset);
            EnderDragonRenderer.submitCrystalBeams((float) -offset.x, crystalY - (float) offset.y,
                    (float) -offset.z, state.ageInTicks, pose, collector, state.lightCoords);
            pose.popPose();
        }
    }

    /**
     * 判断指定实体附近是否有正在发声的便携唱片机。
     */
    public static boolean hasAudiblePortableJukeboxNearby(LivingEntity entity) {
        return ClientJukeboxManager.hasAudibleInstanceNearby(entity, PortableJukeboxSoundInstance.PARROT_NOTIFY_RANGE);
    }
}
