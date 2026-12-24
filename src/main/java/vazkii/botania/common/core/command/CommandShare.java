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
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import vazkii.botania.api.lexicon.ILexicon;
import vazkii.botania.api.lexicon.LexiconEntry;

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

        final LexiconEntry entry = lexiconEntry(args[0]);
        if (sender instanceof EntityPlayerMP player && !player.capabilities.isCreativeMode
            && !entry.getKnowledgeType().autoUnlock
            && !player.canCommandSenderUseCommand(2, "botania-share")) {

            ItemStack lexicon = player.getCurrentEquippedItem();
            if (lexicon != null && lexicon.getItem() instanceof ILexicon iLexicon) {
                if (!iLexicon.isKnowledgeUnlocked(lexicon, entry.getKnowledgeType())) {
                    throw new CommandException("botaniamisc.cantOpen");
                }
            } else {
                throw new CommandException("botaniamisc.noLexicon");
            }
        }

        final String entryKey = entry.getUnlocalizedName();

        final ChatStyle aqua = new ChatStyle().setColor(EnumChatFormatting.AQUA);

        final IChatComponent player_text = new ChatComponentText(sender.getCommandSenderName());
        player_text.getChatStyle().setColor(EnumChatFormatting.LIGHT_PURPLE);

        final IChatComponent lexicon_text = new ChatComponentTranslation("item.botania:lexicon.name");
        lexicon_text.getChatStyle()
            .setColor(EnumChatFormatting.GREEN)
            .setChatHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ChatComponentTranslation("botaniamisc.shareMsg.lexicon_tip")
                    .setChatStyle(aqua)));

        final IChatComponent page_link = new ChatComponentText("[")
            .appendSibling(new ChatComponentTranslation(entryKey)).appendText("]");
        page_link.getChatStyle()
            .setColor(EnumChatFormatting.GREEN)
            .setChatHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new ChatComponentTranslation("botaniamisc.shareMsg.click_me")
                    .setChatStyle(aqua)))
            .setChatClickEvent(new ClickEvent(
                ClickEvent.Action.RUN_COMMAND,
                "/botania-open " + entryKey));

        IChatComponent message = new ChatComponentTranslation("botaniamisc.shareMsg.new", player_text, lexicon_text, page_link);
        message.getChatStyle().setColor(EnumChatFormatting.BLUE);

		MinecraftServer.getServer().getConfigurationManager().sendChatMsg(message);
	}

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length <= 1) {
            final boolean isOp = !(sender instanceof EntityPlayerMP player) || (player.capabilities.isCreativeMode
                || player.canCommandSenderUseCommand(2, "botania-share"));
            final Iterable<String> options = isOp ? lexiconEntries() : lexiconEntries(((EntityPlayerMP) sender).getCurrentEquippedItem());
            return getListOfStringsFromIterableMatchingLastWord(args, options);
        }

        return null;
    }

	@Override
	public int getRequiredPermissionLevel() {
		return 0;
	}

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }
}
