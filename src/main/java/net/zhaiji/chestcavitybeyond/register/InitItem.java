package net.zhaiji.chestcavitybeyond.register;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.api.capability.Organ;
import net.zhaiji.chestcavitybeyond.item.BiologicalAnalyzerItem;
import net.zhaiji.chestcavitybeyond.item.ChestOpenerItem;
import net.zhaiji.chestcavitybeyond.item.PortableJukeboxItem;
import net.zhaiji.chestcavitybeyond.manager.DynamicTooltipsManager;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;
import net.zhaiji.chestcavitybeyond.util.GoalSkillUtil;
import net.zhaiji.chestcavitybeyond.util.OrganInteractUtil;
import net.zhaiji.chestcavitybeyond.util.OrganSkillUtil;
import net.zhaiji.chestcavitybeyond.util.PlayerSkillUtil;

import java.util.function.Supplier;

public class InitItem {

    public static final DeferredRegister<Item> ITEM = DeferredRegister.create(BuiltInRegistries.ITEM, ChestCavityBeyond.MOD_ID);
    private static Supplier<Item> registerOrgan(String name, Supplier<Organ.Builder> builder) {
        return ITEM.register(name, id -> builder.get()
                .properties(properties -> properties.setId(ResourceKey.create(Registries.ITEM, id)))
                .build());
    }

