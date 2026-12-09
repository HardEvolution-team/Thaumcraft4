package com.electrifiedded.thaumcraft4.network;

import com.electrifiedded.thaumcraft4.Reference;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/** Channel "thaumcraft4" (own channel, coexists with Thaumcraft 6). FX/misc messages are added with their features. */
public final class TC4Network {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.MOD_ID);
    private static int id;

    private TC4Network() {}

    public static void init() {
        CHANNEL.registerMessage(MsgSyncKnowledge.Handler.class, MsgSyncKnowledge.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgKnowledgeUpdate.Handler.class, MsgKnowledgeUpdate.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgScannedToServer.Handler.class, MsgScannedToServer.class, id++, Side.SERVER);
        CHANNEL.registerMessage(MsgBiomeChange.Handler.class, MsgBiomeChange.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgPlayerCompleteToServer.Handler.class, MsgPlayerCompleteToServer.class, id++, Side.SERVER);
        CHANNEL.registerMessage(MsgOpenBook.Handler.class, MsgOpenBook.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgResearchTable.Handler.class, MsgResearchTable.class, id++, Side.SERVER);
        CHANNEL.registerMessage(MsgBlockSparkle.Handler.class, MsgBlockSparkle.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgInfusionSource.Handler.class, MsgInfusionSource.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgBlockZap.Handler.class, MsgBlockZap.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgMiscEvent.Handler.class, MsgMiscEvent.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgRunicCharge.Handler.class, MsgRunicCharge.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgVisDrain.Handler.class, MsgVisDrain.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgEssentiaSource.Handler.class, MsgEssentiaSource.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgBoreDig.Handler.class, MsgBoreDig.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgFocusChange.Handler.class, MsgFocusChange.class, id++, Side.SERVER);
        CHANNEL.registerMessage(MsgItemKey.Handler.class, MsgItemKey.class, id++, Side.SERVER);
        CHANNEL.registerMessage(MsgShieldFx.Handler.class, MsgShieldFx.class, id++, Side.CLIENT);
        CHANNEL.registerMessage(MsgFlyToServer.Handler.class, MsgFlyToServer.class, id++, Side.SERVER);
    }
}
