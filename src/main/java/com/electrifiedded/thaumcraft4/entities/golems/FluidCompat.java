package com.electrifiedded.thaumcraft4.entities.golems;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** 1.7 sided IFluidHandler calls of the golem code mapped onto the 1.12 fluid capability. */
public final class FluidCompat {
    private FluidCompat() {}

    public static boolean has(TileEntity te) {
        if (te == null) return false;
        for (EnumFacing f : EnumFacing.values()) if (te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f)) return true;
        return te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
    }

    public static FH of(TileEntity te) { return new FH(te); }

    public static final class FH {
        public final TileEntity te;
        FH(TileEntity te) { this.te = te; }

        private IFluidHandler h(EnumFacing f) {
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f);
            return h != null ? h : te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
        }

        public int fill(EnumFacing f, FluidStack s, boolean doit) {
            IFluidHandler h = h(f);
            return h == null || s == null ? 0 : h.fill(s, doit);
        }

        public FluidStack drain(EnumFacing f, FluidStack s, boolean doit) {
            IFluidHandler h = h(f);
            return h == null || s == null ? null : h.drain(s, doit);
        }

        public FluidStack drain(EnumFacing f, int amount, boolean doit) {
            IFluidHandler h = h(f);
            return h == null ? null : h.drain(amount, doit);
        }

        public boolean canFill(EnumFacing f, Fluid fluid) {
            return fluid != null && fill(f, new FluidStack(fluid, 1), false) > 0;
        }

        public boolean canDrain(EnumFacing f, Fluid fluid) {
            FluidStack d = fluid == null ? null : drain(f, new FluidStack(fluid, 1), false);
            return d != null && d.amount > 0;
        }
    }
}
