package com.alikeork.odm.client;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import org.lwjgl.glfw.GLFW;

import com.alikeork.odm.OdmLang;
import com.alikeork.odm.infrastructure.OdmConfig;
import com.alikeork.odm.infrastructure.network.OdmConfigUpdatePayload;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * In-game debug menu with every server config option, grouped into tabs. Changes are sent to the
 * server immediately, saved to {@code odm-server.toml} and broadcast back to keep the UI in sync.
 */
public final class OdmDebugScreen extends Screen {
	private static final int TAB_Y = 22;
	private static final int TAB_HEIGHT = 20;
	private static final int TAB_GAP = 4;
	private static final int ROWS_TOP = 50;
	private static final int ROW_HEIGHT = 24;
	private static final int FOOTER_HEIGHT = 26;
	private static final int NUMERIC_CONTROLS_WIDTH = 122;
	private static final int BOOLEAN_CONTROLS_WIDTH = 64;

	private enum Tab {
		HOOKS(OdmLang.DEBUG_TAB_HOOKS, path -> path.startsWith("hooks.")),
		MOVEMENT(OdmLang.DEBUG_TAB_MOVEMENT, path -> path.startsWith("movement.")),
		GAS(OdmLang.DEBUG_TAB_GAS, path -> path.startsWith("gas.")),
		BLADES(OdmLang.DEBUG_TAB_BLADES, path -> path.startsWith("blades.")),
		GENERAL(OdmLang.DEBUG_TAB_GENERAL, path -> !path.contains("."));

		private final String translationKey;
		private final Predicate<String> filter;

		Tab(String translationKey, Predicate<String> filter) {
			this.translationKey = translationKey;
			this.filter = filter;
		}

		Component title() {
			return Component.translatable(translationKey);
		}
	}

	private record Row(int optionIndex, OdmConfig.Option option, int y, EditBox editBox, Button toggle) {
	}

	public OdmDebugScreen() {
		super(Component.translatable(OdmLang.DEBUG_TITLE));
	}

	private Tab activeTab = Tab.HOOKS;
	private int scroll;
	private int tabStartX;
	private int tabButtonWidth;
	private final List<Row> rows = new ArrayList<>();
	private final Map<EditBox, Row> editBoxes = new IdentityHashMap<>();

