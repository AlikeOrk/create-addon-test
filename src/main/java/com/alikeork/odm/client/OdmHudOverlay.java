package com.alikeork.odm.client;

import com.alikeork.odm.registry.OdmItems;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.world.item.ItemStack;

/**
 * Compact graphical HUD: gas bar with canister icon, blade count, left/right hook lamps and set indicator.
 */
public final class OdmHudOverlay {
	public static final LayeredDraw.Layer LAYER = OdmHudOverlay::render;

	private static final int PANEL_BG = 0xA010141B;
	private static final int PANEL_EDGE = 0xB0384551;
	private static final int TEXT_OK = 0xFFE6F4F4;
	private static final int TEXT_DIM = 0xFF8A959D;

	private static ItemStack gasIcon;
	private static ItemStack bladeIcon;
	private static ItemStack gearIcon;

	private OdmHudOverlay() {
	}

	private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.options.hideGui || minecraft.player == null || !OdmClientState.hasData())
			return;
		if (!OdmClientState.anyEquipment() && !OdmClientState.leftHooked() && !OdmClientState.rightHooked())
			return;
		if (gasIcon == null) {
			gasIcon = new ItemStack(OdmItems.GAS_CANISTER.get());
			bladeIcon = new ItemStack(OdmItems.BLADE.get());
			gearIcon = new ItemStack(OdmItems.GEAR.get());
		}

		int width = 122;
		int height = 38;
		int x = graphics.guiWidth() - width - 6;
		int y = graphics.guiHeight() - height - 6;
		graphics.fill(x, y, x + width, y + height, PANEL_BG);
		graphics.fill(x, y, x + width, y + 1, PANEL_EDGE);
		graphics.fill(x, y + height - 1, x + width, y + height, PANEL_EDGE);

		graphics.renderItem(gasIcon, x + 2, y + 2);
		int barX = x + 22;
		int barY = y + 7;
		int barWidth = 64;
		int barHeight = 7;
		graphics.fill(barX - 1, barY - 1, barX + barWidth + 1, barY + barHeight + 1, 0xFF26303B);
		int capacity = Math.max(1, OdmClientState.capacity());
		int gas = OdmClientState.gas();
		int filled = Math.max(0, Math.min(barWidth, Math.round(barWidth * (float) gas / capacity)));
		int gasColor = gas <= 0 ? 0xFFB84A3E : (gas * 4 < capacity ? 0xFFD9A441 : 0xFF49C7C1);
		if (filled > 0)
			graphics.fill(barX, barY, barX + filled, barY + barHeight, gasColor);
		graphics.drawString(minecraft.font, Integer.toString(gas), barX + barWidth + 3, barY, TEXT_OK, false);

		graphics.renderItem(bladeIcon, x + 2, y + 19);
		int blades = OdmClientState.blades();
		graphics.drawString(minecraft.font, "x" + blades, x + 21, y + 24, blades > 0 ? TEXT_OK : TEXT_DIM, false);
		drawHookLamp(graphics, minecraft.font, x + 54, y + 21, "L", OdmClientState.leftHooked());
		drawHookLamp(graphics, minecraft.font, x + 72, y + 21, "R", OdmClientState.rightHooked());
		graphics.renderItem(gearIcon, x + 101, y + 19);
		if (!OdmClientState.fullSet())
			graphics.fill(x + 101, y + 19, x + 117, y + 35, 0xA010141B);
	}

	private static void drawHookLamp(GuiGraphics graphics, Font font, int x, int y, String label, boolean active) {
		graphics.fill(x, y, x + 14, y + 14, active ? 0xFF49C7C1 : 0xFF39424D);
		graphics.fill(x + 1, y + 1, x + 13, y + 13, active ? 0xFF1C5A5A : 0xFF161C24);
		graphics.drawString(font, label, x + (14 - font.width(label)) / 2, y + 3, active ? 0xFFC7FFF7 : TEXT_DIM,
			false);
	}
}
