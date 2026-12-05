package vazkii.botania.client.core.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import vazkii.botania.api.lexicon.ILexicon;
import vazkii.botania.api.subtile.SubTileEntity;
import vazkii.botania.api.subtile.SubTileFunctional;
import vazkii.botania.api.subtile.SubTileGenerating;
import vazkii.botania.client.core.handler.HUDHandler.LexiconInfo;
import vazkii.botania.client.core.helper.RenderHelper;
import vazkii.botania.common.block.ModBlocks;
import vazkii.botania.common.block.subtile.functional.SubTileHopperhock;
import vazkii.botania.common.block.subtile.functional.SubTileRannuncarpus;
import vazkii.botania.common.block.subtile.generating.SubTileSpectrolus;
import vazkii.botania.common.block.tile.TileAltar;
import vazkii.botania.common.block.tile.TileBrewery;
import vazkii.botania.common.block.tile.TileCraftCrate;
import vazkii.botania.common.block.tile.TileEnchanter;
import vazkii.botania.common.block.tile.TileHourglass;
import vazkii.botania.common.block.tile.TileRuneAltar;
import vazkii.botania.common.block.tile.TileSpecialFlower;
import vazkii.botania.common.block.tile.corporea.TileCorporeaCrystalCube;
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
import vazkii.botania.common.lexicon.LexiconData;

/** The only class using Dashboard, so only call it while Dashboard is loaded. */
@SideOnly(Side.CLIENT)
public final class DashboardHud {

	private static final int FLIGHT_BAR_WIDTH = 81;
	private static final int BOSS_BAR_WIDTH = 185;
	private static final int BOSS_BAR_HEIGHT = 15;
	private static final int BOSS_BAR_Y = 20;
	private static final int TEXT_HEIGHT = 9;
	private static final int ITEM_SIZE = 16;
	private static final int SAMPLE_POOL_COLOR = 0x4444FF;
	private static final int SAMPLE_POOL_MANA = 500_000;
	private static final int SAMPLE_POOL_MAX_MANA = 1_000_000;
	private static final int SAMPLE_CUBE_COUNT = 64;
	private static final double SAMPLE_SEXTANT_RADIUS = 12;
	private static final int SAMPLE_ITEMS_REMAINING = 200;

	private static final HudElement MANA_BAR = new HudElement("botania:mana_bar", (screenWidth, screenHeight) ->
		new HudBounds(screenWidth / 2 - HUDHandler.MANA_INV_BAR_WIDTH / 2, screenHeight - ConfigHandler.manaBarHeight, HUDHandler.MANA_INV_BAR_WIDTH, 5));

	private static final HudElement FLIGHT_BAR = new HudElement("botania:flight_bar", DashboardHud::getFlightBarBounds);

	private static final HudElement BOSS_BAR = new HudElement("botania:boss_bar", (screenWidth, screenHeight) ->
		new HudBounds(screenWidth / 2 - BOSS_BAR_WIDTH / 2, BOSS_BAR_Y - 10, BOSS_BAR_WIDTH, 38));

	private static final HudElement WAND_MODE = new HudElement("botania:wand_mode", DashboardHud::getWandModeBounds);

	private static final HudElement CORPOREA_HINT = new HudElement("botania:corporea_hint", DashboardHud::getCorporeaHintBounds);

	private static final HudElement WAND_MANA = new HudElement("botania:wand_mana", DashboardHud::getWandManaBounds);

	private static final HudElement WAND_BLOCK = new HudElement("botania:wand_block", DashboardHud::getWandBlockBounds);

	private static final HudElement LEXICON = new HudElement("botania:lexicon", DashboardHud::getLexiconBounds);

	private static final HudElement POOL_RECIPE = new HudElement("botania:pool_recipe", (screenWidth, screenHeight) ->
		new HudBounds(screenWidth / 2 - 31, screenHeight / 2 + 10, 62, ITEM_SIZE));

	private static final HudElement ALTAR_RECIPE = new HudElement("botania:altar_recipe", DashboardHud::getAltarRecipeBounds);

