package net.zhaiji.chestcavitybeyond.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.Vec3;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.client.util.MixinClientUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EndCrystalRenderer.class)
public abstract class EndCrystalRendererMixin {
    @Unique
    private static final ContextKey<List<Vec3>> CRYSTAL_BEAMS = new ContextKey<>(ChestCavityBeyond.of("crystal_beams"));

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;F)V", at = @At("RETURN"))
    private void chestCavityBeyond$extractBeams(EndCrystal crystal, EndCrystalRenderState state, float partialTicks, CallbackInfo ci) {
        state.setRenderData(CRYSTAL_BEAMS, MixinClientUtil.extractCrystalBeams(crystal, partialTicks));
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/EndCrystalRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"))
    private void chestCavityBeyond$submitBeams(EndCrystalRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        MixinClientUtil.submitCrystalBeams(state, state.getRenderDataOrDefault(CRYSTAL_BEAMS, List.of()), pose, collector);
    }
}