	@Override
	protected void init() {
		rebuild();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void rebuild() {
		clearWidgets();
		rows.clear();
		editBoxes.clear();

		Tab[] tabs = Tab.values();
		tabButtonWidth = Math.max(40, Math.min(110, (width - 20 - TAB_GAP * (tabs.length - 1)) / tabs.length));
		int totalTabWidth = tabButtonWidth * tabs.length + TAB_GAP * (tabs.length - 1);
		tabStartX = Math.max(10, (width - totalTabWidth) / 2);
		for (int i = 0; i < tabs.length; i++) {
			Tab tab = tabs[i];
			int x = tabStartX + i * (tabButtonWidth + TAB_GAP);
			Component label = tab.title().copy();
			if (tab == activeTab)
				label = label.copy().withStyle(ChatFormatting.YELLOW);
			addRenderableWidget(Button.builder(label, button -> selectTab(tab))
				.bounds(x, TAB_Y, tabButtonWidth, TAB_HEIGHT)
				.build());
		}

		List<OdmConfig.Option> options = new ArrayList<>();
		List<Integer> optionIndices = new ArrayList<>();
		for (int i = 0; i < OdmConfig.OPTIONS.size(); i++) {
			OdmConfig.Option option = OdmConfig.OPTIONS.get(i);
			if (activeTab.filter.test(option.path())) {
				options.add(option);
				optionIndices.add(i);
			}
		}

		int visibleRows = maxVisibleRows();
		scroll = Mth.clamp(scroll, 0, Math.max(0, options.size() - visibleRows));
		int controlsRight = panelLeft() + panelWidth();
		int lastRow = Math.min(options.size(), scroll + visibleRows);
		for (int row = scroll; row < lastRow; row++) {
			int optionIndex = optionIndices.get(row);
			OdmConfig.Option option = options.get(row);
			int y = ROWS_TOP + (row - scroll) * ROW_HEIGHT;
			if (option.kind() == OdmConfig.Kind.BOOLEAN) {
				Button toggle = Button.builder(toggleLabel(OdmClientConfigState.value(optionIndex) >= 0.5),
					button -> sendUpdate(optionIndex,
						OdmClientConfigState.value(optionIndex) >= 0.5 ? 0.0 : 1.0))
					.bounds(controlsRight - BOOLEAN_CONTROLS_WIDTH, y, BOOLEAN_CONTROLS_WIDTH, 20)
					.build();
				addRenderableWidget(toggle);
				rows.add(new Row(optionIndex, option, y, null, toggle));
			} else {
				Button minus = Button.builder(Component.literal("-"),
					button -> adjust(optionIndex, -option.step()))
					.bounds(controlsRight - NUMERIC_CONTROLS_WIDTH, y, 20, 20)
					.build();
				EditBox box = new EditBox(font, controlsRight - NUMERIC_CONTROLS_WIDTH + 24, y + 2, 74, 16,
					Component.empty());
				box.setMaxLength(12);
				box.setFilter(text -> isValidInput(option, text));
				box.setValue(formatValue(option, OdmClientConfigState.value(optionIndex)));
				Button plus = Button.builder(Component.literal("+"),
					button -> adjust(optionIndex, option.step()))
					.bounds(controlsRight - 20, y, 20, 20)
					.build();
				Row rowWidgets = new Row(optionIndex, option, y, box, null);
				editBoxes.put(box, rowWidgets);
				rows.add(rowWidgets);
				addRenderableWidget(minus);
				addRenderableWidget(box);
				addRenderableWidget(plus);
			}
		}
	}

	private void selectTab(Tab tab) {
		if (tab == activeTab)
			return;
		activeTab = tab;
		scroll = 0;
		rebuild();
	}

	private void adjust(int optionIndex, double delta) {
		double current = OdmClientConfigState.value(optionIndex);
		double next = OdmConfig.OPTIONS.get(optionIndex).normalizeNumber(current + delta);
		sendUpdate(optionIndex, next);
	}

	private void sendUpdate(int optionIndex, double requested) {
		OdmConfig.Option option = OdmConfig.OPTIONS.get(optionIndex);
		double normalized = option.normalizeNumber(requested);
		double current = OdmClientConfigState.value(optionIndex);
		OdmClientConfigState.setLocal(optionIndex, normalized);
		refreshRow(optionIndex);
		if (Math.abs(normalized - current) > 1.0E-9)
			PacketDistributor.sendToServer(new OdmConfigUpdatePayload(optionIndex, normalized));
	}

	public void onConfigSnapshot() {
		refreshValues();
	}

	private void refreshRow(int optionIndex) {
		for (Row row : rows) {
			if (row.optionIndex() != optionIndex)
				continue;
			double value = OdmClientConfigState.value(optionIndex);
			if (row.toggle() != null)
				row.toggle().setMessage(toggleLabel(value >= 0.5));
			else if (row.editBox() != null)
				row.editBox().setValue(formatValue(row.option(), value));
		}
	}

	private void refreshValues() {
		for (Row row : rows) {
			double value = OdmClientConfigState.value(row.optionIndex());
			if (row.toggle() != null) {
				row.toggle().setMessage(toggleLabel(value >= 0.5));
			} else if (row.editBox() != null && !row.editBox().isFocused()) {
				row.editBox().setValue(formatValue(row.option(), value));
			}
		}
	}

	private void commitEdit(EditBox box) {
		Row row = editBoxes.get(box);
		if (row == null)
			return;
		String text = box.getValue().trim().replace(',', '.');
		double parsed = Double.NaN;
		try {
			parsed = Double.parseDouble(text);
		} catch (NumberFormatException ignored) {
		}
		if (Double.isFinite(parsed))
			sendUpdate(row.optionIndex(), parsed);
		box.setValue(formatValue(row.option(), OdmClientConfigState.value(row.optionIndex())));
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER)
			&& getFocused() instanceof EditBox box) {
			commitEdit(box);
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int visibleRows = maxVisibleRows();
		int count = optionCount(activeTab);
		if (count > visibleRows && scrollY != 0.0) {
			int next = Mth.clamp(scroll + (scrollY > 0 ? -1 : 1), 0, count - visibleRows);
			if (next != scroll) {
				scroll = next;
				rebuild();
			}
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, Component.translatable(OdmLang.DEBUG_TITLE), width / 2, 8, 0xFFFFFF);
		int activeX = tabStartX + activeTab.ordinal() * (tabButtonWidth + TAB_GAP);
		graphics.fill(activeX, TAB_Y + TAB_HEIGHT, activeX + tabButtonWidth - 1, TAB_Y + TAB_HEIGHT + 2, 0xFFFFC83C);

		int panelWidth = panelWidth();
		int labelX = panelLeft() + 4;
		for (Row row : rows) {
			int controlsWidth = row.option().kind() == OdmConfig.Kind.BOOLEAN ? BOOLEAN_CONTROLS_WIDTH
				: NUMERIC_CONTROLS_WIDTH;
			String label = font.plainSubstrByWidth(optionLabel(row.option()), panelWidth - controlsWidth - 12);
			graphics.drawString(font, label, labelX, row.y() + 6, 0xE6E6E6, false);
		}

		int count = optionCount(activeTab);
		int visibleRows = maxVisibleRows();
		String hint = font.plainSubstrByWidth(Component.translatable(OdmLang.DEBUG_HINT).getString(), width - 16);
		graphics.drawCenteredString(font, hint, width / 2, height - 14, 0xA8A8A8);
		if (count > visibleRows) {
			String page = (scroll + 1) + "-" + Math.min(count, scroll + visibleRows) + " / " + count;
			graphics.drawString(font, page, panelLeft() + panelWidth - font.width(page), height - 25, 0x909090,
				false);
		}
	}

