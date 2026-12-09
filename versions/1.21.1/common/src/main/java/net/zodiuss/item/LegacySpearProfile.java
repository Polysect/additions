package net.zodiuss.item;

import net.zodiuss.platform.LegacyToolMaterial;

public record LegacySpearProfile(
        float attackDuration, float damageMultiplier, float delay,
        float dismountTime, float dismountThreshold, float knockbackTime,
        float knockbackThreshold, float damageTime, float damageThreshold
) {
    public static LegacySpearProfile forTier(LegacyToolMaterial tier) {
        return switch (tier) {
            case WOOD -> new LegacySpearProfile(0.65F, 0.7F, 0.75F, 5.0F, 14.0F, 10.0F, 5.1F, 15.0F, 4.6F);
            case STONE -> new LegacySpearProfile(0.75F, 0.82F, 0.7F, 4.5F, 13.0F, 9.0F, 5.1F, 13.75F, 4.6F);
            case COPPER -> new LegacySpearProfile(0.85F, 0.82F, 0.65F, 4.0F, 12.0F, 8.25F, 5.1F, 12.5F, 4.6F);
            case IRON -> new LegacySpearProfile(0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F);
            case GOLD -> new LegacySpearProfile(0.95F, 0.7F, 0.7F, 3.5F, 13.0F, 8.5F, 5.1F, 13.75F, 4.6F);
            case DIAMOND -> new LegacySpearProfile(1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F);
            case NETHERITE -> new LegacySpearProfile(1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F);
        };
    }

    public int delayTicks() {
        return (int) (delay * 20.0F);
    }

    public boolean canDamage(int ticksAfterDelay, double relativeSpeed) {
        return ticksAfterDelay >= 0 && ticksAfterDelay <= (int) (damageTime * 20.0F) && relativeSpeed >= damageThreshold;
    }

    public boolean canKnockback(int ticksAfterDelay, double attackerSpeed) {
        return ticksAfterDelay >= 0 && ticksAfterDelay <= (int) (knockbackTime * 20.0F) && attackerSpeed >= knockbackThreshold;
    }

    public boolean canDismount(int ticksAfterDelay, double attackerSpeed) {
        return ticksAfterDelay >= 0 && ticksAfterDelay <= (int) (dismountTime * 20.0F) && attackerSpeed >= dismountThreshold;
    }
}
