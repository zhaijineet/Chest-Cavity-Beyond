package net.zhaiji.chestcavitybeyond.event;

import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.biome.BiomeManager;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyondServerConfig;
import net.zhaiji.chestcavitybeyond.api.TargetResolver;
import net.zhaiji.chestcavitybeyond.api.capability.Organ;
import net.zhaiji.chestcavitybeyond.api.event.ChestCavityRegisterCompletedEvent;
import net.zhaiji.chestcavitybeyond.api.event.ChestCavityRegisterEvent;
import net.zhaiji.chestcavitybeyond.api.event.OrganConversionEvent;
import net.zhaiji.chestcavitybeyond.api.event.OrganRegisterCompletedEvent;
import net.zhaiji.chestcavitybeyond.api.event.OrganRegisterEvent;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.command.ChestCavityCommand;
import net.zhaiji.chestcavitybeyond.compat.CompatChestCavityManager;
import net.zhaiji.chestcavitybeyond.entity.goal.UseOrganSkillGoal;
import net.zhaiji.chestcavitybeyond.manager.AttributeDisplayManager;
import net.zhaiji.chestcavitybeyond.manager.CapabilityManager;
import net.zhaiji.chestcavitybeyond.manager.ChestCavityTypeManager;
import net.zhaiji.chestcavitybeyond.manager.ItemTagManager;
import net.zhaiji.chestcavitybeyond.manager.JukeboxSongEffectManager;
import net.zhaiji.chestcavitybeyond.manager.OrganManager;
import net.zhaiji.chestcavitybeyond.mixinapi.IMobEffectInstance;
import net.zhaiji.chestcavitybeyond.register.InitAttachmentType;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;
import net.zhaiji.chestcavitybeyond.register.InitDamageType;
import net.zhaiji.chestcavitybeyond.register.InitItem;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;
import net.zhaiji.chestcavitybeyond.util.GoalSkillUtil;
import net.zhaiji.chestcavitybeyond.util.MathUtil;
import net.zhaiji.chestcavitybeyond.util.OrganAttributeUtil;
import net.zhaiji.chestcavitybeyond.util.OrganSkillUtil;
import net.zhaiji.chestcavitybeyond.util.PlayerSkillUtil;
import net.zhaiji.chestcavitybeyond.util.RespawnSafetyUtil;

public class CommonEventHandler {
    /**
     * 为物品注册器官capability
     *
     * @param event 注册capability事件
     */
    public static void handlerRegisterCapabilitiesEvent(RegisterCapabilitiesEvent event) {
        OrganManager.getRegistry().forEach((item, organ) -> {
            event.registerItem(CapabilityManager.ORGAN, (itemStack, context) -> organ, item);
        });
    }

    /**
     * 注册酿造台配方
     *
     * @param event 注册酿造配方事件
     */
    public static void handlerRegisterBrewingRecipesEvent(RegisterBrewingRecipesEvent event) {
        // 恶魂之泪 + 毒腺 → 炼金腺
        event.getBuilder().addRecipe(
            Ingredient.of(InitItem.VENOM_GLAND.get()),
            Ingredient.of(Items.GHAST_TEAR),
            InitItem.ALCHEMIST_GLAND.get().getDefaultInstance()
        );
    }

    /**
     * 注册器官
     * <p>
     * 在此阶段注册为已有物品添加器官能力，并触发器官注册事件供外部模组使用。
     *
     * @param event FML常规设置事件
     */
    public static void handlerFMLCommonSetupEvent(FMLCommonSetupEvent event) {
        // 下界之星器官注册
        Organ.builder(Items.NETHER_STAR)
            .addValueAttribute(InitAttribute.HEALTH, 4.5)
            .skill(PlayerSkillUtil::witherSkull)
            .cooldown(20 * 3)
            .goalSkill(GoalSkillUtil.netherStarGoalSkill())
            .build();

        ModLoader.postEvent(new OrganRegisterEvent());
        ModLoader.postEvent(new OrganRegisterCompletedEvent());
    }

    // 服务器启动时建立确定性的唱片效果映射。
    public static void handlerServerStartedEvent(ServerStartedEvent event) {
        JukeboxSongEffectManager.setSeed(BiomeManager.obfuscateSeed(event.getServer().overworld().getSeed()));
    }

