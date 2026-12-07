package net.zhaiji.chestcavitybeyond.datagen;

import net.zhaiji.chestcavitybeyond.compat.jei.OrganAttributeDescriptions;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;

import java.util.function.BiConsumer;

final class OrganAttributeLanguageProvider {
    private OrganAttributeLanguageProvider() {
    }

    static void addTranslations(BiConsumer<String, String> add, boolean chinese) {
        /*add.accept(OrganAttributeDescriptions.NOTATION_KEY,
            chinese ? "加成值为正表示增强、为负表示削弱，相对该生物原本值计算。"
                : "A positive bonus strengthens the attribute; a negative one weakens it. Both are measured against the creature's base value.");*/
        addDescription(add, chinese, InitAttribute.HEALTH.getKey().identifier().getPath(),
            "Affects maximum health.",
            "Creatures that need health lose health over time when the effective value drops too low.",
            "影响生命值上限。",
            "实际值过低时，需要健康的生物会持续损失生命。"
        );
        addDescription(add, chinese, InitAttribute.DEFENSE.getKey().identifier().getPath(),
            "Reduces damage that armor can block.",
            "A negative bonus increases damage taken instead. Fire, freezing and drowning are unaffected.",
            "减少可被护甲减免的伤害。",
            "加成为负时反而受到更多伤害；火焰、冰冻和溺水伤害不受影响。"
        );
        addDescription(add, chinese, InitAttribute.DETOXIFICATION.getKey().identifier().getPath(),
            "Affects how long harmful effects last.",
            "A negative bonus makes harmful effects last longer.",
            "影响中毒、凋零等负面效果的持续时间。",
            "加成为负时负面效果反而持续更久。"
        );
        addDescription(add, chinese, "filtration",
            "Causes periodic poisoning below the base value.",
            "The lower the value, the stronger and longer the poison.",
            "实际值过低时会定期中毒。",
            "数值越低，中毒等级越高、持续越久。"
        );
        addDescription(add, chinese, "iron_repair",
            "Restores health with iron ingots.",
            "The Golem Armor Plate skill heals per ingot; no ingot is used at full health.",
            "用铁锭恢复生命值。",
            "傀儡装甲板技能每消耗一个铁锭恢复生命；满血不消耗。"
        );
        addDescription(add, chinese, "crystallization",
            "Restores health near end crystals.",
            "Players also regain food near end crystals.",
            "靠近末影水晶时恢复生命值。",
            "玩家靠近末影水晶时还会恢复饥饿值。"
        );
        addDescription(add, chinese, "nerves",
            "Affects attack, movement and mining speed.",
            "Cannot move when the effective value is 0 or below.",
            "影响攻击、移动和挖掘速度。",
            "实际值≤0 时无法移动。"
        );
        addDescription(add, chinese, "strength",
            "Affects melee attack damage.",
            "A negative bonus lowers damage.",
            "影响近战攻击伤害。",
            "加成为负时伤害降低。"
        );
        addDescription(add, chinese, "speed",
            "Affects movement speed.",
            "Final speed also depends on Nerves.",
            "影响移动速度。",
            "最终速度还受神经效率影响。"
        );
        addDescription(add, chinese, "leaping",
            "Affects jump height and safe fall distance.",
            "A negative bonus weakens the jump.",
            "影响跳跃高度和安全摔落距离。",
            "加成为负时跳跃变弱。"
        );
        addDescription(add, chinese, "gravity",
            "Affects gravity.",
            "At 0 or below, you can move freely in midair and take no fall damage.",
            "影响重力。",
            "实际值≤0 时可在空中自由移动并免疫坠落伤害。"
        );
        addDescription(add, chinese, "entity_interaction_range",
            "Affects reach for entities.",
            "Each point adds 1 block.",
            "影响攻击和交互实体的距离。",
            "每点增加 1 格。"
        );
        addDescription(add, chinese, "block_interaction_range",
            "Affects reach for blocks.",
            "Each point adds 1 block.",
            "影响挖掘和使用方块的距离。",
            "每点增加 1 格。"
        );
        addDescription(add, chinese, "digestion",
            "Affects food points restored by eating.",
            "No food is absorbed when all related digestion values are 0 or below.",
            "影响进食恢复的饥饿值。",
            "相关消化值全≤0 时无法吸收食物。"
        );
        addDescription(add, chinese, "nutrition",
            "Affects saturation restored by eating.",
            "A negative bonus restores less saturation.",
            "影响进食恢复的饱和度。",
            "加成为负时恢复更少。"
        );
        addDescription(add, chinese, "endurance",
            "Affects how quickly hunger drains.",
            "A higher value slows hunger drain; a negative one speeds it up.",
            "影响饥饿值的消耗速度。",
            "数值越高消耗越慢；加成为负时消耗更快。"
        );
        addDescription(add, chinese, "metabolism",
            "Affects natural healing and starvation damage intervals.",
            "Healing still requires food or saturation.",
            "影响自然回血和饥饿伤害的间隔。",
            "回血仍需食物或饱和度支撑。"
        );
        addDescription(add, chinese, "furnace_power",
            "Uses fuel to restore food and saturation.",
            "Burn time extends the effect.",
            "用燃料恢复饥饿值和饱和度。",
            "燃料燃烧时间越长，效果持续越久。"
        );
        addDescription(add, chinese, "photosynthesis",
            "Restores health and food in daylight.",
            "Requires open sky.",
            "在日光下恢复生命值和饥饿值。",
            "需要头顶可见天空。"
        );
        addDescription(add, chinese, "carnivorous_digestion",
            "Affects food points restored by meat.",
            "Risky meat like raw chicken also uses Scavenger Digestion.",
            "影响食用肉类时恢复的饥饿值。",
            "生鸡肉等还计入腐食消化。"
        );
        addDescription(add, chinese, "carnivorous_nutrition",
            "Affects saturation restored by meat.",
            "Risky meat also uses Scavenger Nutrition.",
            "影响食用肉类时恢复的饱和度。",
            "生鸡肉等还计入腐食营养。"
        );
        addDescription(add, chinese, "herbivorous_digestion",
            "Affects food points restored by non-meat foods.",
            "Only applies to foods without the meat tag.",
            "影响非肉类食物恢复的饥饿值。",
            "只作用于没有肉类标签的食物。"
        );
        addDescription(add, chinese, "herbivorous_nutrition",
            "Affects saturation restored by non-meat foods.",
            "Only applies to foods without the meat tag.",
            "影响非肉类食物恢复的饱和度。",
            "只作用于没有肉类标签的食物。"
        );
        addDescription(add, chinese, InitAttribute.SCAVENGER_DIGESTION.getKey().identifier().getPath(),
            "Affects food points restored by risky foods like rotten flesh.",
            "Above 0, eating cannot cause Poison or Hunger.",
            "影响食用腐肉等食物时恢复的饥饿值。",
            "实际值>0 时免疫进食引发的中毒和饥饿，并额外恢复饥饿值"
        );
        addDescription(add, chinese, "scavenger_nutrition",
            "Affects saturation restored by risky foods like rotten flesh.",
            "Each harmful effect also grants extra saturation.",
            "影响食用腐肉等食物时恢复的饱和度。",
            ">0 时每种有害效果还会额外补充饱和度。"
        );
        addDescription(add, chinese, InitAttribute.BREATH_CAPACITY.getKey().identifier().getPath(),
            "Affects maximum air.",
            "Too little causes air loss during strenuous activity.",
            "影响氧气上限。",
            "容量越大，缺氧时氧气下降越慢"
        );
        addDescription(add, chinese, "breath_recovery",
            "Affects air recovery above water.",
            "Amphibious creatures use the opposite environment's default as a baseline.",
            "影响在空气中恢复氧气的速度。",
                "在空气中恢复氧气的能力。数值越高，回氧越快；低于自身默认值时，回氧会变慢。疾跑时若呼吸效率不足，会额外消耗体力般的氧气恢复"
        );
        addDescription(add, chinese, "water_breath",
            "Affects air recovery underwater.",
            "The baseline follows the same cross-environment rule.",
            "影响在水下恢复氧气的速度。",
            "在水下获取氧气的能力。数值大于 0 时可在水下呼吸；数值越高，水下回氧越快。没有水下呼吸时，水肺效果可临时替代，但仍受呼吸恢复影响"
        );
        addDescription(add, chinese, "swim_speed",
            "Affects movement in water.",
            "Higher values swim faster.",
            "影响水中的移动速度。",
            "数值越高游动越快。"
        );
        addDescription(add, chinese, "water_allergy",
            "Causes damage from water, rain and snowballs.",
            "This is an on/off effect; damage does not scale.",
            "接触水、雨或雪球时会受伤。",
            "大于0时接触水、雨或雪球时会受到和此值无关的固定伤害"
        );
        addDescription(add, chinese, InitAttribute.WATER_WEAKNESS.getKey().identifier().getPath(),
            "Reduces mining speed and damage in water.",
            "Only applies with a positive bonus.",
            "在水中降低挖掘速度和攻击伤害。",
            "此值>0时生效。"
        );
        addDescription(add, chinese, "fire_resistance",
            "Reduces fire damage.",
            "High enough values grant immunity to fire, hot blocks and lava.",
            "减少火焰伤害。",
            "数值足够高时免疫火焰、热方块和熔岩。"
        );
        addDescription(add, chinese, InitAttribute.LAVA_SWIM_SPEED.getKey().identifier().getPath(),
            "Affects movement through lava.",
            "Lava immunity is required before swimming.",
            "影响在熔岩中移动的能力。",
            "需先免疫熔岩伤害才能游动。"
        );
        addDescription(add, chinese, "frost_resistance",
            "Reduces freezing damage.",
            "Reaching the threshold grants immunity and clears freezing buildup.",
            "减少冰冻伤害。",
            "达到阈值时免疫并清除冰冻进度。"
        );
        addDescription(add, chinese, "ender",
            "Affects teleport range.",
            "Drowning damage triggers a teleport attempt.",
            "影响传送距离。",
            "溺水受伤时会自动尝试传送。"
        );
        addDescription(add, chinese, "projectile_dodge",
            "Dodges projectiles and splash water bottles.",
            "Requires Ender and a hit the shield did not block.",
            "闪避弹射物和喷溅水瓶。",
            "需要末影能力，且盾牌未挡下攻击。"
        );
        addDescription(add, chinese, "luck",
            "Affects loot drops.",
            "The exact effect depends on the loot table.",
            "影响战利品掉落。",
            "具体效果取决于战利品表。"
        );
        addDescription(add, chinese, "launch",
            "Knocks targets upward on hit.",
            "The target's knockback resistance reduces it.",
            "攻击时将目标向上击飞。",
            "目标击退抗性能削弱效果。"
        );
        addDescription(add, chinese, "knockback_resistance",
            "Reduces ordinary knockback.",
            "Does not affect upward launches.",
            "减轻受到的普通击退。",
            "不影响向上击飞。"
        );
        addDescription(add, chinese, "withered",
            "Applies Wither on hit.",
            "A Nether Star upgrades and extends it.",
            "攻击时施加凋零效果。",
            "装有下界之星会升级并延长时间。"
        );
        addDescription(add, chinese, "explosive",
            "Affects the Creeper Appendix explosion power.",
            "Requires a value above 0 to detonate.",
            "影响苦力怕阑尾技能的爆炸威力。",
            "实际值>0 时才能引爆。"
        );
        addDescription(add, chinese, "vomit_fireball",
            "Affects fireballs from the Active Blaze Rod.",
            "Higher values fire more.",
            "影响活性烈焰棒发射的小球数量。",
            "数值越高发射越多。"
        );
        addDescription(add, chinese, "ghastly",
            "Affects the Ghast Stomach fireball power.",
            "At 0, Ghasts cannot fire.",
            "影响恶魂胃技能的火球威力。",
            "数值为 0 时恶魂无法发射。"
        );
    }

    private static void addDescription(
        BiConsumer<String, String> add,
        boolean chinese,
        String path,
        String englishSubtitle,
        String englishDetails,
        String chineseSubtitle,
        String chineseDetails
    ) {
        add.accept(OrganAttributeDescriptions.subtitleKey(path), chinese ? chineseSubtitle : englishSubtitle);
        add.accept(OrganAttributeDescriptions.detailsKey(path), chinese ? chineseDetails : englishDetails);
    }
}
