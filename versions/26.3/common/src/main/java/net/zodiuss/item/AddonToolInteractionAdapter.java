package net.zodiuss.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.zodiuss.addon.item.ItemType;

final class AddonToolInteractionAdapter {
    private AddonToolInteractionAdapter() {
    }

    static InteractionResult useOn(ItemType type, UseOnContext context) {
        ResourceKey<BlockTransformer> key = switch (type) {
            case AXE -> BlockTransformers.AXE;
            case HOE -> BlockTransformers.HOE;
            case SHOVEL -> BlockTransformers.SHOVEL;
            default -> null;
        };
        if (key == null) {
            return InteractionResult.PASS;
        }

        var transformer = context.getItemInHand().get(DataComponents.BLOCK_TRANSFORMER);
        if (transformer == null) {
            transformer = context.getLevel().registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER).getOrThrow(key);
        }
        InteractionResult result = transformer.value().transformBlock(context);
        if (result.consumesAction() || type != ItemType.SHOVEL || context.getClickedFace() == Direction.DOWN) {
            return result;
        }

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CampfireBlock) || !state.getValue(CampfireBlock.LIT)) {
            return InteractionResult.PASS;
        }

        Player player = context.getPlayer();
        if (!level.isClientSide()) {
            level.levelEvent(null, 1009, pos, 0);
        }
        CampfireBlock.douse(player, level, pos, state);
        if (!level.isClientSide()) {
            BlockState extinguished = state.setValue(CampfireBlock.LIT, false);
            level.setBlock(pos, extinguished, 11);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, extinguished));
            if (player != null) {
                context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
            }
        }
        return InteractionResult.SUCCESS;
    }
}
