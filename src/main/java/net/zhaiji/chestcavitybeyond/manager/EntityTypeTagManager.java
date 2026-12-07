package net.zhaiji.chestcavitybeyond.manager;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;

/**
 * 实体类型 Tag 注册中心
 * <p>
 * 提供数据驱动的生物分类声明，命中后优先于 {@link ChestCavityTypeManager#getType(net.minecraft.world.entity.LivingEntity)} 内的 instanceof 推断。
 * 附属 mod 与整合包可通过数据包向这些 Tag 追加实体类型。
 * </p>
 * <p>
 * 该优先级只作用于尚未注册过的实体类型：预先注册（{@link net.zhaiji.chestcavitybeyond.event.CommonEventHandler#handlerFMLLoadCompleteEvent}）
 * 与兼容注册的实体类型、以及此前被查询并缓存过分类的实体类型，都会直接返回既有分类而不查询 Tag。
 * 运行期 /reload 修改 Tag 也不会重算已缓存的分类，需要重启服务器或重进世界生效。
 * </p>
 */
public class EntityTypeTagManager {
    /**
     * 两栖生物
     * <p>
     * 用于声明水陆皆可存活的生物，命中后映射为 {@link ChestCavityTypeManager#AMPHIBIOUS}。
     * 判定标准是「水下不溺水且陆地不窒息干枯」：美西螈离开水后会持续受 dryOut 伤害，属水生而非两栖；
     * 青蛙与海龟在陆地无任何伤害机制，属两栖。未预先注册的两栖生物会因
     * {@link net.minecraft.world.entity.animal.fish.WaterAnimal} 等判定被误判为水生。
     * </p>
     */
    public static final TagKey<EntityType<?>> AMPHIBIOUS = TagKey.create(Registries.ENTITY_TYPE, ChestCavityBeyond.of("amphibious"));
}
