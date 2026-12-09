package net.zodiuss.client.render.armor;

/**
 * Marks cubes whose faces use Blockbench's independent per-face UV mapping.
 *
 * <p>Those faces cannot be represented by Minecraft's normal box UV layout.
 * Keeping them separately also prevents render optimizers from treating the
 * placeholder cube created during baking as the final geometry.</p>
 */
public interface AddonCustomCube {
    void additions$setCustomPolygons(AddonArmorPolygon[] polygons);

    AddonArmorPolygon[] additions$getCustomPolygons();
}
