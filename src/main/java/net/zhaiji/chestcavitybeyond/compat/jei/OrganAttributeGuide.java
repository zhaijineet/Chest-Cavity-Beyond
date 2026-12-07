package net.zhaiji.chestcavitybeyond.compat.jei;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;
import net.zhaiji.chestcavitybeyond.register.InitItem;

import java.util.List;
import java.util.function.Supplier;
// FIXME 似乎是可以被代替的类
public record OrganAttributeGuide(Holder<Attribute> attribute, Supplier<Item> icon) {
    public static final List<OrganAttributeGuide> ENTRIES = List.of(
        new OrganAttributeGuide(InitAttribute.HEALTH, InitItem.HEART),
        new OrganAttributeGuide(InitAttribute.DEFENSE, InitItem.RIB),
        new OrganAttributeGuide(InitAttribute.DETOXIFICATION, InitItem.LIVER),
        new OrganAttributeGuide(InitAttribute.FILTRATION, InitItem.KIDNEY),
        new OrganAttributeGuide(InitAttribute.IRON_REPAIR, InitItem.GOLEM_ARMOR_PLATE),
        new OrganAttributeGuide(InitAttribute.CRYSTALLIZATION, InitItem.MANA_REACTOR),
        new OrganAttributeGuide(InitAttribute.NERVES, InitItem.SPINE),
        new OrganAttributeGuide(InitAttribute.STRENGTH, InitItem.BRUTE_MUSCLE),
        new OrganAttributeGuide(InitAttribute.SPEED, InitItem.SWIFT_MUSCLE),
        new OrganAttributeGuide(InitAttribute.LEAPING, InitItem.LEAPING_MUSCLE),
        new OrganAttributeGuide(Attributes.GRAVITY, InitItem.GAS_SAC),
        new OrganAttributeGuide(Attributes.ENTITY_INTERACTION_RANGE, InitItem.SHULKER_SPLEEN),
        new OrganAttributeGuide(Attributes.BLOCK_INTERACTION_RANGE, InitItem.SHULKER_SPLEEN),
        new OrganAttributeGuide(InitAttribute.DIGESTION, InitItem.STOMACH),
        new OrganAttributeGuide(InitAttribute.NUTRITION, InitItem.INTESTINE),
        new OrganAttributeGuide(InitAttribute.ENDURANCE, InitItem.LUNG),
        new OrganAttributeGuide(InitAttribute.METABOLISM, InitItem.SPLEEN),
        new OrganAttributeGuide(InitAttribute.FURNACE_POWER, InitItem.INNER_FURNACE),
        new OrganAttributeGuide(InitAttribute.PHOTOSYNTHESIS, InitItem.CREEPER_LEAF),
        new OrganAttributeGuide(InitAttribute.CARNIVOROUS_DIGESTION, InitItem.CARNIVORE_STOMACH),
        new OrganAttributeGuide(InitAttribute.CARNIVOROUS_NUTRITION, InitItem.CARNIVORE_INTESTINE),
        new OrganAttributeGuide(InitAttribute.HERBIVOROUS_DIGESTION, InitItem.HERBIVORE_STOMACH),
        new OrganAttributeGuide(InitAttribute.HERBIVOROUS_NUTRITION, InitItem.HERBIVORE_INTESTINE),
        new OrganAttributeGuide(InitAttribute.SCAVENGER_DIGESTION, InitItem.ROTTEN_STOMACH),
        new OrganAttributeGuide(InitAttribute.SCAVENGER_NUTRITION, InitItem.ROTTEN_INTESTINE),
        new OrganAttributeGuide(InitAttribute.BREATH_CAPACITY, InitItem.LUNG),
        new OrganAttributeGuide(InitAttribute.BREATH_RECOVERY, InitItem.LUNG),
        new OrganAttributeGuide(InitAttribute.WATER_BREATH, InitItem.GILL),
        new OrganAttributeGuide(NeoForgeMod.SWIM_SPEED, InitItem.AQUATIC_MUSCLE),
        new OrganAttributeGuide(InitAttribute.WATER_ALLERGY, InitItem.ENDER_HEART),
        new OrganAttributeGuide(InitAttribute.WATER_WEAKNESS, InitItem.BASALT_MUSCLE),
        new OrganAttributeGuide(InitAttribute.FIRE_RESISTANCE, InitItem.BLAZE_SHELL),
        new OrganAttributeGuide(InitAttribute.LAVA_SWIM_SPEED, InitItem.FIREPROOF_MUSCLE),
        new OrganAttributeGuide(InitAttribute.FROST_RESISTANCE, InitItem.SNOW_CORE),
        new OrganAttributeGuide(InitAttribute.ENDER, InitItem.ENDER_APPENDIX),
        new OrganAttributeGuide(InitAttribute.PROJECTILE_DODGE, InitItem.ENDER_SPINE),
        new OrganAttributeGuide(Attributes.LUCK, InitItem.APPENDIX),
        new OrganAttributeGuide(InitAttribute.LAUNCH, InitItem.PISTON_MUSCLE),
        new OrganAttributeGuide(Attributes.KNOCKBACK_RESISTANCE, InitItem.GOLEM_ARMOR_PLATE),
        new OrganAttributeGuide(InitAttribute.WITHERED, InitItem.WITHERED_RIB),
        new OrganAttributeGuide(InitAttribute.EXPLOSIVE, InitItem.CREEPER_APPENDIX),
        new OrganAttributeGuide(InitAttribute.VOMIT_FIREBALL, InitItem.ACTIVE_BLAZE_ROD),
        new OrganAttributeGuide(InitAttribute.GHASTLY, InitItem.GHAST_STOMACH)
    );

    public String path() {
        return attribute.unwrapKey().orElseThrow().identifier().getPath();
    }

    public Component title() {
        return Component.translatable(attribute.value().getDescriptionId());
    }
}
