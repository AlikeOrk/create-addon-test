package com.alikeork.odm.client;

import org.lwjgl.glfw.GLFW;

import com.alikeork.odm.OdmLang;
import com.alikeork.odm.OdmMod;
import com.alikeork.odm.accessory.OdmEquipment;
import com.alikeork.odm.item.HandPumpItem;
import com.alikeork.odm.movement.MovementRules;
import com.alikeork.odm.movement.OdmClientBridge;
import com.alikeork.odm.movement.network.HookActionPayload;
import com.alikeork.odm.movement.network.InputStatePayload;
import com.alikeork.odm.registry.OdmItems;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Client-only keybinds, mouse click interception, input polling, HUD layer, rope rendering and pose hooks.
 * Loaded only when the game runs on the physical client.
 */
public final class OdmClientSetup {
	private static final KeyMapping KEY_BOOST_FORWARD = new KeyMapping(OdmLang.KEY_BOOST_FORWARD,
		InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_SHIFT, OdmLang.KEY_CATEGORY);
	private static final KeyMapping KEY_BOOST_LEFT = new KeyMapping(OdmLang.KEY_BOOST_LEFT,
		InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, OdmLang.KEY_CATEGORY);
	private static final KeyMapping KEY_BOOST_RIGHT = new KeyMapping(OdmLang.KEY_BOOST_RIGHT,
		InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, OdmLang.KEY_CATEGORY);
	private static final KeyMapping KEY_REEL = new KeyMapping(OdmLang.KEY_REEL,
		InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_SPACE, OdmLang.KEY_CATEGORY);
	private static final KeyMapping KEY_BLADES = new KeyMapping(OdmLang.KEY_BLADES,
		InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, OdmLang.KEY_CATEGORY);
	private static final KeyMapping KEY_PAYOUT = new KeyMapping(OdmLang.KEY_PAYOUT,
		InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_GRAVE_ACCENT, OdmLang.KEY_CATEGORY);
	private static final KeyMapping KEY_RELEASE_ALL = new KeyMapping(OdmLang.KEY_RELEASE_ALL,
		InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, OdmLang.KEY_CATEGORY);

	private static final int INPUT_RESEND_TICKS = 20;

	private static boolean prevAttackDown;
	private static boolean prevUseDown;
	private static int lastSentMask = -1;
	private static int resendTimer;
	private static boolean wasInWorld;
	private static boolean keysMigrated;

	private OdmClientSetup() {
	}

