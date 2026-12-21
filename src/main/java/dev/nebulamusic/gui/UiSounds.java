package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import net.minecraft.class_1109;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_5819;
import net.minecraft.class_1113.class_1114;

public final class UiSounds {
   public static final class_3414 CLICK = event("ui.click");
   public static final class_3414 HOVER = event("ui.hover");
   public static final class_3414 OPEN = event("ui.open");
   public static final class_3414 CLOSE = event("ui.close");
   public static final class_3414 TAB = event("ui.tab");
   public static final class_3414 TOGGLE_ON = event("ui.toggle_on");
   public static final class_3414 TOGGLE_OFF = event("ui.toggle_off");
   public static final class_3414 SLIDER = event("ui.slider");
   public static final class_3414 SONG = event("ui.song");
   private static final class_3414 S_CLICK = event("ui.serious.click");
   private static final class_3414 S_TAB = event("ui.serious.tab");
   private static final class_3414 S_ON = event("ui.serious.toggle_on");
   private static final class_3414 S_OFF = event("ui.serious.toggle_off");
   private static final class_3414 S_SONG = event("ui.serious.song");
   private static final class_5819 RANDOM = class_5819.method_43047();
   private static long lastHover;
   private static long lastSlider;

   private UiSounds() {
   }

   private static class_3414 event(String name) {
      return class_3414.method_47908(Nebula.id(name));
   }

   public static void play(class_3414 e, float pitch) {
      if (ConfigManager.get().uiSounds || e == SONG) {
         float vol = 1.0F;
         class_310 mc = class_310.method_1551();
         if (mc.method_1483() != null) {
            if (e == SONG) {
               mc.method_1483()
                  .method_4873(new class_1109(e.comp_3319(), class_3419.field_15250, vol, pitch, RANDOM, false, 0, class_1114.field_5478, 0.0, 0.0, 0.0, true));
            } else {
               boolean clicky = e == CLICK || e == TAB || e == TOGGLE_ON || e == TOGGLE_OFF;
               if (clicky) {
                  mc.method_1483().method_4873(class_1109.method_4757((class_3414)class_3417.field_15015.comp_349(), 1.4F, 0.35F * vol));
               }
            }
         }
      }
   }

   public static void play(class_3414 e) {
      play(e, 1.0F);
   }
}