    // 玩家登入时同步映射种子。
    public static void handlerPlayerEvent$PlayerLoggedInEvent(PlayerEvent.PlayerLoggedInEvent event) {
        JukeboxSongEffectManager.sendPlayerSeed(event.getEntity());
    }

    /**
     * 注册实体类型关联胸腔类型
     *
     * @param event FML完成事件
     */
    public static void handlerFMLLoadCompleteEvent(FMLLoadCompleteEvent event) {
        // 人类
        ChestCavityTypeManager.registerEntity(EntityType.PLAYER, ChestCavityTypeManager.HUMAN);
        ChestCavityTypeManager.registerEntity(EntityType.VILLAGER, ChestCavityTypeManager.HUMAN);
        ChestCavityTypeManager.registerEntity(EntityType.WANDERING_TRADER, ChestCavityTypeManager.HUMAN);
        ChestCavityTypeManager.registerEntity(EntityType.ILLUSIONER, ChestCavityTypeManager.HUMAN);
        ChestCavityTypeManager.registerEntity(EntityType.EVOKER, ChestCavityTypeManager.HUMAN);
        ChestCavityTypeManager.registerEntity(EntityType.VINDICATOR, ChestCavityTypeManager.HUMAN);
        ChestCavityTypeManager.registerEntity(EntityType.PILLAGER, ChestCavityTypeManager.HUMAN);
        // 女巫
        ChestCavityTypeManager.registerEntity(EntityType.WITCH, ChestCavityTypeManager.WITCH);
        // 食草生物1型
        ChestCavityTypeManager.registerEntity(EntityType.DONKEY, ChestCavityTypeManager.HERBIVORE1);
        ChestCavityTypeManager.registerEntity(EntityType.MULE, ChestCavityTypeManager.HERBIVORE1);
        // 食草生物3型
        ChestCavityTypeManager.registerEntity(EntityType.COW, ChestCavityTypeManager.HERBIVORE3);
        ChestCavityTypeManager.registerEntity(EntityType.SHEEP, ChestCavityTypeManager.HERBIVORE3);
        // 哞菇
        ChestCavityTypeManager.registerEntity(EntityType.MOOSHROOM, ChestCavityTypeManager.MOOSHROOM);
        // 食肉动物
        ChestCavityTypeManager.registerEntity(EntityType.WOLF, ChestCavityTypeManager.CARNIVORE);
        // 劫掠兽
        ChestCavityTypeManager.registerEntity(EntityType.RAVAGER, ChestCavityTypeManager.RAVAGER);
        // 动物
        ChestCavityTypeManager.registerEntity(EntityType.PIG, ChestCavityTypeManager.ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.CAMEL, ChestCavityTypeManager.ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.PANDA, ChestCavityTypeManager.ANIMAL);
        // 力量型动物
        ChestCavityTypeManager.registerEntity(EntityType.POLAR_BEAR, ChestCavityTypeManager.BRUTE_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.SNIFFER, ChestCavityTypeManager.BRUTE_ANIMAL);
        // 疣猪兽
        ChestCavityTypeManager.registerEntity(EntityType.HOGLIN, ChestCavityTypeManager.HOGLIN);
        // 速度型动物
        ChestCavityTypeManager.registerEntity(EntityType.HORSE, ChestCavityTypeManager.SWIFT_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.CAT, ChestCavityTypeManager.SWIFT_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.OCELOT, ChestCavityTypeManager.SWIFT_ANIMAL);
        // 弹跳型动物
        ChestCavityTypeManager.registerEntity(EntityType.GOAT, ChestCavityTypeManager.LEAPING_ANIMAL);
        // 海龟
        ChestCavityTypeManager.registerEntity(EntityType.TURTLE, ChestCavityTypeManager.TURTLE);
        // 兔子
        ChestCavityTypeManager.registerEntity(EntityType.RABBIT, ChestCavityTypeManager.RABBIT);
        // 小型食肉动物
        ChestCavityTypeManager.registerEntity(EntityType.FOX, ChestCavityTypeManager.SMALL_CARNIVORE);
        // 羊驼
        ChestCavityTypeManager.registerEntity(EntityType.LLAMA, ChestCavityTypeManager.LLAMA);
        ChestCavityTypeManager.registerEntity(EntityType.TRADER_LLAMA, ChestCavityTypeManager.LLAMA);
        // 小型动物
        ChestCavityTypeManager.registerEntity(EntityType.CHICKEN, ChestCavityTypeManager.SMALL_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.PARROT, ChestCavityTypeManager.SMALL_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.BAT, ChestCavityTypeManager.SMALL_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.ALLAY, ChestCavityTypeManager.SMALL_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.VEX, ChestCavityTypeManager.SMALL_ANIMAL);
        ChestCavityTypeManager.registerEntity(EntityType.ARMADILLO, ChestCavityTypeManager.SMALL_ANIMAL);
        // 美西螈
        ChestCavityTypeManager.registerEntity(EntityType.AXOLOTL, ChestCavityTypeManager.AQUATIC);
        // 抗火生物
        ChestCavityTypeManager.registerEntity(EntityType.PIGLIN, ChestCavityTypeManager.FIREPROOF);
        // 玄武岩生物
        ChestCavityTypeManager.registerEntity(EntityType.PIGLIN_BRUTE, ChestCavityTypeManager.BASALT);
        // 炽足兽
        ChestCavityTypeManager.registerEntity(EntityType.STRIDER, ChestCavityTypeManager.STRIDER);
        // 水生生物
        ChestCavityTypeManager.registerEntity(EntityType.SQUID, ChestCavityTypeManager.AQUATIC);
        ChestCavityTypeManager.registerEntity(EntityType.GLOW_SQUID, ChestCavityTypeManager.AQUATIC);
        // 守卫者
        ChestCavityTypeManager.registerEntity(EntityType.GUARDIAN, ChestCavityTypeManager.GUARDIAN);
        // 远古守卫者
        ChestCavityTypeManager.registerEntity(EntityType.ELDER_GUARDIAN, ChestCavityTypeManager.ELDER_GUARDIAN);
        // 海豚
        ChestCavityTypeManager.registerEntity(EntityType.DOLPHIN, ChestCavityTypeManager.DOLPHIN);
        // 鱼类
        ChestCavityTypeManager.registerEntity(EntityType.COD, ChestCavityTypeManager.SMALL_FISH);
        ChestCavityTypeManager.registerEntity(EntityType.SALMON, ChestCavityTypeManager.SMALL_FISH);
        ChestCavityTypeManager.registerEntity(EntityType.PUFFERFISH, ChestCavityTypeManager.SMALL_FISH);
        ChestCavityTypeManager.registerEntity(EntityType.TROPICAL_FISH, ChestCavityTypeManager.SMALL_FISH);
        // 青蛙
        ChestCavityTypeManager.registerEntity(EntityType.FROG, ChestCavityTypeManager.FROG);
        // 蝌蚪
        ChestCavityTypeManager.registerEntity(EntityType.TADPOLE, ChestCavityTypeManager.SMALL_AQUATIC);
        // 亡灵
        ChestCavityTypeManager.registerEntity(EntityType.ZOMBIE, ChestCavityTypeManager.UNDEAD);
        ChestCavityTypeManager.registerEntity(EntityType.HUSK, ChestCavityTypeManager.UNDEAD);
        ChestCavityTypeManager.registerEntity(EntityType.DROWNED, ChestCavityTypeManager.UNDEAD);
        ChestCavityTypeManager.registerEntity(EntityType.ZOMBIE_HORSE, ChestCavityTypeManager.UNDEAD);
        ChestCavityTypeManager.registerEntity(EntityType.PHANTOM, ChestCavityTypeManager.UNDEAD);
        ChestCavityTypeManager.registerEntity(EntityType.ZOMBIE_VILLAGER, ChestCavityTypeManager.UNDEAD);
        ChestCavityTypeManager.registerEntity(EntityType.ZOMBIFIED_PIGLIN, ChestCavityTypeManager.UNDEAD);
        ChestCavityTypeManager.registerEntity(EntityType.ZOGLIN, ChestCavityTypeManager.UNDEAD);
        // 骷髅
        ChestCavityTypeManager.registerEntity(EntityType.SKELETON, ChestCavityTypeManager.SKELETON);
        ChestCavityTypeManager.registerEntity(EntityType.SKELETON_HORSE, ChestCavityTypeManager.SKELETON);
        ChestCavityTypeManager.registerEntity(EntityType.STRAY, ChestCavityTypeManager.SKELETON);
        ChestCavityTypeManager.registerEntity(EntityType.BOGGED, ChestCavityTypeManager.SKELETON);
        // 史莱姆
        ChestCavityTypeManager.registerEntity(EntityType.SLIME, ChestCavityTypeManager.SLIME);
        // 岩浆怪
        ChestCavityTypeManager.registerEntity(EntityType.MAGMA_CUBE, ChestCavityTypeManager.MAGMA_CUBE);
        // 节肢生物
        ChestCavityTypeManager.registerEntity(EntityType.SILVERFISH, ChestCavityTypeManager.ARTHROPOD);
        ChestCavityTypeManager.registerEntity(EntityType.ENDERMITE, ChestCavityTypeManager.ARTHROPOD);
        ChestCavityTypeManager.registerEntity(EntityType.BEE, ChestCavityTypeManager.ARTHROPOD);
        // 蜘蛛
        ChestCavityTypeManager.registerEntity(EntityType.SPIDER, ChestCavityTypeManager.SPIDER);
        // 洞穴蜘蛛
        ChestCavityTypeManager.registerEntity(EntityType.CAVE_SPIDER, ChestCavityTypeManager.CAVE_SPIDER);
        // 末影生物
        ChestCavityTypeManager.registerEntity(EntityType.ENDERMAN, ChestCavityTypeManager.ENDER);
        // 末影龙
        ChestCavityTypeManager.registerEntity(EntityType.ENDER_DRAGON, ChestCavityTypeManager.ENDER_DRAGON);
        // 烈焰人
        ChestCavityTypeManager.registerEntity(EntityType.BLAZE, ChestCavityTypeManager.BLAZE);
        // 恶魂
        ChestCavityTypeManager.registerEntity(EntityType.GHAST, ChestCavityTypeManager.GHAST);
        // 凋零骷髅
        ChestCavityTypeManager.registerEntity(EntityType.WITHER_SKELETON, ChestCavityTypeManager.WITHER_SKELETON);
        // 凋灵
        ChestCavityTypeManager.registerEntity(EntityType.WITHER, ChestCavityTypeManager.WITHER);
        // 苦力怕
        ChestCavityTypeManager.registerEntity(EntityType.CREEPER, ChestCavityTypeManager.CREEPER);
        // 潜影贝
        ChestCavityTypeManager.registerEntity(EntityType.SHULKER, ChestCavityTypeManager.SHULKER);
        // 旋风人
        ChestCavityTypeManager.registerEntity(EntityType.BREEZE, ChestCavityTypeManager.BREEZE);
        // 监守者
        ChestCavityTypeManager.registerEntity(EntityType.WARDEN, ChestCavityTypeManager.WARDEN);
        // 铁傀儡
        ChestCavityTypeManager.registerEntity(EntityType.IRON_GOLEM, ChestCavityTypeManager.IRON_GOLEM);
        // 雪傀儡
        ChestCavityTypeManager.registerEntity(EntityType.SNOW_GOLEM, ChestCavityTypeManager.SNOW_GOLEM);
        // 盔甲架
        ChestCavityTypeManager.registerEntity(EntityType.ARMOR_STAND, ChestCavityTypeManager.ARMOR_STAND);

        // 第三方模组胸腔类型兼容注册
        CompatChestCavityManager.register();

        ModLoader.postEvent(new ChestCavityRegisterEvent());

        ItemTagManager.sort();
        AttributeDisplayManager.sort();

        ModLoader.postEvent(new ChestCavityRegisterCompletedEvent());
    }

