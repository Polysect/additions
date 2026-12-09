package net.zodiuss.client.render.armor;

import com.google.gson.JsonParseException;

enum AddonArmorUvRotation {
    R0, R90, R180, R270;

    static AddonArmorUvRotation parseJson(int degrees) {
        int normalized = Math.floorMod(degrees, 360);
        if (normalized % 90 != 0) {
            throw new JsonParseException("Invalid rotation " + degrees + " found, only 0/90/180/270 allowed");
        }
        return values()[normalized / 90];
    }

    int rotateVertexIndex(int index) {
        return (index + ordinal()) % 4;
    }
}
