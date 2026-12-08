package com.electrifiedded.thaumcraft4.client.gui;

import com.electrifiedded.thaumcraft4.api.wands.FocusUpgradeType;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.container.ContainerArcaneBore;
import com.electrifiedded.thaumcraft4.items.equipment.ItemElementalPickaxe;
import com.electrifiedded.thaumcraft4.items.wands.foci.ItemFocusExcavation;
import com.electrifiedded.thaumcraft4.tiles.TileArcaneBore;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** TC4 GuiArcaneBore: focus + pickaxe slots and a short property list. */
public class GuiArcaneBore extends GuiContainer {
    private static final ResourceLocation TEX = new ResourceLocation("thaumcraft4", "textures/gui/gui_arcanebore.png");
    private final TileArcaneBore bore;

    public GuiArcaneBore(InventoryPlayer inv, TileArcaneBore te) {
        super(new ContainerArcaneBore(inv, te));
        bore = te;
        xSize = 176;
        ySize = 141;
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        super.drawScreen(mx, my, pt);
        renderHoveredToolTip(mx, my);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float pt, int mx, int my) {
        mc.getTextureManager().bindTexture(TEX);
        GlStateManager.color(1, 1, 1, 1);
        int x = (width - xSize) / 2, y = (height - ySize) / 2;
        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);
        ItemStack pick = bore.getStackInSlot(1), focus = bore.getStackInSlot(0);
        if (!pick.isEmpty() && pick.getItemDamage() + 1 >= pick.getMaxDamage()) drawTexturedModalRect(x + 74, y + 18, 184, 0, 16, 16);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 112, y + 8, 0.0F);
        GlStateManager.scale(0.5F, 0.5F, 1.0F);
        fontRenderer.drawStringWithShadow("Width: " + (1 + (bore.area + bore.maxRadius) * 2), 0, 0, 16777215);
        fontRenderer.drawStringWithShadow("Speed: +" + bore.speed, 0, 10, 16777215);
        fontRenderer.drawStringWithShadow("Other properties:", 0, 24, 16777215);
        int base = 0;
        if (pick.getItem() instanceof ItemElementalPickaxe || (focus.getItem() instanceof ItemFocusBasic fb && fb.isUpgradedWith(focus, ItemFocusExcavation.dowsing))) {
            fontRenderer.drawStringWithShadow("Native Clusters", 4, 34 + base, 12632256);
            base += 9;
        }
        if (bore.fortune > 0) {
            fontRenderer.drawStringWithShadow("Fortune " + bore.fortune, 4, 34 + base, 15648330);
            base += 9;
        }
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, pick) > 0 || (focus.getItem() instanceof ItemFocusBasic fb && fb.isUpgradedWith(focus, FocusUpgradeType.silktouch)))
            fontRenderer.drawStringWithShadow("Silk Touch", 4, 34 + base, 8421631);
        GlStateManager.popMatrix();
    }
}
