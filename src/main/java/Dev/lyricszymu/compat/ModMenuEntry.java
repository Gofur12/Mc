package Dev.lyricszymu.compat;

import Dev.lyricszymu.gui.LyricsZymuScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuEntry implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return LyricsZymuScreen::new;
   }
}