	private static final HudElement CRYSTAL_CUBE = new HudElement("botania:crystal_cube", DashboardHud::getCrystalCubeBounds);

	private static final HudElement CRAFTING_HALO = new HudElement("botania:crafting_halo", DashboardHud::getCraftingHaloBounds);

	private static final HudElement SEXTANT = new HudElement("botania:sextant", DashboardHud::getSextantBounds);

	private static final HudElement MONOCLE = new HudElement("botania:monocle", DashboardHud::getMonocleBounds);

	private static final HudElement ITEMS_REMAINING = new HudElement("botania:items_remaining", DashboardHud::getItemsRemainingBounds);

	private static final HudElement MULTIBLOCK_ANCHOR = new HudElement("botania:multiblock_anchor", (screenWidth, screenHeight) ->
		new Area().addCenteredText(screenWidth / 2, screenHeight / 2 - 30, HUDHandler.getAnchorHint()).toBounds());

	private static ItemStack sampleTiara;
	private static ItemStack sampleSkull;
	private static String samplePoolName;
	private static TileHourglass sampleHourglass;
	private static ItemStack sampleIronIngot;
	private static ItemStack sampleManasteel;
	private static TileAltar sampleAltar;
	private static ItemCraftingHalo.HudInfo sampleHaloInfo;
	private static ItemMonocle.HudInfo sampleMonocleInfo;
	private static ItemStack sampleDirt;
	private static String sampleItemsText;

	private static ItemCraftingHalo.HudInfo haloInfo;
	private static double sextantRadius;

	private DashboardHud() {}

	public static void register() {
		sampleTiara = new ItemStack(ModItems.flightTiara);
		sampleSkull = new ItemStack(Items.skull, 1, 3);
		samplePoolName = new ItemStack(ModBlocks.pool).getDisplayName();
		sampleHourglass = new TileHourglass();
		sampleHourglass.setInventorySlotContents(0, new ItemStack(Blocks.sand, 16));
		sampleIronIngot = new ItemStack(Items.iron_ingot);
		sampleManasteel = new ItemStack(ModItems.manaResource);
		sampleAltar = new TileAltar();
		for(int i = 0; i < 4; i++)
			sampleAltar.setInventorySlotContents(i, new ItemStack(ModItems.petal, 1, i));
		ItemStack planks = new ItemStack(Blocks.planks);
		ItemStack table = new ItemStack(Blocks.crafting_table);
		sampleHaloInfo = new ItemCraftingHalo.HudInfo(new ItemStack[] { planks, planks, null, planks, planks, null, null, null, null, table }, table.getDisplayName(), false);
		sampleMonocleInfo = new ItemMonocle.HudInfo(new ItemStack(Items.redstone), EnumChatFormatting.RED + "15");
		sampleDirt = new ItemStack(Blocks.dirt);
		sampleItemsText = ItemsRemainingRenderHandler.getText(sampleDirt, SAMPLE_ITEMS_REMAINING);

		setSample(MANA_BAR, () -> HUDHandler.renderManaInvBar(HudRegistry.getResolution(), HUDHandler.MANA_INV_BAR_WIDTH));
		MANA_BAR.setPreviewOnTop();
		setSample(FLIGHT_BAR, () -> ItemFlightTiara.renderHUD(HudRegistry.getResolution(), Minecraft.getMinecraft().thePlayer, sampleTiara));
		setSample(BOSS_BAR, DashboardHud::drawBossBarSample);
		setSample(WAND_MODE, DashboardHud::drawWandModeSample);
		setSample(CORPOREA_HINT, () -> HUDHandler.renderNearIndexDisplay(HudRegistry.getResolution()));
		setSample(WAND_MANA, () -> HUDHandler.drawSimpleManaHUD(SAMPLE_POOL_COLOR, SAMPLE_POOL_MANA, SAMPLE_POOL_MAX_MANA, samplePoolName, HudRegistry.getResolution()));
		setSample(WAND_BLOCK, () -> sampleHourglass.renderHUD(HudRegistry.getResolution()));
		setSample(LEXICON, () -> HUDHandler.drawLexiconHUD(getSampleLexiconInfo(), HudRegistry.getResolution()));
		setSample(POOL_RECIPE, () -> HUDHandler.renderPoolRecipeHUD(HudRegistry.getResolution(), sampleIronIngot, sampleManasteel, true));
		setSample(ALTAR_RECIPE, () -> sampleAltar.renderHUD(Minecraft.getMinecraft(), HudRegistry.getResolution()));
		setSample(CRYSTAL_CUBE, () -> HUDHandler.renderCrystalCubeHUD(HudRegistry.getResolution(), sampleManasteel, SAMPLE_CUBE_COUNT));
		setSample(CRAFTING_HALO, () -> ItemCraftingHalo.renderHUD(HudRegistry.getResolution(), sampleHaloInfo));
		setSample(SEXTANT, () -> ItemSextant.renderRadius(HudRegistry.getResolution(), SAMPLE_SEXTANT_RADIUS));
		setSample(MONOCLE, () -> ItemMonocle.renderHUD(HudRegistry.getResolution(), sampleMonocleInfo));
		setSample(ITEMS_REMAINING, () -> ItemsRemainingRenderHandler.render(HudRegistry.getResolution(), sampleDirt, sampleItemsText, 0, 1F));
		setSample(MULTIBLOCK_ANCHOR, () -> HUDHandler.renderAnchorHint(HudRegistry.getResolution()));

		for(HudElement element : new HudElement[] { MANA_BAR, FLIGHT_BAR, BOSS_BAR, WAND_MODE, CORPOREA_HINT, WAND_MANA, WAND_BLOCK, LEXICON,
			POOL_RECIPE, ALTAR_RECIPE, CRYSTAL_CUBE, CRAFTING_HALO, SEXTANT, MONOCLE, ITEMS_REMAINING, MULTIBLOCK_ANCHOR })
			HudRegistry.register(element);
	}

