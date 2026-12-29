package de.invsee.summary;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Zahnrad-Button in Mod Menu (nur aktiv, wenn Mod Menu installiert ist). */
public class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> new ItemSelectScreen(parent);
	}
}
