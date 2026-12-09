package net.zodiuss.client.render.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AddonArmorGeometryTest {
    private static final float EPSILON = 0.00001F;

    @Test
    void faceUvRotationUsesMinecraftSixteenUnitCoordinatesAtAnyResolution() {
        var cube = AddonArmorCubeDefinition.boxUv(0, 0, 0, 16, 16, 16, 0, 0, false);
        var face = new AddonArmorFaceDefinition(2, 4, 10, 12, AddonArmorUvRotation.R90);
        var polygon = face(cube, face, false, false);
        float[][] expected = {{2, 12}, {10, 12}, {10, 4}, {2, 4}};
        for (int index = 0; index < 4; index++) {
            assertEquals(expected[index][0] / 16, polygon.vertices()[index].u(), EPSILON);
            assertEquals(expected[index][1] / 16, polygon.vertices()[index].v(), EPSILON);
        }
        assertEquals(1, polygon.normal().length(), EPSILON);
    }

    @Test
    void mirroringReversesWindingAndNormalWithoutLosingUvCoordinates() {
        var cube = AddonArmorCubeDefinition.boxUv(0, 0, 0, 16, 16, 16, 0, 0, false);
        var face = new AddonArmorFaceDefinition(0, 0, 16, 16, AddonArmorUvRotation.R0);
        var original = face(cube, face, false, false);
        var mirrored = face(cube, face, true, false);
        for (int index = 0; index < 4; index++) {
            assertEquals(original.vertices()[3 - index], mirrored.vertices()[index]);
        }
        assertEquals(-1, original.normal().dot(mirrored.normal()), EPSILON);
    }

    @Test
    void blockbenchRotationOccursAroundElementOriginBeforeAxisConversion() {
        var cube = AddonArmorCubeDefinition.perFace(0, 0, 0, 16, 16, 16, Map.of(), false, 12,
                8, 8, 8, 0, 90, 0);
        var polygon = face(cube, new AddonArmorFaceDefinition(0, 0, 16, 16, AddonArmorUvRotation.R0), false, true);
        for (var vertex : polygon.vertices()) {
            assertEquals(0, vertex.pos().x(), EPSILON);
            assertTrue(Math.abs(vertex.pos().y() - 12) < EPSILON || Math.abs(vertex.pos().y() + 4) < EPSILON);
            assertTrue(Math.abs(vertex.pos().z()) < EPSILON || Math.abs(vertex.pos().z() + 16) < EPSILON);
        }
        assertEquals(1, polygon.normal().length(), EPSILON);
    }

    @Test
    void parserHonorsMinecraftSpaceAndBlockbenchAngleAxisRotation() throws Exception {
        var definition = AddonArmorModelParser.parse(new StringReader("""
                {"space":"minecraft","texture_size":[64,32],
                 "elements":[{"from":[0,0,0],"to":[2,4,6],
                  "rotation":{"angle":22.5,"axis":"y","origin":[1,2,3]},
                  "faces":{"north":{"uv":[0,0,16,16],"texture":"#0"}}}],
                 "groups":[{"name":"head","children":[0]}]}
                """));
        var cube = definition.parts().get(AddonArmorPart.HEAD).cubes().getFirst();
        assertFalse(cube.blockbenchSpace());
        assertEquals(22.5F, cube.rotationY());
        assertEquals(1, cube.rotationOriginX());
        assertEquals(3, cube.rotationOriginZ());
    }

    @Test
    void polygonRendererEmitsTransformedWorldUnitsUvColorLightAndNormal() {
        var vertices = new AddonArmorPolygon.Vertex[] {
                new AddonArmorPolygon.Vertex(16, 0, 0, 0.25F, 0.5F),
                new AddonArmorPolygon.Vertex(16, 16, 0, 0.5F, 0.5F),
                new AddonArmorPolygon.Vertex(16, 16, 16, 0.5F, 1),
                new AddonArmorPolygon.Vertex(16, 0, 16, 0.25F, 1)
        };
        var polygon = new AddonArmorPolygon(vertices, new Vector3f(1, 0, 0));
        PoseStack poses = new PoseStack();
        poses.translate(2, 3, 4);
        poses.scale(2, 3, 4);
        List<Object[]> emitted = new ArrayList<>();
        VertexConsumer consumer = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
                new Class<?>[] {VertexConsumer.class}, (proxy, method, arguments) -> {
                    if (method.getName().equals("addVertex") && arguments.length == 11) {
                        emitted.add(arguments);
                    }
                    return method.getReturnType() == VertexConsumer.class ? proxy : null;
                });
        AddonArmorPolygonRenderer.render(new AddonArmorPolygon[] {polygon}, poses.last(), consumer, 15728880, 655360, 0xFFAABBCC);
        assertEquals(4, emitted.size());
        Object[] first = emitted.getFirst();
        assertEquals(4.0F, (float) first[0], EPSILON);
        assertEquals(3.0F, (float) first[1], EPSILON);
        assertEquals(4.0F, (float) first[2], EPSILON);
        assertEquals(0xFFAABBCC, first[3]);
        assertEquals(0.25F, first[4]);
        assertEquals(0.5F, first[5]);
        assertEquals(655360, first[6]);
        assertEquals(15728880, first[7]);
        assertEquals(1.0F, (float) first[8], EPSILON);
        assertEquals(0.0F, (float) first[9], EPSILON);
        assertEquals(0.0F, (float) first[10], EPSILON);
    }

    private static AddonArmorPolygon face(AddonArmorCubeDefinition cube, AddonArmorFaceDefinition face, boolean mirror, boolean blockbench) {
        return AddonArmorCubeBaker.bakeFace(Direction.NORTH, face, new Vector3f(cube.minX(), cube.minY(), cube.minZ()),
                new Vector3f(cube.maxX(), cube.maxY(), cube.maxZ()), cube, blockbench, cube.blockbenchYOffset(), 128, 64, mirror);
    }
}
