package net.zodiuss;

import net.minecraft.resources.Identifier;
import net.zodiuss.addon.AddonContentPersistence;
import net.zodiuss.addon.AddonRegistry;
import net.zodiuss.addon.AddonTabContent;
import net.zodiuss.addon.AdditionsAddon;
import net.zodiuss.block.AddonBlocks;
import net.zodiuss.creative.AddonCreativeTabs;
import net.zodiuss.entity.ModEntityTypes;
import net.zodiuss.item.AddonItems;
import net.zodiuss.platform.PlatformHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;

public final class Additions {
	public static final String MOD_ID = "additions";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private Additions() {}

	/**
	 * Common initialization for Fabric (does registries directly).
	 */
	public static void init(Path gameDir) {
		LOGGER.info("Initializing Additions (common)");

		AddonRegistry.loadFromGameDirectory(gameDir);
		AddonContentPersistence persistence = AddonContentPersistence.load();
		ModEntityTypes.register();
		AddonBlocks.register(persistence);
		AddonItems.register(persistence);
		AddonTabContent.ensureRegistered(persistence);
		persistence.save();
		AddonCreativeTabs.register();
		logLoadedAddons();
	}

	/**
	 * NeoForge pre-registry init: only loads addons, does not touch registries.
	 */
	public static void initPreRegistry(Path gameDir) {
		LOGGER.info("Initializing Additions (common pre-registry)");
		AddonRegistry.loadFromGameDirectory(gameDir);
	}

	/**
	 * NeoForge post-registry init: register content that was queued, then save persistence and log.
	 * Called after AddonBlocks/Items/etc. have been queued but before RegisterEvent fires.
	 * Actually persistence handling is done immediately after queuing in NeoForge entry.
	 */
	public static void initWithPersistence(Path gameDir, AddonContentPersistence persistence) {
		AddonRegistry.loadFromGameDirectory(gameDir);
		// This variant is not used; NeoForge handles persistence separately
	}

	public static void logLoadedAddons() {
		List<AdditionsAddon> addons = AddonRegistry.getAddons();
		if (addons.isEmpty()) {
			LOGGER.info("No additions addons loaded");
			return;
		}

		LOGGER.info("Loaded {} additions addon(s):", addons.size());
		for (AdditionsAddon addon : addons) {
			LOGGER.info(
					"  - {} ({}) from {} with {} block(s), {} item(s), {} recipe(s), and {} tab(s)",
					addon.config().name(),
					addon.config().identifier(),
					addon.sourceName(),
					addon.blocks().size(),
					addon.items().size(),
					addon.recipes().size(),
					addon.tabs().size()
			);
		}
	}

	/** Backwards-compatible no-arg for tests */
	public static void init() {
		init(PlatformHelper.getGameDir());
	}

	public static Identifier id(String path) {
		String normalized = normalizePath(path);
		return Identifier.fromNamespaceAndPath(MOD_ID, normalized);
	}

	public static String normalizePath(String path) {
		if (path == null) {
			return "";
		}
		String trimmed = path.trim();
		if (trimmed.isEmpty()) {
			return trimmed;
		}
		int lastColon = trimmed.lastIndexOf(':');
		if (lastColon >= 0) {
			trimmed = trimmed.substring(lastColon + 1).trim();
		}
		return trimmed;
	}
}
