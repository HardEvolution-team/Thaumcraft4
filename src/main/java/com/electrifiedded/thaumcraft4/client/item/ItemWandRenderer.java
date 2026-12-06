package com.electrifiedded.thaumcraft4.client.item;

import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.electrifiedded.thaumcraft4.api.wands.ItemFocusBasic;
import com.electrifiedded.thaumcraft4.items.wands.ItemWandCasting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/** TC4 ItemWandRenderer: places {@link ModelWand} per render type, plus the casting wave/charge animation while in use. */
public class ItemWandRenderer implements IItemRenderer {
    private final ModelWand model = new ModelWand();

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return helper != ItemRendererHelper.BLOCK_3D;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (item.isEmpty() || !(item.getItem() instanceof ItemWandCasting wand)) return;
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack focusStack = wand.getFocusItem(item);
        boolean staff = wand.isStaff(item);
        float pt = mc.getRenderPartialTicks();
        EntityLivingBase wielder = null;
        if ((type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) && data.length > 1
                && data[1] instanceof EntityLivingBase e) wielder = e;
        GlStateManager.pushMatrix();
        if (staff) GlStateManager.translate(0.0, 0.5, 0.0);
        if (type != ItemRenderType.INVENTORY) {
            if (type == ItemRenderType.ENTITY) {
                if (staff) {
                    GlStateManager.translate(0.0, 1.5, 0.0);
                    GlStateManager.scale(0.9, 0.9, 0.9);
                } else {
                    GlStateManager.translate(0.0, 1.0, 0.0);
                }
            } else {
                GlStateManager.translate(0.5, 1.5, 0.5);
                if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) GlStateManager.scale(1.0, 1.1, 1.0);
            }
        } else {
            if (staff) GlStateManager.scale(0.8, 0.8, 0.8);
            GlStateManager.rotate(66.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(0.0, 0.6, 0.0);
            if (staff) GlStateManager.translate(-0.7, 0.6, 0.0);
        }
        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
        if (wielder instanceof EntityPlayer p && p.isHandActive() && p.getActiveItemStack() == item) {
            float dur = p.getItemInUseMaxCount() + pt;
            float t = Math.min(dur, 3.0F);
            GlStateManager.translate(0.0, 1.0, 0.0);
            if (type != ItemRenderType.EQUIPPED_FIRST_PERSON) {
                GlStateManager.rotate(33.0F, 0.0F, 0.0F, 1.0F);
            } else {
                GlStateManager.rotate(10.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(10.0F, 0.0F, 0.0F, 1.0F);
            }
            GlStateManager.rotate(60.0F * (t / 3.0F), -1.0F, 0.0F, 0.0F);
            ItemFocusBasic f = wand.getFocus(item);
            ItemFocusBasic.WandFocusAnimation anim = f != null ? f.getAnimation(focusStack) : null;
            if (wand.animation == ItemFocusBasic.WandFocusAnimation.WAVE || anim == ItemFocusBasic.WandFocusAnimation.WAVE) {
                GlStateManager.rotate(MathHelper.sin(dur / 10.0F) * 10.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(MathHelper.sin(dur / 15.0F) * 10.0F, 1.0F, 0.0F, 0.0F);
            } else if (anim == ItemFocusBasic.WandFocusAnimation.CHARGE) {
                GlStateManager.rotate(MathHelper.sin(dur / 0.8F), 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(MathHelper.sin(dur / 0.7F), 1.0F, 0.0F, 0.0F);
            }
            GlStateManager.translate(0.0, -1.0, 0.0);
        }
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.color(1, 1, 1, 1);
        model.render(item);
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
