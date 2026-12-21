package dev.nebulamusic.compat;

import dev.nebulamusic.gui.NebulaHubScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuEntry implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return NebulaHubScreen::new;
   }
}
