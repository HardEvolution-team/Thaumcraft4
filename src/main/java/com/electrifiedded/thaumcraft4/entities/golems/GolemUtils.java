package com.electrifiedded.thaumcraft4.entities.golems;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketBlockBreakAnim;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** Bits of TC4 lib.utils.Utils / BlockUtils used by golems. */
public final class GolemUtils {
    private GolemUtils() {}

    public static final String[] colorNames = {"White", "Orange", "Magenta", "Light Blue", "Yellow", "Lime", "Pink", "Gray", "Light Gray", "Cyan", "Purple", "Blue", "Brown", "Green", "Red", "Black"};
    public static final int[] colors = {15790320, 15435844, 12801229, 6719955, 14602026, 4312372, 14188952, 4408131, 10526880, 2651799, 8073150, 2437522, 5320730, 3887386, 11743532, 1973019};

    /** TC4 BlockUtils.destroyBlockPartially: block crack animation for players within 32 blocks (progress -1 clears). */
    public static void destroyBlockPartially(World world, int breakerId, int x, int y, int z, int progress) {
        if (!(world instanceof WorldServer)) return;
        for (EntityPlayerMP p : ((WorldServer) world).getMinecraftServer().getPlayerList().getPlayers()) {
            if (p.world == world && p.getEntityId() != breakerId && p.getDistanceSq(x, y, z) < 1024.0)
                p.connection.sendPacket(new SPacketBlockBreakAnim(breakerId, new BlockPos(x, y, z), progress));
        }
    }
}
