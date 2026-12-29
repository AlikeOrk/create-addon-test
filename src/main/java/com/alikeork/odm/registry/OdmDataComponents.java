package com.alikeork.odm.registry;

import java.util.function.UnaryOperator;

import com.alikeork.odm.OdmMod;
import com.alikeork.odm.item.GasRules;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OdmDataComponents {
	private static final DeferredRegister.DataComponents DATA_COMPONENTS =
		DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, OdmMod.ID);

	public static final DataComponentType<Integer> GAS = register("gas",
		builder -> builder.persistent(Codec.intRange(0, GasRules.MAX_CAPACITY))
			.networkSynchronized(ByteBufCodecs.VAR_INT));

	private OdmDataComponents() {
	}

	private static <T> DataComponentType<T> register(String name,
		UnaryOperator<DataComponentType.Builder<T>> builder) {
		DataComponentType<T> type = builder.apply(DataComponentType.builder()).build();
		DATA_COMPONENTS.register(name, () -> type);
		return type;
	}

	public static void register(IEventBus modEventBus) {
		DATA_COMPONENTS.register(modEventBus);
	}
}
