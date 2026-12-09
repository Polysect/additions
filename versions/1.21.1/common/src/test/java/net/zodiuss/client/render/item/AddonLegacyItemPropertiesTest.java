package net.zodiuss.client.render.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddonLegacyItemPropertiesTest {
    @Test
    void drawProgressMatchesGeneratedBowStageThresholdsAtCustomDrawTimes() {
        assertEquals(0.0F, AddonLegacyItemProperties.pullProgress(72000, 72000, 40));
        assertEquals(0.65F, AddonLegacyItemProperties.pullProgress(72000, 71974, 40));
        assertEquals(0.9F, AddonLegacyItemProperties.pullProgress(72000, 71964, 40));
        assertEquals(1.0F, AddonLegacyItemProperties.pullProgress(72000, 71960, 40));
    }

    @Test
    void progressIsClampedAndInvalidDurationCannotDivideByZero() {
        assertEquals(0.0F, AddonLegacyItemProperties.pullProgress(72000, 72001, 20));
        assertEquals(1.0F, AddonLegacyItemProperties.pullProgress(72000, 71000, 20));
        assertEquals(1.0F, AddonLegacyItemProperties.pullProgress(72000, 71999, 0));
    }
}