    // 开胸器
    public static final Supplier<Item> CHEST_OPENER = ITEM.register(
        "chest_opener",
        id -> new ChestOpenerItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1).enchantable(14))
    );

    // 生物分析仪
    public static final Supplier<Item> BIOLOGICAL_ANALYZER = ITEM.register(
        "biological_analyzer",
        id -> new BiologicalAnalyzerItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).stacksTo(1))
    );

    // 心脏
    public static final Supplier<Item> HEART = registerOrgan(
        "heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 1)
    );

    // 肺脏
    public static final Supplier<Item> LUNG = registerOrgan(
        "lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 1)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 1)
            .addValueAttribute(InitAttribute.ENDURANCE, 1)
    );

    // 脊柱
    public static final Supplier<Item> SPINE = registerOrgan(
        "spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 1)
            .addValueAttribute(InitAttribute.DEFENSE, 0.5)
    );

    // 胃
    public static final Supplier<Item> STOMACH = registerOrgan(
        "stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 1)
    );

    // 肠子
    public static final Supplier<Item> INTESTINE = registerOrgan(
        "intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 1)
    );

    // 肾脏
    public static final Supplier<Item> KIDNEY = registerOrgan(
        "kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 1)
    );

    // 脾脏
    public static final Supplier<Item> SPLEEN = registerOrgan(
        "spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 1)
    );

    // 肝脏
    public static final Supplier<Item> LIVER = registerOrgan(
        "liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 1)
    );

    // 阑尾
    public static final Supplier<Item> APPENDIX = registerOrgan(
        "appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 1)
    );

    // 肋骨
    public static final Supplier<Item> RIB = registerOrgan(
        "rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 1)
    );

    // 肌肉
    public static final Supplier<Item> MUSCLE = registerOrgan(
        "muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 1)
            .addValueAttribute(InitAttribute.SPEED, 1)
    );

    // 动物心脏
    public static final Supplier<Item> ANIMAL_HEART = registerOrgan(
        "animal_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 0.75)
    );

    // 动物肺脏
    public static final Supplier<Item> ANIMAL_LUNG = registerOrgan(
        "animal_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 0.75)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 0.75)
            .addValueAttribute(InitAttribute.ENDURANCE, 0.75)
    );

    // 动物脊柱
    public static final Supplier<Item> ANIMAL_SPINE = registerOrgan(
        "animal_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 0.75)
            .addValueAttribute(InitAttribute.DEFENSE, 0.375)
    );

    // 动物胃
    public static final Supplier<Item> ANIMAL_STOMACH = registerOrgan(
        "animal_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 0.75)
    );

    // 动物肠子
    public static final Supplier<Item> ANIMAL_INTESTINE = registerOrgan(
        "animal_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 0.75)
    );

    // 动物肾脏
    public static final Supplier<Item> ANIMAL_KIDNEY = registerOrgan(
        "animal_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 0.75)
    );

    // 动物脾脏
    public static final Supplier<Item> ANIMAL_SPLEEN = registerOrgan(
        "animal_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 0.75)
    );

    // 动物肝脏
    public static final Supplier<Item> ANIMAL_LIVER = registerOrgan(
        "animal_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 0.75)
    );

    // 动物阑尾
    public static final Supplier<Item> ANIMAL_APPENDIX = registerOrgan(
        "animal_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 0.75)
    );

    // 动物肋骨
    public static final Supplier<Item> ANIMAL_RIB = registerOrgan(
        "animal_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 0.75)
    );

    // 动物肌肉
    public static final Supplier<Item> ANIMAL_MUSCLE = registerOrgan(
        "animal_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.75)
            .addValueAttribute(InitAttribute.SPEED, 0.75)
    );

    // 小型动物心脏
    public static final Supplier<Item> SMALL_ANIMAL_HEART = registerOrgan(
        "small_animal_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 0.5)
    );

    // 小型动物肺脏
    public static final Supplier<Item> SMALL_ANIMAL_LUNG = registerOrgan(
        "small_animal_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 0.5)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 0.5)
            .addValueAttribute(InitAttribute.ENDURANCE, 0.5)
    );

    // 小型动物脊柱
    public static final Supplier<Item> SMALL_ANIMAL_SPINE = registerOrgan(
        "small_animal_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 0.5)
            .addValueAttribute(InitAttribute.DEFENSE, 0.375)
    );

    // 小型动物胃
    public static final Supplier<Item> SMALL_ANIMAL_STOMACH = registerOrgan(
        "small_animal_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 0.5)
    );

    // 小型动物肠子
    public static final Supplier<Item> SMALL_ANIMAL_INTESTINE = registerOrgan(
        "small_animal_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 0.5)
    );

    // 小型动物肾脏
    public static final Supplier<Item> SMALL_ANIMAL_KIDNEY = registerOrgan(
        "small_animal_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 0.5)
    );

    // 小型动物脾脏
    public static final Supplier<Item> SMALL_ANIMAL_SPLEEN = registerOrgan(
        "small_animal_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 0.5)
    );

    // 小型动物肝脏
    public static final Supplier<Item> SMALL_ANIMAL_LIVER = registerOrgan(
        "small_animal_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 0.5)
    );

    // 小型动物阑尾
    public static final Supplier<Item> SMALL_ANIMAL_APPENDIX = registerOrgan(
        "small_animal_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 0.5)
    );

    // 小型动物肋骨
    public static final Supplier<Item> SMALL_ANIMAL_RIB = registerOrgan(
        "small_animal_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 0.5)
    );

    // 小型动物肌肉
    public static final Supplier<Item> SMALL_ANIMAL_MUSCLE = registerOrgan(
        "small_animal_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.5)
            .addValueAttribute(InitAttribute.SPEED, 0.5)
    );

    // 鳃
    public static final Supplier<Item> GILL = registerOrgan(
        "gill",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.WATER_BREATH, 1)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 1)
            .addValueAttribute(InitAttribute.ENDURANCE, 1)
    );

    // 小型鳃
    public static final Supplier<Item> SMALL_GILL = registerOrgan(
        "small_gill",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.WATER_BREATH, 0.5)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 0.5)
            .addValueAttribute(InitAttribute.ENDURANCE, 0.5)
    );

    // 水生生物肌肉
    public static final Supplier<Item> AQUATIC_MUSCLE = registerOrgan(
        "aquatic_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 1)
            .addValueAttribute(InitAttribute.SPEED, 0.5)
            .baseMultipliedAttribute(NeoForgeMod.SWIM_SPEED, 0.1)
    );

    // 小型水生生物肌肉
    public static final Supplier<Item> SMALL_AQUATIC_MUSCLE = registerOrgan(
        "small_aquatic_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.5)
            .addValueAttribute(InitAttribute.SPEED, 0.25)
            .baseMultipliedAttribute(NeoForgeMod.SWIM_SPEED, 0.05)
    );

    // 鱼类脊柱
    public static final Supplier<Item> FISH_SPINE = registerOrgan(
        "fish_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 1)
    );

    // 小型鱼类脊柱
    public static final Supplier<Item> SMALL_FISH_SPINE = registerOrgan(
        "small_fish_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 0.5)
    );

    // 鱼骨
    public static final Supplier<Item> FISH_BONE = registerOrgan(
        "fish_bone",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 0.5)
    );

    // 细小鱼骨
    public static final Supplier<Item> SMALL_FISH_BONE = registerOrgan(
        "small_fish_bone",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 0.25)
    );

    // 鱼肠
    public static final Supplier<Item> FISH_INTESTINE = registerOrgan(
        "fish_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 1.25)
    );

    // 小型鱼肠
    public static final Supplier<Item> SMALL_FISH_INTESTINE = registerOrgan(
        "small_fish_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 1)
    );

    // 鱼类肌肉
    public static final Supplier<Item> FISH_MUSCLE = registerOrgan(
        "fish_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.75)
            .addValueAttribute(InitAttribute.SPEED, 0.25)
            .baseMultipliedAttribute(NeoForgeMod.SWIM_SPEED, 0.075)
    );

    // 小型鱼类肌肉
    public static final Supplier<Item> SMALL_FISH_MUSCLE = registerOrgan(
        "small_fish_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.25)
            .addValueAttribute(InitAttribute.SPEED, 0.25)
            .baseMultipliedAttribute(NeoForgeMod.SWIM_SPEED, 0.025)
    );

    // 盐水型心脏
    public static final Supplier<Item> SALTWATER_HEART = registerOrgan(
        "saltwater_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 2)
            .addValueAttribute(InitAttribute.WATER_BREATH, 0.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, -1)
    );

    // 盐水型肺脏
    public static final Supplier<Item> SALTWATER_LUNG = registerOrgan(
        "saltwater_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 2)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 2)
            .addValueAttribute(InitAttribute.ENDURANCE, 2)
            .addValueAttribute(InitAttribute.WATER_BREATH, 0.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, -1)
    );

    // 盐水型肌肉
    public static final Supplier<Item> SALTWATER_MUSCLE = registerOrgan(
        "saltwater_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 2)
            .addValueAttribute(InitAttribute.SPEED, 2)
            .baseMultipliedAttribute(NeoForgeMod.SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, -0.5)
    );

    // 抗火生物心脏
    public static final Supplier<Item> FIREPROOF_HEART = registerOrgan(
        "fireproof_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物肺脏
    public static final Supplier<Item> FIREPROOF_LUNG = registerOrgan(
        "fireproof_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 1.5)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 1.5)
            .addValueAttribute(InitAttribute.ENDURANCE, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物脊柱
    public static final Supplier<Item> FIREPROOF_SPINE = registerOrgan(
        "fireproof_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 1.5)
            .addValueAttribute(InitAttribute.DEFENSE, 0.75)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物胃
    public static final Supplier<Item> FIREPROOF_STOMACH = registerOrgan(
        "fireproof_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物肠子
    public static final Supplier<Item> FIREPROOF_INTESTINE = registerOrgan(
        "fireproof_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物肾脏
    public static final Supplier<Item> FIREPROOF_KIDNEY = registerOrgan(
        "fireproof_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物脾脏
    public static final Supplier<Item> FIREPROOF_SPLEEN = registerOrgan(
        "fireproof_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物肝脏
    public static final Supplier<Item> FIREPROOF_LIVER = registerOrgan(
        "fireproof_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物阑尾
    public static final Supplier<Item> FIREPROOF_APPENDIX = registerOrgan(
        "fireproof_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物肋骨
    public static final Supplier<Item> FIREPROOF_RIB = registerOrgan(
        "fireproof_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 抗火生物肌肉
    public static final Supplier<Item> FIREPROOF_MUSCLE = registerOrgan(
        "fireproof_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 1.5)
            .addValueAttribute(InitAttribute.SPEED, 1.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.05)
    );

    // 玄武岩心脏
    public static final Supplier<Item> BASALT_HEART = registerOrgan(
        "basalt_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩肺脏
    public static final Supplier<Item> BASALT_LUNG = registerOrgan(
        "basalt_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 2)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 2)
            .addValueAttribute(InitAttribute.ENDURANCE, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩脊柱
    public static final Supplier<Item> BASALT_SPINE = registerOrgan(
        "basalt_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 2)
            .addValueAttribute(InitAttribute.DEFENSE, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩胃
    public static final Supplier<Item> BASALT_STOMACH = registerOrgan(
        "basalt_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩肠子
    public static final Supplier<Item> BASALT_INTESTINE = registerOrgan(
        "basalt_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩肾脏
    public static final Supplier<Item> BASALT_KIDNEY = registerOrgan(
        "basalt_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩脾脏
    public static final Supplier<Item> BASALT_SPLEEN = registerOrgan(
        "basalt_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩肝脏
    public static final Supplier<Item> BASALT_LIVER = registerOrgan(
        "basalt_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩阑尾
    public static final Supplier<Item> BASALT_APPENDIX = registerOrgan(
        "basalt_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩肋骨
    public static final Supplier<Item> BASALT_RIB = registerOrgan(
        "basalt_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 玄武岩肌肉
    public static final Supplier<Item> BASALT_MUSCLE = registerOrgan(
        "basalt_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 2)
            .addValueAttribute(InitAttribute.SPEED, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(InitAttribute.LAVA_SWIM_SPEED, 0.1)
            .addValueAttribute(InitAttribute.WATER_WEAKNESS, 1)
    );

    // 末影心脏
    public static final Supplier<Item> ENDER_HEART = registerOrgan(
        "ender_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 2)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 1)
    );

    // 末影肺脏
    public static final Supplier<Item> ENDER_LUNG = registerOrgan(
        "ender_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 1.75)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 1.75)
            .addValueAttribute(InitAttribute.ENDURANCE, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 1)
    );

    // 末影脊柱
    public static final Supplier<Item> ENDER_SPINE = registerOrgan(
        "ender_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 1.75)
            .addValueAttribute(InitAttribute.DEFENSE, 0.875)
            .addValueAttribute(InitAttribute.PROJECTILE_DODGE, 1)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 1)
    );

    // 末影胃
    public static final Supplier<Item> ENDER_STOMACH = registerOrgan(
        "ender_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 1)
    );

    // 末影肠子
    public static final Supplier<Item> ENDER_INTESTINE = registerOrgan(
        "ender_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 1)
    );

    // 末影肾脏
    public static final Supplier<Item> ENDER_KIDNEY = registerOrgan(
        "ender_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 1)
    );

    // 末影脾脏
    public static final Supplier<Item> ENDER_SPLEEN = registerOrgan(
        "ender_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 1)
    );

    // 末影肝脏
    public static final Supplier<Item> ENDER_LIVER = registerOrgan(
        "ender_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 1)
    );

    // 末影阑尾
    public static final Supplier<Item> ENDER_APPENDIX = registerOrgan(
        "ender_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 1.75)
            .addValueAttribute(InitAttribute.ENDER, 8)
            .cooldown(8 * 20)
            .skill(PlayerSkillUtil::teleport)
            .goalSkill(GoalSkillUtil.enderAppendixGoalSkill())
    );

    // 末影肋骨
    public static final Supplier<Item> ENDER_RIB = registerOrgan(
        "ender_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 1.75)
    );

    // 末影肌肉
    public static final Supplier<Item> ENDER_MUSCLE = registerOrgan(
        "ender_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 1.75)
            .addValueAttribute(InitAttribute.SPEED, 1.75)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 1)
    );

    // 力量型肌肉
    public static final Supplier<Item> BRUTE_MUSCLE = registerOrgan(
        "brute_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 2)
            .addValueAttribute(InitAttribute.SPEED, 1)
    );

    // 速度型肌肉
    public static final Supplier<Item> SWIFT_MUSCLE = registerOrgan(
        "swift_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 1)
            .addValueAttribute(InitAttribute.SPEED, 2)
    );

    // 弹跳型肌肉
    public static final Supplier<Item> LEAPING_MUSCLE = registerOrgan(
        "leaping_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 1)
            .addValueAttribute(InitAttribute.SPEED, 1)
            .addValueAttribute(InitAttribute.LEAPING, 1)
    );

    // 小型弹跳型肌肉
    public static final Supplier<Item> SMALL_LEAPING_MUSCLE = registerOrgan(
        "small_leaping_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.5)
            .addValueAttribute(InitAttribute.SPEED, 0.5)
            .addValueAttribute(InitAttribute.LEAPING, 0.75)
    );

    // 食肉动物胃
    public static final Supplier<Item> CARNIVORE_STOMACH = registerOrgan(
        "carnivore_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_DIGESTION, 1.25)
            .addValueAttribute(InitAttribute.HERBIVOROUS_DIGESTION, 0.25)
    );

    // 小型食肉动物胃
    public static final Supplier<Item> SMALL_CARNIVORE_STOMACH = registerOrgan(
        "small_carnivore_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_DIGESTION, 0.75)
            .addValueAttribute(InitAttribute.HERBIVOROUS_DIGESTION, 0.25)
    );

    // 食肉动物肠子
    public static final Supplier<Item> CARNIVORE_INTESTINE = registerOrgan(
        "carnivore_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_NUTRITION, 1.25)
            .addValueAttribute(InitAttribute.HERBIVOROUS_NUTRITION, 0.25)
    );

    // 小型食肉动物肠子
    public static final Supplier<Item> SMALL_CARNIVORE_INTESTINE = registerOrgan(
        "small_carnivore_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_NUTRITION, 0.75)
            .addValueAttribute(InitAttribute.HERBIVOROUS_NUTRITION, 0.25)
    );

    // 食草动物胃
    public static final Supplier<Item> HERBIVORE_STOMACH = registerOrgan(
        "herbivore_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_DIGESTION, 0.25)
            .addValueAttribute(InitAttribute.HERBIVOROUS_DIGESTION, 1.25)
    );

    // 小型食草动物胃
    public static final Supplier<Item> SMALL_HERBIVORE_STOMACH = registerOrgan(
        "small_herbivore_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_DIGESTION, 0.25)
            .addValueAttribute(InitAttribute.HERBIVOROUS_DIGESTION, 0.75)
    );

    // 食草动物肠子
    public static final Supplier<Item> HERBIVORE_INTESTINE = registerOrgan(
        "herbivore_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_NUTRITION, 0.25)
            .addValueAttribute(InitAttribute.HERBIVOROUS_NUTRITION, 1.25)
    );

    // 小型食草动物肠子
    public static final Supplier<Item> SMALL_HERBIVORE_INTESTINE = registerOrgan(
        "small_herbivore_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_NUTRITION, 0.25)
            .addValueAttribute(InitAttribute.HERBIVOROUS_NUTRITION, 0.75)
    );

    // 食草动物瘤胃
    public static final Supplier<Item> HERBIVORE_RUMEN = registerOrgan(
        "herbivore_rumen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_DIGESTION, -0.5)
            .addValueAttribute(InitAttribute.HERBIVOROUS_DIGESTION, 1)
            .cooldown(2 * 20)
            .skill(PlayerSkillUtil::graze)
            .goalSkill(GoalSkillUtil.herbivoreRumenGoalSkill())
    );

    // 苦力怕阑尾
    public static final Supplier<Item> CREEPER_APPENDIX = registerOrgan(
        "creeper_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 3)
            .addValueAttribute(InitAttribute.EXPLOSIVE, 1)
            .cooldown(20 * 20)
            .skill(PlayerSkillUtil::explosion)
            .goalSkill(GoalSkillUtil.creeperAppendixGoalSkill())
    );

    // 苦力怕叶
    public static final Supplier<Item> CREEPER_LEAF = registerOrgan(
        "creeper_leaf",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.25)
            .addValueAttribute(InitAttribute.SPEED, 1)
            .addValueAttribute(InitAttribute.PHOTOSYNTHESIS, 1)
    );

    // 腐烂心脏
    public static final Supplier<Item> ROTTEN_HEART = registerOrgan(
        "rotten_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 0.5)
    );

    // 腐烂肺脏
    public static final Supplier<Item> ROTTEN_LUNG = registerOrgan(
        "rotten_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 0.5)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 0.5)
            .addValueAttribute(InitAttribute.ENDURANCE, 0.5)
    );

    // 腐烂脊柱
    public static final Supplier<Item> ROTTEN_SPINE = registerOrgan(
        "rotten_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 0.5)
            .addValueAttribute(InitAttribute.DEFENSE, 0.25)
    );

    // 腐烂胃
    public static final Supplier<Item> ROTTEN_STOMACH = registerOrgan(
        "rotten_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 0.5)
            .addValueAttribute(InitAttribute.SCAVENGER_DIGESTION, 1)
    );

    // 腐烂肠子
    public static final Supplier<Item> ROTTEN_INTESTINE = registerOrgan(
        "rotten_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 0.5)
            .addValueAttribute(InitAttribute.SCAVENGER_NUTRITION, 1)
    );

    // 腐烂肾脏
    public static final Supplier<Item> ROTTEN_KIDNEY = registerOrgan(
        "rotten_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 0.5)
    );

    // 腐烂脾脏
    public static final Supplier<Item> ROTTEN_SPLEEN = registerOrgan(
        "rotten_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 0.5)
    );

    // 腐烂肝脏
    public static final Supplier<Item> ROTTEN_LIVER = registerOrgan(
        "rotten_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 0.5)
    );

    // 腐烂阑尾
    public static final Supplier<Item> ROTTEN_APPENDIX = registerOrgan(
        "rotten_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 0.5)
    );

    // 腐烂肋骨
    public static final Supplier<Item> ROTTEN_RIB = registerOrgan(
        "rotten_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 0.5)
    );

    // 腐烂肌肉
    public static final Supplier<Item> ROTTEN_MUSCLE = registerOrgan(
        "rotten_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.5)
            .addValueAttribute(InitAttribute.SPEED, 0.5)
    );

    // 凋零脊柱
    public static final Supplier<Item> WITHERED_SPINE = registerOrgan(
        "withered_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 1)
            .addValueAttribute(InitAttribute.DEFENSE, 0.5)
            .addValueAttribute(InitAttribute.WITHERED, 1)
    );

    // 凋零肋骨
    public static final Supplier<Item> WITHERED_RIB = registerOrgan(
        "withered_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 1)
            .addValueAttribute(InitAttribute.WITHERED, 1)
    );

    // 扭曲灵魂沙
    public static final Supplier<Item> WRITHING_SOUL_SAND = registerOrgan(
        "writhing_soul_sand",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 3)
            .addValueAttribute(InitAttribute.SPEED, 3)
            .addValueAttribute(InitAttribute.WITHERED, 1)
    );

    // 傀儡核心
    public static final Supplier<Item> GOLEM_CORE = registerOrgan(
        "golem_core",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 3)
            .addValueAttribute(Attributes.KNOCKBACK_RESISTANCE, 1)
            .addValueAttribute(InitAttribute.SPEED, -2)
    );

    // 傀儡电缆
    public static final Supplier<Item> GOLEM_CABLE = registerOrgan(
        "golem_cable",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 0.5)
            .addValueAttribute(InitAttribute.DEFENSE, 1)
            .addValueAttribute(Attributes.KNOCKBACK_RESISTANCE, 1)
    );

    // 熔炉内核
    public static final Supplier<Item> INNER_FURNACE = registerOrgan(
        "inner_furnace",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 0.25)
            .addValueAttribute(InitAttribute.DEFENSE, 0.25)
            .addValueAttribute(InitAttribute.FURNACE_POWER, 1)
            .cooldown(20)
            .skill(PlayerSkillUtil::furnacePower)
            .tooltip(DynamicTooltipsManager.INNER_FURNACE_TOOLTIP)
    );

    // 活塞型肌肉
    public static final Supplier<Item> PISTON_MUSCLE = registerOrgan(
        "piston_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 2)
            .addValueAttribute(InitAttribute.SPEED, 0.5)
            .addValueAttribute(InitAttribute.LAUNCH, 1)
    );

    // 傀儡装甲板
    public static final Supplier<Item> GOLEM_ARMOR_PLATE = registerOrgan(
        "golem_armor_plate",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 2)
            .addValueAttribute(InitAttribute.IRON_REPAIR, 1)
            .addValueAttribute(InitAttribute.METABOLISM, -0.5)
            .cooldown(20)
            .skill(PlayerSkillUtil::ironRepair)
            .interact(OrganInteractUtil::ironRepair)
    );

    // 丝腺
    public static final Supplier<Item> SILK_GLAND = registerOrgan(
        "silk_gland",
        () -> Organ.builder()
            .addValueAttribute(Attributes.ENTITY_INTERACTION_RANGE, 1)
            .addValueAttribute(Attributes.BLOCK_INTERACTION_RANGE, 1)
            .cooldown(4 * 20)
            .skill(PlayerSkillUtil::silk)
            .goalSkill(GoalSkillUtil.silkGlandGoalSkill())
    );

    // 毒腺
    public static final Supplier<Item> VENOM_GLAND = registerOrgan(
        "venom_gland",
        () -> Organ.builder(
                properties -> new Item(
                    properties
                        .component(
                            DataComponents.POTION_CONTENTS,
                            ChestCavityUtil.calculatePotionContents(Potions.POISON.value().getEffects())
                        )
                ) {
                    @Override
                    public void appendHoverText(
                        ItemStack stack,
                        TooltipContext context,
                        TooltipDisplay display,
                        Consumer<Component> tooltipComponents,
                        TooltipFlag tooltipFlag
                    ) {
                        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
                        PotionContents potioncontents = stack.get(DataComponents.POTION_CONTENTS);
                        if (potioncontents != null) {
                            PotionContents.addPotionTooltip(potioncontents.getAllEffects(), tooltipComponents, 1.0F, context.tickRate());
                        }
                    }

                    @Override
                    public ItemStack getDefaultInstance() {
                        return ChestCavityUtil.attachPotionContents(super.getDefaultInstance(), Potions.POISON.value().getEffects());
                    }
                }
            )
            .addValueAttribute(InitAttribute.DETOXIFICATION, 1)
            .attack((context, target, source, damageContainer) -> {
                if (OrganSkillUtil.hasCooldown(context.entity(), context.stack())) return;
                if (context.entity() == target) return;
                OrganSkillUtil.addCooldown(context.entity(), context.stack(), 4 * 20);
                context.stack()
                    .getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                    .forEachEffect(target::addEffect, 1.0F);
            })
    );

    // 炼金腺
    public static final Supplier<Item> ALCHEMIST_GLAND = registerOrgan(
        "alchemist_gland",
        () -> Organ.builder(
                properties -> new Item(
                    properties
                        .component(DataComponents.POTION_CONTENTS, new PotionContents(Potions.REGENERATION))
                ) {
                    @Override
                    public void appendHoverText(
                        ItemStack stack,
                        TooltipContext context,
                        TooltipDisplay display,
                        Consumer<Component> tooltipComponents,
                        TooltipFlag tooltipFlag
                    ) {
                        super.appendHoverText(stack, context, display, tooltipComponents, tooltipFlag);
                        PotionContents potioncontents = stack.get(DataComponents.POTION_CONTENTS);
                        if (potioncontents != null) {
                            PotionContents.addPotionTooltip(potioncontents.getAllEffects(), tooltipComponents, 1.0F, context.tickRate());
                        }
                    }

                    @Override
                    public ItemStack getDefaultInstance() {
                        ItemStack stack = super.getDefaultInstance();
                        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.REGENERATION));
                        return stack;
                    }
                }
            )
            .addValueAttribute(InitAttribute.DETOXIFICATION, 2)
            .cooldown(context -> {
                PotionContents contents = context.stack().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                int maxDuration = 0;
                for (MobEffectInstance effect : contents.getAllEffects()) {
                    // 瞬时效果记作60秒，非瞬时取实际时长，最终取最长
                    int duration = effect.getEffect().value().isInstantenous() ? 60 * 20 : effect.getDuration();
                    maxDuration = Math.max(maxDuration, duration);
                }
                return maxDuration;
            })
            .skill(PlayerSkillUtil::alchemistGland)
            .goalSkill(GoalSkillUtil.alchemistGlandGoalSkill())
    );

    // 节肢生物心脏
    public static final Supplier<Item> ARTHROPOD_HEART = registerOrgan(
        "arthropod_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 0.5)
            .addValueAttribute(InitAttribute.FILTRATION, 0.5)
    );

    // 节肢生物肠子
    public static final Supplier<Item> ARTHROPOD_INTESTINE = registerOrgan(
        "arthropod_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 0.5)
            .addValueAttribute(InitAttribute.DIGESTION, 0.25)
            .addValueAttribute(InitAttribute.DETOXIFICATION, 0.25)
    );

    // 节肢生物肺脏
    public static final Supplier<Item> ARTHROPOD_LUNG = registerOrgan(
        "arthropod_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 0.75)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 0.75)
            .addValueAttribute(InitAttribute.ENDURANCE, 0.75)
            .addValueAttribute(InitAttribute.METABOLISM, 0.25)
    );

    // 节肢生物肌肉
    public static final Supplier<Item> ARTHROPOD_MUSCLE = registerOrgan(
        "arthropod_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 0.5)
            .addValueAttribute(InitAttribute.SPEED, 1.25)
    );

    // 节肢生物胃
    public static final Supplier<Item> ARTHROPOD_STOMACH = registerOrgan(
        "arthropod_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 0.5)
            .addValueAttribute(InitAttribute.NUTRITION, 0.25)
            .addValueAttribute(InitAttribute.METABOLISM, 0.25)
    );

    // 节肢生物盲囊
    public static final Supplier<Item> ARTHROPOD_CAECUM = registerOrgan(
        "arthropod_caecum",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 0.5)
            .addValueAttribute(InitAttribute.DIGESTION, 0.25)
            .addValueAttribute(InitAttribute.NERVES, 0.5)
    );

    // 羊驼肺脏
    public static final Supplier<Item> LLAMA_LUNG = registerOrgan(
        "llama_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 0.75)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 0.75)
            .addValueAttribute(InitAttribute.ENDURANCE, 0.75)
            .skill(PlayerSkillUtil::spit)
            .goalSkill(GoalSkillUtil.llamaLungGoalSkill())
    );

    // 烈焰核心
    public static final Supplier<Item> BLAZE_CORE = registerOrgan(
        "blaze_core",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 2)
            .addValueAttribute(InitAttribute.NERVES, 1)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 3)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 3)
    );

    // 烈焰外壳
    public static final Supplier<Item> BLAZE_SHELL = registerOrgan(
        "blaze_shell",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 1)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 3)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 3)
    );

    // 活性烈焰棒
    public static final Supplier<Item> ACTIVE_BLAZE_ROD = registerOrgan(
        "active_blaze_rod",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 2)
            .addValueAttribute(InitAttribute.VOMIT_FIREBALL, 1)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 3)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 3)
            .cooldown(15 * 20)
            .skill(PlayerSkillUtil::smallFireball)
            .goalSkill(GoalSkillUtil.activeBlazeRodGoalSkill())
    );

    // 雪之核心
    public static final Supplier<Item> SNOW_CORE = registerOrgan(
        "snow_core",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 1)
            .addValueAttribute(InitAttribute.FROST_RESISTANCE, 5)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 1)
            .skill(PlayerSkillUtil::snowball)
            .goalSkill(GoalSkillUtil.snowCoreGoalSkill())
    );

    // 恶魂胃
    public static final Supplier<Item> GHAST_STOMACH = registerOrgan(
        "ghast_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 4)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .addValueAttribute(InitAttribute.GHASTLY, 1)
            .cooldown(15 * 20)
            .skill(PlayerSkillUtil::largeFireball)
            .goalSkill(GoalSkillUtil.ghastStomachGoalSkill())
    );

    // 气囊
    public static final Supplier<Item> GAS_SAC = registerOrgan(
        "gas_sac",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 1.5)
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 0.25)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .baseMultipliedAttribute(Attributes.GRAVITY, -0.25)
    );

    // 潜影贝脾脏
    public static final Supplier<Item> SHULKER_SPLEEN = registerOrgan(
        "shulker_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 0.75)
            .cooldown(5 * 20)
            .skill(PlayerSkillUtil::shulkerBullet)
            .goalSkill(GoalSkillUtil.shulkerSpleenGoalSkill())
    );

    // 旋风核心
    public static final Supplier<Item> BREEZE_CORE = registerOrgan(
        "breeze_core",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 2)
            .cooldown(8 * 20)
            .skill(PlayerSkillUtil::windCharge)
            .goalSkill(GoalSkillUtil.breezeCoreGoalSkill())
    );

    // 活性旋风棒
    public static final Supplier<Item> ACTIVE_BREEZE_ROD = registerOrgan(
        "active_breeze_rod",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.SPEED, 2)
            .addValueAttribute(InitAttribute.LEAPING, 1)
    );

    // 龙之心脏
    public static final Supplier<Item> DRAGON_HEART = registerOrgan(
        "dragon_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 5)
    );

    // 龙之肺脏
    public static final Supplier<Item> DRAGON_LUNG = registerOrgan(
        "dragon_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 5)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 5)
            .addValueAttribute(InitAttribute.ENDURANCE, 5)
            .cooldown(60 * 20)
            .skill(PlayerSkillUtil::dragonFireball)
            .goalSkill(GoalSkillUtil.dragonLungGoalSkill())
    );

    // 龙之脊柱
    public static final Supplier<Item> DRAGON_SPINE = registerOrgan(
        "dragon_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 5)
            .addValueAttribute(InitAttribute.DEFENSE, 5)
            .addValueAttribute(Attributes.KNOCKBACK_RESISTANCE, 1)
    );

    // 龙之肾脏
    public static final Supplier<Item> DRAGON_KIDNEY = registerOrgan(
        "dragon_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 5)
    );

    // 龙之脾脏
    public static final Supplier<Item> DRAGON_SPLEEN = registerOrgan(
        "dragon_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 5)
    );

    // 龙之肝脏
    public static final Supplier<Item> DRAGON_LIVER = registerOrgan(
        "dragon_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 5)
    );

    // 龙之阑尾
    public static final Supplier<Item> DRAGON_APPENDIX = registerOrgan(
        "dragon_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 5)
    );

    // 龙之肋骨
    public static final Supplier<Item> DRAGON_RIB = registerOrgan(
        "dragon_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 5)
            .addValueAttribute(Attributes.KNOCKBACK_RESISTANCE, 1)
    );

    // 龙之肌肉
    public static final Supplier<Item> DRAGON_MUSCLE = registerOrgan(
        "dragon_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 5)
            .addValueAttribute(InitAttribute.SPEED, 5)
    );

    // 魔力反应装置
    public static final Supplier<Item> MANA_REACTOR = registerOrgan(
        "mana_reactor",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CRYSTALLIZATION, 1)
    );

    // 史莱姆核心
    public static final Supplier<Item> SLIME_CORE = registerOrgan(
        "slime_core",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 0.5)
            .addValueAttribute(InitAttribute.SCAVENGER_DIGESTION, 1)
            .addValueAttribute(InitAttribute.SCAVENGER_NUTRITION, 1)
    );

    // 粘液胃
    public static final Supplier<Item> SLIME_STOMACH = registerOrgan(
        "slime_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.SCAVENGER_DIGESTION, 2)
            .addValueAttribute(InitAttribute.SCAVENGER_NUTRITION, 2)
    );

    // 岩浆怪核心
    public static final Supplier<Item> MAGMA_CUBE_CORE = registerOrgan(
        "magma_cube_core",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 0.5)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 2)
            .addValueAttribute(InitAttribute.DIGESTION, 1)
            .addValueAttribute(InitAttribute.NUTRITION, 1)
    );

    // 熔岩胃
    public static final Supplier<Item> MAGMA_STOMACH = registerOrgan(
        "magma_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 3)
            .addValueAttribute(InitAttribute.DIGESTION, 2)
            .addValueAttribute(InitAttribute.NUTRITION, 2)
    );

    // 幽匿心脏
    public static final Supplier<Item> SCULK_HEART = registerOrgan(
        "sculk_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 3)
    );

    // 幽匿肋骨
    public static final Supplier<Item> SCULK_RIB = registerOrgan(
        "sculk_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 2)
    );

    // 幽匿肌肉
    public static final Supplier<Item> SCULK_MUSCLE = registerOrgan(
        "sculk_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 4)
            .addValueAttribute(InitAttribute.SPEED, 2)
    );

    // 幽匿核心
    public static final Supplier<Item> SCULK_CORE = registerOrgan(
        "sculk_core",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 5)
            .addValueAttribute(InitAttribute.NERVES, 2)
            .addValueAttribute(Attributes.KNOCKBACK_RESISTANCE, 1)
            .cooldown(60 * 20)
            .skill(PlayerSkillUtil::sonicBoom)
            .goalSkill(GoalSkillUtil.sculkCoreGoalSkill())
    );

    // 远古心脏
    public static final Supplier<Item> ELDER_HEART = registerOrgan(
        "elder_heart",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.HEALTH, 3)
    );

    // 远古肺脏
    public static final Supplier<Item> ELDER_LUNG = registerOrgan(
        "elder_lung",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.BREATH_RECOVERY, 3)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 3)
            .addValueAttribute(InitAttribute.ENDURANCE, 3)
    );

    // 远古鳃
    public static final Supplier<Item> ELDER_GILL = registerOrgan(
        "elder_gill",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.WATER_BREATH, 3)
            .addValueAttribute(InitAttribute.BREATH_CAPACITY, 3)
            .addValueAttribute(InitAttribute.ENDURANCE, 3)
    );

    // 远古阑尾
    public static final Supplier<Item> ELDER_APPENDIX = registerOrgan(
        "elder_appendix",
        () -> Organ.builder()
            .addValueAttribute(Attributes.LUCK, 3)
    );

    // 远古肝脏
    public static final Supplier<Item> ELDER_LIVER = registerOrgan(
        "elder_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 3)
    );

    // 远古脾脏
    public static final Supplier<Item> ELDER_SPLEEN = registerOrgan(
        "elder_spleen",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.METABOLISM, 3)
    );

    // 远古肾脏
    public static final Supplier<Item> ELDER_KIDNEY = registerOrgan(
        "elder_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 3)
    );

    // 远古胃
    public static final Supplier<Item> ELDER_STOMACH = registerOrgan(
        "elder_stomach",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DIGESTION, 3)
    );

    // 远古肌肉
    public static final Supplier<Item> ELDER_MUSCLE = registerOrgan(
        "elder_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 3)
            .addValueAttribute(InitAttribute.SPEED, 3)
    );

    // 远古鱼类肌肉
    public static final Supplier<Item> ELDER_FISH_MUSCLE = registerOrgan(
        "elder_fish_muscle",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.STRENGTH, 3)
            .addValueAttribute(InitAttribute.SPEED, 1.5)
            .baseMultipliedAttribute(NeoForgeMod.SWIM_SPEED, 0.2)
    );

    // 远古脊柱
    public static final Supplier<Item> ELDER_SPINE = registerOrgan(
        "elder_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 3)
            .addValueAttribute(InitAttribute.DEFENSE, 2)
    );

    // 远古肋骨
    public static final Supplier<Item> ELDER_RIB = registerOrgan(
        "elder_rib",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 3)
    );

    // 远古鱼类脊柱
    public static final Supplier<Item> ELDER_FISH_SPINE = registerOrgan(
        "elder_fish_spine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NERVES, 3)
    );

    // 远古鱼骨
    public static final Supplier<Item> ELDER_FISH_BONE = registerOrgan(
        "elder_fish_bone",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DEFENSE, 2)
    );

    // 远古肠子
    public static final Supplier<Item> ELDER_INTESTINE = registerOrgan(
        "elder_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 3)
    );

    // 远古鱼肠
    public static final Supplier<Item> ELDER_FISH_INTESTINE = registerOrgan(
        "elder_fish_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.NUTRITION, 4)
    );

    // 远古魔力反应装置
    public static final Supplier<Item> ELDER_MANA_REACTOR = registerOrgan(
        "elder_mana_reactor",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CRYSTALLIZATION, 2)
    );

    // 守卫者之眼
    public static final Supplier<Item> GUARDIAN_EYE = registerOrgan(
        "guardian_eye",
        () -> Organ.builder()
            .addValueAttribute(Attributes.ENTITY_INTERACTION_RANGE, 2)
            .addValueAttribute(Attributes.BLOCK_INTERACTION_RANGE, 2)
            .cooldown(5 * 20)
            .skill(PlayerSkillUtil::guardianLaser)
            .goalSkill(GoalSkillUtil.guardianEyeGoalSkill())
    );

    // 远古守卫者之眼
    public static final Supplier<Item> ELDER_GUARDIAN_EYE = registerOrgan(
        "elder_guardian_eye",
        () -> Organ.builder()
            .addValueAttribute(Attributes.ENTITY_INTERACTION_RANGE, 4)
            .addValueAttribute(Attributes.BLOCK_INTERACTION_RANGE, 4)
            .cooldown(8 * 20)
            .skill(PlayerSkillUtil::elderGuardianLaser)
            .goalSkill(GoalSkillUtil.elderGuardianEyeGoalSkill())
    );

    // 炽足兽肾脏
    public static final Supplier<Item> STRIDER_KIDNEY = registerOrgan(
        "strider_kidney",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.FILTRATION, 2)
            .addValueAttribute(InitAttribute.FIRE_RESISTANCE, 1)
            .addValueAttribute(InitAttribute.WATER_ALLERGY, 1)
    );

    // 共生肠道
    public static final Supplier<Item> SYMBIOTIC_INTESTINE = registerOrgan(
        "symbiotic_intestine",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.CARNIVOROUS_NUTRITION, 0.5)
            .addValueAttribute(InitAttribute.HERBIVOROUS_NUTRITION, 2.5)
            .cooldown(20)
            .skill(PlayerSkillUtil::flowerFermentation)
            .goalSkill(GoalSkillUtil.symbioticIntestineGoalSkill())
    );

    // 巫蛊之肝
    public static final Supplier<Item> BEWITCHED_LIVER = registerOrgan(
        "bewitched_liver",
        () -> Organ.builder()
            .addValueAttribute(InitAttribute.DETOXIFICATION, 2)
            .cooldown(10 * 20)
            .skill(PlayerSkillUtil::purgeEffects)
            .goalSkill(GoalSkillUtil.bewitchedLiverGoalSkill())
    );

    public static final Supplier<Item> PORTABLE_JUKEBOX = registerOrgan(
        "portable_jukebox",
        () -> Organ.builder(PortableJukeboxItem::new)
            .properties(properties -> properties.component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY))
            .addValueAttribute(InitAttribute.NERVES, 2)
            .addValueAttribute(InitAttribute.DEFENSE, 1)
            .cooldown(OrganSkillUtil::portableJukeboxCooldownTicks)
            .skill(PlayerSkillUtil::portableJukebox)
            .goalSkill(GoalSkillUtil.portableJukeboxGoalSkill())
            .removed(OrganSkillUtil::stopPortableJukebox)
            .tooltip(DynamicTooltipsManager.PORTABLE_JUKEBOX_TOOLTIP)
    );
}
