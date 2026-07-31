package net.zhaiji.chestcavitybeyond.client.event;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.zhaiji.chestcavitybeyond.api.TooltipsKeyContext;
import net.zhaiji.chestcavitybeyond.api.capability.Organ;
import net.zhaiji.chestcavitybeyond.api.client.task.IRenderTask;
import net.zhaiji.chestcavitybeyond.api.task.IChestCavityTask;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.client.key.KeyMappings;
import net.zhaiji.chestcavitybeyond.client.manager.ClientJukeboxManager;
import net.zhaiji.chestcavitybeyond.client.overlay.OrganSelectedOverlay;
import net.zhaiji.chestcavitybeyond.client.screen.ChestCavityScreen;
import net.zhaiji.chestcavitybeyond.client.screen.OrganSkillScreen;
import net.zhaiji.chestcavitybeyond.client.tooltip.ClientPortableJukeboxTooltip;
import net.zhaiji.chestcavitybeyond.client.util.ChestCavityClientUtil;
import net.zhaiji.chestcavitybeyond.compat.CompatManager;
import net.zhaiji.chestcavitybeyond.compat.jei.JeiCompat;
import net.zhaiji.chestcavitybeyond.inventory.tooltip.PortableJukeboxTooltip;
import net.zhaiji.chestcavitybeyond.item.PortableJukeboxItem;
import net.zhaiji.chestcavitybeyond.manager.JukeboxSongEffectManager;
import net.zhaiji.chestcavitybeyond.register.InitEntityType;
import net.zhaiji.chestcavitybeyond.register.InitItem;
import net.zhaiji.chestcavitybeyond.register.InitMenuType;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;
import net.zhaiji.chestcavitybeyond.util.TooltipUtil;

import java.util.Optional;

public class ClientEventHandler {
    /**
     * @param event 注册MenuScreen事件
     */
    public static void handlerRegisterMenuScreensEvent(RegisterMenuScreensEvent event) {
        event.register(InitMenuType.CHEST_CAVITY.get(), ChestCavityScreen::new);
    }

    /**
     * @param event 按键注册事件
     */
    public static void handlerRegisterKeyMappingsEvent(RegisterKeyMappingsEvent event) {
        event.register(KeyMappings.OPEN_SKILL_GUI);
        event.register(KeyMappings.USE_ORGAN_SKILL);
        event.register(KeyMappings.DESCEND_VEHICLE);
        event.register(KeyMappings.SKILL_PREV);
        event.register(KeyMappings.SKILL_NEXT);
        event.register(KeyMappings.SKILL_CONFIRM);
        KeyMappings.USE_SKILLS_MAPPINGS.forEach(event::register);
    }

