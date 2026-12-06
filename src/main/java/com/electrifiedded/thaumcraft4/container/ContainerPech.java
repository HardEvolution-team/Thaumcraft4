package com.electrifiedded.thaumcraft4.container;

import com.electrifiedded.thaumcraft4.entities.InventoryPech;
import com.electrifiedded.thaumcraft4.entities.monster.EntityPech;
import com.electrifiedded.thaumcraft4.util.TC4Sounds;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTableList;

import java.util.ArrayList;
import java.util.List;

/** TC4 ContainerPech: offer a valuable in slot 0, press the dice (enchantItem 0) and get loot back in slots 1-4. */
public class ContainerPech extends Container {
    private final EntityPech pech;
    private final InventoryPech inventory;
    private final EntityPlayer player;
    private final World theWorld;

    public ContainerPech(InventoryPlayer inv, World world, EntityPech pech) {
        this.pech = pech;
        this.theWorld = world;
        this.player = inv.player;
        this.inventory = new InventoryPech(pech, this);
        pech.trading = true;
        addSlotToContainer(new Slot(inventory, 0, 36, 29));
        for (int i = 0; i < 2; i++)
            for (int j = 0; j < 2; j++)
                addSlotToContainer(new Slot(inventory, 1 + j + i * 2, 106 + 18 * j, 20 + 18 * i) {
                    @Override public boolean isItemValid(ItemStack s) { return false; }
                });
        for (int r = 0; r < 3; r++)
            for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j + r * 9 + 9, 8 + j * 18, 84 + r * 18));
        for (int j = 0; j < 9; j++) addSlotToContainer(new Slot(inv, j, 8 + j * 18, 142));
    }

    public InventoryPech getMerchantInventory() { return inventory; }

    @Override
    public boolean enchantItem(EntityPlayer p, int id) {
        if (id == 0) {
            generateContents();
            return true;
        }
        return super.enchantItem(p, id);
    }

    private boolean hasStuffInPack() {
        for (ItemStack s : pech.loot) if (!s.isEmpty()) return true;
        return false;
    }

    private ItemStack dungeonLoot() {
        if (!(theWorld instanceof WorldServer)) return ItemStack.EMPTY;
        List<ItemStack> l = theWorld.getLootTableManager().getLootTableFromLocation(LootTableList.CHESTS_SIMPLE_DUNGEON)
                .generateLootForPools(theWorld.rand, new LootContext.Builder((WorldServer) theWorld).build());
        return l.isEmpty() ? ItemStack.EMPTY : l.get(theWorld.rand.nextInt(l.size()));
    }

    private void generateContents() {
        if (theWorld.isRemote || inventory.getStackInSlot(0).isEmpty()) return;
        for (int i = 1; i < 5; i++) if (!inventory.getStackInSlot(i).isEmpty()) return;
        if (!pech.isValued(inventory.getStackInSlot(0))) return;
        int value = pech.getValue(inventory.getStackInSlot(0));
        if (theWorld.rand.nextInt(100) <= value / 2) {
            pech.setTamed(false);
            pech.updateAINextTick = true;
            net.minecraft.util.SoundEvent s = TC4Sounds.get("pech_trade");
            if (s != null) pech.playSound(s, 0.4F, 1.0F);
        }
        if (theWorld.rand.nextInt(5) == 0) value += theWorld.rand.nextInt(3);
        else if (theWorld.rand.nextBoolean()) value -= theWorld.rand.nextInt(3);
        ArrayList<Object[]> pos = EntityPech.trades(pech.getPechType());
        while (value > 0) {
            int am = Math.min(5, Math.max((value + 1) / 2, theWorld.rand.nextInt(value) + 1));
            value -= am;
            if (am == 1 && theWorld.rand.nextBoolean() && hasStuffInPack()) {
                ArrayList<Integer> loot = new ArrayList<>();
                for (int a = 0; a < pech.loot.length; a++) if (!pech.loot[a].isEmpty()) loot.add(a);
                int r = loot.get(theWorld.rand.nextInt(loot.size()));
                ItemStack is = pech.loot[r].copy();
                is.setCount(1);
                give(is);
                pech.loot[r].shrink(1);
            } else if (am >= 4 && theWorld.rand.nextBoolean()) {
                ItemStack is = dungeonLoot();
                if (!is.isEmpty()) {
                    is.onCrafting(theWorld, player, 0);
                    give(is);
                } else {
                    value += am;
                }
            } else {
                boolean any = false;
                for (Object[] o : pos) if ((Integer) o[0] == am) { any = true; break; }
                if (!any) continue;
                Object[] it;
                do {
                    it = pos.get(theWorld.rand.nextInt(pos.size()));
                } while ((Integer) it[0] != am);
                ItemStack is = ((ItemStack) it[1]).copy();
                is.onCrafting(theWorld, player, 0);
                give(is);
            }
        }
        inventory.decrStackSize(0, 1);
    }

    /** TC4 overrode mergeItemStack to ignore the output slots' validity: put into slots 1-4 directly. */
    private void give(ItemStack is) {
        for (int k = 1; k < 5 && !is.isEmpty(); k++) {
            ItemStack o = inventory.getStackInSlot(k);
            if (!o.isEmpty() && ItemStack.areItemsEqual(o, is) && ItemStack.areItemStackTagsEqual(o, is) && is.isStackable()) {
                int n = Math.min(is.getCount(), o.getMaxStackSize() - o.getCount());
                o.grow(n);
                is.shrink(n);
            }
        }
        for (int k = 1; k < 5 && !is.isEmpty(); k++) {
            if (inventory.getStackInSlot(k).isEmpty()) {
                inventory.setInventorySlotContents(k, is.copy());
                is.setCount(0);
            }
        }
    }

    @Override public boolean canInteractWith(EntityPlayer p) { return pech.isTamed(); }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack s1 = slot.getStack();
            itemstack = s1.copy();
            if (index < 5) {
                if (!mergeItemStack(s1, 5, 41, true)) return ItemStack.EMPTY;
            } else if (!mergeItemStack(s1, 0, 1, true)) {
                return ItemStack.EMPTY;
            }
            if (s1.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
            if (s1.getCount() == itemstack.getCount()) return ItemStack.EMPTY;
            slot.onTake(p, s1);
        }
        return itemstack;
    }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        pech.trading = false;
        if (!theWorld.isRemote) {
            for (int a = 0; a < 5; a++) {
                ItemStack s = inventory.removeStackFromSlot(a);
                if (!s.isEmpty()) {
                    EntityItem ei = p.dropItem(s, false);
                    if (ei != null) ei.setThrower("PechDrop");
                }
            }
        }
    }
}
