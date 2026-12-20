package Dev.lyricszymu;

import Dev.lyricszymu.config.ConfigManager;
import Dev.lyricszymu.gui.ZymuMenuRenderer;
import Dev.lyricszymu.media.MediaManager;
import Dev.lyricszymu.render.ExtraHud;
import Dev.lyricszymu.render.Hud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStarted;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_310;

public class LyricsZymuClient implements ClientModInitializer {
   public void onInitializeClient() {
      ConfigManager.load();
      Keys.register();
      ExtraHud.init();
      ZymuMenuRenderer.init();
      HudRenderCallback.EVENT.register((HudRenderCallback)(var0, var1) -> {
         class_310 var2 = class_310.method_1551();
         if (var2 != null && var2.field_1724 != null && var2.field_1687 != null) {
            if (var2.field_1690 == null || !var2.field_1690.field_1842) {
               Hud.renderWorldLayer(var0, var1);
               Hud.renderTopLayer(var0, var1);
               ExtraHud.render(var0, var1);
            }
         }
      });
      ClientTickEvents.END_CLIENT_TICK.register(Keys::tick);
      ClientLifecycleEvents.CLIENT_STARTED.register((ClientStarted)var0 -> MediaManager.get().start());
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)var0 -> MediaManager.get().stop());
      LyricsZymu.LOG.info("LyricsZymu {} ready", "v1.6");
   }
}
