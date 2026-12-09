package net.zodiuss.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.zodiuss.Additions;
import net.zodiuss.platform.RegistryHelper;

public final class ModEntityTypes {
    public static final ResourceKey<EntityType<?>> ADDON_PROJECTILE_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Additions.id("addon_projectile")
    );

    public static EntityType<AddonProjectileEntity> ADDON_PROJECTILE;

    private ModEntityTypes() {
    }

    @SuppressWarnings("unchecked")
    public static void register() {
        if (RegistryHelper.isNeoForge()) {
            RegistryHelper.queueEntityTypeFactory(
                    Additions.id("addon_projectile"),
                    () -> EntityType.Builder.<AddonProjectileEntity>of(AddonProjectileEntity::new, MobCategory.MISC)
                            .noLootTable()
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build(ADDON_PROJECTILE_KEY)
            );
            Additions.LOGGER.info("Queued additions projectile entity for NeoForge");
            return;
        }

        EntityType<AddonProjectileEntity> type = EntityType.Builder.<AddonProjectileEntity>of(AddonProjectileEntity::new, MobCategory.MISC)
                .noLootTable()
                .sized(0.25F, 0.25F)
                .clientTrackingRange(4)
                .updateInterval(10)
                .build(ADDON_PROJECTILE_KEY);

        ADDON_PROJECTILE = (EntityType<AddonProjectileEntity>) RegistryHelper.registerEntityType(
                Additions.id("addon_projectile"),
                type
        );

        Additions.LOGGER.info("Registered additions projectile entity");
    }

    @SuppressWarnings("unchecked")
    public static void setFromRegistered(EntityType<?> type) {
        ADDON_PROJECTILE = (EntityType<AddonProjectileEntity>) type;
    }
}
