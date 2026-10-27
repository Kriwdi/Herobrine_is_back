package hu.kriwdi.herobrine.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Mod Menu integráció (ha a Mod Menu telepítve van): a "Beállítások" gomb a mod listában. */
public class HerobrineModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return HerobrineConfigScreen::new;
	}
}