    /**
     * @param event 注册实体渲染事件
     */
    public static void handlerEntityRenderersEvent$RegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(InitEntityType.THROWN_COBWEB.get(), ThrownItemRenderer::new);
    }

    public static void handlerRegisterClientTooltipComponentFactoriesEvent(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(PortableJukeboxTooltip.class, tooltip -> new ClientPortableJukeboxTooltip(tooltip.contents()));
    }

    /**
     * @param event 注册gui覆层事件
     */
    public static void handlerRegisterGuiLayersEvent(RegisterGuiLayersEvent event) {
        event.registerBelow(VanillaGuiLayers.HOTBAR, OrganSelectedOverlay.ORGAN_SELECTED, OrganSelectedOverlay::render);
    }

    /**
     * @param event 渲染Level阶段事件
     */
    public static void handlerRenderLevelStageEvent(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;
            MultiBufferSource multibuffersource = minecraft.renderBuffers().bufferSource();
            for (IChestCavityTask task : ChestCavityUtil.getData(player).getTasks()) {
                if (task instanceof IRenderTask rendererTask) {
                    rendererTask.render(
                        player,
                        event.getPartialTick().getGameTimeDeltaPartialTick(minecraft.level.tickRateManager().isEntityFrozen(player)),
                        event.getPoseStack(),
                        multibuffersource
                    );
                }
            }
        }
    }

    /**
     * 触发器官的工具提示
     *
     * @param event 物品工具提示事件
     */
    public static void handlerItemTooltipEvent(ItemTooltipEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        TooltipsKeyContext keyContext;
        // 物品检索没有玩家上下文时显示完整提示。
        if (player == null) {
            player = minecraft.player;
            keyContext = new TooltipsKeyContext(true, true);
        } else {
            keyContext = new TooltipsKeyContext(Screen.hasShiftDown(), Screen.hasControlDown());
        }

        // 唱片不是器官，需在此单独追加便携唱片机效果提示。
        if (JukeboxSongEffectManager.isSeedInitialized()
            && PortableJukeboxItem.isDisc(stack)
            && ChestCavityUtil.getData(player).hasOrgan(InitItem.PORTABLE_JUKEBOX.get())
            && event.getContext().registries() instanceof HolderLookup.Provider registries) {
            Optional<Holder<MobEffect>> discEffect = PortableJukeboxItem.getDiscEffect(registries, stack);
            if (discEffect.isEmpty()) {
                event.getToolTip().add(
                    Component.translatable(TooltipUtil.PREFIX + "portable_jukebox.no_effect")
                        .withStyle(ChatFormatting.DARK_GRAY)
                );
            } else {
                MobEffect mobEffect = discEffect.get().value();
                ChatFormatting color = mobEffect.getCategory() == MobEffectCategory.HARMFUL
                                       ? ChatFormatting.RED
                                       : ChatFormatting.BLUE;
                // 提示时长使用纯音乐时长，不包含播放尾部余量。
                int songLengthTicks = JukeboxSong.fromStack(registries, stack)
                    .map(song -> song.value().lengthInTicks())
                    .orElse(0);
                Component duration = MobEffectUtil.formatDuration(
                    new MobEffectInstance(discEffect.get(), songLengthTicks),
                    1.0F,
                    event.getContext().tickRate()
                );
                event.getToolTip().add(
                    Component.translatable(
                        TooltipUtil.PREFIX + "portable_jukebox.disc_effect",
                        Component.translatable(mobEffect.getDescriptionId()),
                        duration
                    ).withStyle(color)
                );
            }
        }

        Organ organ = ChestCavityUtil.getOrganCap(stack);
        if (organ == Organ.EMPTY) return;

        // JEI 胸腔类型页面专用逻辑
        if (CompatManager.JEI_LOADED && JeiCompat.handlerTooltip(
            organ,
            stack,
            event.getContext(),
            event.getToolTip(),
            event.getFlags()
        )) {
            return;
        }

        ChestCavityData data;
        if (minecraft.screen instanceof ChestCavityScreen screen) {
            data = screen.getMenu().getData();
        } else {
            data = ChestCavityUtil.getData(player);
        }

        // 通过引用匹配查找器官在胸腔中的槽位索引
        int index = -1;
        for (int i = 0; i < data.getSlots(); i++) {
            if (data.getStackInSlot(i) == stack) {
                index = i;
                break;
            }
        }

        organ.organTooltip(
            ChestCavityUtil.createContext(data, index, stack),
            keyContext,
            event.getContext(),
            event.getToolTip(),
            event.getFlags()
        );
    }

    /**
     * 设置自定义按键的功能
     *
     * @param event 鼠标按键输入事件
     */
    public static void handlerInputEvent$MouseButton$Pre(InputEvent.MouseButton.Pre event) {
        if (event.getAction() != InputConstants.PRESS) return;
        KeyMappings.customKeyTrigger(InputConstants.Type.MOUSE.getOrCreate(event.getButton()));
    }

    /**
     * 设置自定义按键的功能
     *
     * @param event 键盘按键输入事件
     */
    public static void handlerInputEvent$Key(InputEvent.Key event) {
        if (event.getAction() != InputConstants.PRESS) return;
        KeyMappings.customKeyTrigger(InputConstants.getKey(event.getKey(), event.getScanCode()));
    }

    // 退出世界时清理唱片效果和客户端音效状态。
    public static void handlerClientPlayerNetworkEvent$LoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        JukeboxSongEffectManager.clear();
        ClientJukeboxManager.clear();
    }

    // 维度切换时清理便携唱片机音效状态。
    public static void handlerLevelEvent$Unload(LevelEvent.Unload event) {
        ClientJukeboxManager.clear();
    }

    /**
     * 在打开OrganSkill界面时禁止渲染准星
     *
     * @param event 渲染界面图层前事件
     */
    public static void handlerRenderGuiLayerEvent$Pre(RenderGuiLayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof OrganSkillScreen && event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            event.setCanceled(true);
        }
    }

    /**
     * 为了在OrganSkill界面打开时也能够移动
     *
     * @param event 移动输入更新事件
     */
    public static void handlerMovementInputUpdateEvent(MovementInputUpdateEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        Input input = event.getInput();
        if (minecraft.screen instanceof OrganSkillScreen) {
            Options options = minecraft.options;
            // 按键检测
            input.up = ChestCavityClientUtil.isKeyDown(options.keyUp);
            input.down = ChestCavityClientUtil.isKeyDown(options.keyDown);
            input.left = ChestCavityClientUtil.isKeyDown(options.keyLeft);
            input.right = ChestCavityClientUtil.isKeyDown(options.keyRight);
            // 移动计算
            input.forwardImpulse = input.up == input.down ? 0.0F : (input.up ? 1.0F : -1.0F);
            input.leftImpulse = input.left == input.right ? 0.0F : (input.left ? 1.0F : -1.0F);
            input.jumping = ChestCavityClientUtil.isKeyDown(options.keyJump);
            input.shiftKeyDown = ChestCavityClientUtil.isKeyDown(options.keyShift);
            if (minecraft.player.isMovingSlowly()) {
                input.leftImpulse *= 0.3F;
                input.forwardImpulse *= 0.3F;
            }
        }
        // 无重力时，启用额外移动操控
        Player player = event.getEntity();
        LivingEntity entity = null;
        boolean isPlayer = false;
        // 检测需要操控的实体
        if (player.isPassenger() && player.getVehicle() instanceof LivingEntity vehicle) {
            entity = vehicle;
        } else if (!player.isPassenger()) {
            entity = player;
            isPlayer = true;
        }
        if (entity == null || entity.getAttributeValue(Attributes.GRAVITY) > 0) return;
        double speed = 0.05;
        if (input.jumping) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0, speed, 0));
        }
        if (isPlayer ? input.shiftKeyDown : ChestCavityClientUtil.isKeyDown(KeyMappings.DESCEND_VEHICLE)) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(0, -speed, 0));
        }
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(1, 0.8, 1));
    }
}
