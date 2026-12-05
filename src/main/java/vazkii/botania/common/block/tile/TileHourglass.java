/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Botania Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 * 
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 * 
 * File Created @ [May 29, 2015, 8:21:17 PM (GMT)]
 */
package vazkii.botania.common.block.tile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import vazkii.botania.api.internal.VanillaPacketDispatcher;
import vazkii.botania.common.lib.LibBlockNames;

public class TileHourglass extends TileSimpleInventory {

	private static final String TAG_TIME = "time";
	private static final String TAG_TIME_FRACTION = "timeFraction";
	private static final String TAG_FLIP = "flip";
	private static final String TAG_FLIP_TICKS = "flipTicks";
	private static final String TAG_LOCK = "lock";
	private static final String TAG_MOVE = "move";

	int time = 0;
	public float timeFraction = 0F;
	public boolean flip = false;
	public int flipTicks = 0;
	public boolean lock = false;
	public boolean move = true;

	@Override
	public void updateEntity() {
		super.updateEntity();

		int totalTime = getTotalTime();
		if(totalTime > 0) {
			if(move)
				time++;
			if(time >= totalTime) {
				time = 0;
				flip = !flip;
				flipTicks = 4;
				worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, 1, 1 | 2);
				worldObj.scheduleBlockUpdate(xCoord, yCoord, zCoord, getBlockType(), getBlockType().tickRate(worldObj));
			}
			timeFraction = (float) time / (float) totalTime;
		} else {
			time = 0;
			timeFraction = 0F;
		}

		if(flipTicks > 0)
			flipTicks--;
	}

	public int getTotalTime() {
		ItemStack stack = getStackInSlot(0);
		if(stack == null)
			return 0;

		return getStackItemTime(stack) * stack.stackSize;
	}

	public static int getStackItemTime(ItemStack stack) {
		if(stack == null)
			return 0;
		if(stack.getItem() == Item.getItemFromBlock(Blocks.sand))
			return stack.getItemDamage() == 1 ? 200 : 20;
		if(stack.getItem() == Item.getItemFromBlock(Blocks.soul_sand))
			return 1200;
		return 0;
	}

	public int getColor() {
		ItemStack stack = getStackInSlot(0);
		if(stack == null)
			return 0;
		if(stack.getItem() == Item.getItemFromBlock(Blocks.sand))
			return stack.getItemDamage() == 1 ? 0xE95800 : 0xFFEC49;
		if(stack.getItem() == Item.getItemFromBlock(Blocks.soul_sand))
			return 0x5A412f;
		return 0;
	}

	@Override
	public boolean isItemValidForSlot(int i, ItemStack itemstack) {
		if(itemstack == null)
			return false;
		Item item = itemstack.getItem();
		return item == Item.getItemFromBlock(Blocks.sand) || item == Item.getItemFromBlock(Blocks.soul_sand);
	}

	@Override
	public void writeCustomNBT(NBTTagCompound compound) {
		super.writeCustomNBT(compound);
		compound.setInteger(TAG_TIME, time);
		compound.setFloat(TAG_TIME_FRACTION, timeFraction);
		compound.setBoolean(TAG_FLIP, flip);
		compound.setInteger(TAG_FLIP_TICKS, flipTicks);
		compound.setBoolean(TAG_MOVE, move);
		compound.setBoolean(TAG_LOCK, lock);
	}

	@Override
	public void readCustomNBT(NBTTagCompound compound) {
		super.readCustomNBT(compound);
		time = compound.getInteger(TAG_TIME);
		timeFraction = compound.getFloat(TAG_TIME_FRACTION);
		flip = compound.getBoolean(TAG_FLIP);
		flipTicks = compound.getInteger(TAG_FLIP_TICKS);
		move = compound.getBoolean(TAG_MOVE);
		lock = compound.getBoolean(TAG_LOCK);
	}

	@Override
	public int getSizeInventory() {
		return 1;
	}

	@Override
	public void markDirty() {
		super.markDirty();
		time = 0;
		timeFraction = 0F;
		VanillaPacketDispatcher.dispatchTEToNearbyPlayers(this);
	}

	public void renderHUD(ScaledResolution res) {
		Minecraft mc = Minecraft.getMinecraft();
		int x = res.getScaledWidth() / 2 + 10;
		int y = res.getScaledHeight() / 2 - 10;

		ItemStack stack = getStackInSlot(0);
		if(stack != null) {
			RenderHelper.enableGUIStandardItemLighting();
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			RenderItem.getInstance().renderItemIntoGUI(mc.fontRenderer, mc.renderEngine, stack, x, y);
			RenderItem.getInstance().renderItemOverlayIntoGUI(mc.fontRenderer, mc.renderEngine, stack, x, y);
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
			RenderHelper.disableStandardItemLighting();

			int time = getTotalTime();
			String timeStr = StringUtils.ticksToElapsedTime(time);
			mc.fontRenderer.drawStringWithShadow(timeStr, x + 20, y, getColor());

			String status = getHudStatus();
			if(!status.isEmpty())
				mc.fontRenderer.drawStringWithShadow(status, x + 20, y + 12, getColor());
		}

	}

	/** Empty while running unlocked. */
	public String getHudStatus() {
		String status = "";
		if(lock)
			status = "locked";
		if(!move)
			status = status.isEmpty() ? "stopped" : "lockedStopped";
		return status.isEmpty() ? "" : StatCollector.translateToLocal("botaniamisc." + status);
	}

	@Override
	public String getInventoryName() {
		return LibBlockNames.HOURGLASS;
	}

}
