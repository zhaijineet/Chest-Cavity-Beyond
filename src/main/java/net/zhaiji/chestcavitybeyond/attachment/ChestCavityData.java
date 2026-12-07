package net.zhaiji.chestcavitybeyond.attachment;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyondServerConfig;
import net.zhaiji.chestcavitybeyond.api.AttributeBonus;
import net.zhaiji.chestcavitybeyond.api.ChestCavitySize;
import net.zhaiji.chestcavitybeyond.api.ChestCavityType;
import net.zhaiji.chestcavitybeyond.api.task.IChestCavityTask;
import net.zhaiji.chestcavitybeyond.api.task.ISerializableTask;
import net.zhaiji.chestcavitybeyond.entity.goal.UseOrganSkillGoal;
import net.zhaiji.chestcavitybeyond.manager.ChestCavityTypeManager;
import net.zhaiji.chestcavitybeyond.manager.DamageSourceManager;
import net.zhaiji.chestcavitybeyond.manager.TaskManager;
import net.zhaiji.chestcavitybeyond.menu.ChestCavityMenu;
import net.zhaiji.chestcavitybeyond.network.client.packet.SyncChestCavityFlagsPacket;
import net.zhaiji.chestcavitybeyond.network.common.packet.SyncSelectedSlotPacket;
import net.zhaiji.chestcavitybeyond.register.InitAttachmentType;
import net.zhaiji.chestcavitybeyond.register.InitAttribute;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;
import net.zhaiji.chestcavitybeyond.util.MathUtil;
import net.zhaiji.chestcavitybeyond.util.OrganAttributeUtil;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

public class ChestCavityData extends ItemStacksResourceHandler {
    private final List<IChestCavityTask> tasks = new ArrayList<>();

    /**
     * 非玩家实体的物品冷却管理器
     */
    private final ItemCooldowns itemCooldowns = new ItemCooldowns();

    /**
     * 当前选择释放技能的器官槽位索引，-1 表示未选择
     */
    private int selectedSlot = -1;

    /**
     * 剩余氧气缓存
     */
    public double oxygenRemainder;

    private boolean init = false;

    /**
     * 是否需要呼吸
     */
    private boolean needBreath;

    /**
     * 是否需要健康
     */
    private boolean needHealth;

    private ChestCavityType type;

    private ChestCavitySize size = ChestCavitySize.DEFAULT_SIZE;

    private LivingEntity owner;

    /**
     * 血液过滤周期偏移量
     * <p>
     * 随机分布，防止集中判断
     * </P>
     */
    private int filtrationTickOffset;

    /**
     * 光合作用计时器
     */
    private double photosynthesisTimer;

    /**
     * 器官变更计数
     */
    private int organChangeCount;

    /**
     * 缓存的 UseOrganSkillGoal 引用，避免受伤时遍历 goalSelector。
     * 不序列化，由 EntityJoinLevelEvent 设置。
     */
    @Nullable
    private UseOrganSkillGoal skillGoal;

    public ChestCavityData(IAttachmentHolder attachmentHolder) {
        super(ChestCavitySize.DEFAULT_SIZE.getSlots());
        if (attachmentHolder instanceof LivingEntity entity) {
            initializeOwner(entity, ChestCavityTypeManager.getType(entity));
        }
    }

    private ChestCavityData(LivingEntity owner, ChestCavityType type) {
        super(ChestCavitySize.DEFAULT_SIZE.getSlots());
        initializeOwner(owner, type);
    }

    private void initializeOwner(LivingEntity owner, ChestCavityType type) {
        this.owner = owner;
        this.type = type;
        updateSize(type.getSize());
        needBreath = type.getNeedBreath();
        needHealth = type.getNeedHealth();
        if (!owner.level().isClientSide()) {
            filtrationTickOffset = ThreadLocalRandom.current().nextInt(ChestCavityBeyondServerConfig.FILTRATION_PERIOD.get());
        }
    }

    /**
     * 创建只用于预览完整默认布局的胸腔数据
     */
    public static ChestCavityData createPreview(LivingEntity owner, ChestCavityType type) {
        ChestCavityData data = new ChestCavityData(owner, type);
        data.fillDefaultOrgans(false);
        return data;
    }