	public static void init(IEventBus modEventBus) {
		modEventBus.addListener(OdmClientSetup::onRegisterKeyMappings);
		modEventBus.addListener(OdmClientSetup::onRegisterGuiLayers);
		modEventBus.addListener(OdmClientSetup::onClientSetup);
		modEventBus.addListener(OdmClientSetup::onRegisterLayerDefinitions);
		modEventBus.addListener(OdmClientSetup::onAddEntityLayers);
		NeoForge.EVENT_BUS.addListener(OdmClientSetup::onClientTick);
		NeoForge.EVENT_BUS.addListener(OdmClientSetup::onInteractionKey);
		NeoForge.EVENT_BUS.addListener(OdmClientVisuals::onRenderLevel);
		NeoForge.EVENT_BUS.addListener(OdmClientVisuals::onRenderPlayer);
		NeoForge.EVENT_BUS.addListener(OdmClientVisuals::onLoggingOut);
		OdmClientBridge.setHudHandler(OdmClientState::update);
		OdmClientBridge.setVisualHandler(OdmClientVisuals::update);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemProperties.register(OdmItems.LEFT_HANDLE.get(), OdmItems.DRAWN,
				(stack, level, entity, seed) -> entity != null && OdmClientVisuals.holdingBlades(entity) ? 1.0F
					: 0.0F);
			ItemProperties.register(OdmItems.RIGHT_HANDLE.get(), OdmItems.DRAWN,
				(stack, level, entity, seed) -> entity != null && OdmClientVisuals.holdingBlades(entity) ? 1.0F
					: 0.0F);
		});
	}

	private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
		event.register(KEY_BOOST_FORWARD);
		event.register(KEY_BOOST_LEFT);
		event.register(KEY_BOOST_RIGHT);
		event.register(KEY_REEL);
		event.register(KEY_BLADES);
		event.register(KEY_PAYOUT);
		event.register(KEY_RELEASE_ALL);
	}

	private static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.HOTBAR,
			ResourceLocation.fromNamespaceAndPath(OdmMod.ID, "hud"), OdmHudOverlay.LAYER);
	}

	private static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(OdmGearLayer.OVERLAY_LAYER, OdmGearLayer::createOverlayLayer);
		event.registerLayerDefinition(OdmGearLayer.GEAR_LAYER, OdmGearLayer::createGearLayer);
	}

	private static void onAddEntityLayers(EntityRenderersEvent.AddLayers event) {
		EntityModelSet models = event.getEntityModels();
		ModelPart overlayRoot = models.bakeLayer(OdmGearLayer.OVERLAY_LAYER);
		ModelPart gearRoot = models.bakeLayer(OdmGearLayer.GEAR_LAYER);
		for (PlayerSkin.Model skin : event.getSkins()) {
			PlayerRenderer renderer = event.getSkin(skin);
			if (renderer != null)
				renderer.addLayer(new OdmGearLayer(renderer, overlayRoot, gearRoot));
		}
	}

	/**
	 * Left click is a left-hook action only while the left handle is in the offhand; right click is a
	 * right-hook action only while the right handle is in the main hand. Without the handle the click
	 * falls through to normal attack/use. The actual hook toggle is sent on the press edge in the client
	 * tick handler.
	 */
	private static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		if (player == null || minecraft.screen != null)
			return;
		if (event.isAttack()) {
			if (!canControlHook(player, true))
				return;
		} else if (event.isUseItem()) {
			if (!canControlHook(player, false))
				return;
			ItemStack held = player.getItemInHand(event.getHand());
			if (held.is(OdmItems.HAND_PUMP.get()) && HandPumpItem.canPump(player, event.getHand()))
				return;
		} else {
			return;
		}

		event.setCanceled(true);
		event.setSwingHand(false);
	}

	private static void onClientTick(ClientTickEvent.Post event) {
		Minecraft minecraft = Minecraft.getInstance();
		migrateKeyBindings(minecraft);
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.level == null) {
			if (wasInWorld) {
				OdmClientState.reset();
				OdmClientVisuals.clear();
				OdmClientEffects.reset();
				wasInWorld = false;
			}
			prevAttackDown = false;
			prevUseDown = false;
			lastSentMask = -1;
			resendTimer = 0;
			return;
		}
		wasInWorld = true;
		OdmClientVisuals.tickLevel(minecraft.level);

		boolean inGame = minecraft.screen == null;
		boolean mouseActive = inGame && minecraft.mouseHandler.isMouseGrabbed();
		boolean fullSet = isFullSetClient(player);
		boolean leftControl = canControlHook(player, true);
		boolean rightControl = canControlHook(player, false);

		boolean rawAttack = minecraft.options.keyAttack.isDown();
		boolean rawUse = minecraft.options.keyUse.isDown();
		if (mouseActive) {
			if (leftControl && rawAttack && !prevAttackDown)
				PacketDistributor.sendToServer(new HookActionPayload(HookActionPayload.TOGGLE_LEFT));
			// A pump that can actually refuel keeps right click for itself instead of firing the right hook.
			if (rightControl && rawUse && !prevUseDown && !isPumpAction(player))
				PacketDistributor.sendToServer(new HookActionPayload(HookActionPayload.TOGGLE_RIGHT));
		}
		prevAttackDown = rawAttack;
		prevUseDown = rawUse;

		boolean canRelease = fullSet || OdmClientState.leftHooked() || OdmClientState.rightHooked();
		while (KEY_RELEASE_ALL.consumeClick()) {
			if (inGame && canRelease)
				PacketDistributor.sendToServer(new HookActionPayload(HookActionPayload.RELEASE_ALL));
		}

		int mask = 0;
		if (inGame) {
			if (KEY_BOOST_FORWARD.isDown())
				mask |= MovementRules.INPUT_FORWARD;
			if (KEY_BOOST_LEFT.isDown())
				mask |= MovementRules.INPUT_LEFT;
			if (KEY_BOOST_RIGHT.isDown())
				mask |= MovementRules.INPUT_RIGHT;
			if (KEY_REEL.isDown())
				mask |= MovementRules.INPUT_REEL;
			if (KEY_BLADES.isDown())
				mask |= MovementRules.INPUT_BLADES;
			if (KEY_PAYOUT.isDown())
				mask |= MovementRules.INPUT_PAYOUT;
		}
		if (mask != lastSentMask) {
			lastSentMask = mask;
			resendTimer = 0;
			PacketDistributor.sendToServer(new InputStatePayload(mask));
		} else if (mask != 0 && ++resendTimer >= INPUT_RESEND_TICKS) {
			resendTimer = 0;
			PacketDistributor.sendToServer(new InputStatePayload(mask));
		}
		OdmClientEffects.tick(player, mask, fullSet);
	}

	/**
	 * Existing installs have the old defaults (boost = Space, reel = Left Shift) persisted in options.txt,
	 * which override the new Java defaults. Swap them once when both still hold the old pair.
	 */
	private static void migrateKeyBindings(Minecraft minecraft) {
		if (keysMigrated)
			return;
		keysMigrated = true;
		boolean boostIsOldSpace = KEY_BOOST_FORWARD.getKey().getValue() == GLFW.GLFW_KEY_SPACE;
		boolean reelIsOldShift = KEY_REEL.getKey().getValue() == GLFW.GLFW_KEY_LEFT_SHIFT;
		if (boostIsOldSpace && reelIsOldShift) {
			minecraft.options.setKey(KEY_BOOST_FORWARD,
				InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_LEFT_SHIFT));
			minecraft.options.setKey(KEY_REEL, InputConstants.Type.KEYSYM.getOrCreate(GLFW.GLFW_KEY_SPACE));
			minecraft.options.save();
			// Rebuild NeoForge's key lookup so keyboard events reach the renamed bindings this session.
			KeyMapping.resetMapping();
		}
	}

	private static boolean isFullSetClient(Player player) {
		return OdmClientState.fullSet() || OdmEquipment.hasFullSet(player);
	}

	private static boolean canControlHook(Player player, boolean left) {
		boolean handleHeld = left ? OdmEquipment.hasLeftHandle(player) : OdmEquipment.hasRightHandle(player);
		if (!handleHeld)
			return false;
		boolean synced = left ? OdmClientState.leftControl() : OdmClientState.rightControl();
		return synced || OdmEquipment.hasWornGear(player);
	}

	private static boolean isPumpAction(Player player) {
		ItemStack mainHand = player.getMainHandItem();
		return mainHand.is(OdmItems.HAND_PUMP.get())
			&& HandPumpItem.canPump(player, InteractionHand.MAIN_HAND);
	}
}
