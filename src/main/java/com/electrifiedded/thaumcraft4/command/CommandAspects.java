package com.electrifiedded.thaumcraft4.command;

import com.electrifiedded.thaumcraft4.api.aspects.Aspect;
import com.electrifiedded.thaumcraft4.api.aspects.AspectList;
import com.electrifiedded.thaumcraft4.crafting.AspectGenerator;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

/** /tc4aspects &lt;item&gt; [meta] - prints the TC4 aspects of an item (registered, generated from recipes, bonuses). */
public class CommandAspects extends CommandBase {
    @Override public String getName() { return "tc4aspects"; }
    @Override public String getUsage(ICommandSender s) { return "/tc4aspects <item> [meta]"; }
    @Override public int getRequiredPermissionLevel() { return 2; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1) throw new CommandException(getUsage(sender));
        Item item = getItemByText(sender, args[0]);
        int meta = args.length > 1 ? parseInt(args[1]) : 0;
        AspectList l = AspectGenerator.getAspects(new ItemStack(item, 1, meta));
        StringBuilder b = new StringBuilder(args[0]).append('@').append(meta).append(':');
        if (l == null || l.size() == 0) b.append(" none");
        else for (Aspect a : l.getAspectsSortedAmount()) b.append(' ').append(a.getTag()).append('=').append(l.getAmount(a));
        sender.sendMessage(new TextComponentString(b.toString()));
    }
}