	private int optionCount(Tab tab) {
		int count = 0;
		for (OdmConfig.Option option : OdmConfig.OPTIONS) {
			if (tab.filter.test(option.path()))
				count++;
		}
		return count;
	}

	private int maxVisibleRows() {
		return Math.max(1, (height - ROWS_TOP - FOOTER_HEIGHT) / ROW_HEIGHT);
	}

	private int panelWidth() {
		return Math.max(140, Math.min(width - 16, 480));
	}

	private int panelLeft() {
		return (width - panelWidth()) / 2;
	}

	private static Component toggleLabel(boolean on) {
		return Component.translatable(on ? OdmLang.DEBUG_ON : OdmLang.DEBUG_OFF);
	}

	private static boolean isValidInput(OdmConfig.Option option, String text) {
		if (text.isEmpty() || text.equals("-"))
			return true;
		if (option.kind() == OdmConfig.Kind.INT)
			return text.matches("-?\\d{0,9}");
		return text.matches("-?\\d{0,9}([.,]\\d{0,6})?");
	}

	private static String optionLabel(OdmConfig.Option option) {
		String name = Component.translatable(OdmLang.configOptionKey(option.path())).getString();
		if (option.kind() == OdmConfig.Kind.BOOLEAN)
			return name;
		if (option.kind() == OdmConfig.Kind.INT)
			return name + " (" + (int) option.min() + ".." + (int) option.max() + ")";
		return name + " (" + formatDecimal(option.min()) + ".." + formatDecimal(option.max()) + ")";
	}

	private static String formatValue(OdmConfig.Option option, double value) {
		if (option.kind() == OdmConfig.Kind.INT)
			return Integer.toString((int) Math.round(value));
		return formatDecimal(value);
	}

	private static String formatDecimal(double value) {
		String text = BigDecimal.valueOf(value)
			.setScale(6, RoundingMode.HALF_UP)
			.stripTrailingZeros()
			.toPlainString();
		return text.equals("-0") ? "0" : text;
	}
}
