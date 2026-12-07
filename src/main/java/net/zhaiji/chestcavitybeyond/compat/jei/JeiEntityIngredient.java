package net.zhaiji.chestcavitybeyond.compat.jei;

import com.mojang.serialization.Codec;
import mezz.jei.api.ingredients.IIngredientType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.zhaiji.chestcavitybeyond.ChestCavityBeyond;

import java.util.Objects;

public record JeiEntityIngredient(Identifier entityTypeIdentifier) {
    public static final IIngredientType<JeiEntityIngredient> TYPE = new IIngredientType<>() {
        @Override
        public Class<? extends JeiEntityIngredient> getIngredientClass() {
            return JeiEntityIngredient.class;
        }

        @Override
        public String getUid() {
            return ChestCavityBeyond.MOD_ID + ":entity";
        }
    };

    public static final Codec<JeiEntityIngredient> CODEC = BuiltInRegistries.ENTITY_TYPE.byNameCodec().xmap(
        JeiEntityIngredient::new,
        JeiEntityIngredient::entityType
    );

    public JeiEntityIngredient {
        Objects.requireNonNull(entityTypeIdentifier, "entityTypeIdentifier");
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(entityTypeIdentifier)) {
            throw new IllegalArgumentException("Unknown entity type: " + entityTypeIdentifier);
        }
    }

    public JeiEntityIngredient(EntityType<?> entityType) {
        this(getEntityTypeIdentifier(entityType));
    }

    private static Identifier getEntityTypeIdentifier(EntityType<?> entityType) {
        Objects.requireNonNull(entityType, "entityType");
        return BuiltInRegistries.ENTITY_TYPE.getResourceKey(entityType)
            .orElseThrow(() -> new IllegalArgumentException("Unregistered entity type: " + entityType))
            .identifier();
    }

    public EntityType<?> entityType() {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(entityTypeIdentifier)
            .orElseThrow(() -> new IllegalStateException("Unknown entity type: " + entityTypeIdentifier));
    }
}
