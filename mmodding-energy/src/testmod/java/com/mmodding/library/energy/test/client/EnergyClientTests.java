package com.mmodding.library.energy.test.client;

import com.mmodding.library.energy.test.client.screen.SuperMachineryScreen;
import com.mmodding.library.energy.test.init.EnergyTestMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;

public class EnergyClientTests implements ClientModInitializer {

	@Override
	@SuppressWarnings("NullableProblems")
	public void onInitializeClient() {
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?,?>>) BuiltInClientRegistries.MENU_SCREEN, EnergyTestMenus.SUPER_MACHINERY, SuperMachineryScreen::new);
	}
}
