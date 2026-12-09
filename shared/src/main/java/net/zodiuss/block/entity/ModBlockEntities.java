package net.zodiuss.block.entity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.zodiuss.Additions;
import net.zodiuss.platform.RegistryHelper;

import java.util.List;
import java.util.Set;

public final class ModBlockEntities {
    public static BlockEntityType<AddonFurnaceBlockEntity> ADDON_FURNACE;

    private ModBlockEntities() {
    }

    public static void register(List<Block> furnaceBlocks) {
        if (furnaceBlocks.isEmpty()) {
            return;
        }

        if (RegistryHelper.isNeoForge()) {
            // Defer creation to RegisterEvent when registry is writable
            RegistryHelper.queueBlockEntityFactory(
                    Additions.id("addon_furnace"),
                    () -> new BlockEntityType<>(AddonFurnaceBlockEntity::new, Set.copyOf(furnaceBlocks))
            );
            Additions.LOGGER.info("Queued additions furnace block entity for {} block(s)", furnaceBlocks.size());
            return;
        }

        BlockEntityType<AddonFurnaceBlockEntity> type = new BlockEntityType<>(AddonFurnaceBlockEntity::new, Set.copyOf(furnaceBlocks));

        @SuppressWarnings("unchecked")
        BlockEntityType<AddonFurnaceBlockEntity> registered = (BlockEntityType<AddonFurnaceBlockEntity>) RegistryHelper.registerBlockEntity(
                Additions.id("addon_furnace"),
                type
        );
        ADDON_FURNACE = registered;

        Additions.LOGGER.info("Registered additions furnace block entity for {} block(s)", furnaceBlocks.size());
    }

    @SuppressWarnings("unchecked")
    public static void setFromRegistered(BlockEntityType<?> type) {
        ADDON_FURNACE = (BlockEntityType<AddonFurnaceBlockEntity>) type;
    }
}
