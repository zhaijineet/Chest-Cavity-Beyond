package net.zhaiji.chestcavitybeyond.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;
import net.zhaiji.chestcavitybeyond.api.AttributeBonus;
import net.zhaiji.chestcavitybeyond.api.ChestCavityType;
import net.zhaiji.chestcavitybeyond.client.manager.EasterEggManager;
import net.zhaiji.chestcavitybeyond.manager.ChestCavityTypeManager;
import net.zhaiji.chestcavitybeyond.manager.ItemTagManager;
import net.zhaiji.chestcavitybeyond.manager.OrganManager;
import net.zhaiji.chestcavitybeyond.util.ChestCavityUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 在 JEI 中注册胸腔类型信息页面，让玩家能浏览所有胸腔类型的器官布局和附加实体。
 */
@JeiPlugin
public class ChestCavityJeiPlugin implements IModPlugin {
    public static final IRecipeType<ChestCavityTypeDisplay> CHEST_CAVITY_TYPE = IRecipeType.create(
        ChestCavityBeyond.MOD_ID,
        "chest_cavity_type",
        ChestCavityTypeDisplay.class
    );

    @Override
    public Identifier getPluginUid() {
        return ChestCavityBeyond.of("jei_plugin");
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        registration.register(
            JeiEntityIngredient.TYPE,
            List.of(),
            JeiEntityIngredientHelper.INSTANCE,
            JeiEntityIngredientRenderer.INSTANCE,
            JeiEntityIngredient.CODEC
        );
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IJeiHelpers jeiHelpers = registration.getJeiHelpers();
        registration.addRecipeCategories(
            new ChestCavityTypeCategory(
                jeiHelpers.getGuiHelper(),
                jeiHelpers.getIngredientManager().getIngredientRenderer(VanillaTypes.ITEM_STACK)
            )
        );
        for (OrganAttributeGuide guide : OrganAttributeGuide.ENTRIES) {
            registration.addRecipeCategories(new OrganAttributeCategory(jeiHelpers.getGuiHelper(), guide));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // 构建反向映射：ChestCavityType → List<EntityType<?>>
        Map<ChestCavityType, List<EntityType<?>>> typeToEntities = new HashMap<>();

        for (Map.Entry<EntityType<? extends LivingEntity>, ChestCavityType> entry :
            ChestCavityTypeManager.ENTITY_CHEST_CAVITY_TYPE_MAP.entrySet()) {
            typeToEntities.computeIfAbsent(entry.getValue(), k -> new ArrayList<>()).add(entry.getKey());
        }

        // 为每个注册的胸腔类型创建 Display
        List<ChestCavityTypeDisplay> displays = new ArrayList<>();
        for (Map.Entry<Identifier, ChestCavityType> entry :
            ChestCavityTypeManager.CHEST_CAVITY_TYPE_REGISTRY.entrySet()) {
            Identifier typeId = entry.getKey();
            ChestCavityType type = entry.getValue();
            List<EntityType<?>> entities = typeToEntities.getOrDefault(type, List.of());
            displays.add(new ChestCavityTypeDisplay(typeId, type, entities));
        }

        registration.addRecipes(CHEST_CAVITY_TYPE, displays);
        registerOrganAttributeRecipes(registration);
    }

    private static void registerOrganAttributeRecipes(IRecipeRegistration registration) {
        Map<Holder<Attribute>, Set<Item>> organsByAttribute = new HashMap<>();
        OrganManager.getRegistry().forEach((item, organ) -> {
            ItemStack stack = item.getDefaultInstance();
            for (Holder<Attribute> attribute : organ.getAttributeModifiers(ChestCavityUtil.createContext(null, 0, stack)).keySet()) {
                organsByAttribute.computeIfAbsent(attribute, key -> new HashSet<>()).add(item);
            }
        });
        for (ChestCavityType type : ChestCavityTypeManager.CHEST_CAVITY_TYPE_REGISTRY.values()) {
            type.getAllAttributeBonuses().forEach((item, bonuses) -> {
                for (AttributeBonus bonus : bonuses) {
                    organsByAttribute.computeIfAbsent(bonus.attribute(), key -> new HashSet<>()).add(item);
                }
            });
        }

        for (OrganAttributeGuide guide : OrganAttributeGuide.ENTRIES) {
            Set<Item> organs = organsByAttribute.get(guide.attribute());
            if (organs == null) continue;
            List<ItemStack> stacks = organs.stream()
                .sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey))
                .map(Item::getDefaultInstance)
                .toList();
            registration.addRecipes(OrganAttributeCategory.recipeType(guide), List.of(new OrganAttributeCategory.Display(stacks)));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // 遍历 chest_openers tag，将所有开胸器注册为催化剂
        BuiltInRegistries.ITEM.get(ItemTagManager.CHEST_OPENERS)
            .ifPresent(holderSet -> {
                for (Holder<Item> holder : holderSet) {
                    registration.addCraftingStation(
                            CHEST_CAVITY_TYPE,
                        holder.value().getDefaultInstance()
                    );
                }
            });
    }

    @Override
    public void onRuntimeUnavailable() {
        JeiEntityCache.clear();
        JeiChestCavityPreviewCache.clear();
        JeiOrganTooltipContext.clear();
        EasterEggManager.clearHerobrinePlayerCache();
    }
}
