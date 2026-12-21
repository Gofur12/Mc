package dev.nebula.compat;

import dev.nebula.gui.NebulaHubScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuEntry implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return NebulaHubScreen::new;
   }
}
