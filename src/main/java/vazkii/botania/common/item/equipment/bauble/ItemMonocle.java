/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Botania Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 * 
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 * 
 * File Created @ [Jan 24, 2015, 3:03:18 PM (GMT)]
 */
package vazkii.botania.common.item.equipment.bauble;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderPlayerEvent;

import org.lwjgl.opengl.GL11;

import vazkii.botania.api.item.IBurstViewerBauble;
import vazkii.botania.api.item.ICosmeticAttachable;
import vazkii.botania.api.item.ICosmeticBauble;
import vazkii.botania.common.lib.LibItemNames;
import baubles.api.BaubleType;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemMonocle extends ItemBauble implements IBurstViewerBauble, ICosmeticBauble {

	public ItemMonocle() {
		super(LibItemNames.MONOCLE);
	}

	@Override
	public BaubleType getBaubleType(ItemStack arg0) {
		return BaubleType.AMULET;
	}

	@Override
	public void onPlayerBaubleRender(ItemStack stack, RenderPlayerEvent event, RenderType type) {
		if(type == RenderType.HEAD) {
			float f = itemIcon.getMinU();
			float f1 = itemIcon.getMaxU();
			float f2 = itemIcon.getMinV();
			float f3 = itemIcon.getMaxV();
			boolean armor = event.entityPlayer.getCurrentArmor(3) != null;
			Helper.translateToHeadLevel(event.entityPlayer);
			Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.locationItemsTexture);
			GL11.glRotatef(90F, 0F, 1F, 0F);
			GL11.glRotatef(180F, 1F, 0F, 0F);
			GL11.glTranslatef(-0.35F, -0.1F, armor ? -0.3F : -0.25F);
			GL11.glScalef(0.35F, 0.35F, 0.35F);
			ItemRenderer.renderItemIn2D(Tessellator.instance, f1, f2, f, f3, itemIcon.getIconWidth(), itemIcon.getIconHeight(), 1F / 16F);
		}
	}

	/** The redstone component's item and its power or setting. */
	public static final class HudInfo {
		public final ItemStack stack;
		public final String text;

		public HudInfo(ItemStack stack, String text) {
			this.stack = stack;
			this.text = text;
		}
	}

	@SideOnly(Side.CLIENT)
	public static void renderHUD(ScaledResolution resolution, EntityPlayer player) {
		HudInfo info = getHudInfo(player);
		if(info != null)
			renderHUD(resolution, info);
	}

	/** Null unless looking at redstone wire, a repeater or a comparator. */
	@SideOnly(Side.CLIENT)
	public static HudInfo getHudInfo(EntityPlayer player) {
		MovingObjectPosition pos = Minecraft.getMinecraft().objectMouseOver;
		if(pos == null)
			return null;
		Block block = player.worldObj.getBlock(pos.blockX, pos.blockY, pos.blockZ);
		int meta = player.worldObj.getBlockMetadata(pos.blockX, pos.blockY, pos.blockZ);
		player.worldObj.getTileEntity(pos.blockX, pos.blockY, pos.blockZ);

		if(block == Blocks.redstone_wire)
			return new HudInfo(new ItemStack(Items.redstone), EnumChatFormatting.RED + "" + meta);
		if(block == Blocks.unpowered_repeater || block == Blocks.powered_repeater)
			return new HudInfo(new ItemStack(Items.repeater), "" + (((meta & 12) >> 2) + 1));
		if(block == Blocks.unpowered_comparator || block == Blocks.powered_comparator)
			return new HudInfo(new ItemStack(Items.comparator), (meta & 4) == 4 ? "-" : "+");
		return null;
	}

	@SideOnly(Side.CLIENT)
	public static void renderHUD(ScaledResolution resolution, HudInfo info) {
		Minecraft mc = Minecraft.getMinecraft();
		int x = resolution.getScaledWidth() / 2 + 15;
		int y = resolution.getScaledHeight() / 2 - 8;

		net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
		RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, info.stack, x, y);
		net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();

		mc.fontRenderer.drawStringWithShadow(info.text, x + 20, y + 4, 0xFFFFFF);
	}

	public static boolean hasMonocle(EntityPlayer player) {
		return hasMonocle(PlayerHandler.getPlayerBaubles(player));
	}

	public static boolean hasMonocle(InventoryBaubles inv) {
		for(int i = 0; i < 4; i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if(stack != null) {
				Item item = stack.getItem();
				if(item instanceof IBurstViewerBauble)
					return true;

				if(item instanceof ICosmeticAttachable attach) {
                    ItemStack cosmetic = attach.getCosmeticItem(stack);
					if(cosmetic != null && cosmetic.getItem() instanceof IBurstViewerBauble)
						return true;
				}
			}
		}

		return false;
	}

}
