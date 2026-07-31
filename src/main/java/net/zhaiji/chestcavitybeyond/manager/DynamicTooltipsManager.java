package net.zhaiji.chestcavitybeyond.manager;

import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.zhaiji.chestcavitybeyond.api.DynamicValues;
import net.zhaiji.chestcavitybeyond.api.FormulaValue;
import net.zhaiji.chestcavitybeyond.api.OrganTooltip;
import net.zhaiji.chestcavitybeyond.api.function.OrganTooltipConsumer;
import net.zhaiji.chestcavitybeyond.api.function.TooltipSectionFunction;
import net.zhaiji.chestcavitybeyond.item.PortableJukeboxItem;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;
import net.zhaiji.chestcavitybeyond.util.OrganSkillUtil;
import net.zhaiji.chestcavitybeyond.util.TooltipUtil;

import java.util.List;
import java.util.Map;

public class DynamicTooltipsManager {
    private static final FormulaValue INNER_FURNACE_FORMULA_VALUE = new FormulaValue(
        context -> {
            double furnacePower = context.data().getCurrentValue(InitAttribute.FURNACE_POWER);
            if (context.index() == -1) {
                furnacePower += 1;
            }
            int effectLevel = Math.max(1, (int) furnacePower);
            int intervalTicks = 200 / effectLevel;
            return Component.literal(TooltipUtil.formatAttributeValue(intervalTicks / 20.0));
        },
        context -> {
            double furnacePower = context.data().getCurrentValue(InitAttribute.FURNACE_POWER);
            if (context.index() == -1) {
                furnacePower += 1;
            }
            int effectLevel = Math.max(1, (int) furnacePower);
            return Component.empty()
                .append(Component.literal("200"))
                .append(TooltipUtil.formulaOperator("÷"))
                .append(TooltipUtil.attributeName(InitAttribute.FURNACE_POWER))
                .append(Component.literal(String.valueOf(effectLevel)))
                .append(TooltipUtil.formulaOperator("÷"))
                .append(Component.literal("20"));
        }
    );

    public static final OrganTooltipConsumer INNER_FURNACE_TOOLTIP = OrganTooltip.builder()
        .dynamicActiveSkill(slotContext -> DynamicValues.split(
            Map.of(0, List.of(INNER_FURNACE_FORMULA_VALUE)),
            Map.of(1, List.of(INNER_FURNACE_FORMULA_VALUE))
        ))
        .build();

    private static final FormulaValue PORTABLE_JUKEBOX_DURATION_VALUE = new FormulaValue(
        context -> Component.literal(
            TooltipUtil.formatAttributeValue(OrganSkillUtil.portableJukeboxSongTicks(context) / 20.0)
        ),
        context -> Component.translatable(TooltipUtil.PREFIX + "portable_jukebox.duration_formula")
    );

    private static final TooltipSectionFunction PORTABLE_JUKEBOX_ACTIVE_SECTION =
        (slotContext, keyContext, context, tooltipComponents, tooltipFlag) -> {
            List<Component> result = TooltipUtil.dynamicEffectLines(
                slotContext,
                keyContext,
                "active_skill",
                DynamicValues.same(Map.of(0, List.of(PORTABLE_JUKEBOX_DURATION_VALUE)))
            );

            HolderLookup.Provider registries = slotContext.entity().level().registryAccess();
            ItemStack stack = slotContext.stack();

            Component songComponent = PortableJukeboxItem.getSong(registries, stack)
                .map(song -> (Component) song.value().description().copy())
                .orElseGet(() -> Component.translatable(TooltipUtil.PREFIX + "portable_jukebox.none")
                    .withStyle(ChatFormatting.DARK_GRAY));

            Component effectComponent = PortableJukeboxItem
                .getJukeboxEffect(registries, stack)
                .map(effect -> (Component) Component.translatable(effect.value().getDescriptionId()))
                .orElseGet(() -> Component.translatable(TooltipUtil.PREFIX + "portable_jukebox.no_effect")
                    .withStyle(ChatFormatting.DARK_GRAY));

            List<Component> discLines = List.of(
                Component.literal(TooltipUtil.DEFAULT_PREFIX)
                    .append(Component.translatable(TooltipUtil.PREFIX + "portable_jukebox.song", songComponent)),
                Component.literal(TooltipUtil.DEFAULT_PREFIX)
                    .append(Component.translatable(TooltipUtil.PREFIX + "portable_jukebox.effect", effectComponent))
            );
            int cooldownLineCount = TooltipUtil.cooldownLine(slotContext).size();
            result.addAll(result.size() - cooldownLineCount, discLines);
            return result;
        };

    public static final OrganTooltipConsumer PORTABLE_JUKEBOX_TOOLTIP = OrganTooltip.builder()
        .activeSkill(PORTABLE_JUKEBOX_ACTIVE_SECTION)
        .hint(TooltipUtil.hintSection(true))
        .build();
}
