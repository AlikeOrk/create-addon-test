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
		add(OdmLang.KEY_DEBUG_MENU, "Меню отладки");
		add(OdmLang.DEBUG_TITLE, "Меню отладки УПМ");
		add(OdmLang.DEBUG_HINT, "Применяется сразу · Enter — ввести значение · Колесо — прокрутка");
		add(OdmLang.DEBUG_TAB_HOOKS, "Крюки");
		add(OdmLang.DEBUG_TAB_MOVEMENT, "Движение");
		add(OdmLang.DEBUG_TAB_GAS, "Газ");
		add(OdmLang.DEBUG_TAB_BLADES, "Клинки");
		add(OdmLang.DEBUG_TAB_GENERAL, "Общее");
		add(OdmLang.DEBUG_ON, "Вкл");
		add(OdmLang.DEBUG_OFF, "Выкл");
		add(OdmLang.configOptionKey("hooks.hookRange"), "Дальность крюка");
		add(OdmLang.configOptionKey("hooks.hookBreakDistance"), "Дистанция обрыва крюка");
		add(OdmLang.configOptionKey("hooks.hookShotCost"), "Газ за выстрел крюком");
		add(OdmLang.configOptionKey("movement.forwardAcceleration"), "Ускорение вперёд");
		add(OdmLang.configOptionKey("movement.sideAcceleration"), "Ускорение вбок");
		add(OdmLang.configOptionKey("movement.reelRetractSpeed"), "Скорость подмотки");
		add(OdmLang.configOptionKey("movement.ropeStiffness"), "Жёсткость троса");
		add(OdmLang.configOptionKey("movement.ropeMaxPull"), "Макс. тяга троса");
		add(OdmLang.configOptionKey("movement.maxSpeed"), "Макс. скорость");
		add(OdmLang.configOptionKey("movement.minRopeLength"), "Мин. длина троса");
		add(OdmLang.configOptionKey("movement.payoutSpeed"), "Скорость размотки");
		add(OdmLang.configOptionKey("gas.capacity"), "Ёмкость баллона");
		add(OdmLang.configOptionKey("gas.pumpPerUse"), "Газ за заправку");
		add(OdmLang.configOptionKey("gas.forwardGasPerTick"), "Газ: импульс вперёд");
		add(OdmLang.configOptionKey("gas.sideGasPerTick"), "Газ: импульс вбок");
		add(OdmLang.configOptionKey("gas.reelGasPerTick"), "Газ: подмотка");
		add(OdmLang.configOptionKey("blades.bladeDamage"), "Урон лезвия");
		add(OdmLang.configOptionKey("blades.bladeReach"), "Дальность лезвия");
		add(OdmLang.configOptionKey("blades.minAttackSpeed"), "Мин. скорость атаки");
		add(OdmLang.configOptionKey("blades.blockBreakSpeed"), "Мин. скорость разрушения");
		add(OdmLang.configOptionKey("blades.breakMaxHardness"), "Макс. твёрдость блока");
		add(OdmLang.configOptionKey("blades.hitMargin"), "Запас хитбокса");
		add(OdmLang.configOptionKey("blades.searchMargin"), "Радиус поиска цели");
		add(OdmLang.configOptionKey("blades.bladeCooldownTicks"), "Кулдаун удара (тики)");
		add(OdmLang.configOptionKey("blades.pvpEnabled"), "Урон по игрокам (PvP)");
		add(OdmLang.configOptionKey("fallGraceTicks"), "Защита от падения (тики)");
		add(OdmLang.configOptionKey("creativeConsumesResources"), "Траты в креативе");
	}
}