	// False means the player hid the element, so skip drawing it and do not call endRender()

	public static boolean beginManaBar(ScaledResolution resolution) {
		return HudRegistry.beginRender(MANA_BAR, resolution);
	}

	public static boolean beginFlightBar(ScaledResolution resolution) {
		return HudRegistry.beginRender(FLIGHT_BAR, resolution);
	}

	public static boolean beginBossBar(ScaledResolution resolution) {
		return HudRegistry.beginRender(BOSS_BAR, resolution);
	}

	public static boolean beginWandMode(ScaledResolution resolution) {
		return HudRegistry.beginRender(WAND_MODE, resolution);
	}

	public static boolean beginCorporeaHint(ScaledResolution resolution) {
		return HudRegistry.beginRender(CORPOREA_HINT, resolution);
	}

	public static boolean beginWandMana(ScaledResolution resolution) {
		return HudRegistry.beginRender(WAND_MANA, resolution);
	}

	public static boolean beginWandBlock(ScaledResolution resolution) {
		return HudRegistry.beginRender(WAND_BLOCK, resolution);
	}

	public static boolean beginLexicon(ScaledResolution resolution) {
		return HudRegistry.beginRender(LEXICON, resolution);
	}

	public static boolean beginPoolRecipe(ScaledResolution resolution) {
		return HudRegistry.beginRender(POOL_RECIPE, resolution);
	}

	public static boolean beginAltarRecipe(ScaledResolution resolution) {
		return HudRegistry.beginRender(ALTAR_RECIPE, resolution);
	}

	public static boolean beginCrystalCube(ScaledResolution resolution) {
		return HudRegistry.beginRender(CRYSTAL_CUBE, resolution);
	}

	public static boolean beginCraftingHalo(ScaledResolution resolution, ItemCraftingHalo.HudInfo info) {
		haloInfo = info;
		return HudRegistry.beginRender(CRAFTING_HALO, resolution);
	}

	public static boolean beginSextant(ScaledResolution resolution, double radius) {
		sextantRadius = radius;
		return HudRegistry.beginRender(SEXTANT, resolution);
	}

