package com.electrifiedded.thaumcraft4.items.armor;

import com.electrifiedded.thaumcraft4.api.*;
import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.nodes.IRevealer;
import com.electrifiedded.thaumcraft4.config.ConfigItems;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * TC4 ItemCultistRobeArmor / ItemCultistPlateArmor / ItemCultistLeaderArmor / ItemCultistBoots in one class
 * (they differ only in icons, model, texture, warp and vis discount).
 */
public class ItemCultistArmor extends TC4Armor implements IWarpingGear, IVisDiscountGear {
    public enum Kind { ROBE, PLATE, LEADER, BOOTS }
    public final Kind kind;
    private Object models;

    public ItemCultistArmor(Kind kind, ArmorMaterial m, int r, int type) {
        super(m, r, type, icons(kind));
        this.kind = kind;
        repair(() -> new ItemStack(Items.IRON_INGOT));
        if (kind == Kind.LEADER) rarity(EnumRarity.RARE);
        texture(kind == Kind.ROBE ? "thaumcraft4:textures/models/cultist_robe_armor.png"
                : kind == Kind.LEADER ? "thaumcraft4:textures/models/cultist_leader_armor.png"
                : kind == Kind.BOOTS ? "thaumcraft4:textures/models/cultistboots.png"
                : "thaumcraft4:textures/models/cultist_plate_armor.png");
    }

    private static String[] icons(Kind k) {
        switch (k) {
            case ROBE: return new String[]{"cultistrobehelm", "cultistrobechest", "cultistrobelegs"};
            case PLATE: return new String[]{"cultistplatehelm", "cultistplatechest", "cultistplatelegs"};
            case LEADER: return new String[]{"cultistplateleaderhelm", "cultistplateleaderchest", "cultistplateleaderlegs"};
            default: return new String[]{"cultistboots"};
        }
    }

    @Override
    public String getArmorTexture17(ItemStack stack, Entity entity, int slot, String type) {
        if (kind == Kind.PLATE && entity instanceof com.electrifiedded.thaumcraft4.entities.monster.EntityInhabitedZombie) {
            return "thaumcraft4:textures/models/zombie_plate_armor.png";
        }
        return texture;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel17(EntityLivingBase e, ItemStack stack, int slot) {
        if (kind == Kind.BOOTS) return null;
        if (models == null) {
            models = new Models(kind == Kind.ROBE ? com.electrifiedded.thaumcraft4.client.model.gear.ModelRobe::new
                    : kind == Kind.PLATE ? com.electrifiedded.thaumcraft4.client.model.gear.ModelKnightArmor::new
                    : com.electrifiedded.thaumcraft4.client.model.gear.ModelLeaderArmor::new);
        }
        return ((Models) models).get(armorType17, e, slot);
    }

    @Override
    public int getWarp(ItemStack stack, EntityPlayer player) { return kind == Kind.ROBE || kind == Kind.BOOTS ? 1 : 0; }

    @Override
    public int getVisDiscount(ItemStack stack, EntityPlayer player, Aspect aspect) { return kind == Kind.ROBE || kind == Kind.BOOTS ? 1 : 0; }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, World world, java.util.List<String> list, net.minecraft.client.util.ITooltipFlag flag) {
        if (kind == Kind.ROBE || kind == Kind.BOOTS) super.addInformation(stack, world, list, flag);
    }
}
