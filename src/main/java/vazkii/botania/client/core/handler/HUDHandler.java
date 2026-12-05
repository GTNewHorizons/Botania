/**
 * This class was created by <Vazkii>. It's distributed as
 * part of the Botania Mod. Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 * 
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 * 
 * File Created @ [Jan 25, 2014, 6:11:10 PM (GMT)]
 */
package vazkii.botania.client.core.handler;

import java.awt.Color;
import java.lang.reflect.Field;
import java.util.function.BooleanSupplier;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import vazkii.botania.api.BotaniaAPI;
import vazkii.botania.api.lexicon.ILexicon;
import vazkii.botania.api.lexicon.ILexiconable;
import vazkii.botania.api.lexicon.LexiconEntry;
import vazkii.botania.api.mana.ICreativeManaProvider;
import vazkii.botania.api.mana.IManaItem;
import vazkii.botania.api.mana.IManaUsingItem;
import vazkii.botania.api.recipe.RecipeManaInfusion;
import vazkii.botania.api.subtile.SubTileEntity;
import vazkii.botania.api.subtile.SubTileFunctional;
import vazkii.botania.api.subtile.SubTileGenerating;
import vazkii.botania.api.wand.IWandHUD;
import vazkii.botania.api.wiki.IWikiProvider;
import vazkii.botania.api.wiki.WikiHooks;
import vazkii.botania.client.core.helper.RenderHelper;
import vazkii.botania.client.lib.LibResources;
import vazkii.botania.common.Botania;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.block.tile.TileAltar;
import vazkii.botania.common.block.tile.TileBrewery;
import vazkii.botania.common.block.tile.TileCraftCrate;
import vazkii.botania.common.block.tile.TileEnchanter;
import vazkii.botania.common.block.tile.TileHourglass;
import vazkii.botania.common.block.tile.TileRuneAltar;
import vazkii.botania.common.block.tile.TileSpecialFlower;
import vazkii.botania.common.block.tile.corporea.TileCorporeaCrystalCube;
import vazkii.botania.common.block.tile.corporea.TileCorporeaIndex;
import vazkii.botania.common.block.tile.mana.TilePool;
import vazkii.botania.common.block.tile.mana.TileSpreader;
import vazkii.botania.common.block.tile.mana.TileTurntable;
import vazkii.botania.common.core.handler.ConfigHandler;
import vazkii.botania.common.item.ItemCraftingHalo;
import vazkii.botania.common.item.ItemSextant;
import vazkii.botania.common.item.ItemTwigWand;
import vazkii.botania.common.item.ModItems;
import vazkii.botania.common.item.equipment.bauble.ItemFlightTiara;
import vazkii.botania.common.item.equipment.bauble.ItemMonocle;
import vazkii.botania.common.lib.LibObfuscation;
import vazkii.botania.utils.ReflectionUtils;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public final class HUDHandler {

	public static final ResourceLocation manaBar = new ResourceLocation(LibResources.GUI_MANA_HUD);
	static final String LEXICON_SHIFT_HINT = EnumChatFormatting.BOLD + "Shift";
	static final int MANA_INV_BAR_WIDTH = 182;

	private static final Field REMAINING_HIGHLIGHT_TICKS = ReflectionUtils.findField(GuiIngame.class, LibObfuscation.REMAINING_HIGHLIGHT_TICKS);

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onDrawScreenPre(RenderGameOverlayEvent.Pre event) {
		Minecraft mc = Minecraft.getMinecraft();
		Profiler profiler = mc.mcProfiler;

		if(event.type == ElementType.HEALTH) {
			profiler.startSection("botania-hud");
			ItemStack amulet = PlayerHandler.getPlayerBaubles(mc.thePlayer).getStackInSlot(0);
			if(amulet != null && amulet.getItem() == ModItems.flightTiara && !Botania.dashboardLoaded) {
				profiler.startSection("flugelTiara");
				ItemFlightTiara.renderHUD(event.resolution, mc.thePlayer, amulet);
				profiler.endSection();
			}
			profiler.endSection();
		}
	}

	@SubscribeEvent
	public void onDrawScreenPost(RenderGameOverlayEvent.Post event) {
		Minecraft mc = Minecraft.getMinecraft();
		Profiler profiler = mc.mcProfiler;
		ItemStack equippedStack = mc.thePlayer.getCurrentEquippedItem();

		if(event.type == ElementType.ALL) {
			profiler.startSection("botania-hud");
			MovingObjectPosition pos = mc.objectMouseOver;

			if(pos != null) {
				Block block = mc.theWorld.getBlock(pos.blockX, pos.blockY, pos.blockZ);
				TileEntity tile = mc.theWorld.getTileEntity(pos.blockX, pos.blockY, pos.blockZ);

				if(equippedStack != null) {
					if(pos != null && equippedStack.getItem() == ModItems.twigWand) {
						renderWandModeDisplay(event.resolution);

						if(block instanceof IWandHUD) {
							profiler.startSection("wandItem");
							renderWandHUD((IWandHUD) block, tile, pos, event.resolution);
							profiler.endSection();
						}
					} else if(pos != null && equippedStack.getItem() instanceof ILexicon) {
						LexiconInfo lexiconInfo = getLexiconInfo(equippedStack, block, pos);
						if(lexiconInfo != null)
							renderWithDashboard(() -> DashboardHud.beginLexicon(event.resolution), () -> drawLexiconHUD(lexiconInfo, event.resolution));
					}
					if(tile != null && tile instanceof TilePool) {
						TilePool pool = (TilePool) tile;
						RecipeManaInfusion recipe = getPoolRecipe(pool, equippedStack);
						if(recipe != null) {
							boolean enoughMana = pool.getCurrentMana() >= recipe.getManaToConsume();
							renderWithDashboard(() -> DashboardHud.beginPoolRecipe(event.resolution),
								() -> renderPoolRecipeHUD(event.resolution, equippedStack, recipe.getOutput(), enoughMana));
						}
					}
				}
				if(tile != null && tile instanceof TileAltar) {
					TileAltar altar = (TileAltar) tile;
					if(altar.getHudItemCount() > 0 || altar.showsRefillHint())
						renderWithDashboard(() -> DashboardHud.beginAltarRecipe(event.resolution), () -> altar.renderHUD(mc, event.resolution));
				} else if(tile != null && tile instanceof TileRuneAltar) {
					TileRuneAltar altar = (TileRuneAltar) tile;
					if(altar.getHudItemCount() > 0 || altar.showsRefillHint())
						renderWithDashboard(() -> DashboardHud.beginAltarRecipe(event.resolution), () -> altar.renderHUD(mc, event.resolution));
				}

				if(tile != null && tile instanceof TileCorporeaCrystalCube) {
					TileCorporeaCrystalCube cube = (TileCorporeaCrystalCube) tile;
					ItemStack target = cube.getRequestTarget();
					if(target != null)
						renderWithDashboard(() -> DashboardHud.beginCrystalCube(event.resolution), () -> renderCrystalCubeHUD(event.resolution, target, cube.getItemCount()));
				}
			}

			if(mc.currentScreen != null && mc.currentScreen instanceof GuiChat && TileCorporeaIndex.InputHandler.hasNearbyIndexes(mc.thePlayer)) {
				profiler.startSection("nearIndex");
				renderWithDashboard(() -> DashboardHud.beginCorporeaHint(event.resolution), () -> renderNearIndexDisplay(event.resolution));
				profiler.endSection();
			}

			if(MultiblockRenderHandler.currentMultiblock != null && MultiblockRenderHandler.anchor == null) {
				profiler.startSection("multiblockRightClick");
				renderWithDashboard(() -> DashboardHud.beginMultiblockAnchor(event.resolution), () -> renderAnchorHint(event.resolution));
				profiler.endSection();
			}

			if(equippedStack != null && equippedStack.getItem() instanceof ItemCraftingHalo) {
				profiler.startSection("craftingHalo");
				ItemCraftingHalo.HudInfo haloInfo = ItemCraftingHalo.getHudInfo(mc.thePlayer, equippedStack);
				renderWithDashboard(() -> DashboardHud.beginCraftingHalo(event.resolution, haloInfo), () -> ItemCraftingHalo.renderHUD(event.resolution, haloInfo));
				profiler.endSection();
			}

			if(equippedStack != null && equippedStack.getItem() instanceof ItemSextant && ItemSextant.isShowingRadius(mc.thePlayer, equippedStack)) {
				profiler.startSection("sextant");
				// Also spawns the wisp at the center, so it runs even while the element is hidden
				double radius = ItemSextant.calculateRadius(equippedStack, mc.thePlayer);
				renderWithDashboard(() -> DashboardHud.beginSextant(event.resolution, radius), () -> ItemSextant.renderRadius(event.resolution, radius));
				profiler.endSection();
			}

			/*if(equippedStack != null && equippedStack.getItem() == ModItems.flugelEye) {
				profiler.startSection("flugelEye");
				ItemFlugelEye.renderHUD(event.resolution, mc.thePlayer, equippedStack);
				profiler.endSection();
			}*/

			EntityPlayer player = mc.thePlayer;
			InventoryBaubles baubles = PlayerHandler.getPlayerBaubles(player);

			if(ItemMonocle.hasMonocle(baubles)) {
				profiler.startSection("monocle");
				ItemMonocle.HudInfo monocleInfo = ItemMonocle.getHudInfo(player);
				if(monocleInfo != null)
					renderWithDashboard(() -> DashboardHud.beginMonocle(event.resolution), () -> ItemMonocle.renderHUD(event.resolution, monocleInfo));
				profiler.endSection();
			}

			profiler.startSection("manaBar");
			int totalMana = 0;
			int totalMaxMana = 0;
			boolean anyRequest = false;
			boolean creative = false;

			IInventory mainInv = player.inventory;
			IInventory baublesInv = baubles;

			int invSize = mainInv.getSizeInventory();
			int size = invSize;
			if(baublesInv != null)
				size += baublesInv.getSizeInventory();

			for(int i = 0; i < size; i++) {
				boolean useBaubles = i >= invSize;
				IInventory inv = useBaubles ? baublesInv : mainInv;
				ItemStack stack = inv.getStackInSlot(i - (useBaubles ? invSize : 0));

				if(stack != null) {
					Item item = stack.getItem();
					if(item instanceof IManaUsingItem)
						anyRequest = anyRequest || ((IManaUsingItem) item).usesMana(stack);

					if(item instanceof IManaItem) {
						if(!((IManaItem) item).isNoExport(stack)) {
							totalMana += ((IManaItem) item).getMana(stack);
							totalMaxMana += ((IManaItem) item).getMaxMana(stack);
						}
					}

					if(item instanceof ICreativeManaProvider && ((ICreativeManaProvider) item).isCreative(stack))
						creative = true;
				}
			}

			int manaBarWidth = anyRequest ? getManaInvBarWidth(creative, totalMana, totalMaxMana) : 0;
			if(manaBarWidth > 0)
				renderWithDashboard(() -> DashboardHud.beginManaBar(event.resolution), () -> renderManaInvBar(event.resolution, manaBarWidth));

			profiler.endStartSection("bossBar");
			BossBarHandler.render(event.resolution);
			profiler.endStartSection("itemsRemaining");
			ItemsRemainingRenderHandler.render(event.resolution, event.partialTicks);
			if(Botania.dashboardLoaded) {
				profiler.endStartSection("flugelTiara");
				renderFlightBarLast(event.resolution, player, baubles);
			}
			profiler.endSection();
			profiler.endSection();

			GL11.glColor4f(1F, 1F, 1F, 1F);
		}
	}

	/** Draws normally without Dashboard, otherwise only if begin allows it, moved to where the player put the element. */
	static void renderWithDashboard(BooleanSupplier begin, Runnable draw) {
		if(!Botania.dashboardLoaded) {
			draw.run();
			return;
		}
		if(!begin.getAsBoolean())
			return;
		try {
			draw.run();
		} finally {
			DashboardHud.endRender();
		}
	}

	/**
	 * With Dashboard, drawn here instead of with the health bar, so it does not move or hide with it. Skipped in
	 * creative like the health bar.
	 */
	private static void renderFlightBarLast(ScaledResolution res, EntityPlayer player, InventoryBaubles baubles) {
		ItemStack amulet = baubles.getStackInSlot(0);
		if(amulet == null || amulet.getItem() != ModItems.flightTiara || !Minecraft.getMinecraft().playerController.shouldDrawHUD())
			return;

		renderWithDashboard(() -> DashboardHud.beginFlightBar(res), () -> drawFlightBar(res, player, amulet));
	}

	/** With the blending it has next to the health bar, and the GL state it changes put back. */
	static void drawFlightBar(ScaledResolution res, EntityPlayer player, ItemStack amulet) {
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		try {
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glEnable(GL11.GL_ALPHA_TEST);
			ItemFlightTiara.renderHUD(res, player, amulet);
		} finally {
			GL11.glPopAttrib();
		}
	}

	/** Blocks from other mods have their own layout, so they are drawn without Dashboard. */
	private static void renderWandHUD(IWandHUD block, TileEntity tile, MovingObjectPosition pos, ScaledResolution res) {
		Minecraft mc = Minecraft.getMinecraft();
		Runnable draw = () -> block.renderHUD(mc, res, mc.theWorld, pos.blockX, pos.blockY, pos.blockZ);
		if(isWandManaTile(tile))
			renderWithDashboard(() -> DashboardHud.beginWandMana(res), draw);
		else if(isWandBlockTile(tile))
			renderWithDashboard(() -> DashboardHud.beginWandBlock(res), draw);
		else draw.run();
	}

	private static boolean isWandManaTile(TileEntity tile) {
		if(tile instanceof TileSpecialFlower) {
			SubTileEntity subTile = ((TileSpecialFlower) tile).getSubTile();
			return subTile instanceof SubTileGenerating || subTile instanceof SubTileFunctional;
		}
		return tile instanceof TilePool || tile instanceof TileSpreader;
	}

	/** Only while they show something. */
	private static boolean isWandBlockTile(TileEntity tile) {
		if(tile instanceof TileHourglass)
			return ((TileHourglass) tile).getStackInSlot(0) != null;
		if(tile instanceof TileBrewery)
			return ((TileBrewery) tile).isShowingHudProgress();
		if(tile instanceof TileEnchanter)
			return ((TileEnchanter) tile).isShowingHudProgress();
		return tile instanceof TileCraftCrate || tile instanceof TileTurntable;
	}

	private void renderWandModeDisplay(ScaledResolution res) {
		Minecraft mc = Minecraft.getMinecraft();
		Profiler profiler = mc.mcProfiler;

		profiler.startSection("wandMode");
		int ticks = ReflectionUtils.getInt(REMAINING_HIGHLIGHT_TICKS, mc.ingameGUI);
		ticks -= 15;
		if(ticks > 0) {
			int alpha = Math.min(255, (int) (ticks * 256.0F / 10.0F));
			int color = 0x00CC00 + (alpha << 24);
			String disp = StatCollector.translateToLocal(ItemTwigWand.getModeString(mc.thePlayer.getCurrentEquippedItem()));

			int x = res.getScaledWidth() / 2 - mc.fontRenderer.getStringWidth(disp) / 2;
			int y = res.getScaledHeight() - 70;

			renderWithDashboard(() -> DashboardHud.beginWandMode(res), () -> {
				GL11.glEnable(GL11.GL_BLEND);
				GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
				mc.fontRenderer.drawStringWithShadow(disp, x, y, color);
				GL11.glDisable(GL11.GL_BLEND);
			});
		}
		profiler.endSection();
	}

	/** 0 if there is nothing to draw. */
	static int getManaInvBarWidth(boolean hasCreative, int totalMana, int totalMaxMana) {
		int width = MANA_INV_BAR_WIDTH;
		if(!hasCreative) {
			if(totalMaxMana == 0)
				width = 0;
			else width *= (double) totalMana / (double) totalMaxMana;
		}

		if(width == 0 && totalMana > 0)
			width = 1;
		return width;
	}

	static void renderManaInvBar(ScaledResolution res, int width) {
		Minecraft mc = Minecraft.getMinecraft();
		int x = res.getScaledWidth() / 2 - MANA_INV_BAR_WIDTH / 2;
		int y = res.getScaledHeight() - ConfigHandler.manaBarHeight;

		int rgb = Color.HSBtoRGB(0.55F, (float) Math.min(1F, Math.sin(System.currentTimeMillis() / 200D) * 0.5 + 1F), 1F);
		GL11.glColor4ub((byte) (rgb >> 16), (byte) (rgb >> 8), (byte) rgb, (byte) (255 - (rgb >> 16)));
		mc.renderEngine.bindTexture(manaBar);

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		RenderHelper.drawTexturedModalRect(x, y, 0, 0, 251, width, 5);
		GL11.glDisable(GL11.GL_BLEND);
	}

	/** Null if the item has no recipe this pool can do. */
	static RecipeManaInfusion getPoolRecipe(TilePool tile, ItemStack stack) {
		for(RecipeManaInfusion recipe : BotaniaAPI.manaInfusionRecipes)
			if(recipe.matches(stack) && (!recipe.isAlchemy() || tile.alchemy) && (!recipe.isConjuration() || tile.conjuration))
				return recipe;
		return null;
	}

	static void renderPoolRecipeHUD(ScaledResolution res, ItemStack stack, ItemStack output, boolean enoughMana) {
		Minecraft mc = Minecraft.getMinecraft();
		Profiler profiler = mc.mcProfiler;

		profiler.startSection("poolRecipe");
		int x = res.getScaledWidth() / 2 - 11;
		int y = res.getScaledHeight() / 2 + 10;

		int u = enoughMana ? 0 : 22;
		int v = mc.thePlayer.getCommandSenderName().equals("haighyorkie") && mc.thePlayer.isSneaking() ? 23 : 8;

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		mc.renderEngine.bindTexture(manaBar);
		RenderHelper.drawTexturedModalRect(x, y, 0, u, v, 22, 15);
		GL11.glColor4f(1F, 1F, 1F, 1F);

		net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
		RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, stack, x - 20, y);
		RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, output, x + 26, y);
		RenderItem.getInstance().renderItemOverlayIntoGUI(mc.fontRenderer, mc.renderEngine, output, x + 26, y);
		net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();

		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_BLEND);
		profiler.endSection();
	}

	static void renderCrystalCubeHUD(ScaledResolution res, ItemStack target, int count) {
		Minecraft mc = Minecraft.getMinecraft();
		Profiler profiler = mc.mcProfiler;

		profiler.startSection("crystalCube");
		String s1 = target.getDisplayName();
		String s2 = count + "x";
		int strlen = Math.max(mc.fontRenderer.getStringWidth(s1), mc.fontRenderer.getStringWidth(s2));
		int w = res.getScaledWidth();
		int h = res.getScaledHeight();
		Gui.drawRect(w / 2 + 8, h / 2 - 12, w / 2 + strlen + 32, h / 2 + 10, 0x44000000);
		Gui.drawRect(w / 2 + 6, h / 2 - 14, w / 2 + strlen + 34, h / 2 + 12, 0x44000000);

		mc.fontRenderer.drawStringWithShadow(s1, w / 2 + 30, h / 2 - 10, 0x6666FF);
		mc.fontRenderer.drawStringWithShadow(s2, w / 2 + 30, h / 2, 0xFFFFFF);
		net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, target, w / 2 + 10, h / 2 - 10);
		net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();

		profiler.endSection();
	}

	static final class LexiconInfo {
		final FontRenderer font;
		final String text;
		final String secondLine;
		final boolean shiftHint;

		LexiconInfo(FontRenderer font, String text, String secondLine) {
			Minecraft mc = Minecraft.getMinecraft();
			shiftHint = mc.thePlayer == null || !mc.thePlayer.isSneaking();
			this.font = shiftHint ? mc.fontRenderer : font;
			this.text = shiftHint ? "?" : text;
			this.secondLine = shiftHint ? "" : secondLine;
		}
	}

	/** Null if the Lexicon shows nothing for this block. */
	static LexiconInfo getLexiconInfo(ItemStack stack, Block block, MovingObjectPosition pos) {
		Minecraft mc = Minecraft.getMinecraft();
		Profiler profiler = mc.mcProfiler;

		profiler.startSection("lexicon");
		FontRenderer font = mc.fontRenderer;
		boolean draw = false;
		String drawStr = "";
		String secondLine = "";

		if(block instanceof ILexiconable) {
			LexiconEntry entry = ((ILexiconable) block).getEntry(mc.theWorld, pos.blockX, pos.blockY, pos.blockZ, mc.thePlayer, mc.thePlayer.getCurrentEquippedItem());
			if(entry != null) {
				if(!((ILexicon) stack.getItem()).isKnowledgeUnlocked(stack, entry.getKnowledgeType()))
					font = mc.standardGalacticFontRenderer;

				drawStr = StatCollector.translateToLocal(entry.getUnlocalizedName());
				secondLine = EnumChatFormatting.ITALIC + StatCollector.translateToLocal(entry.getTagline());
				draw = true;
			}
		}

		if(!draw && pos.entityHit == null) {
			profiler.startSection("wikiLookup");
			if(!block.isAir(mc.theWorld, pos.blockX, pos.blockY, pos.blockZ) && !(block instanceof BlockLiquid)) {
				IWikiProvider provider = WikiHooks.getWikiFor(block);
				String url = provider.getWikiURL(mc.theWorld, pos);
				if(url != null && !url.isEmpty()) {
					String name = provider.getBlockName(mc.theWorld, pos);
					String wikiName = provider.getWikiName(mc.theWorld, pos);
					drawStr = name + " @ " + EnumChatFormatting.AQUA + wikiName;
					draw = true;
				}
			}
			profiler.endSection();
		}

		profiler.endSection();
		return draw ? new LexiconInfo(font, drawStr, secondLine) : null;
	}

	static void drawLexiconHUD(LexiconInfo info, ScaledResolution res) {
		Minecraft mc = Minecraft.getMinecraft();
		Profiler profiler = mc.mcProfiler;

		profiler.startSection("lexicon");
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		int sx = res.getScaledWidth() / 2 - 17;
		int sy = res.getScaledHeight() / 2 + 2;

		RenderItem.getInstance().renderItemIntoGUI(mc.fontRenderer, mc.renderEngine, new ItemStack(ModItems.lexicon), sx, sy);
		GL11.glDisable(GL11.GL_LIGHTING);
		info.font.drawStringWithShadow(info.text, sx + 10, sy + 8, 0xFFFFFFFF);
		info.font.drawStringWithShadow(info.secondLine, sx + 10, sy + 18, 0xFFAAAAAA);

		if(info.shiftHint) {
			GL11.glScalef(0.5F, 0.5F, 1F);
			mc.fontRenderer.drawStringWithShadow(LEXICON_SHIFT_HINT, (sx + 10) * 2 - 16, (sy + 8) * 2 + 20, 0xFFFFFFFF);
			GL11.glScalef(2F, 2F, 1F);
		}

		GL11.glDisable(GL11.GL_BLEND);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		profiler.endSection();
	}

	static String getAnchorHint() {
		return StatCollector.translateToLocal("botaniamisc.rightClickToAnchor");
	}

	static void renderAnchorHint(ScaledResolution res) {
		Minecraft mc = Minecraft.getMinecraft();
		String s = getAnchorHint();
		mc.fontRenderer.drawStringWithShadow(s, res.getScaledWidth() / 2 - mc.fontRenderer.getStringWidth(s) / 2, res.getScaledHeight() / 2 - 30, 0xFFFFFF);
	}

	static void renderNearIndexDisplay(ScaledResolution res) {
		Minecraft mc = Minecraft.getMinecraft();
		String txt0 = StatCollector.translateToLocal("botaniamisc.nearIndex0");
		String txt1 = EnumChatFormatting.GRAY + StatCollector.translateToLocal("botaniamisc.nearIndex1");
		String txt2 = EnumChatFormatting.GRAY + StatCollector.translateToLocal("botaniamisc.nearIndex2");

		int l = Math.max(mc.fontRenderer.getStringWidth(txt0), Math.max(mc.fontRenderer.getStringWidth(txt1), mc.fontRenderer.getStringWidth(txt2))) + 20;
		int x = res.getScaledWidth() - l - 20;
		int y = res.getScaledHeight() - 60;

		Gui.drawRect(x - 6, y - 6, x + l + 6, y + 37, 0x44000000);
		Gui.drawRect(x - 4, y - 4, x + l + 4, y + 35, 0x44000000);
		net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, new ItemStack(ModBlocks.corporeaIndex), x, y + 10);
		net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();

		mc.fontRenderer.drawStringWithShadow(txt0, x + 20, y, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow(txt1, x + 20, y + 14, 0xFFFFFF);
		mc.fontRenderer.drawStringWithShadow(txt2, x + 20, y + 24, 0xFFFFFF);
	}

	public static void drawSimpleManaHUD(int color, int mana, int maxMana, String name, ScaledResolution res) {
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		Minecraft mc = Minecraft.getMinecraft();
		int x = res.getScaledWidth() / 2 - mc.fontRenderer.getStringWidth(name) / 2;
		int y = res.getScaledHeight() / 2 + 10;

		mc.fontRenderer.drawStringWithShadow(name, x, y, color);

		x = res.getScaledWidth() / 2 - 51;
		y += 10;

		renderManaBar(x, y, color, mana < 0 ? 0.5F : 1F, mana, maxMana);

		if(mana < 0) {
			String text = StatCollector.translateToLocal("botaniamisc.statusUnknown");
			x = res.getScaledWidth() / 2 - mc.fontRenderer.getStringWidth(text) / 2;
			y -= 1;
			mc.fontRenderer.drawString(text, x, y, color);
		}

		GL11.glDisable(GL11.GL_BLEND);
	}

	public static void drawComplexManaHUD(int color, int mana, int maxMana, String name, ScaledResolution res, ItemStack bindDisplay, boolean properlyBound) {
		drawSimpleManaHUD(color, mana, maxMana, name, res);

		Minecraft mc = Minecraft.getMinecraft();

		int x = res.getScaledWidth() / 2 + 55;
		int y = res.getScaledHeight() / 2 + 12;

		net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderItem.getInstance().renderItemAndEffectIntoGUI(mc.fontRenderer, mc.renderEngine, bindDisplay, x, y);
		net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();

		GL11.glDisable(GL11.GL_DEPTH_TEST);
		if(properlyBound) {
			mc.fontRenderer.drawStringWithShadow("\u2714", x + 10, y + 9, 0x004C00);
			mc.fontRenderer.drawStringWithShadow("\u2714", x + 10, y + 8, 0x0BD20D);
		} else {
			mc.fontRenderer.drawStringWithShadow("\u2718", x + 10, y + 9, 0x4C0000);
			mc.fontRenderer.drawStringWithShadow("\u2718", x + 10, y + 8, 0xD2080D);
		}
		GL11.glEnable(GL11.GL_DEPTH_TEST);
	}

	public static void renderManaBar(int x, int y, int color, float alpha, int mana, int maxMana) {
		Minecraft mc = Minecraft.getMinecraft();

		GL11.glColor4f(1F, 1F, 1F, alpha);
		mc.renderEngine.bindTexture(manaBar);
		RenderHelper.drawTexturedModalRect(x, y, 0, 0, 0, 102, 5);

		int manaPercentage = Math.max(0, (int) ((double) mana / (double) maxMana * 100));

		if(manaPercentage == 0 && mana > 0)
			manaPercentage = 1;

		RenderHelper.drawTexturedModalRect(x + 1, y + 1, 0, 0, 5, 100, 3);

		GL11.glColor4ub((byte) (color >> 16), (byte) (color >> 8), (byte) color, (byte) (255F * alpha));
		RenderHelper.drawTexturedModalRect(x + 1, y + 1, 0, 0, 5, Math.min(100, manaPercentage), 3);
	}
}
