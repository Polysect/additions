package net.zodiuss.addon.action.runtime.handler;

import com.google.gson.JsonParser;
import net.zodiuss.addon.action.runtime.ActionExecutor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ActionRegistryTest {
    @Test
    void preservesExistingOrderAndAppendsNewOperations() {
        assertEquals(List.of("command", "item", "block", "entity", "repeat", "random", "fill", "explosion",
                "sound", "particle", "structure", "effect", "impulse", "message", "time", "difficulty"),
                ActionExecutor.INSTANCE.operationNames());
    }

    @Test
    void handlerSnapshotCannotChangeDispatchOrder() {
        assertThrows(UnsupportedOperationException.class, () -> ActionExecutor.INSTANCE.operationNames().clear());
    }

    @Test
    void metadataAndUnknownOperationsRemainIgnored() {
        assertDoesNotThrow(() -> ActionExecutor.INSTANCE.dispatch(
                JsonParser.parseString("{\"delay\":1,\"unknown\":{}}").getAsJsonObject(), null));
    }
}
