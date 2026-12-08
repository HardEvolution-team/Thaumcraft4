package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.*;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemTripleMeatTreat: food 6 / 0.8, wolf food, always edible, 66% Regeneration 5 s. */
public class ItemTripleMeatTreat extends ItemFood {
    @SideOnly(Side.CLIENT) public IIcon icon;
    public ItemTripleMeatTreat() {
        super(6, 0.8F, true);
        setAlwaysEdible();
        setPotionEffect(new PotionEffect(MobEffects.REGENERATION, 5 * 20, 0), 0.66F);
        setCreativeTab(TC4Tab.TAB);
    }
    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:tripletreat"); }
    @SideOnly(Side.CLIENT) public IIcon getIconFromDamage(int meta) { return icon; }
}
