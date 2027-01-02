package vazkii.botania.client.core.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import vazkii.botania.client.core.helper.RenderHelper;
import vazkii.botania.common.core.handler.ConfigHandler;
import vazkii.botania.common.entity.EntityDoppleganger;
import vazkii.botania.common.item.ModItems;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The only class using Dashboard, so only call it while Dashboard is loaded. */
@SideOnly(Side.CLIENT)
public final class DashboardHud {

	private static final int FLIGHT_BAR_WIDTH = 81;
	private static final int BOSS_BAR_WIDTH = 185;
	private static final int BOSS_BAR_HEIGHT = 15;
	private static final int BOSS_BAR_Y = 20;

	private static final HudElement MANA_BAR = new HudElement("botania:mana_bar", (screenWidth, screenHeight) ->
		new HudBounds(screenWidth / 2 - HUDHandler.MANA_INV_BAR_WIDTH / 2, screenHeight - ConfigHandler.manaBarHeight, HUDHandler.MANA_INV_BAR_WIDTH, 5));

	private static final HudElement FLIGHT_BAR = new HudElement("botania:flight_bar", DashboardHud::getFlightBarBounds);

	private static final HudElement BOSS_BAR = new HudElement("botania:boss_bar", (screenWidth, screenHeight) ->
		new HudBounds(screenWidth / 2 - BOSS_BAR_WIDTH / 2, BOSS_BAR_Y - 10, BOSS_BAR_WIDTH, 38));

	private static ItemStack sampleTiara;

	private DashboardHud() {}

	public static void register() {
		sampleTiara = new ItemStack(ModItems.flightTiara);

		setSample(MANA_BAR, () -> HUDHandler.renderManaInvBar(HudRegistry.getResolution(), HUDHandler.MANA_INV_BAR_WIDTH));
		MANA_BAR.setPreviewOnTop()
			.setAttachedByDefault("minecraft:experience")
			.setLockedByDefault();
		setSample(FLIGHT_BAR, () -> HUDHandler.drawFlightBar(HudRegistry.getResolution(), Minecraft.getMinecraft().thePlayer, sampleTiara));
		setSample(BOSS_BAR, DashboardHud::drawBossBarSample);

		HudRegistry.register(MANA_BAR);
		HudRegistry.register(FLIGHT_BAR);
		HudRegistry.register(BOSS_BAR);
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

		EntityDoppleganger.renderPlayerCount(x, BOSS_BAR_Y, 1);
	}

	/** Higher while underwater, so it stays above the air bubbles. The dash line while flying is 2 above the feathers. */
	private static HudBounds getFlightBarBounds(int screenWidth, int screenHeight) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		boolean underwater = player != null && player.getAir() < 300;
		int height = underwater ? ConfigHandler.flightBarBreathHeight : ConfigHandler.flightBarHeight;
		return new HudBounds(screenWidth / 2 + 10, screenHeight - height - 2, FLIGHT_BAR_WIDTH, 11);
	}
}
