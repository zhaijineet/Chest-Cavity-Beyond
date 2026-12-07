package net.zhaiji.chestcavitybeyond.item;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.zhaiji.chestcavitybeyond.api.task.PortableJukeboxTask;
import net.zhaiji.chestcavitybeyond.attachment.ChestCavityData;
import net.zhaiji.chestcavitybeyond.inventory.tooltip.PortableJukeboxTooltip;
import net.zhaiji.chestcavitybeyond.manager.JukeboxSongEffectManager;
import net.zhaiji.chestcavitybeyond.register.InitItem;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;
import net.zhaiji.chestcavitybeyond.util.OrganAttributeUtil;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * 保存唱片和羊毛并提供便携唱片机的播放行为。
 */
public class PortableJukeboxItem extends BundleItem {
    public PortableJukeboxItem(Properties properties) {
        super(properties);
    }

    private static void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    private static void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }

    public static boolean isDisc(ItemStack stack) {
        return stack.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    public static boolean isWool(ItemStack stack) {
        return stack.is(ItemTags.WOOL);
    }

    public static boolean isPortableJukebox(ItemStack stack) {
        return stack.getItem() instanceof PortableJukeboxItem;
    }

    /**
     * 返回便携唱片机内的音乐唱片，没有唱片时返回空栈。
     */
    public static ItemStack getDisc(ItemStack stack) {
        if(!isPortableJukebox(stack)) return ItemStack.EMPTY;
        BundleContents contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        for (ItemStack content : contents.itemCopyStream().toList()) {
            if (isDisc(content)) {
                return content;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasWool(ItemStack stack) {
        if(!isPortableJukebox(stack)) return false;
        BundleContents contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        for (ItemStack content : contents.itemCopyStream().toList()) {
            if (isWool(content)) {
                return true;
            }
        }
        return false;
    }

    public static Optional<Holder<JukeboxSong>> getSong(HolderLookup.Provider registries, ItemStack stack) {
        ItemStack disc = getDisc(stack);
        if (disc.isEmpty()) return Optional.empty();
        return JukeboxSong.fromStack(disc);
    }

    public static Optional<ResourceKey<JukeboxSong>> getSongKey(HolderLookup.Provider registries, ItemStack stack) {
        return getSong(registries, stack).flatMap(Holder::unwrapKey);
    }

    /**
     * 判断物品栈是否仍能播放指定音乐。
     */
    public static boolean canKeepPlaying(
        HolderLookup.Provider registries, ItemStack stack, ResourceKey<JukeboxSong> songKey
    ) {
        if (!stack.is(InitItem.PORTABLE_JUKEBOX.get())) return false;
        return getSongKey(registries, stack).filter(songKey::equals).isPresent();
    }

    public static Optional<Holder<MobEffect>> getDiscEffect(HolderLookup.Provider registries, ItemStack disc) {
        return JukeboxSong.fromStack(disc)
            .flatMap(Holder::unwrapKey)
            .flatMap(songKey -> JukeboxSongEffectManager.getEffect(registries, songKey));
    }

    public static Optional<Holder<MobEffect>> getJukeboxEffect(HolderLookup.Provider registries, ItemStack stack) {
        return getDiscEffect(registries, getDisc(stack));
    }

    /**
     * 判断实体是否正在非静音播放便携唱片机，供双端的跳舞判定使用
     */
    public static boolean isPlayingAloud(LivingEntity entity) {
        ChestCavityData data = ChestCavityUtil.getData(entity);
        return data.hasTaskIf(task -> {
            if (!(task instanceof PortableJukeboxTask jukeboxTask)) return false;
            int slot = jukeboxTask.getSlot();
            if (slot < 0 || slot >= data.getSlots()) return false;
            return !hasWool(data.getStackInSlot(slot));
        });
    }

    /**
     * 判断指定槽位的便携唱片机是否正在播放，含装有羊毛的静音播放
     */
    public static boolean isPlaying(ChestCavityData data, int slot) {
        return data.hasTaskIf(
            task -> task instanceof PortableJukeboxTask jukeboxTask && jukeboxTask.getSlot() == slot
        );
    }

    private static boolean canInsert(BundleContents contents, ItemStack stack) {
        if (isDisc(stack)) {
            return !hasMatching(contents, PortableJukeboxItem::isDisc);
        }
        if (isWool(stack)) {
            return !hasMatching(contents, PortableJukeboxItem::isWool);
        }
        return false;
    }

    private static boolean hasMatching(BundleContents contents, Predicate<ItemStack> predicate) {
        for (ItemStack stack : contents.itemCopyStream().toList()) {
            if (predicate.test(stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (stack.getCount() != 1 || action != ClickAction.SECONDARY) return false;
        BundleContents contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        ItemStack target = slot.getItem();
        if (target.isEmpty()) {
            if (!contents.isEmpty()) {
                ArrayList<ItemStack> newItems = new ArrayList<>();
                contents.itemCopyStream().forEach(newItems::add);
                ItemStack removed = newItems.removeFirst();
                playRemoveOneSound(player);
                ItemStack remainder = slot.safeInsert(removed);
                if (!remainder.isEmpty()) {
                    newItems.addFirst(remainder);
                }
                stack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(newItems.stream().map(ItemStackTemplate::fromNonEmptyStack).toList()));
            }
        } else if (canInsert(contents, target)) {
            ItemStack taken = slot.safeTake(1, 1, player);
            if (!taken.isEmpty()) {
                ArrayList<ItemStack> newItems = new ArrayList<>();
                newItems.add(taken);
                contents.itemCopyStream().forEach(newItems::add);
                playInsertSound(player);
                stack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(newItems.stream().map(ItemStackTemplate::fromNonEmptyStack).toList()));
            }
        }
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(
        ItemStack stack,
        ItemStack other,
        Slot slot,
        ClickAction action,
        Player player,
        SlotAccess access
    ) {
        if (stack.getCount() != 1) return false;
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        BundleContents contents = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
        if (other.isEmpty()) {
            if (!contents.isEmpty()) {
                ArrayList<ItemStack> newItems = new ArrayList<>();
                contents.itemCopyStream().forEach(newItems::add);
                ItemStack removed = newItems.removeFirst();
                playRemoveOneSound(player);
                access.set(removed);
                stack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(newItems.stream().map(ItemStackTemplate::fromNonEmptyStack).toList()));
            }
        } else if (canInsert(contents, other)) {
            ArrayList<ItemStack> newItems = new ArrayList<>();
            newItems.add(other.split(1));
            contents.itemCopyStream().forEach(newItems::add);
            playInsertSound(player);
            stack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(newItems.stream().map(ItemStackTemplate::fromNonEmptyStack).toList()));
        }
        if (slot instanceof ResourceHandlerSlot resourceSlot
            && resourceSlot.getResourceHandler() instanceof ChestCavityData data) {
            BundleContents updated = stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
            if (!contents.equals(updated)) {
                int index = slot.getSlotIndex();
                ItemStack organ = data.getStackInSlot(index);
                ItemStack previous = organ.copy();
                organ.set(DataComponents.BUNDLE_CONTENTS, updated);
                OrganAttributeUtil.updateOrganAttributeModifier(data, index, previous, organ);
                ChestCavityUtil.syncSlot(data, index, organ);
                // 刷新 ResourceHandlerSlot 的缓存，供菜单随后调用 setChanged。
                slot.getItem();
            }
        }
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        return !display.hideTooltip() && display.shows(DataComponents.BUNDLE_CONTENTS)
               ? Optional.ofNullable(stack.get(DataComponents.BUNDLE_CONTENTS)).map(PortableJukeboxTooltip::new)
               : Optional.empty();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        // 由器官 tooltip 管线接管
    }
}