	public static boolean beginMonocle(ScaledResolution resolution) {
		return HudRegistry.beginRender(MONOCLE, resolution);
	}

	public static boolean beginItemsRemaining(ScaledResolution resolution) {
		return HudRegistry.beginRender(ITEMS_REMAINING, resolution);
	}

	public static boolean beginMultiblockAnchor(ScaledResolution resolution) {
		return HudRegistry.beginRender(MULTIBLOCK_ANCHOR, resolution);
	}

	public static void endRender() {
		HudRegistry.endRender();
	}

	/** Drawn at the element's default place, moved like the real one. */
	private static void setSample(HudElement element, Runnable draw) {
		element.setPreview((screenWidth, screenHeight) -> HudRegistry.render(element, draw));
	}

	private static void drawBossBarSample() {
		Minecraft mc = Minecraft.getMinecraft();
		ScaledResolution resolution = HudRegistry.getResolution();
		int x = resolution.getScaledWidth() / 2 - BOSS_BAR_WIDTH / 2;

		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		mc.renderEngine.bindTexture(BossBarHandler.defaultBossBar);
		RenderHelper.drawTexturedModalRect(x, BOSS_BAR_Y, 0, 0, 0, BOSS_BAR_WIDTH, BOSS_BAR_HEIGHT);
		RenderHelper.drawTexturedModalRect(x + 2, BOSS_BAR_Y + 4, 0, 0, BOSS_BAR_HEIGHT, 181 * 2 / 3, 7);

		String name = StatCollector.translateToLocal("entity.Botania.botania:doppleganger.name");
		mc.fontRenderer.drawStringWithShadow(name, resolution.getScaledWidth() / 2 - mc.fontRenderer.getStringWidth(name) / 2, BOSS_BAR_Y - 10, 0xA2018C);

		drawBossBarPlayerCount(mc, x + 160, BOSS_BAR_Y + 12);
	}

	/** Like the Guardian of Gaia's skull with its player count. */
	private static void drawBossBarPlayerCount(Minecraft mc, int x, int y) {
		net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderItem.getInstance().renderItemIntoGUI(mc.fontRenderer, mc.renderEngine, sampleSkull, x, y);
		net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();

		boolean unicode = mc.fontRenderer.getUnicodeFlag();
		mc.fontRenderer.setUnicodeFlag(true);
		try {
			mc.fontRenderer.drawStringWithShadow("1", x + 15, y + 4, 0xFFFFFF);
		} finally {
			mc.fontRenderer.setUnicodeFlag(unicode);
		}
	}

	private static void drawWandModeSample() {
		ScaledResolution resolution = HudRegistry.getResolution();
		HudBounds bounds = getWandModeBounds(resolution.getScaledWidth(), resolution.getScaledHeight());
		Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(getWandModeText(), bounds.x, bounds.y, 0x00CC00);
	}

