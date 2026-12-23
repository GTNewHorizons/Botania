/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Botania Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 *
 * File Created @ [Sep 23, 2014, 8:06:49 PM (GMT)]
 */
package vazkii.botania.common.core.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import java.util.List;

import static vazkii.botania.common.core.command.CommandOpen.lexiconEntries;
import static vazkii.botania.common.core.command.CommandOpen.lexiconEntry;

public class CommandShare extends CommandBase {

	@Override
	public String getCommandName() {
		return "botania-share";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "botania.command.share.usage";
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
        if (args.length != 1)
            throw new WrongUsageException("botania.command.share.usage");

        final String entry = lexiconEntry(args[0]);

        final ChatStyle aqua = new ChatStyle().setColor(EnumChatFormatting.AQUA);

        final IChatComponent player = new ChatComponentText(sender.getCommandSenderName());
        player.getChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE);

        final IChatComponent lexicon = new ChatComponentTranslation("item.botania:lexicon.name");
        lexicon.getChatStyle()
            .setColor(EnumChatFormatting.GREEN)
            .setChatHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ChatComponentTranslation("botaniamisc.shareMsg.lexicon_tip")
                    .setChatStyle(aqua)));

        final IChatComponent page_link = new ChatComponentText("[")
            .appendSibling(new ChatComponentTranslation(entry)).appendText("]");
        page_link.getChatStyle()
            .setColor(EnumChatFormatting.GREEN)
            .setChatHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ChatComponentTranslation("botaniamisc.shareMsg.click_me")
                    .setChatStyle(aqua)))
            .setChatClickEvent(new ClickEvent(
                ClickEvent.Action.RUN_COMMAND,
                "/botania-open " + entry));

        IChatComponent message = new ChatComponentTranslation("botaniamisc.shareMsg.new", player, lexicon, page_link);
        message.getChatStyle().setColor(EnumChatFormatting.BLUE);

		MinecraftServer.getServer().getConfigurationManager().sendChatMsg(message);
	}

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length <= 1) {
            return getListOfStringsFromIterableMatchingLastWord(args, lexiconEntries());
        }

        return null;
    }

	@Override
	public int getRequiredPermissionLevel() {
		return 0;
	}
}
