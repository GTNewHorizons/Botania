/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Botania Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 * 
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 * 
 * File Created @ [Jul 17, 2015, 5:13:06 PM (GMT)]
 */
package vazkii.botania.common.core.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import vazkii.botania.common.core.helper.MathHelper;
import vazkii.botania.common.world.SkyblockWorldEvents;

import java.util.List;

public class CommandSkyblockSpread extends CommandBase {

	@Override
	public String getCommandName() {
		return "botania-skyblock-spread";
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return "botania.command.skyblock_spread.usage";
	}

	@Override
	public int getRequiredPermissionLevel() {
		return 2;
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1 || args.length > 2)
            throw new WrongUsageException("botania.command.skyblock_spread.usage");

		final int minDist = 100;

		int maxrange = args.length == 2 ? parseIntBounded(sender, args[1], 250, 1000000) : 200000;

        EntityPlayer player = getPlayer(sender, args[0]);
        ChunkCoordinates spawn = player.worldObj.getSpawnPoint();

        int x, z;
        do {
            x = player.worldObj.rand.nextInt(maxrange) - maxrange / 2 + spawn.posX;
            z = player.worldObj.rand.nextInt(maxrange) - maxrange / 2 + spawn.posZ;
        } while (MathHelper.pointDistancePlane(x, z, spawn.posX, spawn.posZ) < minDist);

        SkyblockWorldEvents.spawnPlayer(player, x, spawn.posY, z, true);
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0;
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length <= 1) {
            return getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
        }

        return null;
    }
}