    /**
     * 初始化器官
     */
    public void init() {
        if (init) return;
        fillDefaultOrgans(true);
        // 首次填充器官后需同步，覆盖 getData 创建默认 attachment 时的空状态
        sync();
    }

    private void fillDefaultOrgans(boolean triggerAddedEvent) {
        stacks.clear();
        NonNullList<Item> organs = type.getOrgans();
        for (int i = 0; i < getSlots(); i++) {
            stacks.set(i, organs.get(i).getDefaultInstance());
            if (triggerAddedEvent) {
                ChestCavityUtil.organAdded(this, i, stacks.get(i));
            }
        }
        initAttributeModifier();
        init = true;
    }

    /**
     * 重置器官
     */
    public void reset() {
        NonNullList<Item> organs = type.getOrgans();
        for (int i = 0; i < getSlots(); i++) {
            ItemStack oldStack = getStackInSlot(i);
            ItemStack newStack = organs.get(i).getDefaultInstance();
            stacks.set(i, newStack);
            // 此处不发增量包
            ChestCavityUtil.changeOrgan(this, i, oldStack, newStack, false);
        }
        initAttributeModifier();
        init = true;
        sync();
    }

    /**
     * 获取选择的技能槽位索引
     *
     * @return 槽位索引，-1 表示未选择
     */
    public int getSelectedSlot() {
        return selectedSlot;
    }

    /**
     * 设置选择的技能槽位索引，默认触发网络同步
     *
     * @param selectedSlot 槽位索引，-1 表示未选择
     */
    public void setSelectedSlot(int selectedSlot) {
        setSelectedSlot(selectedSlot, true);
    }

    /**
     * 设置选择的技能槽位索引
     *
     * @param selectedSlot 槽位索引，-1 表示未选择
     * @param sync         是否触发网络同步
     */
    public void setSelectedSlot(int selectedSlot, boolean sync) {
        this.selectedSlot = selectedSlot;
        if (sync) {
            syncSelectedSlot();
        }
    }

