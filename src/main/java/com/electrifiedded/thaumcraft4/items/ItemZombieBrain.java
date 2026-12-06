package com.electrifiedded.thaumcraft4.items;

import com.electrifiedded.archaiclib.v1710.api.client.IIcon;
import com.electrifiedded.archaiclib.v1710.api.client.IIconRegister;
import com.electrifiedded.thaumcraft4.TC4Tab;
import com.electrifiedded.thaumcraft4.api.ThaumcraftApiHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** TC4 ItemZombieBrain: food (4, hunger 80%), 10% sticky warp 1 else temporary warp 1-3. */
public class ItemZombieBrain extends ItemFood {
    @SideOnly(Side.CLIENT) public IIcon icon;

    public ItemZombieBrain() {
        super(4, 0.2F, true);
        setPotionEffect(new PotionEffect(MobEffects.HUNGER, 30 * 20, 0), 0.8F);
        setCreativeTab(TC4Tab.TAB);
    }

    @SideOnly(Side.CLIENT) public void registerIcons(IIconRegister ir) { icon = ir.registerIcon("thaumcraft4:brain"); }
    @SideOnly(Side.CLIENT) public IIcon getIconFromDamage(int meta) { return icon; }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        if (!world.isRemote && player instanceof EntityPlayerMP) {
            if (world.rand.nextFloat() < 0.1F) ThaumcraftApiHelper.addStickyWarpToPlayer(player, 1);
            else ThaumcraftApiHelper.addWarpToPlayer(player, 1 + world.rand.nextInt(3), true);
        }
    }
}
