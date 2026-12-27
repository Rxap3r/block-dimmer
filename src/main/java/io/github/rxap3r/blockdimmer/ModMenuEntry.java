package io.github.rxap3r.blockdimmer;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import io.github.rxap3r.blockdimmer.screen.MainScreen;

/** The settings button in Mod Menu. Only loaded if Mod Menu is installed. */
public final class ModMenuEntry implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return MainScreen::new;
	}
}