    /**
     * 根据当前 side 双向同步当前选择的技能槽位
     */
    private void syncSelectedSlot() {
        if (owner.level().isClientSide()) {
            ClientPacketDistributor.sendToServer(new SyncSelectedSlotPacket(selectedSlot));
        } else if (owner instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer, new SyncSelectedSlotPacket(selectedSlot));
        }
    }

    /**
     * 获取胸腔类型
     *
     * @return 胸腔类型
     */
    public ChestCavityType getType() {
        return type;
    }

    /**
     * 获取当前胸腔容量大小
     */
    public ChestCavitySize getSize() {
        return size;
    }

    public void setSize(int size) {
        resize(ChestCavitySize.bySlots(size));
    }

    public ItemStack getStackInSlot(int slot) {
        return stacks.get(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        setStackInSlot(slot, stack, true);
    }

    public void setStackInSlot(int slot, ItemStack stack, boolean syncToClient) {
        ItemStack previous = stacks.set(slot, stack);
        if (!ItemStack.matches(previous, stack)) {
            ChestCavityUtil.changeOrgan(this, slot, previous, stack, syncToClient);
        }
    }

    public int getSlots() {
        return size();
    }

    @Override
    protected void onContentsChanged(int slot, ItemStack previous) {
        ItemStack current = getStackInSlot(slot);
        if (!ItemStack.matches(previous, current)) {
            ChestCavityUtil.changeOrgan(this, slot, previous, current);
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        output.putBoolean("init", init);
        ValueOutput.ValueOutputList items = output.childrenList("items");
        for (int slot = 0; slot < getSlots(); slot++) {
            ItemStack stack = stacks.get(slot);
            if (!stack.isEmpty()) {
                ValueOutput item = items.addChild();
                item.putInt("slot", slot);
                item.store("stack", ItemStack.CODEC, stack);
            }
        }

        output.putInt("selectedSlot", selectedSlot);
        output.putBoolean("needBreath", needBreath);
        output.putBoolean("needHealth", needHealth);
        output.putInt("chestCavitySize", size.getId());
        ValueOutput.ValueOutputList savedTasks = output.childrenList("tasks");
        for (IChestCavityTask task : tasks) {
            if (task instanceof ISerializableTask serializableTask) {
                ValueOutput savedTask = savedTasks.addChild();
                savedTask.store("type", Identifier.CODEC, serializableTask.getType());
                savedTask.store("data", CompoundTag.CODEC, serializableTask.serializeNBT(owner.registryAccess()));
            }
        }
    }

    @Override
    public void deserialize(ValueInput input) {
        stacks.clear();

        // 旧存档存在附件但没有 init 字段时，视为已经初始化。
        init = input.getBooleanOr("init", true);
        updateSize(input.getInt("chestCavitySize").map(ChestCavitySize::byId)
                .or(() -> input.getInt("Size").map(ChestCavitySize::bySlots))
                .orElse(type != null ? type.getSize() : ChestCavitySize.DEFAULT_SIZE));

        for (ValueInput item : input.childrenList("items").orElseGet(() -> input.childrenListOrEmpty("Items"))) {
            int slot = item.getInt("slot").orElseGet(() -> item.getIntOr("Slot", -1));
            if (slot >= 0 && slot < getSlots()) {
                // 1.21.1 将物品字段直接保存到槽位条目中。
                item.read("stack", ItemStack.CODEC).or(() -> item.read(ItemStack.MAP_CODEC))
                        .ifPresent(stack -> stacks.set(slot, stack));
            }
        }

        selectedSlot = input.getIntOr("selectedSlot", 0);
        needBreath = input.getBooleanOr("needBreath", false);
        needHealth = input.getBooleanOr("needHealth", false);

        if (!owner.level().isClientSide()) {
            tasks.clear();
            for (ValueInput savedTask : input.childrenListOrEmpty("tasks")) {
                var taskType = savedTask.read("type", Identifier.CODEC);
                if (taskType.isEmpty()) continue;
                CompoundTag data = savedTask.read("data", CompoundTag.CODEC).orElseGet(CompoundTag::new);
                IChestCavityTask task = TaskManager.deserializeTask(this, taskType.get(), owner.registryAccess(), data);
                if (task != null) {
                    tasks.add(task);
                }
            }
        }
    }

    /**
     * 获取器官变更计数
     *
     * @return 器官变更计数
     */
    public int getOrganChangeCount() {
        return organChangeCount;
    }

    /**
     * 递增器官变更计数，通知使用方器官已变化、需要重建缓存
     */
    public void bumpOrganChangeCount() {
        organChangeCount++;
    }

    /**
     * 获取缓存的 UseOrganSkillGoal 引用
     *
     * @return 缓存的 Goal 引用，未设置时为 null
     */
    @Nullable
    public UseOrganSkillGoal getSkillGoal() {
        return skillGoal;
    }

    /**
     * 设置缓存的 UseOrganSkillGoal 引用
     *
     * @param skillGoal Goal 引用
     */
    public void setSkillGoal(@Nullable UseOrganSkillGoal skillGoal) {
        this.skillGoal = skillGoal;
    }

    /**
     * 更新胸腔容量并保留仍在范围内的器官，不触发 resize 的副作用（缩小不掉落物品、不关闭菜单等）
     * <p>
     * 供网络反序列化（{@link ChestCavityDataSyncHandler#read}）和 menu 初始化直接设置 size 使用，
     * 避免触发 resize 的掉落/关菜单副作用。
     * </p>
     */
    public void updateSize(ChestCavitySize newSize) {
        if (size == newSize) return;

        NonNullList<ItemStack> resized = NonNullList.withSize(newSize.getSlots(), ItemStack.EMPTY);
        for (int i = 0; i < Math.min(size(), resized.size()); i++) {
            resized.set(i, stacks.get(i));
        }
        setStacks(resized);
        size = newSize;
    }

    /**
     * 调整胸腔容量大小
     * 缩小时多余器官先尝试放入玩家背包，放不下再掉落到脚下
     */
    public void resize(ChestCavitySize newSize) {
        if (!owner.isAlive() || !(owner.level() instanceof ServerLevel serverLevel)) return;

        if (newSize != size) {
            int oldSlots = size.getSlots();
            int newSlots = newSize.getSlots();

            if (newSlots < oldSlots) {
                // 缩小：处理多余器官
                List<ItemStack> excess = new ArrayList<>();
                for (int i = newSlots; i < oldSlots; i++) {
                    ItemStack stack = getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        excess.add(stack.copy());
                        stacks.set(i, ItemStack.EMPTY);
                        ChestCavityUtil.changeOrgan(this, i, stack, ItemStack.EMPTY, false);
                    }
                }
                // 尝试放入玩家背包
                if (owner instanceof Player player) {
                    for (ItemStack stack : excess) {
                        if (!player.getInventory().add(stack)) {
                            player.drop(stack, false);
                        }
                    }
                } else {
                    // 非玩家实体，直接掉落
                    for (ItemStack stack : excess) {
                        owner.spawnAtLocation(serverLevel, stack);
                    }
                }
            }

            updateSize(newSize);
            // 缩小后 selectedSlot 可能指向已移除的槽位，重置为未选择
            if (selectedSlot >= newSlots) {
                setSelectedSlot(-1, false);
            }
            OrganAttributeUtil.updateScale(this);

            // 关闭后重新打开本实体胸腔的 GUI，更新布局
            for (ServerPlayer player : serverLevel.players()) {
                if (player.containerMenu instanceof ChestCavityMenu menu && menu.getData() == this) {
                    player.closeContainer();
                    ChestCavityUtil.openChestCavity(player, owner);
                }
            }
            sync();
        }
    }

    /**
     * 获取胸腔主人
     *
     * @return 胸腔主人
     */
    public @Nullable LivingEntity getOwner() {
        return owner;
    }

    /**
     * 获取当前胸腔槽位的列表副本
     */
    public NonNullList<ItemStack> getOrgans() {
        return copyToList();
    }

    /**
     * @return 是否需要呼吸
     */
    public boolean isNeedBreath() {
        return needBreath;
    }

    public void setNeedBreath(boolean needBreath) {
        this.needBreath = needBreath;
        syncChestCavityFlags();
    }

    /**
     * @return 是否需要健康
     */
    public boolean isNeedHealth() {
        return needHealth;
    }

    public void setNeedHealth(boolean needHealth) {
        this.needHealth = needHealth;
        syncChestCavityFlags();
    }

    /**
     * 向所有追踪者增量同步是否需要呼吸/健康
     */
    private void syncChestCavityFlags() {
        if (owner.level().isClientSide()) return;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            owner,
            new SyncChestCavityFlagsPacket(owner.getId(), needBreath, needHealth)
        );
    }

    /**
     * 是否拥有某个器官
     */
    public boolean hasOrgan(Item item) {
        for (int i = 0; i < getSlots(); i++) {
            if (stacks.get(i).is(item)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasOrgan(ItemStack stack) {
        for (int i = 0; i < getSlots(); i++) {
            if (ItemStack.isSameItemSameComponents(stacks.get(i), stack)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasOrgan(TagKey<Item> tag) {
        for (int i = 0; i < getSlots(); i++) {
            if (stacks.get(i).is(tag)) {
                return true;
            }
        }
        return false;
    }

    public boolean hasOrgan(Predicate<ItemStack> predicate) {
        for (int i = 0; i < getSlots(); i++) {
            if (predicate.test(stacks.get(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获得同类器官在胸腔内的数量
     */
    public int getOrganCount(Item item) {
        int count = 0;
        for (int i = 0; i < getSlots(); i++) {
            if (stacks.get(i).is(item)) {
                count++;
            }
        }
        return count;
    }

    public int getOrganCount(ItemStack stack) {
        int count = 0;
        for (int i = 0; i < getSlots(); i++) {
            if (ItemStack.isSameItemSameComponents(stacks.get(i), stack)) {
                count++;
            }
        }
        return count;
    }

    public int getOrganCount(TagKey<Item> tag) {
        int count = 0;
        for (int i = 0; i < getSlots(); i++) {
            if (stacks.get(i).is(tag)) {
                count++;
            }
        }
        return count;
    }

    public int getOrganCount(Predicate<ItemStack> predicate) {
        int count = 0;
        for (int i = 0; i < getSlots(); i++) {
            if (predicate.test(stacks.get(i))) {
                count++;
            }
        }
        return count;
    }

    /**
     * 获得同类标签下不同种类的器官数量
     */
    public int getDistinctOrganTypeCount(TagKey<Item> tag) {
        Set<Item> distinctItems = new HashSet<>();
        for (int i = 0; i < getSlots(); i++) {
            if (stacks.get(i).is(tag)) {
                distinctItems.add(stacks.get(i).getItem());
            }
        }
        return distinctItems.size();
    }

    /**
     * 获取第一个匹配的器官
     */
    public Optional<ItemStack> getFirstOrgan(Item item) {
        for (int i = 0; i < getSlots(); i++) {
            if (stacks.get(i).getItem() == item) {
                return Optional.of(stacks.get(i));
            }
        }
        return Optional.empty();
    }

    public Optional<ItemStack> getFirstOrgan(ItemStack stack) {
        for (int i = 0; i < getSlots(); i++) {
            if (ItemStack.isSameItemSameComponents(stacks.get(i), stack)) {
                return Optional.of(stacks.get(i));
            }
        }
        return Optional.empty();
    }

    public Optional<ItemStack> getFirstOrgan(TagKey<Item> tag) {
        for (int i = 0; i < getSlots(); i++) {
            if (stacks.get(i).is(tag)) {
                return Optional.of(stacks.get(i));
            }
        }
        return Optional.empty();
    }

    public Optional<ItemStack> getFirstOrgan(Predicate<ItemStack> predicate) {
        for (int i = 0; i < getSlots(); i++) {
            if (predicate.test(stacks.get(i))) {
                return Optional.of(stacks.get(i));
            }
        }
        return Optional.empty();
    }

    /**
     * 根据指定条件筛选器官
     *
     * @param predicate 筛选条件
     * @return 匹配的器官列表
     */
    public List<ItemStack> filterOrgans(Predicate<ItemStack> predicate) {
        List<ItemStack> list = new ArrayList<>();
        for (int i = 0; i < getSlots(); i++) {
            if (predicate.test(stacks.get(i))) {
                list.add(stacks.get(i));
            }
        }
        return list;
    }

    /**
     * 触发 attachment 同步到所有 tracking 玩家
     */
    public void sync() {
        owner.syncData(InitAttachmentType.CHEST_CAVITY);
    }

    /**
     * 初始化修饰符
     */
    public void initAttributeModifier() {
        // 应用胸腔类型的默认属性加成
        for (AttributeBonus bonus : type.getTypeDefaultBonuses()) {
            OrganAttributeUtil.updateAttributeModifier(owner, bonus.attribute(), bonus.create(ChestCavityBeyond.of("type_default")));
        }

        // 应用所有器官的基础属性和补偿属性
        for (int i = 0; i < getSlots(); i++) {
            ItemStack stack = getStackInSlot(i);
            if (stack.isEmpty()) continue;
            OrganAttributeUtil.updateOrganAttributeModifier(this, i, ItemStack.EMPTY, stack);
            for (AttributeBonus bonus : type.getAttributeBonuses(stack.getItem())) {
                OrganAttributeUtil.updateAttributeModifier(owner, bonus.attribute(), bonus.create(ChestCavityUtil.getSlotId(i)));
            }
        }

        // 多轮刷新所有动态器官的 modifier 直到稳定
        OrganAttributeUtil.refreshAllDynamicAttributes(this);

        OrganAttributeUtil.updateDefaultModifier(this);
        OrganAttributeUtil.updateScale(this);
    }

    /**
     * 器官tick
     */
    public void tick() {
        if (!owner.level().isClientSide()) {
            applyHealth();
            applyFiltration();
            applyPhotosynthesis();
            for (int i = 0; i < getSlots(); i++) {
                ItemStack stack = stacks.get(i);
                ChestCavityUtil.organTick(this, i, stack);
            }
        }
        if (!(owner instanceof Player) && !owner.level().isClientSide()) {
            itemCooldowns.tick();
        }
        // 客户端和服务端都要执行task
        Iterator<IChestCavityTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            IChestCavityTask task = iterator.next();
            task.tick(owner);
            if (task.canRemove(owner)) {
                task.onRemoved(owner);
                iterator.remove();
            }
        }
    }

    /**
     * 获取非玩家实体的物品冷却管理器
     *
     * @return 物品冷却管理器
     */
    public ItemCooldowns getItemCooldowns() {
        return itemCooldowns;
    }

    /**
     * 添加胸腔任务
     *
     * @param task 胸腔任务
     */
    public void addTask(IChestCavityTask task) {
        tasks.add(task);
        task.onAdded(owner);
    }

    /**
     * 获取胸腔任务列表
     *
     * @return 胸腔任务列表
     */
    public List<IChestCavityTask> getTasks() {
        return tasks;
    }

    /**
     * 检查是否存在符合条件的任务
     *
     * @param predicate 匹配条件
     * @return 是否存在符合条件的任务
     */
    public boolean hasTaskIf(Predicate<IChestCavityTask> predicate) {
        for (IChestCavityTask task : tasks) {
            if (predicate.test(task)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取第一个符合条件的任务
     *
     * @param predicate 匹配条件
     * @return 第一个符合条件的任务
     */
    public Optional<IChestCavityTask> getFirstTaskIf(Predicate<IChestCavityTask> predicate) {
        for (IChestCavityTask task : tasks) {
            if (predicate.test(task)) {
                return Optional.of(task);
            }
        }
        return Optional.empty();
    }

    /**
     * 删除第一个符合条件的任务
     *
     * @param predicate 匹配条件
     * @return 是否成功删除
     */
    public boolean removeTaskIf(Predicate<IChestCavityTask> predicate) {
        Iterator<IChestCavityTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            IChestCavityTask task = iterator.next();
            if (predicate.test(task)) {
                task.onRemoved(owner);
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    /**
     * 删除指定的任务实例
     *
     * @param task 要删除的任务
     * @return 是否成功删除
     */
    public boolean removeTask(IChestCavityTask task) {
        Iterator<IChestCavityTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            IChestCavityTask current = iterator.next();
            if (current == task) {
                task.onRemoved(owner);
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    /**
     * 删除所有符合条件的任务
     *
     * @param predicate 匹配条件
     * @return 删除的任务数量
     */
    public int removeTasks(Predicate<IChestCavityTask> predicate) {
        int removed = 0;
        Iterator<IChestCavityTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            IChestCavityTask task = iterator.next();
            if (predicate.test(task)) {
                task.onRemoved(owner);
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    /**
     * 清空所有任务
     */
    public void clearTasks() {
        Iterator<IChestCavityTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            IChestCavityTask task = iterator.next();
            task.onRemoved(owner);
            iterator.remove();
        }
    }

    /**
     * 如果健康小于等于0，就会持续受伤
     */
    private void applyHealth() {
        if (!needHealth) return;
        double health = getCurrentValue(InitAttribute.HEALTH);
        if (health <= 0) {
            owner.hurt(DamageSourceManager.organLoss(owner.level()), 2);
        }
    }

    /**
     * 应用血液过滤效果
     *
     * <pre>
     *  filtration |  duration
     * ------------|--------------
     *    0.0      | 30 (1.5s)
     *   -0.5      | 36 (1.8s)
     *   -1.0      | 51 (2.55s)
     *   -1.5      | 71 (3.55s)
     *   -2.0      | 96 (4.8s)
     *   -2.5      | 124 (6.2s)
     *   -3.0      | 155 (7.75s)
     *   -3.5      | 188 (9.4s)
     *   -4.0      | 223 (11.15s)
     * </pre>
     */
    private void applyFiltration() {
        double filtration = getDifferenceValue(InitAttribute.FILTRATION);
        if (filtration >= 0) return;
        int period = ChestCavityBeyondServerConfig.FILTRATION_PERIOD.get();
        // 配置热重载导致周期变小时，越界的偏移量会使过滤永不触发，需重新随机
        if (filtrationTickOffset >= period) {
            filtrationTickOffset = ThreadLocalRandom.current().nextInt(period);
        }
        if (owner.tickCount % period == filtrationTickOffset && !(owner instanceof Player player && player.getAbilities().invulnerable)) {
            int amplifier = Math.max(0, (int) Math.floor(-filtration / 2));
            owner.addEffect(new MobEffectInstance(MobEffects.POISON, (int) (30 * MathUtil.getInverseScale(filtration)), amplifier));
        }
    }

    /**
     * 在白天且能看见天空时，随时间恢复饥饿值、饱和度（仅玩家）和生命值
     */
    private void applyPhotosynthesis() {
        double photosynthesis = getCurrentValue(InitAttribute.PHOTOSYNTHESIS);
        if (photosynthesis <= 0) return;
        Level level = owner.level();
        if (!level.isBrightOutside() || !level.canSeeSky(owner.blockPosition())) return;
        photosynthesisTimer += photosynthesis;
        if (photosynthesisTimer >= 800) {
            photosynthesisTimer = 0;
            if (owner instanceof Player player) {
                FoodData foodData = player.getFoodData();
                if (foodData.getFoodLevel() < 20) {
                    foodData.add(1, 0);
                } else {
                    foodData.add(0, 1);
                }
            }
            owner.heal(1.0F);
        }
    }

    /**
     * 获取当前属性和默认属性的差值
     *
     * @param attribute 属性
     * @return 当前属性和默认属性的差值
     */
    public double getDifferenceValue(Holder<Attribute> attribute) {
        return getCurrentValue(attribute) - getDefaultValue(attribute);
    }

    /**
     * 获取默认属性值
     *
     * @param attribute 属性
     * @return 默认属性值
     */
    public double getDefaultValue(Holder<Attribute> attribute) {
        Map<Holder<Attribute>, Double> typeAttrs = type.getDefaultAttributes(owner.getType());
        if (typeAttrs.containsKey(attribute)) {
            return typeAttrs.get(attribute);
        }
        AttributeInstance instance = owner.getAttribute(attribute);
        return instance != null ? instance.getBaseValue() : 0;
    }

    /**
     * 获取当前属性值
     *
     * @param attribute 属性
     * @return 当前属性值
     */
    public double getCurrentValue(Holder<Attribute> attribute) {
        return owner.getAttributeValue(attribute);
    }

    /**
     * 实体转换时调用，根据源类型的转换映射将器官转为目标类型对应的器官
     * <p>
     * 例如村民（HUMAN）→ 僵尸村民（UNDEAD）时，MUSCLE 会变为 ROTTEN_MUSCLE。
     * 无映射的器官保持原样。
     * </p>
     *
     * @param sourceType 源胸腔类型，用于查找转换映射
     */
    public void convertOrgans(ChestCavityType sourceType) {
        // 重置为目标胸腔类型的设置（size 保留旧值）
        needBreath = type.getNeedBreath();
        needHealth = type.getNeedHealth();

        // 检测当前器官是否为源类型原始默认器官（未被修改过）
        NonNullList<Item> sourceDefaults = sourceType.getOrgans();
        boolean unchanged = true;
        for (int i = 0; i < stacks.size(); i++) {
            if (stacks.get(i).getItem() != sourceDefaults.get(i)) {
                unchanged = false;
                break;
            }
        }

        if (unchanged) {
            // 未被修改过：直接初始化
            init = false;
            init();
        } else {
            // 已被修改过：逐个按源类型的映射表转换
            for (int i = 0; i < getSlots(); i++) {
                ItemStack current = stacks.get(i);
                if (current.isEmpty()) continue;

                ItemStack converted = sourceType.getConversionResult(
                    ChestCavityUtil.createContext(this, i, current),
                    type.getId()
                );
                if (converted != current || !ItemStack.isSameItemSameComponents(converted, current)) {
                    stacks.set(i, converted);
                }
            }

            // 属性修饰符：新实体上没有旧修饰符（NeoForge 不拷贝 AttributeModifier），直接全量应用
            initAttributeModifier();

            // 触发 organAdded：确保 add 专有效果在新实体上正确初始化
            for (int i = 0; i < getSlots(); i++) {
                ItemStack stack = stacks.get(i);
                if (!stack.isEmpty()) {
                    ChestCavityUtil.organAdded(this, i, stack);
                }
            }
        }
        // 器官转换直接操作 stacks，不经 changeOrgan，需单独标记变更计数
        bumpOrganChangeCount();
        // 注意：此处不能 setSkillGoal(null)。
        // Mob.convertTo() 的执行顺序为 addFreshEntity(outcome)（触发 EntityJoinLevelEvent
        // → 注入 Goal + setSkillGoal）→ onLivingConvert（触发 convertOrgans）。
        // 若在此清空，EntityJoinLevelEvent 已设置的 skillGoal 会被抹掉，且不会再次触发。
        // onLivingConvert 的 copyAttachmentsFrom 直接操作 map 不触发 syncData，需主动同步
        // unchanged 分支已由 init() 末尾同步，无需重复
        if (!unchanged) {
            sync();
        }
    }
}
