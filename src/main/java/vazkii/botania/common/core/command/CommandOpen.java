/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Botania Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 * 
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 * 
 * File Created @ [Sep 23, 2014, 9:50:14 PM (GMT)]
 */
package vazkii.botania.common.core.command;

import com.google.common.collect.Iterables;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import vazkii.botania.api.BotaniaAPI;
import vazkii.botania.api.lexicon.LexiconEntry;
import vazkii.botania.common.item.ItemLexicon;

import java.util.List;

public class CommandOpen extends CommandBase {

	@Override
	public String getCommandName() {
		return "botania-open";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "botania.command.open.usage";
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
        if (args.length != 1)
            throw new WrongUsageException("botania.command.open.usage");

        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        ItemStack stack = player.getCurrentEquippedItem();
        if (stack != null && stack.getItem() instanceof ItemLexicon) {
            ItemLexicon.setForcedPage(stack, lexiconEntry(args[0]));
            ItemLexicon.setQueueTicks(stack, 5);
        } else {
            throw new CommandException("botaniamisc.noLexicon");
        }
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 0;
	}

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length <= 1) {
            return getListOfStringsFromIterableMatchingLastWord(args, lexiconEntries());
        }

        return null;
    }

    static Iterable<String> lexiconEntries() {
        return Iterables.transform(BotaniaAPI.getAllEntries(), LexiconEntry::getUnlocalizedName);
    }

    static String lexiconEntry(String key) {
        for (LexiconEntry e : BotaniaAPI.getAllEntries()) {
            if (e.getUnlocalizedName().equals(key)) {
                return key;
            }
        }

        throw new CommandException("botania.command.no_such_entry", key);
    }
}
