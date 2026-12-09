package net.zodiuss.core.action;

public final class ActionVectors {
    private ActionVectors() {
    }

    public static int[] rotateHorizontal(int offsetX, int offsetZ, int rotation) {
        double rotatedX = offsetX;
        double rotatedZ = offsetZ;
        for (int index = 0; index < Math.floorMod(rotation, 4); index++) {
            double previousX = rotatedX;
            rotatedX = rotatedZ;
            rotatedZ = -previousX;
        }
        return new int[] {(int) Math.round(rotatedX), (int) Math.round(rotatedZ)};
    }
}
