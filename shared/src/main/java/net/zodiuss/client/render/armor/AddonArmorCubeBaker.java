package net.zodiuss.client.render.armor;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.core.Direction;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

final class AddonArmorCubeBaker {
    private AddonArmorCubeBaker() {
    }

    static ModelPart.Cube bake(AddonArmorCubeDefinition cube, int textureWidth, int textureHeight) {
        if (cube.usesPerFaceUv()) {
            return bakePerFaceCube(cube, textureWidth, textureHeight);
        }

        return new ModelPart.Cube(
                cube.boxUvX(),
                cube.boxUvY(),
                cube.minX(),
                cube.minY(),
                cube.minZ(),
                cube.sizeX(),
                cube.sizeY(),
                cube.sizeZ(),
                0.0F,
                0.0F,
                0.0F,
                cube.mirror(),
                textureWidth,
                textureHeight,
                EnumSet.allOf(Direction.class)
        );
    }

    private static ModelPart.Cube bakePerFaceCube(AddonArmorCubeDefinition cube, int textureWidth, int textureHeight) {
        Vector3f from = new Vector3f(cube.minX(), cube.minY(), cube.minZ());
        Vector3f to = new Vector3f(cube.maxX(), cube.maxY(), cube.maxZ());
        List<AddonArmorPolygon> polygons = new ArrayList<>();

        for (Map.Entry<Direction, AddonArmorFaceDefinition> entry : cube.faces().entrySet()) {
            AddonArmorPolygon polygon = bakeFace(
                    entry.getKey(),
                    entry.getValue(),
                    from,
                    to,
                    cube,
                    cube.blockbenchSpace(),
                    cube.blockbenchYOffset(),
                    textureWidth,
                    textureHeight,
                    cube.mirror()
            );
            if (polygon != null) {
                polygons.add(polygon);
            }
        }

        ModelPart.Cube baked = new ModelPart.Cube(
                0,
                0,
                cube.minX(),
                cube.minY(),
                cube.minZ(),
                cube.sizeX(),
                cube.sizeY(),
                cube.sizeZ(),
                0.0F,
                0.0F,
                0.0F,
                false,
                textureWidth,
                textureHeight,
                EnumSet.noneOf(Direction.class)
        );
        ((AddonCustomCube) (Object) baked).additions$setCustomPolygons(polygons.toArray(AddonArmorPolygon[]::new));
        return baked;
    }

    static AddonArmorPolygon bakeFace(
            Direction direction,
            AddonArmorFaceDefinition face,
            Vector3fc from,
            Vector3fc to,
            AddonArmorCubeDefinition cube,
            boolean blockbenchSpace,
            float blockbenchYOffset,
            int textureWidth,
            int textureHeight,
            boolean mirror
    ) {
        FaceInfo faceInfo = FaceInfo.fromFacing(direction);
        AddonArmorPolygon.Vertex[] vertices = new AddonArmorPolygon.Vertex[4];
        for (int index = 0; index < 4; index++) {
            Vector3f position = faceInfo.getVertexInfo(index).select(from, to);
            if (cube.hasRotation()) {
                position = rotateAroundBlockbenchOrigin(position, cube);
            }
            vertices[index] = transformVertex(position.x(), position.y(), position.z(), blockbenchSpace, blockbenchYOffset);
        }

        for (int index = 0; index < 4; index++) {
            int rotatedIndex = face.rotation().rotateVertexIndex(index);
            float u = (rotatedIndex == 0 || rotatedIndex == 1 ? face.minU() : face.maxU()) / 16.0F;
            float v = (rotatedIndex == 0 || rotatedIndex == 3 ? face.minV() : face.maxV()) / 16.0F;
            vertices[index] = vertices[index].remap(u, v);
        }

        if (mirror) {
            swapVertices(vertices, 0, 3);
            swapVertices(vertices, 1, 2);
        }

        return new AddonArmorPolygon(vertices, computeNormal(vertices));
    }

    private static AddonArmorPolygon.Vertex transformVertex(float x, float y, float z, boolean blockbenchSpace, float blockbenchYOffset) {
        if (blockbenchSpace) {
            return new AddonArmorPolygon.Vertex(x, -y + blockbenchYOffset, -z, 0.0F, 0.0F);
        }

        return new AddonArmorPolygon.Vertex(x, y, z, 0.0F, 0.0F);
    }

    private static Vector3f rotateAroundBlockbenchOrigin(Vector3f position, AddonArmorCubeDefinition cube) {
        return position.sub(cube.rotationOriginX(), cube.rotationOriginY(), cube.rotationOriginZ())
                .rotateX((float) Math.toRadians(cube.rotationX()))
                .rotateY((float) Math.toRadians(cube.rotationY()))
                .rotateZ((float) Math.toRadians(cube.rotationZ()))
                .add(cube.rotationOriginX(), cube.rotationOriginY(), cube.rotationOriginZ());
    }

    private static void swapVertices(AddonArmorPolygon.Vertex[] vertices, int first, int second) {
        AddonArmorPolygon.Vertex temporary = vertices[first];
        vertices[first] = vertices[second];
        vertices[second] = temporary;
    }

    private static Vector3fc computeNormal(AddonArmorPolygon.Vertex[] vertices) {
        float edgeOneX = vertices[1].pos().x() - vertices[0].pos().x();
        float edgeOneY = vertices[1].pos().y() - vertices[0].pos().y();
        float edgeOneZ = vertices[1].pos().z() - vertices[0].pos().z();
        float edgeTwoX = vertices[2].pos().x() - vertices[0].pos().x();
        float edgeTwoY = vertices[2].pos().y() - vertices[0].pos().y();
        float edgeTwoZ = vertices[2].pos().z() - vertices[0].pos().z();
        Vector3f normal = new Vector3f(
                edgeOneY * edgeTwoZ - edgeOneZ * edgeTwoY,
                edgeOneZ * edgeTwoX - edgeOneX * edgeTwoZ,
                edgeOneX * edgeTwoY - edgeOneY * edgeTwoX
        );
        if (normal.lengthSquared() == 0.0F) {
            return new Vector3f(0.0F, 1.0F, 0.0F);
        }

        return normal.normalize();
    }
}
