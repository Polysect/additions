package net.zodiuss.addon.action.runtime;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ActionTemplateTest {
    private ActionContext context() {
        return new ActionContext(Identifier.parse("test:action"), null, new BlockPos(1, 64, 3),
                null, null, null, RandomSource.create(1), "$.use[0]", 2);
    }

    @Test
    void directLookTemplatesRetainTheirNoPlayerFallback() {
        assertEquals("{Motion:[0d,0d,1d],other:[0d,0d,0.5d]}",
                ActionExecutor.INSTANCE.expandTemplates("{Motion:#pLookVector,other:#pLookVector*0.5}", context()));
    }

    @Test
    void extractedArithmeticStillServesScalarAndVectorTemplates() {
        assertEquals("8 [1d,2d,4d]", ActionExecutor.INSTANCE.expandTemplates(
                "#calc((#index+2)*2) #calc([1,2,3]+#pLookVector)", context()));
    }

    @Test
    void childPathsAndRepeatIndexRemainStable() {
        ActionContext child = context().child(".repeat").child(".drops[1]");
        assertEquals("$.use[0].repeat.drops[1]", child.path());
        assertEquals(2, child.repeatIndex());
        assertEquals("1 64 3 2", ActionExecutor.INSTANCE.expandTemplates("#bPosX #bPosY #bPosZ #index", child));
    }
}
