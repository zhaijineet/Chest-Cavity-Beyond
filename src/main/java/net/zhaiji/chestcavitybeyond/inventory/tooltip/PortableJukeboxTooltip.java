package net.zhaiji.chestcavitybeyond.inventory.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.BundleContents;

/**
 * 保存便携唱片机 Tooltip 的内容。
 */
public record PortableJukeboxTooltip(BundleContents contents) implements TooltipComponent {
}
