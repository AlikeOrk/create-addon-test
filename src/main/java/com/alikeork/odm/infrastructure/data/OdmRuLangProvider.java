package com.alikeork.odm.infrastructure.data;

import com.alikeork.odm.OdmLang;
import com.alikeork.odm.OdmMod;
import com.alikeork.odm.accessory.OdmSlots;
import com.alikeork.odm.registry.OdmItems;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public final class OdmRuLangProvider extends LanguageProvider {
	public OdmRuLangProvider(PackOutput output) {
		super(output, OdmMod.ID, "ru_ru");
	}

	@Override
	protected void addTranslations() {
		add("itemGroup.odm.odm_gear", "ODM Gear (УПМ)");

		addItem(OdmItems.CHEST_HARNESS, "Грудной ремень");
		addItem(OdmItems.WAIST_BELT, "Поясной ремень");
		addItem(OdmItems.LEG_STRAPS, "Ножные ремни");
		addItem(OdmItems.GEAR, "УПМ с коробами для лезвий");
		addItem(OdmItems.LEFT_HANDLE, "Левая рукоятка");
		addItem(OdmItems.RIGHT_HANDLE, "Правая рукоятка");
		addItem(OdmItems.GAS_CANISTER, "Баллон с газом");
		addItem(OdmItems.HAND_PUMP, "Ручной насос");
		addItem(OdmItems.BLADE, "Лезвие");

		add(OdmLang.curioSlotKey(OdmSlots.BELT_CHEST), "Грудной ремень");
		add(OdmLang.curioSlotKey(OdmSlots.BELT_WAIST), "Поясной ремень");
		add(OdmLang.curioSlotKey(OdmSlots.BELT_LEGS), "Ножные ремни");
		add(OdmLang.curioSlotKey(OdmSlots.GEAR), "УПМ");
		add(OdmLang.curioSlotKey(OdmSlots.GAS), "Баллон с газом");

		add(OdmLang.TOOLTIP_GAS, "Газ: %s / %s");
		add(OdmLang.TOOLTIP_HAND_PUMP, "Удерживайте ПКМ, чтобы заправить баллон (+%s газа)");
		add(OdmLang.TOOLTIP_BLADE, "Тяжёлое лезвие УПМ: %s урона, %s использований");
		add(OdmLang.SUBTITLE_LAUNCH, "Выстрел крюком УПМ");
		add(OdmLang.SUBTITLE_BOOST, "Газовый импульс УПМ");
		add(OdmLang.SUBTITLE_DRAW, "Клинки УПМ извлечены");
		add(OdmLang.SUBTITLE_PUMP, "Ручной насос");
		add(OdmLang.SUBTITLE_REEL, "Сматывание троса УПМ");
		add(OdmLang.KEY_CATEGORY, "УПМ");
		add(OdmLang.KEY_BOOST_FORWARD, "Импульс вперёд (удержание)");
		add(OdmLang.KEY_BOOST_LEFT, "Импульс влево (удержание)");
		add(OdmLang.KEY_BOOST_RIGHT, "Импульс вправо (удержание)");
		add(OdmLang.KEY_REEL, "Подмотка (удержание)");
		add(OdmLang.KEY_BLADES, "Клинки (удержание)");
		add(OdmLang.KEY_PAYOUT, "Размотка троса (удержание)");
		add(OdmLang.KEY_RELEASE_ALL, "Отпустить все крюки");
	}
}