    /**
     * 实体加入世界时附加胸腔数据，未初始化的实体（含存档中途加入 mod 的存量生物）填充默认器官
     *
     * @param event 实体加入维度事件
     */
    public static void handlerEntityJoinLevelEvent(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel serverLevel) || !(event.getEntity() instanceof LivingEntity entity)) return;

        boolean loadedFromDisk = event.loadedFromDisk();
        Runnable initialize = () -> {
            if (entity.isRemoved() || entity.level() != serverLevel) return;

            // 无胸腔数据或数据未初始化的实体（含存档中途加入 mod 的存量生物）填充默认器官
            ChestCavityData data = entity.getData(InitAttachmentType.CHEST_CAVITY);
            data.init();
            if (loadedFromDisk) {
                // 从磁盘加载的实体不会重算属性，chest_cavity_scale 修饰符随 NBT 恢复旧值，需按当前配置刷新
                OrganAttributeUtil.updateScale(data);
            }
            // Goal 注入对所有 Mob 执行（含从存档加载的，因 goalSelector 不序列化）
            if (entity instanceof Mob mob) {
                UseOrganSkillGoal skillGoal = mob.goalSelector.getAvailableGoals().stream()
                    .filter(wrapped -> wrapped.getGoal() instanceof UseOrganSkillGoal)
                    .map(wrapped -> (UseOrganSkillGoal) wrapped.getGoal())
                    .findFirst()
                    .orElse(null);
                if (skillGoal == null) {
                    skillGoal = new UseOrganSkillGoal(mob);
                    mob.goalSelector.addGoal(3, skillGoal);
                }
                data.setSkillGoal(skillGoal);
            }
        };

        MinecraftServer server = serverLevel.getServer();
        if (server.isSameThread()) {
            initialize.run();
        } else {
            server.execute(initialize);
        }
    }

    /**
     * 为所有实体添加默认初始化器官属性
     *
     * @param event 实体属性初始化事件
     */
    public static void handlerEntityAttributeModificationEvent(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(entityType -> {
            InitAttribute.ATTRIBUTE.getEntries().forEach(attribute -> {
                event.add(entityType, attribute);
            });
        });
    }

    /**
     * 重置玩家器官属性，并为缺失关键器官的玩家补充最低限度的器官以避免反复死亡
     *
     * @param event 玩家重生事件
     */
    public static void handlerPlayerEvent$PlayerRespawnEvent(PlayerEvent.PlayerRespawnEvent event) {
        ChestCavityData data = ChestCavityUtil.getData(event.getEntity());
        data.initAttributeModifier();
        if (event.getEntity() instanceof ServerPlayer player) {
            RespawnSafetyUtil.ensureVitalOrgans(player, data);
        }
    }

    /**
     * 开胸器打开生物胸腔 / 生物分析仪查看属性
     * <p>
     * 拦截不带命中位置的普通实体交互（interact 路径），
     * </p>
     *
     * @param event 玩家交互实体事件
     */
    public static void handlerPlayerInteractEvent$EntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (ChestCavityUtil.shouldCancelEntityInteract(event.getEntity(), event.getHand(), event.getTarget())) {
            event.setCanceled(true);
        }
    }

    /**
     * 开胸器打开生物胸腔 / 生物分析仪查看属性 / 器官被动交互
     * <p>
     * 拦截带命中位置的精确实体交互（interactAt 路径）。优先处理开胸器/分析仪取消；
     * 之后遍历所有器官的 interact 回调，框架根据回调中是否标记 consume 统一处理事件取消。
     * </p>
     *
     * @param event 玩家交互实体事件（带命中位置）
     */
    public static void handlerPlayerInteractEvent$EntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (ChestCavityUtil.shouldCancelEntityInteract(event.getEntity(), event.getHand(), event.getTarget())) {
            event.setCanceled(true);
            return;
        }
        // 遍历器官被动交互回调（使用 TargetResolver 解析多碰撞箱部件）
        if (!(TargetResolver.resolve(event.getTarget()) instanceof LivingEntity target)) return;
        ChestCavityData data = ChestCavityUtil.getData(target);
        ChestCavityUtil.interact(data, event.getEntity(), event.getHand(), event);
    }

    /**
     * 应用实体解毒效率和凋零化的更改
     *
     * @param event 效果能否适用事件
     */
    public static void handlerMobEffectEvent$Applicable(MobEffectEvent.Applicable event) {
        if (event.getEntity().level().isClientSide()) return;
        ChestCavityData data = ChestCavityUtil.getData(event.getEntity());
        double detoxification = data.getDifferenceValue(InitAttribute.DETOXIFICATION);
        double withered = data.getDifferenceValue(InitAttribute.WITHERED);
        if (detoxification == 0 && withered == 0) return;
        MobEffectInstance instance = event.getEffectInstance();
        if (!(instance instanceof IMobEffectInstance mobEffectInstance)
            || !mobEffectInstance.isHarmful()
            || instance.getEffect().value().isInstantenous()) {
            return;
        }
        double witheredDurationScale = instance.is(MobEffects.WITHER)
                                       ? MathUtil.getSquareRootInverseScale(withered)
                                       : 1;
        double durationScale = MathUtil.getSquareRootInverseScale(detoxification) * witheredDurationScale;
        int originalDuration = instance.getDuration();
        int reducedDuration = instance.mapDuration(duration -> (int) (duration * durationScale));
        if (reducedDuration == originalDuration) return;
        if (reducedDuration < originalDuration && reducedDuration <= ChestCavityBeyondServerConfig.DETOXIFICATION_IMMUNITY_DURATION_THRESHOLD.get()) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            return;
        }
        mobEffectInstance.setDuration(duration -> reducedDuration, event.getEntity());
    }

    /**
     * 应用弹射物闪避效果、无重力取消伤害
     *
     * @param event 实体即将受伤事件
     */
    public static void handlerLivingIncomingDamageEvent(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        ChestCavityData data = ChestCavityUtil.getData(entity);
        // 触发攻击者的attack回调
        DamageSource source = event.getSource();
        LivingEntity attacker = source.getEntity() instanceof LivingEntity attackerEntity
                                ? attackerEntity
                                : source.getDirectEntity() instanceof LivingEntity directEntity
                                  ? directEntity
                                  : null;
        // 开胸手术伤害跳过攻击者器官的 attack 回调，避免固定伤害被增伤器官异常放大导致杀死目标生物
        if (attacker != null && !source.is(InitDamageType.OPEN_CHEST)) {
            ChestCavityData attackerData = ChestCavityUtil.getData(attacker);
            ChestCavityUtil.attack(attackerData, entity, source, event.getContainer());
        }
        // 触发所有器官的incomingDamage效果
        ChestCavityUtil.incomingDamage(data, event);
        // 检查事件是否已被取消
        if (event.isCanceled()) return;
        // 阶梯式火焰免疫（恶魂被玩家反弹/发射的大型火球命中时放行）
        if (!OrganAttributeUtil.isPlayerFireballKillingGhast(entity, source) && source.is(DamageTypeTags.IS_FIRE)) {
            double fireResistance = data.getCurrentValue(InitAttribute.FIRE_RESISTANCE);
            if (OrganAttributeUtil.isFireImmune(fireResistance, source)) {
                if (fireResistance >= ChestCavityBeyondServerConfig.FIRE_IMMUNITY_FIRE.get()) {
                    entity.clearFire();
                }
                event.setCanceled(true);
                return;
            }
        }
        // 冰霜免疫
        if (source.is(DamageTypeTags.IS_FREEZING)) {
            double frostResistance = data.getCurrentValue(InitAttribute.FROST_RESISTANCE);
            if (OrganAttributeUtil.isFrostImmune(frostResistance, source)) {
                entity.setTicksFrozen(0);
                event.setCanceled(true);
                return;
            }
        }
        boolean isProjectile = source.is(DamageTypeTags.IS_PROJECTILE);
        boolean isWaterPotion = source.getDirectEntity() instanceof ThrownSplashPotion potion
                                && potion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
        // 注意：isDamageSourceBlocked 仅检测原版及使用原版格挡逻辑的盾牌格挡；
        // 其他 mod 若自定义格挡机制（绕过 isDamageSourceBlocked），此处检测可能失效。
        if ((isProjectile || isWaterPotion) && !wouldBlockDamage(entity, source, event.getAmount())) {
            double ender = data.getCurrentValue(InitAttribute.ENDER);
            if (data.getCurrentValue(InitAttribute.PROJECTILE_DODGE) > 0 && ender > 0) {
                OrganSkillUtil.randomTeleport(entity, ender);
                event.setCanceled(true);
                return;
            }
        }
        if (source.is(DamageTypeTags.IS_FALL) && entity.getAttributeValue(Attributes.GRAVITY) <= 0) {
            event.setCanceled(true);
        }
        // Mob 受伤时主动刷新 Goal 技能目标记忆
        if (attacker != null && attacker != entity && attacker.isAlive() && entity instanceof Mob mob) {
            UseOrganSkillGoal goal = ChestCavityUtil.getData(mob).getSkillGoal();
            if (goal != null) {
                goal.refreshTargetMemory(attacker, mob.tickCount);
            }
        }
    }

    /**
     * 触发所有器官的被治疗回调
     *
     * @param event 实体治疗事件
     */
    public static void handlerLivingHealEvent(LivingHealEvent event) {
        LivingEntity entity = event.getEntity();
        ChestCavityData data = ChestCavityUtil.getData(entity);
        ChestCavityUtil.heal(data, event);
    }

    /**
     * 应用实体防御属性的增减伤
     *
     * @param event 实体受伤前事件
     */
    public static void handlerLivingDamageEvent$Pre(LivingDamageEvent.Pre event) {
        LivingEntity entity = event.getEntity();
        ChestCavityData data = ChestCavityUtil.getData(entity);
        double damage = event.getNewDamage();
        DamageSource source = event.getSource();
        boolean flag = false;
        // 应用火焰伤害修改
        if (source.is(DamageTypeTags.IS_FIRE)) {
            double fireResistance = data.getCurrentValue(InitAttribute.FIRE_RESISTANCE);
            damage *= MathUtil.getAttenuationScale(damage, fireResistance);
            flag = true;
        }

        // 应用冰霜伤害修改
        if (source.is(DamageTypeTags.IS_FREEZING)) {
            double frostResistance = data.getCurrentValue(InitAttribute.FROST_RESISTANCE);
            damage *= MathUtil.getAttenuationScale(damage, frostResistance);
            flag = true;
        }

        // 应用溺水伤害修改
        if (source.is(DamageTypeTags.IS_DROWNING)) {
            double ender = data.getCurrentValue(InitAttribute.ENDER);
            if (ender > 0) OrganSkillUtil.randomTeleport(event.getEntity(), ender);
            flag = true;
        }

        LivingEntity attacker = source.getEntity() instanceof LivingEntity attackerEntity
                                ? attackerEntity
                                : source.getDirectEntity() instanceof LivingEntity directEntity
                                  ? directEntity
                                  : null;

        // 应用凋零化效果
        if (attacker != null) {
            ChestCavityData attackerData = ChestCavityUtil.getData(attacker);
            double withered = attackerData.getCurrentValue(InitAttribute.WITHERED);
            if (withered > 0) {
                int duration = (int) (40 * withered);
                int amplifier = 0;
                if (attackerData.hasOrgan(Items.NETHER_STAR)) {
                    duration += 200;
                    amplifier++;
                }
                entity.addEffect(new MobEffectInstance(MobEffects.WITHER, duration, amplifier), attacker);
            }
            double waterWeakness = attackerData.getDifferenceValue(InitAttribute.WATER_WEAKNESS);
            if (waterWeakness > 0 && attacker.isInWater()) {
                damage /= (1 + waterWeakness * 0.1);
            }
        }

        // 当以上伤害类型都未检测通过时，应用防御减伤
        // 这样对吗？应该对的，出问题再改
        if (!flag && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            double defense = data.getDifferenceValue(InitAttribute.DEFENSE);
            damage *= MathUtil.getAttenuationScale(damage, defense);
        }

        event.setNewDamage((float) damage);

        // 触发所有器官的hurt效果
        ChestCavityUtil.hurt(data, source, event.getContainer());
    }

    /**
     * 触发所有器官的受伤结算后回调
     *
     * @param event 实体受伤后事件
     */
    public static void handlerLivingDamageEvent$Post(LivingDamageEvent.Post event) {
        LivingEntity entity = event.getEntity();
        ChestCavityData data = ChestCavityUtil.getData(entity);
        ChestCavityUtil.afterHurt(data, event);
    }

    /**
     * 显示因开胸而死亡的生物的死亡信息
     *
     * @param event 实体死亡事件
     */
    public static void handlerLivingDeathEvent(LivingDeathEvent event) {
        DamageSource source = event.getSource();
        if (!source.is(InitDamageType.OPEN_CHEST)) return;
        LivingEntity entity = event.getEntity();
        if (source.getDirectEntity() instanceof ServerPlayer player && !(entity instanceof OwnableEntity ownable && ownable.getOwnerReference() != null)) {
            player.sendSystemMessage(source.getLocalizedDeathMessage(entity));
        }
    }

    /**
     * 实体转换时，在 attachment 拷贝前清理旧实体上所有器官的 remove 回调
     * <p>
     * 高优先级执行，确保在 NeoForge 拷贝 attachment 之前先清除 organAdded 产生的副作用。
     * </p>
     *
     * @param event 实体转换后事件
     */
    public static void handlerLivingConversionEvent$Post$Clean(LivingConversionEvent.Post event) {
        LivingEntity original = event.getEntity();
        ChestCavityData data = ChestCavityUtil.getData(original);
        for (int i = 0; i < data.getSlots(); i++) {
            ItemStack stack = data.getStackInSlot(i);
            if (!stack.isEmpty()) {
                ChestCavityUtil.organRemoved(data, i, stack);
            }
        }
    }

    /**
     * 处理实体转换时的器官转换
     * <p>
     * 先发布 {@link OrganConversionEvent.Pre}（可取消），若未取消则执行默认转换，
     * 再发布 {@link OrganConversionEvent.Post}。
     * </p>
     *
     * @param event 实体转换后事件
     */
    public static void handlerLivingConversionEvent$Post(LivingConversionEvent.Post event) {
        LivingEntity original = event.getEntity();
        LivingEntity outcome = event.getOutcome();
        ChestCavityData oldData = ChestCavityUtil.getData(original);
        ChestCavityData newData = ChestCavityUtil.getData(outcome);

        // Pre 事件（可取消）
        OrganConversionEvent.Pre preEvent = new OrganConversionEvent.Pre(original, outcome, oldData, newData);
        NeoForge.EVENT_BUS.post(preEvent);
        if (preEvent.isCanceled()) return;

        // 执行默认转换，以旧实体类型为转换源
        newData.convertOrgans(oldData.getType());

        // Post 事件
        NeoForge.EVENT_BUS.post(new OrganConversionEvent.Post(original, outcome, oldData, newData));
    }

    /**
     * 应用神经效率的挖掘速度改变
     *
     * @param event 玩家破坏速度事件
     */
    public static void handlerPlayerEvent$BreakSpeed(PlayerEvent.BreakSpeed event) {
        ChestCavityData data = ChestCavityUtil.getData(event.getEntity());
        double nerves = data.getDifferenceValue(InitAttribute.NERVES);
        if (nerves != 0) {
            double factor = 1 + MathUtil.getLog10Scale(nerves);
            double value = nerves > 0 ? factor : 1 / factor;
            event.setNewSpeed((float) (event.getOriginalSpeed() * value));
        }
        if (event.getEntity().isInWater()) {
            double waterWeakness = data.getDifferenceValue(InitAttribute.WATER_WEAKNESS);
            if (waterWeakness > 0) {
                event.setNewSpeed((float) (event.getNewSpeed() / (1 + waterWeakness * 0.1)));
            }
        }
    }

    /**
     * 应用胸腔Tick
     *
     * @param event 实体tick之后事件
     */
    public static void handlerEntityTickEvent$Post(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            ChestCavityUtil.getData(entity).tick();
        }
    }


    /**
     * @param event 注册命令事件
     */
    public static void handlerRegisterCommandsEvent(RegisterCommandsEvent event) {
        ChestCavityCommand.register(event.getDispatcher());
    }

    private static boolean wouldBlockDamage(LivingEntity entity, DamageSource source, float damage) {
        ItemStack blockingItem = entity.getItemBlockingWith();
        if (blockingItem == null || source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) {
            return false;
        }
        BlocksAttacks blocks = blockingItem.get(DataComponents.BLOCKS_ATTACKS);
        if (blocks == null) return false;
        Vec3 sourcePosition = source.getSourcePosition();
        if (sourcePosition == null) return false;
        Vec3 offset = sourcePosition.subtract(entity.position());
        Vec3 direction = new Vec3(offset.x, 0, offset.z).normalize();
        Vec3 view = Vec3.directionFromRotation(0, entity.getYHeadRot());
        return blocks.resolveBlockedDamage(source, damage, Math.acos(direction.dot(view))) > 0;
    }
}
