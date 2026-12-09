package net.zodiuss.platform;

import java.lang.reflect.Method;
import java.nio.file.Path;

public final class PlatformHelper {
    private static final boolean IS_NEOFORGE = detectNeoForge();

    private static boolean detectNeoForge() {
        try {
            Class.forName("net.neoforged.fml.ModList");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public static boolean isNeoForge() {
        return IS_NEOFORGE;
    }

    public static boolean isFabric() {
        return !IS_NEOFORGE;
    }

    public static Path getGameDir() {
        if (IS_NEOFORGE) {
            try {
                Class<?> fmlPaths = Class.forName("net.neoforged.fml.loading.FMLPaths");
                Object pathField = fmlPaths.getField("GAMEDIR").get(null);
                Method getMethod = pathField.getClass().getMethod("get");
                return (Path) getMethod.invoke(pathField);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Failed to get NeoForge game dir", e);
            }
        } else {
            try {
                Class<?> fabricLoaderClass = Class.forName("net.fabricmc.loader.api.FabricLoader");
                Method getInstance = fabricLoaderClass.getMethod("getInstance");
                Object instance = getInstance.invoke(null);
                Method getGameDir = instance.getClass().getMethod("getGameDir");
                return (Path) getGameDir.invoke(instance);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Failed to get Fabric game dir", e);
            }
        }
    }

    public static Path getConfigDir() {
        if (IS_NEOFORGE) {
            try {
                Class<?> fmlPaths = Class.forName("net.neoforged.fml.loading.FMLPaths");
                Object pathField = fmlPaths.getField("CONFIGDIR").get(null);
                Method getMethod = pathField.getClass().getMethod("get");
                return (Path) getMethod.invoke(pathField);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Failed to get NeoForge config dir", e);
            }
        } else {
            try {
                Class<?> fabricLoaderClass = Class.forName("net.fabricmc.loader.api.FabricLoader");
                Method getInstance = fabricLoaderClass.getMethod("getInstance");
                Object instance = getInstance.invoke(null);
                Method getConfigDir = instance.getClass().getMethod("getConfigDir");
                return (Path) getConfigDir.invoke(instance);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException("Failed to get Fabric config dir", e);
            }
        }
    }
}
