package net.zodiuss.client.addon;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddonLegacyResourcesTest {
    @Test
    void vanillaModelScanSkipsArmorButArmorReloadCanStillDiscoverIt() {
        List<ResourceLocation> locations = new ArrayList<>();
        PackResources.ResourceOutput output = (location, supplier) -> locations.add(location);
        var armor = ResourceLocation.fromNamespaceAndPath("additions", "models/armor/helmet.json");
        var item = ResourceLocation.fromNamespaceAndPath("additions", "models/item/wand.json");
        var scan = AddonLegacyResources.filterModelScan(PackType.CLIENT_RESOURCES, "models", output);
        scan.accept(armor, () -> new ByteArrayInputStream(new byte[0]));
        scan.accept(item, () -> new ByteArrayInputStream(new byte[0]));
        assertEquals(List.of(item), locations);
        locations.clear();
        AddonLegacyResources.filterModelScan(PackType.CLIENT_RESOURCES, "models/armor", output)
                .accept(armor, () -> new ByteArrayInputStream(new byte[0]));
        assertEquals(List.of(armor), locations);
    }
}
