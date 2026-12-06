package com.electrifiedded.thaumcraft4.client.tile;

import com.electrifiedded.thaumcraft4.api.visnet.VisNetHandler;
import com.electrifiedded.thaumcraft4.tiles.TileMagicWorkbenchCharger;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;

/** TC4 TileMagicWorkbenchChargerRenderer: floating ring + crystal (no base) above the workbench. */
public class TileMagicWorkbenchChargerRenderer extends TileEntitySpecialRenderer<TileMagicWorkbenchCharger> {
    @Override
    public void render(TileMagicWorkbenchCharger tile, double x, double y, double z, float pt, int destroyStage, float alpha) {
        boolean linked = VisNetHandler.isNodeValid(tile.getParent());
        TileVisRelayRenderer.renderRelay(1, tile.color, linked, pt, true, x, y, z);
        if (linked) TileVisRelayRenderer.drawBeam(tile, tile.getParent().get(), x, y, z);
    }
}