	/** Higher while underwater, so it stays above the air bubbles. The dash line while flying is 2 above the feathers. */
	private static HudBounds getFlightBarBounds(int screenWidth, int screenHeight) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		boolean underwater = player != null && player.getAir() < 300;
		int height = underwater ? ConfigHandler.flightBarBreathHeight : ConfigHandler.flightBarHeight;
		return new HudBounds(screenWidth / 2 + 10, screenHeight - height - 2, FLIGHT_BAR_WIDTH, 11);
	}

	private static HudBounds getWandModeBounds(int screenWidth, int screenHeight) {
		int width = Minecraft.getMinecraft().fontRenderer.getStringWidth(getWandModeText());
		return new HudBounds(screenWidth / 2 - width / 2, screenHeight - 70, width, TEXT_HEIGHT);
	}

	/** The held wand's mode while it is shown, otherwise the sample's. */
	private static String getWandModeText() {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		ItemStack stack = player == null ? null : player.getCurrentEquippedItem();
		if(WAND_MODE.isCurrentlyShowing() && stack != null && stack.getItem() == ModItems.twigWand)
			return StatCollector.translateToLocal(ItemTwigWand.getModeString(stack));
		return StatCollector.translateToLocal("botaniamisc.wandMode.function");
	}

	/** Three lines right of the corporea index icon, in two dark boxes. */
	private static HudBounds getCorporeaHintBounds(int screenWidth, int screenHeight) {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		int textWidth = 0;
		for(int i = 0; i < 3; i++)
			textWidth = Math.max(textWidth, font.getStringWidth(StatCollector.translateToLocal("botaniamisc.nearIndex" + i)));
		int width = textWidth + 20;
		int x = screenWidth - width - 20;
		int y = screenHeight - 60;
		return new HudBounds(x - 6, y - 6, width + 12, 43);
	}

	/** The looked at block's mana info while it is shown, otherwise the sample Mana Pool's. */
	private static HudBounds getWandManaBounds(int screenWidth, int screenHeight) {
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		HudBounds bounds = WAND_MANA.isCurrentlyShowing() ? getWandManaArea(getLookedAtTile(), centerX, centerY).toBounds() : null;
		return bounds != null ? bounds : new Area().addManaHud(centerX, centerY, samplePoolName).toBounds();
	}

	private static Area getWandManaArea(TileEntity tile, int centerX, int centerY) {
		Area area = new Area();
		if(tile instanceof TilePool) {
			area.addManaHud(centerX, centerY, ((TilePool) tile).getHudName());
			area.add(centerX - 31, centerY + 30, 62, ITEM_SIZE);
		} else if(tile instanceof TileSpreader) {
			TileSpreader spreader = (TileSpreader) tile;
			area.addManaHud(centerX, centerY, spreader.getHudName());
			area.addItemLine(centerX, centerY + 30, spreader.getReceiverHudStack());
			area.addItemLine(centerX, centerY + 50, spreader.getStackInSlot(0));
		} else if(tile instanceof TileSpecialFlower) {
			SubTileEntity subTile = ((TileSpecialFlower) tile).getSubTile();
			if(subTile instanceof SubTileGenerating || subTile instanceof SubTileFunctional) {
				area.addManaHud(centerX, centerY, StatCollector.translateToLocal("tile.botania:flower." + subTile.getUnlocalizedName() + ".name"));
				area.add(centerX + 55, centerY + 12, ITEM_SIZE, ITEM_SIZE);
				area.add(centerX + 65, centerY + 20, Minecraft.getMinecraft().fontRenderer.getStringWidth("\u2714"), TEXT_HEIGHT + 1);
			}
			if(subTile instanceof SubTileHopperhock)
				area.addCenteredText(centerX, centerY + 30, ((SubTileHopperhock) subTile).getFilterName());
			else if(subTile instanceof SubTileRannuncarpus)
				area.addItemLine(centerX, centerY + 30, ((SubTileRannuncarpus) subTile).getFilterStack());
			else if(subTile instanceof SubTileSpectrolus)
				area.addItemLine(centerX, centerY + 30, ((SubTileSpectrolus) subTile).getNextWoolStack());
		}
		return area;
	}

	/** The looked at block's info while it is shown, otherwise the sample Hovering Hourglass's. */
	private static HudBounds getWandBlockBounds(int screenWidth, int screenHeight) {
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		HudBounds bounds = WAND_BLOCK.isCurrentlyShowing() ? getWandBlockArea(getLookedAtTile(), centerX, centerY).toBounds() : null;
		return bounds != null ? bounds : getWandBlockArea(sampleHourglass, centerX, centerY).toBounds();
	}

	private static Area getWandBlockArea(TileEntity tile, int centerX, int centerY) {
		Area area = new Area();
		if(tile instanceof TileHourglass) {
			TileHourglass hourglass = (TileHourglass) tile;
			int x = centerX + 10;
			int y = centerY - 10;
			if(hourglass.getStackInSlot(0) != null) {
				area.add(x, y, ITEM_SIZE, ITEM_SIZE);
				area.addText(x + 20, y, StringUtils.ticksToElapsedTime(hourglass.getTotalTime()));
				String status = hourglass.getHudStatus();
				if(!status.isEmpty())
					area.addText(x + 20, y + 12, status);
			}
		} else if(tile instanceof TileCraftCrate)
			area.add(centerX + 14, centerY - 32, 64, 64);
		else if(tile instanceof TileTurntable)
			area.addCenteredText(centerX, centerY - 15, ((TileTurntable) tile).getHudText());
		else if(tile instanceof TileBrewery || tile instanceof TileEnchanter)
			area.add(centerX + 18, centerY - 10, 20, 20);
		return area;
	}

	/** The looked at block's Lexicon info while it is shown, otherwise the sample Mana Pool entry's. */
	private static HudBounds getLexiconBounds(int screenWidth, int screenHeight) {
		LexiconInfo info = LEXICON.isCurrentlyShowing() ? getLookedAtLexiconInfo() : null;
		if(info == null)
			info = getSampleLexiconInfo();

		int x = screenWidth / 2 - 17;
		int y = screenHeight / 2 + 2;
		Area area = new Area();
		area.add(x, y, ITEM_SIZE, ITEM_SIZE);
		area.addText(info.font, x + 10, y + 8, info.text);
		if(!info.secondLine.isEmpty())
			area.addText(info.font, x + 10, y + 18, info.secondLine);
		if(info.shiftHint)
			area.add(x + 2, y + 18, info.font.getStringWidth(HUDHandler.LEXICON_SHIFT_HINT) / 2, TEXT_HEIGHT / 2);
		return area.toBounds();
	}

	private static LexiconInfo getLookedAtLexiconInfo() {
		Minecraft mc = Minecraft.getMinecraft();
		MovingObjectPosition pos = mc.objectMouseOver;
		ItemStack stack = mc.thePlayer == null ? null : mc.thePlayer.getCurrentEquippedItem();
		if(pos == null || mc.theWorld == null || stack == null || !(stack.getItem() instanceof ILexicon))
			return null;
		return HUDHandler.getLexiconInfo(stack, mc.theWorld.getBlock(pos.blockX, pos.blockY, pos.blockZ), pos);
	}

	private static LexiconInfo getSampleLexiconInfo() {
		return new LexiconInfo(Minecraft.getMinecraft().fontRenderer, StatCollector.translateToLocal(LexiconData.pool.getUnlocalizedName()),
			EnumChatFormatting.ITALIC + StatCollector.translateToLocal(LexiconData.pool.getTagline()));
	}

	/** The looked at altar's items and recipe while it is shown, otherwise the sample altar's. */
	private static HudBounds getAltarRecipeBounds(int screenWidth, int screenHeight) {
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		HudBounds bounds = ALTAR_RECIPE.isCurrentlyShowing() ? getAltarArea(getLookedAtTile(), centerX, centerY).toBounds() : null;
		return bounds != null ? bounds : getAltarArea(sampleAltar, centerX, centerY).toBounds();
	}

	/** Items in a circle, then the recipe arrow and output right of it, or the refill hint while empty. */
	private static Area getAltarArea(TileEntity tile, int centerX, int centerY) {
		Area area = new Area();
		if(tile instanceof TileAltar) {
			TileAltar altar = (TileAltar) tile;
			int amount = altar.getHudItemCount();
			if(amount > 0) {
				area.addItemRing(centerX, centerY, amount);
				if(altar.hasHudRecipe()) {
					area.add(centerX + 33, centerY - 8, 22, 15);
					area.add(centerX + 56, centerY - 8, ITEM_SIZE, ITEM_SIZE);
					area.add(centerX + 40, centerY + 6, ITEM_SIZE, ITEM_SIZE);
					area.addText(centerX + 38, centerY + 10, "+");
				}
			} else if(altar.showsRefillHint())
				area.addRefillHint(centerX, centerY);
		} else if(tile instanceof TileRuneAltar) {
			TileRuneAltar altar = (TileRuneAltar) tile;
			int amount = altar.getHudItemCount();
			if(amount > 0) {
				area.addItemRing(centerX, centerY, amount);
				if(altar.hasHudRecipe()) {
					area.add(centerX + 33, centerY - 8, 22, 15);
					// The progress circle around the output reaches 2 past it
					area.add(centerX + 54, centerY - 10, 20, 20);
					if((float) altar.getCurrentMana() / (float) altar.manaToGet == 1F) {
						area.add(centerX + 40, centerY + 8, 24, ITEM_SIZE);
						area.addText(centerX + 38, centerY + 12, "+");
					}
				}
			} else if(altar.showsRefillHint())
				area.addRefillHint(centerX, centerY);
		}
		return area;
	}

	/** The looked at cube's item while it is shown, otherwise the sample's. Two dark boxes as wide as the longer line. */
	private static HudBounds getCrystalCubeBounds(int screenWidth, int screenHeight) {
		ItemStack target = sampleManasteel;
		int count = SAMPLE_CUBE_COUNT;
		TileEntity tile = CRYSTAL_CUBE.isCurrentlyShowing() ? getLookedAtTile() : null;
		if(tile instanceof TileCorporeaCrystalCube && ((TileCorporeaCrystalCube) tile).getRequestTarget() != null) {
			target = ((TileCorporeaCrystalCube) tile).getRequestTarget();
			count = ((TileCorporeaCrystalCube) tile).getItemCount();
		}

		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		int textWidth = Math.max(font.getStringWidth(target.getDisplayName()), font.getStringWidth(count + "x"));
		return new HudBounds(screenWidth / 2 + 6, screenHeight / 2 - 14, textWidth + 28, 26);
	}

	/** The crafting table segment's box, or the recipe grid with up to two lines above it, reaching 122 above the crosshair. */
	private static HudBounds getCraftingHaloBounds(int screenWidth, int screenHeight) {
		ItemCraftingHalo.HudInfo info = CRAFTING_HALO.isCurrentlyShowing() && haloInfo != null ? haloInfo : sampleHaloInfo;
		int centerX = screenWidth / 2;
		int centerY = screenHeight / 2;
		Area area = new Area();
		if(info.recipe == null) {
			int width = Minecraft.getMinecraft().fontRenderer.getStringWidth(info.label);
			area.add(centerX - width / 2 - 6, centerY - 71, width + 12, 43);
		} else {
			if(info.recipe[9] != null)
				area.add(centerX - 51, centerY - 96, 102, 66);
			int labelY = centerY - 110;
			if(info.cantCraft) {
				area.addCenteredText(centerX, labelY, ItemCraftingHalo.getCantCraftWarning());
				labelY -= 12;
			}
			area.addCenteredText(centerX, labelY, info.label);
		}
		return area.toBounds();
	}

	/** The radius number with the circle around it, right of the crosshair. */
	private static HudBounds getSextantBounds(int screenWidth, int screenHeight) {
		double radius = SEXTANT.isCurrentlyShowing() ? sextantRadius : SAMPLE_SEXTANT_RADIUS;
		int centerX = screenWidth / 2 + 30;
		int centerY = screenHeight / 2;
		Area area = new Area().addCenteredText(centerX, centerY - 4, "" + (int) radius);
		if(radius > 0) {
			// Drawn 4 further out, with a 3 pixel wide line. Botania does not limit the radius, so keep it on screen
			int outer = (int) Math.min(Math.ceil(radius + 4) + 2, screenWidth + screenHeight);
			int left = Math.max(0, centerX - outer);
			int top = Math.max(0, centerY - outer);
			area.add(left, top, Math.min(screenWidth, centerX + outer) - left, Math.min(screenHeight, centerY + outer) - top);
		}
		return area.toBounds();
	}

	private static HudBounds getMonocleBounds(int screenWidth, int screenHeight) {
		ItemMonocle.HudInfo info = null;
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if(MONOCLE.isCurrentlyShowing() && player != null)
			info = ItemMonocle.getHudInfo(player);
		if(info == null)
			info = sampleMonocleInfo;

		int x = screenWidth / 2 + 15;
		int y = screenHeight / 2 - 8;
		return new Area().add(x, y, ITEM_SIZE, ITEM_SIZE).addText(x + 20, y + 4, info.text).toBounds();
	}

	/** The item with the count right of it, where it rests before sliding away while fading out. */
	private static HudBounds getItemsRemainingBounds(int screenWidth, int screenHeight) {
		boolean showing = ITEMS_REMAINING.isCurrentlyShowing() && ItemsRemainingRenderHandler.isShowing();
		String text = showing ? ItemsRemainingRenderHandler.getText() : sampleItemsText;
		int x = screenWidth / 2 + 10;
		int y = screenHeight / 2;
		return new Area().add(x, y, ITEM_SIZE, ITEM_SIZE).addText(x + 20, y + 6, text).toBounds();
	}

	private static TileEntity getLookedAtTile() {
		Minecraft mc = Minecraft.getMinecraft();
		MovingObjectPosition pos = mc.objectMouseOver;
		if(pos == null || mc.theWorld == null)
			return null;
		return mc.theWorld.getTileEntity(pos.blockX, pos.blockY, pos.blockZ);
	}

	/** Grows to fit everything added, laid out like Botania's own drawing. */
	private static final class Area {
		private final FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		private int left = Integer.MAX_VALUE;
		private int top = Integer.MAX_VALUE;
		private int right = Integer.MIN_VALUE;
		private int bottom = Integer.MIN_VALUE;

		Area add(int x, int y, int width, int height) {
			left = Math.min(left, x);
			top = Math.min(top, y);
			right = Math.max(right, x + width);
			bottom = Math.max(bottom, y + height);
			return this;
		}

		Area addText(FontRenderer textFont, int x, int y, String text) {
			return add(x, y, textFont.getStringWidth(text), TEXT_HEIGHT);
		}

		Area addText(int x, int y, String text) {
			return addText(font, x, y, text);
		}

		Area addCenteredText(int centerX, int y, String text) {
			int width = font.getStringWidth(text);
			return add(centerX - width / 2, y, width, TEXT_HEIGHT);
		}

		/** Name above a mana bar, see {@link HUDHandler#drawSimpleManaHUD}. */
		Area addManaHud(int centerX, int centerY, String name) {
			addCenteredText(centerX, centerY + 10, name);
			return add(centerX - 51, centerY + 20, 102, 5);
		}

		/** An item with its name right of it, centered together. */
		Area addItemLine(int centerX, int y, ItemStack stack) {
			if(stack == null || stack.getItem() == null)
				return this;
			String name = stack.getDisplayName();
			int x = centerX - 16 - font.getStringWidth(name) / 2;
			add(x, y, ITEM_SIZE, ITEM_SIZE);
			return addText(x + 20, y + 5, name);
		}

		/** Items spread evenly on a circle around the crosshair, starting at the top. */
		Area addItemRing(int centerX, int centerY, int amount) {
			float angle = -90;
			float anglePer = 360F / amount;
			for(int i = 0; i < amount; i++) {
				double x = centerX + Math.cos(angle * Math.PI / 180D) * 24 - 8;
				double y = centerY + Math.sin(angle * Math.PI / 180D) * 24 - 8;
				int itemLeft = (int) Math.floor(x);
				int itemTop = (int) Math.floor(y);
				add(itemLeft, itemTop, (int) Math.ceil(x + ITEM_SIZE) - itemLeft, (int) Math.ceil(y + ITEM_SIZE) - itemTop);
				angle += anglePer;
			}
			return this;
		}

		Area addRefillHint(int centerX, int centerY) {
			addCenteredText(centerX, centerY + 10, StatCollector.translateToLocal("botaniamisc.altarRefill0"));
			return addCenteredText(centerX, centerY + 20, StatCollector.translateToLocal("botaniamisc.altarRefill1"));
		}

		/** Null if nothing was added. */
		HudBounds toBounds() {
			return left > right ? null : new HudBounds(left, top, right - left, bottom - top);
		}
	}
}
