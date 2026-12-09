package net.zodiuss.additions.internal.dropengine;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.zodiuss.addon.action.runtime.ActionContext;
import net.zodiuss.addon.action.runtime.ActionExecutor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ActionPositionTest {
    private static final BlockPos BLOCK = new BlockPos(3, 64, -6);
    private final ActionContext context = new ActionContext(
            Identifier.parse("test:position"), null, BLOCK, null, null, null,
            RandomSource.create(1), "$", -1);

    @Test
    void playerPointOriginKeepsFractionalCoordinates() {
        Vec3 player = new Vec3(3.125, 64.25, -5.875);
        assertEquals(player, DropEngine.pointOrigin(object("{\"pos\":\"player\"}"), BLOCK, player, true));
        assertEquals(player, DropEngine.pointOrigin(object("{\"anchor\":\"#pPos\"}"), BLOCK, player, true));
        assertEquals(Vec3.atCenterOf(BLOCK),
                DropEngine.pointOrigin(object("{\"pos\":\"block\"}"), BLOCK, player, true));
    }

    @Test
    void pointOffsetsAreEvaluatedOnceAndKeepFractions() {
        assertEquals(new Vec3(5.5, 64.75, -5.5),
                ActionExecutor.INSTANCE.resolveActionPosition(object("{\"x\":2,\"y\":0.25}"), context).orElseThrow());
        var vector = object("{\"posOffset\":[2,0.25,0],\"z\":-0.5}");
        assertEquals(new Vec3(2, 0.25, -0.5), ActionExecutor.INSTANCE.resolveOffset(vector, context));
        assertEquals(ActionExecutor.INSTANCE.resolveOffset(vector, context),
                ActionExecutor.INSTANCE.resolveOffset(object("{\"posOffset\":\"[2,0.25,-0.5]\"}"), context));
        assertThrows(IllegalArgumentException.class,
                () -> ActionExecutor.INSTANCE.resolveOffset(object("{\"posOffset\":[2,0.25]}"), context));
    }

    @Test
    void structurePivotsAcceptJsonAndLegacyVectors() {
        Vec3i size = new Vec3i(9, 3, 11);
        BlockPos pivot = new BlockPos(2, 0, 4);
        assertEquals(pivot, StructurePlacement.centerOffset(object("{\"centerOffset\":[2,0,4]}"), size));
        assertEquals(pivot, StructurePlacement.centerOffset(object("{\"centerOffset\":\"2,0,4\"}"), size));
    }

    private static JsonObject object(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }
}
