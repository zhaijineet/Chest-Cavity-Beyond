package net.zhaiji.chestcavitybeyond;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.zhaiji.chestcavitybeyond.api.JukeboxEffectFilterMode;
import net.zhaiji.chestcavitybeyond.manager.JukeboxSongEffectManager;
import net.zhaiji.chestcavitybeyond.util.OrganAttributeUtil;

import java.util.List;

/**
 * 服务端配置：服务端权威逻辑与被客户端读取（tooltip、渲染、客户端行为判定）的配置项，随存档存储并同步到客户端。
 */
public class ChestCavityBeyondServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue DETOXIFICATION_IMMUNITY_DURATION_THRESHOLD = BUILDER
        .push("Organ")
        .comment(
            "Immunize harmful effects reduced by detoxification or withered when their duration is at or below this value (ticks, 0 = only effects reduced to 0 ticks)")
        .defineInRange(
            "detoxificationImmunityDurationThreshold",
            20,
            0,
            Integer.MAX_VALUE
        );

    public static final ModConfigSpec.IntValue FILTRATION_PERIOD = BUILDER
        .comment("Filtration period of organ system (ticks)")
        .defineInRange(
            "filtrationPeriod",
            60,
            20,
            600
        );

    public static final ModConfigSpec.BooleanValue ENABLE_CHEST_CAVITY_SCALE_SIDE_EFFECT = BUILDER
        .comment("Enable entity scale side effect when chest cavity size increases (each extra row adds 0.25 scale)")
        .define(
            "enableChestCavityScaleSideEffect",
            true
        );

    public static final ModConfigSpec.IntValue MIN_CHEST_OPEN_MAX_HEALTH = BUILDER
        .pop()
        .push("ChestOpener")
        .comment("Target max health at or below this value can be opened directly without reducing current health")
        .defineInRange(
            "minChestOpenMaxHealth",
            15,
            1,
            Integer.MAX_VALUE
        );

    public static final ModConfigSpec.DoubleValue CHEST_OPEN_BASE_HEALTH_RATIO = BUILDER
        .comment(
            "When target max health exceeds direct-open threshold, target current health must be below this ratio of max health to open (0.3 = ≤30%, each Advanced Surgery level adds +10%)")
        .defineInRange(
            "chestOpenBaseHealthRatio",
            0.3,
            0.0,
            1.0
        );

    public static final ModConfigSpec.BooleanValue CHESTPLATE_BLOCKS_CHEST_OPENER = BUILDER
        .comment("Whether chestplate blocks the chest opener from opening the chest cavity (creative mode is not affected)")
        .define(
            "chestplateBlocksChestOpener",
            true
        );

    public static final ModConfigSpec.EnumValue<JukeboxEffectFilterMode> PORTABLE_JUKEBOX_EFFECT_FILTER_MODE = BUILDER
        .pop()
        .push("SkillParameters")
        .push("PortableJukebox")
        .comment("Filter mode for effects a music disc can grant: BLACKLIST excludes listed effects, WHITELIST allows only listed effects")
        .defineEnum(
            "portableJukeboxEffectFilterMode",
            JukeboxEffectFilterMode.BLACKLIST
        );

    public static final ModConfigSpec.ConfigValue<List<? extends String>> PORTABLE_JUKEBOX_EFFECT_FILTER = BUILDER
        .comment(
            "Effect ids for the filter, e.g. \"minecraft:wither\"",
            "An empty whitelist disables the jukebox effect entirely",
            "Changing this reshuffles which effect each disc grants"
        )
        .defineListAllowEmpty(
            "portableJukeboxEffectFilter",
            List.of(),
            () -> "minecraft:wither",
            entry -> entry instanceof String value && ResourceLocation.tryParse(value) != null
        );

    public static final ModConfigSpec.IntValue GUARDIAN_LASER_DISTANCE = BUILDER
        .pop()
        .comment("Effective distance of guardian laser skill")
        .defineInRange(
            "guardianLaserDistance",
            16,
            5,
            64
        );

    public static final ModConfigSpec.IntValue FURNACE_POWER_MAX_DURATION = BUILDER
        .comment("Maximum duration of furnace power effect (ticks)")
        .defineInRange(
            "furnacePowerMaxDuration",
            24000,
            1200,
            72000
        );

    public static final ModConfigSpec.IntValue CRYSTAL_EFFECT_SEARCH_RANGE = BUILDER
        .comment("Search range of end crystal for has crystallization entities")
        .defineInRange(
            "crystalEffectSearchRange",
            16,
            5,
            64
        );

    public static final ModConfigSpec.IntValue RANDOM_TELEPORT_ATTEMPTS = BUILDER
        .comment("Attempt loops for enderman teleport skill")
        .defineInRange(
            "randomTeleportAttempts",
            16,
            1,
            64
        );

    public static final ModConfigSpec.IntValue SHULKER_BULLET_DISTANCE = BUILDER
        .comment("Detection distance of shulker bullet skill")
        .defineInRange(
            "shulkerBulletDistance",
            32,
            10,
            128
        );

    public static final ModConfigSpec.IntValue SONIC_BOOM_DISTANCE = BUILDER
        .comment("Distance of warden sonic boom skill")
        .defineInRange(
            "sonicBoomDistance",
            7,
            3,
            32
        );

    public static final ModConfigSpec.DoubleValue FIRE_IMMUNITY_HOT_FLOOR = BUILDER
        .pop()
        .push("Immunity")
        .comment("Fire resistance threshold: immune to hot block (magma block/campfire) damage")
        .defineInRange(
            "fireImmunityHotFloor",
            5.0,
            0.0,
            100.0
        );

    public static final ModConfigSpec.DoubleValue FIRE_IMMUNITY_FIRE = BUILDER
        .comment("Fire resistance threshold: immune to fire damage, and clear fire status")
        .defineInRange(
            "fireImmunityFire",
            10.0,
            0.0,
            100.0
        );

    public static final ModConfigSpec.DoubleValue FIRE_IMMUNITY_LAVA = BUILDER
        .comment("Fire resistance threshold: immune to lava damage")
        .defineInRange(
            "fireImmunityLava",
            15.0,
            0.0,
            100.0
        );

    public static final ModConfigSpec.DoubleValue FROST_IMMUNITY = BUILDER
        .comment("Frost resistance threshold: immune to freezing damage, and clear frozen ticks")
        .defineInRange(
            "frostImmunity",
            5.0,
            0.0,
            100.0
        );

    public static final ModConfigSpec.BooleanValue ENABLE_MOB_ORGAN_SKILL = BUILDER
        .pop()
        .push("MobSkill")
        .comment("Enable non-player entities to automatically use organ skills")
        .define(
            "enableMobGoalSkill",
            true
        );

    public static final ModConfigSpec.IntValue GOAL_SKILL_EVAL_INTERVAL = BUILDER
        .comment(
            "Goal organ skill evaluation interval (ticks), higher = better performance but slower reaction",
            "Note: odd values are rounded up to even (e.g. 3→4) due to Mob AI dual-tick, minimum effective value is 2"
        )
        .defineInRange(
            "goalSkillEvalInterval",
            100,
            2,
            1000
        );

    public static final ModConfigSpec.DoubleValue GOAL_SKILL_ENEMY_DETECT_RANGE = BUILDER
        .comment("Enemy detection range for Goal organ skill (blocks)")
        .defineInRange(
            "goalSkillEnemyDetectRange",
            16.0,
            4.0,
            64.0
        );

    public static final ModConfigSpec.IntValue GOAL_SKILL_TARGET_MEMORY_TICKS = BUILDER
        .comment("Goal organ skill target memory duration (ticks), how long the mob keeps attacking after losing target (0 = disabled, 300 = 15s)")
        .defineInRange(
            "goalSkillTargetMemoryTicks",
            300,
            0,
            1200
        );

    public static final ModConfigSpec.BooleanValue MOB_SKILL_RETALIATE_PLAYER = BUILDER
        .comment(
            "Whether pet-type mobs' (wolves/cats, i.e. ownable entities) organ skills retaliate against players who dealt damage",
            "false = no, default protects against accidental player damage (only affects OwnableEntity, not monsters)"
        )
        .define(
            "mobSkillRetaliatePlayer",
            false
        );

    public static final ModConfigSpec.BooleanValue MOB_SKILL_RETALIATE_OTHER_PET = BUILDER
        .comment(
            "Whether pet-type mobs' (wolves/cats, i.e. ownable entities) organ skills retaliate against other pets with different owners",
            "false = no, default prevents pet mutual damage (only affects OwnableEntity, not monsters)"
        )
        .define(
            "mobSkillRetaliateOtherPet",
            false
        );

    public static final ModConfigSpec SPEC = BUILDER.pop().build();

    public static void handlerModConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) return;
        JukeboxSongEffectManager.invalidate();
        if (event instanceof ModConfigEvent.Loading) {
            OrganAttributeUtil.initScaleSideEffectBaseline();
        } else if (event instanceof ModConfigEvent.Reloading) {
            OrganAttributeUtil.refreshScaleSideEffect();
        }
    }
}
