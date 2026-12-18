/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Botania Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 * 
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 * 
 * File Created @ [Apr 24, 2014, 4:43:47 PM (GMT)]
 */
package vazkii.botania.common.item.equipment.bauble;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import vazkii.botania.api.mana.IManaGivingItem;
import vazkii.botania.common.core.handler.ManaRegenHandler;
import vazkii.botania.common.lib.LibItemNames;

import baubles.api.BaubleType;

public class ItemAuraRing extends ItemBauble implements IManaGivingItem {

	public ItemAuraRing(String name) {
		super(name);
	}

	public ItemAuraRing() {
		this(LibItemNames.AURA_RING);
	}

	int getDelay() {
		return 10;
	}

	@Override
	public BaubleType getBaubleType(ItemStack itemstack) {
		return BaubleType.RING;
	}

	@Override
	public void onEquippedOrLoadedIntoWorld(ItemStack stack, EntityLivingBase player) {
		ManaRegenHandler.markDirty(player);
	}

	@Override
	public void onUnequipped(ItemStack stack, EntityLivingBase player) {
		ManaRegenHandler.markDirty(player);
	}

	@Override
	public int getManaPerSecond(ItemStack stack, EntityPlayer player) {
		int delay = getDelay();
		return delay > 0 ? 20 / delay : 0;
	}
}
