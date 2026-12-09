package net.zodiuss.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.zodiuss.addon.block.BlockHitboxDefinition;

public final class LegacyBlockCodecs {
    public static final Codec<BlockHitboxDefinition> HITBOX = RecordCodecBuilder.<BlockHitboxDefinition>create(instance -> instance.group(
            Codec.floatRange(0.0F, 16.0F).fieldOf("offset_x").forGetter(BlockHitboxDefinition::offsetX),
            Codec.floatRange(0.0F, 16.0F).fieldOf("offset_y").forGetter(BlockHitboxDefinition::offsetY),
            Codec.floatRange(0.0F, 16.0F).fieldOf("offset_z").forGetter(BlockHitboxDefinition::offsetZ),
            Codec.floatRange(0.0F, 16.0F).fieldOf("size_x").forGetter(BlockHitboxDefinition::sizeX),
            Codec.floatRange(0.0F, 16.0F).fieldOf("size_y").forGetter(BlockHitboxDefinition::sizeY),
            Codec.floatRange(0.0F, 16.0F).fieldOf("size_z").forGetter(BlockHitboxDefinition::sizeZ)
    ).apply(instance, BlockHitboxDefinition::new)).validate(hitbox -> {
        if (hitbox.sizeX() <= 0.0F || hitbox.sizeY() <= 0.0F || hitbox.sizeZ() <= 0.0F
                || hitbox.offsetX() + hitbox.sizeX() > 16.0F
                || hitbox.offsetY() + hitbox.sizeY() > 16.0F
                || hitbox.offsetZ() + hitbox.sizeZ() > 16.0F) {
            return DataResult.error(() -> "Hitbox must have positive dimensions within the block bounds");
        }
        return DataResult.success(hitbox);
    });

    private LegacyBlockCodecs() {
    }
}
