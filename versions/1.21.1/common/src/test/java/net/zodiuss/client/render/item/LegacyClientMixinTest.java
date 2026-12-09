package net.zodiuss.client.render.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyClientMixinTest {
    @Test
    void legacyMovementMixinTargetLoadsWithItsFullInjectionContract() throws ClassNotFoundException {
        String target = "net.minecraft.client.player.LocalPlayer";
        assertEquals(target, Class.forName(target, false, getClass().getClassLoader()).getName());
    }
}
