package dev.nebulamusicmusic.gui;

import dev.nebulamusicmusic.gui.theme.FoxCollabArt;
import dev.nebulamusicmusic.gui.theme.ThemeRenderer;
import dev.nebulamusicmusic.gui.theme.UiTheme;
import dev.nebulamusicmusic.gui.theme.NebulaVanillaThemeRenderer;
import dev.nebulamusicmusic.render.Gfx;
import dev.nebulamusicmusic.util.Anim;
import dev.nebulamusicmusic.util.Col;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseClick;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseDrag;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseRelease;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.AllowMouseScroll;
import net.minecraft.class_1074;
import net.minecraft.class_1131;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_32;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_34;
import net.minecraft.class_342;
import net.minecraft.class_350;
import net.minecraft.class_357;
import net.minecraft.class_364;
import net.minecraft.class_404;
import net.minecraft.class_4069;
import net.minecraft.class_4185;
import net.minecraft.class_4189;
import net.minecraft.class_420;
import net.minecraft.class_422;
import net.minecraft.class_426;
import net.minecraft.class_4267;
import net.minecraft.class_4288;
import net.minecraft.class_429;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_443;
import net.minecraft.class_446;
import net.minecraft.class_458;
import net.minecraft.class_4667;
import net.minecraft.class_500;
import net.minecraft.class_521;
import net.minecraft.class_524;
import net.minecraft.class_525;
import net.minecraft.class_5250;
import net.minecraft.class_526;
import net.minecraft.class_528;
import net.minecraft.class_5375;
import net.minecraft.class_641;
import net.minecraft.class_642;
import net.minecraft.class_6599;
import net.minecraft.class_7842;
import net.minecraft.class_8019;
import net.minecraft.class_8130;
import net.minecraft.class_8573;
import net.minecraft.class_8021;
import net.minecraft.class_353.class_12292;
import net.minecraft.class_4185.class_4241;
import net.minecraft.class_4267.class_4269;
import net.minecraft.class_4267.class_4270;
import net.minecraft.class_4267.class_504;
import net.minecraft.class_459.class_460;
import net.minecraft.class_459.class_462;
import net.minecraft.class_528.class_4272;
import net.minecraft.class_642.class_9083;

public final class NebulaMenuRenderer {
   private static final String[] SIDEBAR_LABELS = new String[]{
      "General", "Video", "Audio", "Controls", "Keybinds", "Language", "Resource Packs", "Chat", "Accessibility"
   };
   private static final String[] SIDEBAR_ICONS = new String[]{"style", "display", "volume", "move", "keys", "lyrics", "themes", "source", "check"};
   private static final int CAT_GENERAL = 0;
   private static final int CAT_VIDEO = 1;
   private static final int CAT_AUDIO = 2;
   private static final int CAT_CONTROLS = 3;
   private static final int CAT_KEYBINDS = 4;
   private static final int CAT_LANGUAGE = 5;
   private static final int CAT_PACKS = 6;
   private static final int CAT_CHAT = 7;
   private static final int CAT_ACCESS = 8;
   private static final int PAL_SETTING = 0;
   private static final int PAL_WORLD = 1;
   private static final int PAL_SERVER = 2;
   private static final int PAL_HUB = 3;
   private static final NebulaMenuRenderer.MenuLayout L = new NebulaMenuRenderer.MenuLayout();
   private static final NebulaMenuRenderer.OverlayInput INPUT_LISTENER = new NebulaMenuRenderer.OverlayInput();
   private static WeakReference<class_437> activeScreenRef = new WeakReference<>(null);
   private static NebulaMenuRenderer.ScreenKind activeKind = NebulaMenuRenderer.ScreenKind.NONE;
   private static WeakReference<class_437> lastLayoutScreenRef = new WeakReference<>(null);
   private static int lastLayoutW = -1;
   private static int lastLayoutH = -1;
   private static boolean bgDrawnThisFrame;
   private static boolean panesDrawnThisFrame;
   private static boolean fgDrawnThisFrame;
   private static class_11909 lastMouseClick;
   private static long screenOpenNanos;
   private static boolean screenOpenPending;
   private static long optTabSwitchNanos;
   private static boolean optTabSwitchPending;
   private static long inspectorSwitchNanos;
   private static String lastInspectorKey;
   private static Object lastSelEntryForBar;
   private static float lastSelEntryY;
   private static float listBarAnimOffset;
   private static float sidebarHighlightY = -1.0F;
   private static float railActiveBarY = -1.0F;
   private static final float[] RAIL_HOVER = new float[3];
   private static final float[] RAIL_PRESS = new float[3];
   private static final float[] SIDE_HOVER = new float[SIDEBAR_LABELS.length];
   private static final float[] SIDE_PRESS = new float[SIDEBAR_LABELS.length];
   private static final float[] SEC_HOVER = new float[5];
   private static float primaryHoverAnim;
   private static float primaryPressAnim;
   private static float doneHoverAnim;
   private static float donePressAnim;
   private static float jumpHoverAnim;
   private static float bgHoverAnim;
   private static float paletteAnim;
   private static float paletteScrollSmooth;
   private static float paletteSelBarY = -1.0F;
   private static final int PRESS_NONE = 0;
   private static final int PRESS_PRIMARY_ACTION = 1;
   private static final int PRESS_SIDEBAR_DONE = 2;
   private static final int PRESS_SIDEBAR_CAT = 3;
   private static int pressedControl = 0;
   private static int pressedCatIdx = -1;
   private static final int PANE_CENTER = 0;
   private static final int PANE_RIGHT = 1;
   private static final int PANE_RIGHT_FOOTER = 2;
   private static final int MAX_PANE_WIDGETS = 96;
   private static final class_339[] PANE_WIDGETS = new class_339[96];
   private static final class_350<?>[] PANE_LISTS = new class_350[96];
   private static final int[] PANE_REST_X = new int[96];
   private static final int[] PANE_REST_Y = new int[96];
   private static final int[] PANE_REST_W = new int[96];
   private static final int[] PANE_REST_H = new int[96];
   private static final int[] PANE_KIND = new int[96];
   private static final boolean[] PANE_IS_LIST = new boolean[96];
   private static int paneWidgetCount;
   private static boolean widgetsOffsetActive;
   private static class_437 rootMenuParent;
   private static class_4185 cachedVideoButton;
   private static class_4185 cachedDoneButton;
   private static class_528 cachedWorldList;
   private static class_342 cachedWorldSearch;
   private static class_4185 worldPlayButton;
   private static class_4185 worldNewButton;
   private static class_4185 worldEditButton;
   private static class_4185 worldRecreateButton;
   private static class_4185 worldDeleteButton;
   private static class_4185 worldCancelButton;
   private static class_4267 cachedMpList;
   private static class_4185 mpJoinButton;
   private static class_4185 mpAddButton;
   private static class_4185 mpEditButton;
   private static class_4185 mpDirectButton;
   private static class_4185 mpRefreshButton;
   private static class_4185 mpDelButton;
   private static class_4185 mpCancelButton;
   private static Class<?> loadIntermediaryClass(String name) {
      try {
         return Class.forName(name);
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static final Class<?> OPT_HEADER_CLASS = loadIntermediaryClass("net.minecraft.class_353$class_12143");
   private static final Class<?> OPT_WIDGET_ENTRY_CLASS = loadIntermediaryClass("net.minecraft.class_353$class_354");
   private static final Field F_SW_PARENT = findField(class_526.class, "field_3221");
   private static final Field F_SW_SEARCH = findField(class_526.class, "field_3220");
   private static final Field F_SW_LIST = findField(class_526.class, "field_3218");
   private static final Field F_SW_PLAY = findField(class_526.class, "field_3224");
   private static final Field F_SW_EDIT = findField(class_526.class, "field_3215");
   private static final Field F_SW_RECREATE = findField(class_526.class, "field_3216");
   private static final Field F_SW_DELETE = findField(class_526.class, "field_3219");
   private static final Field F_MP_PARENT = findField(class_500.class, "field_3049");
   private static final Field F_MP_LIST = findField(class_500.class, "field_3043");
   private static final Field F_MP_JOIN = findField(class_500.class, "field_3050");
   private static final Field F_MP_EDIT = findField(class_500.class, "field_3041");
   private static final Field F_MP_DEL = findField(class_500.class, "field_3047");
   private static final Field F_OPT_PARENT = findField(class_429.class, "field_2501");
   private static final Field F_OPT_DIFF = findField(class_429.class, "field_2500");
   private static final Field F_OPT_LOCK = findField(class_429.class, "field_2503");
   private static final Field F_GOPT_PARENT = findField(class_4667.class, "field_21335");
   private static final Field F_GOPT_BODY = findField(class_4667.class, "field_51824");
   private static final Field F_PACK_SEARCH = findField(class_5375.class, "field_62928");
   private static final Field F_PACK_DONE = findField(class_5375.class, "field_25475");
   private static final Field F_PACK_AVAIL = findField(class_5375.class, "field_25472");
   private static final Field F_PACK_SEL = findField(class_5375.class, "field_25473");
   private static final Field F_LANG_SEARCH = findField(class_426.class, "field_64430");
   private static final Field F_LANG_LIST = findField(class_426.class, "field_2486");
   private static final Field F_KEY_LIST = findField(class_6599.class, "field_34801");
   private static final Field F_LIST_CHILDREN = findField(class_350.class, "field_22739");
   private static final Field F_WE_WIDGETS = findField(OPT_WIDGET_ENTRY_CLASS, "field_18214");
   private static final Field F_KE_RESET = findField(class_462.class, "field_2743");
   private static final Field F_KE_EDIT = findField(class_462.class, "field_2739");
   private static final Field F_WORLD_LEVEL = findField(class_4272.class, "field_19138");
   private static final Field F_WORLD_ICON = findField(class_4272.class, "field_19141");
   private static final Field F_SRV_INFO = findField(class_4270.class, "field_19120");
   private static final Field F_SRV_ICON = findField(class_4270.class, "field_19123");
   private static final Field F_LAN_INFO = findField(class_4269.class, "field_19114");
   private static final Field F_HDR_TEXT = findField(OPT_HEADER_CLASS, "field_63516");
   private static final Field F_HDR_YOFF = findField(OPT_HEADER_CLASS, "field_63515");
   private static final Field F_CAT_TEXT = findField(class_460.class, "field_62179");
   private static final Field F_BTN_ONPRESS = findField(class_4185.class, "field_22767");
   private static final Method M_LIST_CENTER = findMethodByNameAndParameterCount(class_350.class, "method_25324", 1);
   private static final Method M_SRVLIST_UPDATE = findMethod(class_4267.class, "method_20131");
   private static final Method M_MP_REFRESH = findMethod(class_500.class, "method_2534");
   private static final Method M_LVL_VER = findMethod(class_34.class, "method_258");
   private static String mpSearchText = "";
   private static boolean mpSearchFocused;
   private static boolean paletteOpen;
   private static String paletteQuery = "";
   private static float paletteScroll;
   private static int paletteSelectedIdx;
   private static boolean paletteDragActive;
   private static boolean paletteDragMoved;
   private static double paletteDragStartY;
   private static float paletteDragStartScroll;
   private static final List<NebulaMenuRenderer.PaletteItem> PALETTE_ALL = new ArrayList<>(64);
   private static final int[] PALETTE_MATCHES = new int[256];
   private static int paletteMatchCount;
   private static final List<class_34> CACHED_WORLDS = new ArrayList<>(32);
   private static boolean worldsLoading;
   private static String pendingWorldSelect;
   private static String pendingServerSelect;
   private static final Map<Long, String> DATE_CACHE = new HashMap<>(128);
   private static final SimpleDateFormat DATE_FMT = new SimpleDateFormat("dd MMM yy, HH:mm", Locale.ENGLISH);
   private static final List<class_339> TEMP_WIDGETS = new ArrayList<>(24);
   private static final List<class_339> TEMP_ENTRY_WIDGETS = new ArrayList<>(4);
   private static final float SIDEBAR_START_OFFSET = 18.0F;

   private static Field findField(Class<?> var0, String var1) {
      for (Class var2 = var0; var2 != null && var2 != Object.class; var2 = var2.getSuperclass()) {
         try {
            Field var3 = var2.getDeclaredField(var1);
            var3.setAccessible(true);
            return var3;
         } catch (Throwable var4) {
         }
      }

      return null;
   }

   private static Method findMethodByNameAndParameterCount(Class<?> owner, String name, int parameterCount) {
      for (Class<?> type = owner; type != null && type != Object.class; type = type.getSuperclass()) {
         for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameterCount) {
               try {
                  method.setAccessible(true);
                  return method;
               } catch (Throwable ignored) {
               }
            }
         }
      }
      return null;
   }

   private static int invokeEntryInt(Object entry, String name) {
      if (entry == null) return 0;
      for (Class<?> type = entry.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         try {
            Method method = type.getDeclaredMethod(name);
            method.setAccessible(true);
            Object value = method.invoke(entry);
            return value instanceof Number number ? number.intValue() : 0;
         } catch (Throwable ignored) {
         }
      }
      return 0;
   }

   private static void invokeEntryVoid(Object entry, String name, int value) {
      if (entry == null) return;
      for (Class<?> type = entry.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
         try {
            Method method = type.getDeclaredMethod(name, int.class);
            method.setAccessible(true);
            method.invoke(entry, value);
            return;
         } catch (Throwable ignored) {
         }
      }
   }

   private static Method findMethod(Class<?> var0, String var1, Class<?>... var2) {
      for (Class var3 = var0; var3 != null && var3 != Object.class; var3 = var3.getSuperclass()) {
         try {
            Method var4 = var3.getDeclaredMethod(var1, var2);
            var4.setAccessible(true);
            return var4;
         } catch (Throwable var5) {
         }
      }

      return null;
   }

   private static <T> T getFieldVal(Field var0, Object var1) {
      if (var0 != null && var1 != null) {
         try {
            return (T)var0.get(var1);
         } catch (Throwable var3) {
            return null;
         }
      } else {
         return null;
      }
   }

   private static void setWidgetBounds(class_339 var0, int var1, int var2, int var3, int var4) {
      if (var0 != null) {
         var0.method_55444(Math.max(1, var3), Math.max(1, var4), var1, var2);
      }
   }

   private static void setListBounds(class_350<?> var0, int var1, int var2, int var3, int var4) {
      if (var0 != null) {
         var0.method_73369(Math.max(20, var3), Math.max(20, var4), var1, var2);
      }
   }

   private static void clearPaneWidgets() {
      for (int var0 = 0; var0 < paneWidgetCount; var0++) {
         PANE_WIDGETS[var0] = null;
         PANE_LISTS[var0] = null;
      }

      paneWidgetCount = 0;
      widgetsOffsetActive = false;
   }

   private static void recordPaneWidget(class_339 var0, int var1, int var2, int var3, int var4, int var5) {
      if (var0 != null && paneWidgetCount < 96) {
         int var6 = paneWidgetCount++;
         PANE_WIDGETS[var6] = var0;
         PANE_LISTS[var6] = null;
         PANE_REST_X[var6] = var1;
         PANE_REST_Y[var6] = var2;
         PANE_REST_W[var6] = Math.max(1, var3);
         PANE_REST_H[var6] = Math.max(1, var4);
         PANE_KIND[var6] = var5;
         PANE_IS_LIST[var6] = false;
      }
   }

   private static void recordPaneList(class_350<?> var0, int var1, int var2, int var3, int var4, int var5) {
      if (var0 != null && paneWidgetCount < 96) {
         int var6 = paneWidgetCount++;
         PANE_WIDGETS[var6] = null;
         PANE_LISTS[var6] = var0;
         PANE_REST_X[var6] = var1;
         PANE_REST_Y[var6] = var2;
         PANE_REST_W[var6] = Math.max(20, var3);
         PANE_REST_H[var6] = Math.max(20, var4);
         PANE_KIND[var6] = var5;
         PANE_IS_LIST[var6] = true;
      }
   }

   private static void applyAnimatedPaneWidgets(int var0, int var1, int var2, int var3) {
      boolean var4 = var0 != 0 || var1 != 0 || var2 != 0 || var3 != 0;
      if (var4 || widgetsOffsetActive) {
         for (int var5 = 0; var5 < paneWidgetCount; var5++) {
            int var6 = PANE_KIND[var5];
            int var7 = var6 == 0 ? var0 : var2;
            int var8 = var6 == 0 ? var1 : (var6 == 1 ? var3 : 0);
            int var9 = PANE_REST_X[var5] + var7;
            int var10 = PANE_REST_Y[var5] + var8;
            int var11 = PANE_REST_W[var5];
            int var12 = PANE_REST_H[var5];
            if (PANE_IS_LIST[var5]) {
               int var13 = var8 > 0 ? Math.max(20, var12 - var8) : var12;
               setListBounds(PANE_LISTS[var5], var9, var10, var11, var13);
            } else {
               setWidgetBounds(PANE_WIDGETS[var5], var9, var10, var11, var12);
            }
         }

         widgetsOffsetActive = var4;
      }
   }

   private static float easeOutQuint(float var0) {
      float var1 = var0 < 0.0F ? 0.0F : (var0 > 1.0F ? 1.0F : var0);
      float var2 = 1.0F - var1;
      float var3 = var2 * var2;
      return 1.0F - var3 * var3 * var2;
   }

   private static float animProgress(long var0, float var2, float var3) {
      if (var0 < 0L) {
         return 0.0F;
      }

      if (var0 != 0L && !(var3 <= 0.0F)) {
         float var4 = (float)(System.nanoTime() - var0) * 1.0E-6F - var2;
         if (var4 <= 0.0F) {
            return 0.0F;
         } else {
            return var4 >= var3 ? 1.0F : easeOutQuint(var4 / var3);
         }
      } else {
         return 1.0F;
      }
   }

   private static void latchPendingAnims() {
      long var0 = 0L;
      if (screenOpenPending) {
         var0 = System.nanoTime();
         screenOpenNanos = var0;
         screenOpenPending = false;
      }

      if (optTabSwitchPending) {
         if (var0 == 0L) {
            var0 = System.nanoTime();
         }

         optTabSwitchNanos = var0;
         optTabSwitchPending = false;
      }
   }

   private static void resetSmoothControls() {
      for (int var0 = 0; var0 < RAIL_HOVER.length; var0++) {
         RAIL_HOVER[var0] = 0.0F;
         RAIL_PRESS[var0] = 0.0F;
      }

      for (int var1 = 0; var1 < SIDE_HOVER.length; var1++) {
         SIDE_HOVER[var1] = 0.0F;
         SIDE_PRESS[var1] = 0.0F;
      }

      for (int var2 = 0; var2 < SEC_HOVER.length; var2++) {
         SEC_HOVER[var2] = 0.0F;
      }

      primaryHoverAnim = 0.0F;
      primaryPressAnim = 0.0F;
      doneHoverAnim = 0.0F;
      donePressAnim = 0.0F;
      jumpHoverAnim = 0.0F;
      bgHoverAnim = 0.0F;
   }

   private static void pressButton(class_4185 var0) {
      pressButton(var0, lastMouseClick);
   }

   private static void pressButton(class_4185 var0, class_11909 var1) {
      if (var0 != null) {
         class_4241 var2 = getFieldVal(F_BTN_ONPRESS, var0);
         if (var2 != null) {
            var2.onPress(var0);
         } else {
            if (var1 != null) {
               boolean var3 = var0.field_22764;
               boolean var4 = var0.field_22763;
               int var5 = var0.method_46426();
               int var6 = var0.method_46427();
               int var7 = var0.method_25368();
               int var8 = var0.method_25364();
               var0.field_22764 = true;
               var0.field_22763 = true;
               setWidgetBounds(var0, (int)var1.comp_4798() - 4, (int)var1.comp_4799() - 4, Math.max(20, var7), Math.max(20, var8));

               try {
                  var0.method_25348(var1, false);
               } finally {
                  setWidgetBounds(var0, var5, var6, var7, var8);
                  var0.field_22764 = var3;
                  var0.field_22763 = var4;
               }
            }
         }
      }
   }

   private NebulaMenuRenderer() {
   }

   public static void init() {
   }

   public static boolean isNebulaThreePaneScreen(class_437 var0) {
      if (var0 != null && !NebulaVanillaThemeRenderer.isIncompatibleScreen(var0)) {
         String var1 = var0.getClass().getName();
         return !var1.startsWith("net.minecraft.")
            ? false
            : var0 instanceof class_526
               || var0 instanceof class_525
               || var0 instanceof class_524
               || var0 instanceof class_500
               || var0 instanceof class_422
               || var0 instanceof class_420;
      } else {
         return false;
      }
   }

   public static boolean isNebulaOptionsScreen(class_437 var0) {
      if (var0 != null && !NebulaVanillaThemeRenderer.isIncompatibleScreen(var0)) {
         String var1 = var0.getClass().getName();
         return !var1.startsWith("net.minecraft.") ? false : var0 instanceof class_429 || var0 instanceof class_4667 || var0 instanceof class_5375;
      } else {
         return false;
      }
   }

   public static NebulaMenuRenderer.ScreenKind classify(class_437 var0) {
      if (var0 == null || var0 instanceof class_442) {
         return NebulaMenuRenderer.ScreenKind.NONE;
      }

      if (isNebulaThreePaneScreen(var0)) {
         if (var0 instanceof class_526) {
            return NebulaMenuRenderer.ScreenKind.SELECT_WORLD;
         } else {
            return var0 instanceof class_500 ? NebulaMenuRenderer.ScreenKind.MULTIPLAYER : NebulaMenuRenderer.ScreenKind.CHILD_FORM;
         }
      } else if (isNebulaOptionsScreen(var0)) {
         return var0 instanceof class_429 ? NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT : NebulaMenuRenderer.ScreenKind.OPTIONS_SUB;
      } else {
         return NebulaMenuRenderer.ScreenKind.NONE;
      }
   }

   public static boolean shouldRenderOverlay(class_437 var0) {
      return isActiveVanillaScreen(var0);
   }

   private static boolean isActiveVanillaScreen(class_437 var0) {
      NebulaMenuRenderer.ScreenKind var1 = classify(var0);
      if (var1 == NebulaMenuRenderer.ScreenKind.NONE) {
         return false;
      }

      if ((var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) && !isNebulaOptionsScreen(var0)) {
         return false;
      }

      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1755 != null) {
         if (var2.field_1755 != var0) {
            return false;
         }

         if (!var2.field_1755.getClass().getName().startsWith("net.minecraft.") || NebulaVanillaThemeRenderer.isIncompatibleScreen(var2.field_1755)) {
            return false;
         }
      }

      return true;
   }

   public static boolean shouldStyleCurrentScreen() {
      class_310 var0 = class_310.method_1551();
      return var0 == null ? false : isActiveVanillaScreen(var0.field_1755);
   }

   public static boolean isThreePaneActive() {
      class_310 var0 = class_310.method_1551();
      if (var0 == null) {
         return false;
      }

      NebulaMenuRenderer.ScreenKind var1 = classify(var0.field_1755);
      return var1 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD || var1 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER;
   }

   public static boolean shouldStyleList(class_350<?> var0) {
      return var0 == null ? false : shouldStyleCurrentScreen();
   }

   public static boolean shouldStyleTextField(class_342 var0) {
      if (var0 == null) {
         return false;
      } else {
         class_310 var1 = class_310.method_1551();
         if (var1 == null
            || var1.field_1755 == null
            || var1.field_1755.getClass().getName().startsWith("net.minecraft.") && !NebulaVanillaThemeRenderer.isIncompatibleScreen(var1.field_1755)) {
            return shouldStyleCurrentScreen() ? true : NebulaVanillaThemeRenderer.isEnabled();
         } else {
            return false;
         }
      }
   }

   public static int getStyledRowWidth(class_350<?> var0) {
      return var0 == null ? 220 : Math.max(110, var0.method_25368() - 16);
   }

   public static int getStyledRowLeft(class_350<?> var0) {
      return var0 == null ? 0 : var0.method_46426() + 5;
   }

   public static int getStyledScrollbarX(class_350<?> var0) {
      return var0 == null ? 0 : var0.method_46426() + var0.method_25368() - 7;
   }

   public static void onScreenInit(class_437 var0) {
      NebulaMenuRenderer.ScreenKind var1 = classify(var0);
      if (var1 == NebulaMenuRenderer.ScreenKind.NONE) {
         activeKind = NebulaMenuRenderer.ScreenKind.NONE;
         activeScreenRef = new WeakReference<>(null);
         lastLayoutScreenRef = new WeakReference<>(null);
         paletteOpen = false;
         paletteAnim = 0.0F;
         paletteSelBarY = -1.0F;
         mpSearchFocused = false;
         paletteDragActive = false;
         screenOpenNanos = 0L;
         screenOpenPending = false;
         optTabSwitchNanos = 0L;
         optTabSwitchPending = false;
         inspectorSwitchNanos = 0L;
         lastInspectorKey = null;
         lastSelEntryForBar = null;
         listBarAnimOffset = 0.0F;
         sidebarHighlightY = -1.0F;
         railActiveBarY = -1.0F;
         pressedControl = 0;
         pressedCatIdx = -1;
         resetSmoothControls();
         clearPaneWidgets();
      } else {
         NebulaMenuRenderer.ScreenKind var2 = activeKind;
         boolean var3 = activeScreenRef.get() == var0;
         boolean var4 = var2 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var2 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB;
         boolean var5 = var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB;
         activeScreenRef = new WeakReference<>(var0);
         activeKind = var1;
         if (!var3) {
            paletteOpen = false;
            paletteAnim = 0.0F;
            paletteSelBarY = -1.0F;
            mpSearchFocused = false;
            paletteDragActive = false;
            pressedControl = 0;
            pressedCatIdx = -1;
            lastSelEntryForBar = null;
            listBarAnimOffset = 0.0F;
            primaryPressAnim = 0.0F;
            donePressAnim = 0.0F;

            for (int var6 = 0; var6 < SIDE_PRESS.length; var6++) {
               SIDE_PRESS[var6] = 0.0F;
            }

            if (!var4 || !var5 || screenOpenNanos <= 0L && !screenOpenPending) {
               screenOpenNanos = -1L;
               screenOpenPending = true;
               optTabSwitchNanos = 0L;
               optTabSwitchPending = false;
               inspectorSwitchNanos = 0L;
               lastInspectorKey = null;
               sidebarHighlightY = -1.0F;
               if (var2 != NebulaMenuRenderer.ScreenKind.SELECT_WORLD && var2 != NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
                  railActiveBarY = -1.0F;
               }

               resetSmoothControls();
            } else {
               optTabSwitchNanos = -1L;
               optTabSwitchPending = true;
            }
         }

         ensureInputListener(var0);
         applyLayoutToScreen(var0, var1);
      }
   }

   private static void applyLayoutToScreen(class_437 var0, NebulaMenuRenderer.ScreenKind var1) {
      computeLayout(var0.field_22789, var0.field_22790, var1, var0);
      lastLayoutScreenRef = new WeakReference<>(var0);
      lastLayoutW = var0.field_22789;
      lastLayoutH = var0.field_22790;
      clearPaneWidgets();
      if (var1 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD) {
         initSelectWorld((class_526)var0);
      } else if (var1 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
         initMultiplayer((class_500)var0);
      } else if (var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT) {
         initOptionsRoot((class_429)var0);
      } else if (var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) {
         initOptionsSub(var0);
      }
   }

   private static void ensureScreenLayoutApplied(class_437 var0, NebulaMenuRenderer.ScreenKind var1) {
      if (var0 != null && var1 != NebulaMenuRenderer.ScreenKind.NONE) {
         boolean var2 = lastLayoutScreenRef.get() != var0 || lastLayoutW != var0.field_22789 || lastLayoutH != var0.field_22790;
         if (!var2) {
            computeLayout(var0.field_22789, var0.field_22790, var1, var0);
            if (var1 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD) {
               class_528 var3 = getWorldList((class_526)var0);
               if (var3 != null && var3.method_46426() != (int)L.centerX + 4) {
                  var2 = true;
               }
            } else if (var1 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
               class_4267 var4 = getMultiplayerList((class_500)var0);
               if (var4 != null && var4.method_46426() != (int)L.centerX + 4) {
                  var2 = true;
               }
            } else if (var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT) {
               if (cachedDoneButton != null && cachedDoneButton.field_22764) {
                  var2 = true;
               }
            } else if (var1 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB && cachedDoneButton != null && cachedDoneButton.field_22764) {
               var2 = true;
            }
         }

         if (var2) {
            applyLayoutToScreen(var0, var1);
         }
      }
   }

   private static void ensureInputListener(class_437 var0) {
      List var1 = var0.method_25396();
      if (var1 != null && !var1.contains(INPUT_LISTENER)) {
         var1.add(0, INPUT_LISTENER);
      }
   }

   private static void computeLayout(int var0, int var1, NebulaMenuRenderer.ScreenKind var2, class_437 var3) {
      L.sw = var0;
      L.sh = var1;
      boolean var4 = var3 instanceof class_525;
      L.headerH = 28.0F;
      String var5 = NebulaTitleScreenRenderer.getBgPillLabel();
      L.bgW = Math.max(58.0F, Gfx.textWidth(var5, Ui.FB, 6.2F) + 16.0F);
      L.bgH = 20.0F;
      L.bgX = var0 - 8.0F - L.bgW;
      L.bgY = 6.0F;
      L.jumpW = var4 ? 64.0F : 86.0F;
      L.jumpH = 20.0F;
      L.jumpX = L.bgX - 6.0F - L.jumpW;
      L.jumpY = 6.0F;
      L.contentTop = 32.0F;
      L.contentBottom = var1 - 8.0F;
      L.contentH = Math.max(80.0F, L.contentBottom - L.contentTop);
      if (var2 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD || var2 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
         L.railX = 8.0F;
         L.railW = 64.0F;
         L.railY = L.contentTop;
         L.railH = L.contentH;
         L.centerX = 78.0F;
         L.centerW = Math.max(120.0F, (var0 - 94.0F) * 0.56F);
         float var10 = Math.max(120.0F, var0 - 8.0F - L.centerX - 6.0F - 104.0F);
         if (L.centerW > var10) {
            L.centerW = var10;
         }

         L.centerY = L.contentTop;
         L.centerH = L.contentH;
         L.mpSearchX = L.centerX + 6.0F;
         L.mpSearchY = L.centerY + 6.0F;
         L.mpSearchW = L.centerW - 12.0F;
         L.mpSearchH = 20.0F;
         L.rightX = L.centerX + L.centerW + 6.0F;
         L.rightW = Math.max(100.0F, var0 - 8.0F - L.rightX);
         L.rightY = L.contentTop;
         L.rightH = L.contentH;
         L.primaryBtnW = L.rightW - 16.0F;
         L.primaryBtnX = L.rightX + 8.0F;
         L.primaryBtnH = 26.0F;
         L.secBtnH = 20.0F;
         L.secGap = 4.0F;
         float var11 = L.primaryBtnH + 6.0F + L.secBtnH * 2.0F + L.secGap + 8.0F;
         L.primaryBtnY = L.rightY + L.rightH - var11;
         L.secStartY = L.primaryBtnY + L.primaryBtnH + 6.0F;
         L.secBtnW = (L.primaryBtnW - L.secGap) * 0.5F;
      } else if (var2 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var2 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) {
         float var6 = 32.0F;
         float var7 = var1 - 8.0F;
         float var8 = var1 - 34.0F;
         L.sideX = 8.0F;
         L.sideY = var6;
         L.sideW = var0 >= 360 ? 122.0F : Math.max(88.0F, var0 * 0.27F);
         L.sideH = Math.max(80.0F, var7 - var6);
         L.sideDoneX = L.sideX + 6.0F;
         L.sideDoneW = L.sideW - 12.0F;
         L.sideDoneH = 20.0F;
         L.sideDoneY = var1 - 30.0F;
         float var9 = Math.max(60.0F, L.sideDoneY - 5.0F - (L.sideY + 18.0F));
         L.sideItemH = Math.max(11.0F, Math.min(22.0F, (var9 - (SIDEBAR_LABELS.length - 1) * 2.0F) / SIDEBAR_LABELS.length));
         L.optPaneX = L.sideX + L.sideW + 6.0F;
         L.optPaneY = var6;
         L.optPaneW = Math.max(120.0F, var0 - 8.0F - L.optPaneX);
         L.optPaneH = Math.max(70.0F, var8 - var6);
      }

      L.palW = Math.min(340.0F, Math.max(220.0F, var0 * 0.62F));
      L.palH = Math.min(260.0F, Math.max(150.0F, var1 * 0.74F));
      L.palX = (var0 - L.palW) * 0.5F;
      L.palY = (var1 - L.palH) * 0.5F;
      L.palInputX = L.palX + 10.0F;
      L.palInputY = L.palY + 26.0F;
      L.palInputW = L.palW - 20.0F;
      L.palInputH = 22.0F;
      L.palListX = L.palX + 10.0F;
      L.palListY = L.palInputY + L.palInputH + 6.0F;
      L.palListW = L.palW - 20.0F;
      L.palListH = Math.max(40.0F, L.palY + L.palH - L.palListY - 10.0F);
   }

   private static class_528 getWorldList(class_526 var0) {
      if (var0 == null) {
         return null;
      }

      class_528 var1 = getFieldVal(F_SW_LIST, var0);
      if (var1 != null) {
         return var1;
      }

      if (cachedWorldList != null) {
         return cachedWorldList;
      }

      List<? extends class_364> var2 = var0.method_25396();
      if (var2 != null) {
         for (class_364 var4 : var2) {
            if (var4 instanceof class_528) {
               cachedWorldList = (class_528)var4;
               return cachedWorldList;
            }
         }
      }

      return null;
   }

   private static class_4267 getMultiplayerList(class_500 var0) {
      if (var0 == null) {
         return null;
      }

      class_4267 var1 = getFieldVal(F_MP_LIST, var0);
      if (var1 != null) {
         return var1;
      }

      if (cachedMpList != null) {
         return cachedMpList;
      }

      List<? extends class_364> var2 = var0.method_25396();
      if (var2 != null) {
         for (class_364 var4 : var2) {
            if (var4 instanceof class_4267) {
               cachedMpList = (class_4267)var4;
               return cachedMpList;
            }
         }
      }

      return null;
   }

   private static void initSelectWorld(class_526 var0) {
      class_437 var1 = getFieldVal(F_SW_PARENT, var0);
      if (var1 != null && classify(var1) == NebulaMenuRenderer.ScreenKind.NONE) {
         rootMenuParent = var1;
      }

      worldPlayButton = getFieldVal(F_SW_PLAY, var0);
      worldEditButton = getFieldVal(F_SW_EDIT, var0);
      worldRecreateButton = getFieldVal(F_SW_RECREATE, var0);
      worldDeleteButton = getFieldVal(F_SW_DELETE, var0);
      worldNewButton = null;
      worldCancelButton = null;
      cachedWorldList = getFieldVal(F_SW_LIST, var0);
      cachedWorldSearch = getFieldVal(F_SW_SEARCH, var0);
      String var2 = safeTr("selectWorld.select");
      String var3 = safeTr("selectWorld.create");
      String var4 = safeTr("selectWorld.edit");
      String var5 = safeTr("selectWorld.recreate");
      String var6 = safeTr("selectWorld.delete");
      String var7 = safeTr("gui.cancel");
      String var8 = safeTr("gui.back");
      List<? extends class_364> var9 = var0.method_25396();
      if (var9 != null) {
         for (class_364 var11 : var9) {
            if (var11 instanceof class_7842 || var11 instanceof class_8019) {
               class_339 var19 = (class_339)var11;
               if (var19.method_46427() < 32) {
                  var19.field_22764 = false;
               }
            } else if (var11 instanceof class_342 && cachedWorldSearch == null) {
               cachedWorldSearch = (class_342)var11;
            } else if (var11 instanceof class_528 && cachedWorldList == null) {
               cachedWorldList = (class_528)var11;
            } else if (var11 instanceof class_4185 var12) {
               var12.field_22764 = false;
               String var13 = var12.method_25369() == null ? "" : var12.method_25369().getString();
               String var14 = var13.toLowerCase(Locale.ROOT);
               if (worldPlayButton != null || !var13.equals(var2) && !var14.contains("play selected")) {
                  if (worldNewButton != null || !var13.equals(var3) && !var14.contains("create")) {
                     if (worldEditButton != null || !var13.equals(var4) && !var13.equalsIgnoreCase("Edit")) {
                        if (worldRecreateButton != null || !var13.equals(var5) && !var14.contains("re-create") && !var14.contains("recreate")) {
                           if (worldDeleteButton != null || !var13.equals(var6) && !var13.equalsIgnoreCase("Delete")) {
                              if (worldCancelButton == null
                                 && (var13.equals(var7) || var13.equals(var8) || var13.equalsIgnoreCase("Cancel") || var13.equalsIgnoreCase("Back"))) {
                                 worldCancelButton = var12;
                              }
                           } else {
                              worldDeleteButton = var12;
                           }
                        } else {
                           worldRecreateButton = var12;
                        }
                     } else {
                        worldEditButton = var12;
                     }
                  } else {
                     worldNewButton = var12;
                  }
               } else {
                  worldPlayButton = var12;
               }
            }
         }
      }

      if (cachedWorldSearch != null) {
         int var15 = (int)L.mpSearchX;
         int var17 = (int)L.mpSearchY;
         int var20 = (int)L.mpSearchW;
         int var22 = (int)L.mpSearchH;
         setWidgetBounds(cachedWorldSearch, var15, var17, var20, var22);
         cachedWorldSearch.method_47404(lit("Search worlds..."));
         recordPaneWidget(cachedWorldSearch, var15, var17, var20, var22, 0);
      }

      if (cachedWorldList != null) {
         int var16 = (int)L.centerX + 4;
         int var18 = (int)(L.centerY + 32.0F);
         int var21 = (int)L.centerW - 8;
         int var23 = Math.max(40, (int)(L.centerY + L.centerH - 6.0F) - var18);
         setListBounds(cachedWorldList, var16, var18, var21, var23);
         recordPaneList(cachedWorldList, var16, var18, var21, var23, 0);
      }
   }

   private static void initMultiplayer(class_500 var0) {
      class_437 var1 = getFieldVal(F_MP_PARENT, var0);
      if (var1 != null && classify(var1) == NebulaMenuRenderer.ScreenKind.NONE) {
         rootMenuParent = var1;
      }

      mpJoinButton = getFieldVal(F_MP_JOIN, var0);
      mpEditButton = getFieldVal(F_MP_EDIT, var0);
      mpDelButton = getFieldVal(F_MP_DEL, var0);
      mpAddButton = null;
      mpDirectButton = null;
      mpRefreshButton = null;
      mpCancelButton = null;
      cachedMpList = getFieldVal(F_MP_LIST, var0);
      String var2 = safeTr("selectServer.select");
      String var3 = safeTr("selectServer.add");
      String var4 = safeTr("selectServer.edit");
      String var5 = safeTr("selectServer.direct");
      String var6 = safeTr("selectServer.refresh");
      String var7 = safeTr("selectServer.delete");
      String var8 = safeTr("gui.cancel");
      String var9 = safeTr("gui.back");
      List<? extends class_364> var10 = var0.method_25396();
      if (var10 != null) {
         for (class_364 var12 : var10) {
            if (var12 instanceof class_7842 || var12 instanceof class_8019) {
               class_339 var18 = (class_339)var12;
               if (var18.method_46427() < 32) {
                  var18.field_22764 = false;
               }
            } else if (var12 instanceof class_4267 && cachedMpList == null) {
               cachedMpList = (class_4267)var12;
            } else if (var12 instanceof class_4185 var13) {
               var13.field_22764 = false;
               String var14 = var13.method_25369() == null ? "" : var13.method_25369().getString();
               String var15 = var14.toLowerCase(Locale.ROOT);
               if (mpJoinButton != null || !var14.equals(var2) && !var15.contains("join server")) {
                  if (mpAddButton != null || !var14.equals(var3) && !var15.contains("add server")) {
                     if (mpEditButton != null || !var14.equals(var4) && !var14.equalsIgnoreCase("Edit")) {
                        if (mpDirectButton != null || !var14.equals(var5) && !var15.contains("direct")) {
                           if (mpRefreshButton != null || !var14.equals(var6) && !var14.equalsIgnoreCase("Refresh")) {
                              if (mpDelButton != null || !var14.equals(var7) && !var14.equalsIgnoreCase("Delete")) {
                                 if (mpCancelButton == null
                                    && (var14.equals(var8) || var14.equals(var9) || var14.equalsIgnoreCase("Cancel") || var14.equalsIgnoreCase("Back"))) {
                                    mpCancelButton = var13;
                                 }
                              } else {
                                 mpDelButton = var13;
                              }
                           } else {
                              mpRefreshButton = var13;
                           }
                        } else {
                           mpDirectButton = var13;
                        }
                     } else {
                        mpEditButton = var13;
                     }
                  } else {
                     mpAddButton = var13;
                  }
               } else {
                  mpJoinButton = var13;
               }
            }
         }
      }

      if (cachedMpList != null) {
         int var16 = (int)L.centerX + 4;
         int var17 = (int)(L.centerY + 32.0F);
         int var19 = (int)L.centerW - 8;
         int var20 = Math.max(40, (int)(L.centerY + L.centerH - 6.0F) - var17);
         setListBounds(cachedMpList, var16, var17, var19, var20);
         recordPaneList(cachedMpList, var16, var17, var19, var20, 0);
         if (!mpSearchText.isEmpty()) {
            filterServerEntries(cachedMpList);
         }
      }
   }

   private static void initOptionsRoot(class_429 var0) {
      class_437 var1 = getFieldVal(F_OPT_PARENT, var0);
      if (var1 != null && classify(var1) == NebulaMenuRenderer.ScreenKind.NONE) {
         rootMenuParent = var1;
      }

      cachedDoneButton = null;
      String var2 = safeTr("options.sounds");
      String var3 = safeTr("options.video");
      String var4 = safeTr("options.controls");
      String var5 = safeTr("options.language");
      String var6 = safeTr("options.resourcepack");
      String var7 = safeTr("options.chat");
      String var8 = safeTr("options.accessibility");
      String var9 = safeTr("gui.done");
      String var10 = var0.method_25440() != null ? var0.method_25440().getString() : "";
      TEMP_WIDGETS.clear();
      class_339 var11 = null;
      class_339 var12 = getFieldVal(F_OPT_DIFF, var0);
      class_339 var13 = getFieldVal(F_OPT_LOCK, var0);
      List<? extends class_364> var14 = var0.method_25396();
      if (var14 != null) {
         for (class_364 var16 : var14) {
            if (var16 instanceof class_8130) {
               if (var16 instanceof class_339) {
                  ((class_339)var16).field_22764 = false;
               }
            } else if (var16 instanceof class_339 var17) {
               String var18 = var17.method_25369() == null ? "" : var17.method_25369().getString();
               if (!(var17 instanceof class_7842) && (!(var17 instanceof class_8019) || var17.method_46427() >= 32 && !var18.equals(var10))) {
                  if (var17 instanceof class_4185 var19) {
                     if (var18.equals(var3) || var18.equalsIgnoreCase("Video Settings...") || var18.equalsIgnoreCase("Video Settings")) {
                        cachedVideoButton = var19;
                        var19.field_22764 = false;
                        continue;
                     }

                     if (var18.equals(var9) || var18.equalsIgnoreCase("Done")) {
                        cachedDoneButton = var19;
                        var19.field_22764 = false;
                        continue;
                     }

                     if (var18.equals(var2)
                        || var18.equalsIgnoreCase("Music & Sounds...")
                        || var18.equals(var4)
                        || var18.equalsIgnoreCase("Controls...")
                        || var18.equals(var5)
                        || var18.equalsIgnoreCase("Language...")
                        || var18.equals(var6)
                        || var18.equalsIgnoreCase("Resource Packs...")
                        || var18.equals(var7)
                        || var18.equalsIgnoreCase("Chat Settings...")
                        || var18.equals(var8)
                        || var18.equalsIgnoreCase("Accessibility Settings...")) {
                        var19.field_22764 = false;
                        continue;
                     }
                  }

                  if (var17 != var13) {
                     if (var11 != null || !(var17 instanceof class_357) && !var18.toLowerCase(Locale.ROOT).contains("fov")) {
                        TEMP_WIDGETS.add(var17);
                     } else {
                        var11 = var17;
                     }
                  }
               } else {
                  var17.field_22764 = false;
               }
            }
         }
      }

      byte var32 = 8;
      int var33 = (int)L.optPaneX + var32;
      int var34 = Math.max(120, (int)L.optPaneW - var32 * 2);
      int var35 = (int)L.optPaneY + 8;
      int var36 = (int)(L.optPaneY + L.optPaneH - 8.0F);
      int var20 = TEMP_WIDGETS.size();
      int var21 = (var20 + 1) / 2;
      int var22 = Math.max(40, var36 - var35 - (var11 != null ? 24 : 0));
      int var23 = var21 > 0 ? Math.min(25, Math.max(17, var22 / var21)) : 24;
      int var24 = Math.min(20, Math.max(15, var23 - 3));
      if (var11 != null) {
         setWidgetBounds(var11, var33, var35, var34, var24);
         recordPaneWidget(var11, var33, var35, var34, var24, 1);
         var35 += var24 + 5;
      }

      byte var25 = 8;
      int var26 = Math.max(66, (var34 - var25) / 2);
      byte var27 = 0;

      for (int var28 = 0; var28 < var20; var28++) {
         class_339 var29 = TEMP_WIDGETS.get(var28);
         if (var29 == var12 && var13 != null && var13.field_22764) {
            if (var27 == 1) {
               var35 += var23;
               boolean var37 = false;
            }

            byte var38 = 20;
            int var31 = Math.max(56, var26 - var38 - 3);
            setWidgetBounds(var29, var33, var35, var31, var24);
            recordPaneWidget(var29, var33, var35, var31, var24, 1);
            setWidgetBounds(var13, var33 + var31 + 3, var35, var38, var24);
            recordPaneWidget(var13, var33 + var31 + 3, var35, var38, var24, 1);
            var27 = 1;
         } else {
            int var30 = var33 + var27 * (var26 + var25);
            setWidgetBounds(var29, var30, var35, var26, var24);
            recordPaneWidget(var29, var30, var35, var26, var24, 1);
            if (var27 == 1) {
               var27 = 0;
               var35 += var23;
            } else {
               var27 = 1;
            }
         }
      }

      TEMP_WIDGETS.clear();
   }

   private static void initOptionsSub(class_437 var0) {
      cachedDoneButton = null;
      String var1 = safeTr("gui.done");
      String var2 = var0.method_25440() != null ? var0.method_25440().getString() : "";
      class_350 var3 = null;
      class_342 var4 = null;
      class_521 var5 = null;
      class_521 var6 = null;
      TEMP_WIDGETS.clear();
      if (var0 instanceof class_5375) {
         var4 = getFieldVal(F_PACK_SEARCH, var0);
         cachedDoneButton = getFieldVal(F_PACK_DONE, var0);
         var5 = getFieldVal(F_PACK_AVAIL, var0);
         var6 = getFieldVal(F_PACK_SEL, var0);
      } else if (var0 instanceof class_426) {
         var4 = getFieldVal(F_LANG_SEARCH, var0);
         var3 = getFieldVal(F_LANG_LIST, var0);
      } else if (var0 instanceof class_6599) {
         var3 = getFieldVal(F_KEY_LIST, var0);
      } else if (var0 instanceof class_4667) {
         var3 = getFieldVal(F_GOPT_BODY, var0);
      }

      List<? extends class_364> var7 = var0.method_25396();
      if (var7 != null) {
         for (class_364 var9 : var7) {
            if (var9 instanceof class_8130) {
               if (var9 instanceof class_339) {
                  ((class_339)var9).field_22764 = false;
               }
            } else if (var9 instanceof class_342) {
               if (var4 == null) {
                  var4 = (class_342)var9;
               }
            } else if (var9 instanceof class_350) {
               if (var0 instanceof class_5375) {
                  if (var9 instanceof class_521) {
                     if (var5 == null && var9 != var6) {
                        var5 = (class_521)var9;
                     } else if (var6 == null && var9 != var5) {
                        var6 = (class_521)var9;
                     }
                  }
               } else if (var3 == null) {
                  var3 = (class_350)var9;
               }
            } else if (var9 instanceof class_7842 || var9 instanceof class_8019) {
               class_339 var26 = (class_339)var9;
               String var28 = var26.method_25369() == null ? "" : var26.method_25369().getString();
               if (var26.method_46427() >= 32 && !var28.equals(var2) && (!(var0 instanceof class_5375) || var26.method_46427() >= 48)) {
                  var26.field_22764 = false;
               } else {
                  var26.field_22764 = false;
               }
            } else if (var9 instanceof class_4185 var10) {
               String var11 = var10.method_25369() == null ? "" : var10.method_25369().getString();
               if (cachedDoneButton != null || !var11.equals(var1) && !var11.equalsIgnoreCase("Done")) {
                  if (var10 == cachedDoneButton) {
                     var10.field_22764 = false;
                  } else {
                     TEMP_WIDGETS.add(var10);
                  }
               } else {
                  cachedDoneButton = var10;
                  var10.field_22764 = false;
               }
            } else if (var9 instanceof class_339 && var9 != var4) {
               TEMP_WIDGETS.add((class_339)var9);
            }
         }
      }

      int var24 = (int)L.optPaneX + 4;
      int var25 = Math.max(120, (int)L.optPaneW - 8);
      int var27 = (int)L.optPaneY + 4;
      int var29 = (int)(L.optPaneY + L.optPaneH) - 4;
      if (var4 != null) {
         setWidgetBounds(var4, var24, var27, var25, 20);
         recordPaneWidget(var4, var24, var27, var25, 20, 1);
         var27 += 24;
      }

      int var12 = Math.max(40, var29 - var27);
      if (var0 instanceof class_5375) {
         byte var13 = 8;
         int var14 = Math.max(70, (var25 - var13) / 2);
         if (var5 != null) {
            setListBounds(var5, var24, var27, var14, var12);
            recordPaneList(var5, var24, var27, var14, var12, 1);
         }

         if (var6 != null) {
            setListBounds(var6, var24 + var14 + var13, var27, var14, var12);
            recordPaneList(var6, var24 + var14 + var13, var27, var14, var12, 1);
         }
      } else if (var3 != null) {
         setListBounds(var3, var24, var27, var25, var12);
         recordPaneList(var3, var24, var27, var25, var12, 1);
      }

      int var30 = TEMP_WIDGETS.size();
      if (var30 > 0) {
         int var31 = (int)L.optPaneX;
         int var15 = Math.max(120, (int)L.optPaneW);
         byte var16 = 6;
         int var17 = Math.min(160, Math.max(58, (var15 - var16 * (var30 - 1)) / var30));
         int var18 = var17 * var30 + var16 * (var30 - 1);
         int var19 = var31 + Math.max(0, (var15 - var18) / 2);
         int var20 = L.sh - 28;

         for (int var21 = 0; var21 < var30; var21++) {
            int var22 = var19 + var21 * (var17 + var16);
            class_339 var23 = TEMP_WIDGETS.get(var21);
            setWidgetBounds(var23, var22, var20, var17, 20);
            recordPaneWidget(var23, var22, var20, var17, 20, 2);
         }
      }

      TEMP_WIDGETS.clear();
   }

   public static void onBeforeRender(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      bgDrawnThisFrame = false;
      panesDrawnThisFrame = false;
      fgDrawnThisFrame = false;
      if (isActiveVanillaScreen(var0) && var1 != null) {
         NebulaMenuRenderer.ScreenKind var5 = classify(var0);
         activeScreenRef = new WeakReference<>(var0);
         activeKind = var5;
         latchPendingAnims();
         ensureScreenLayoutApplied(var0, var5);
         if (NebulaTitleScreenRenderer.isNebulaBackgroundActive()) {
            if (renderScreenBackground(var0, var1, var2, var3, var4)) {
               bgDrawnThisFrame = true;
            }

            renderScreenPanes(var0, var1, var2, var3, var4);
            panesDrawnThisFrame = true;
         }
      }
   }

   public static boolean onVanillaRenderBackgroundHead(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      if (!isActiveVanillaScreen(var0) || var1 == null) {
         return false;
      }

      if (!NebulaTitleScreenRenderer.isNebulaBackgroundActive()) {
         return false;
      }

      if (!bgDrawnThisFrame && renderScreenBackground(var0, var1, var2, var3, var4)) {
         bgDrawnThisFrame = true;
      }

      if (!panesDrawnThisFrame) {
         renderScreenPanes(var0, var1, var2, var3, var4);
         panesDrawnThisFrame = true;
      }

      return true;
   }

   public static void onVanillaRenderBackgroundTail(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      if (isActiveVanillaScreen(var0) && var1 != null) {
         if (!NebulaTitleScreenRenderer.isNebulaBackgroundActive()) {
            if (ThemeRenderer.isFoxGlass()) {
               var1.method_25296(0, 0, var0.field_22789, var0.field_22790, 1443434782, 1778847000);
               FoxCollabArt.renderSnowParticles(var1, var0.field_22789, var0.field_22790, 0.85F);
               FoxCollabArt.drawFoxCornerTail(var1, var0.field_22789, var0.field_22790, 0.85F);
            }

            if (!panesDrawnThisFrame) {
               renderScreenPanes(var0, var1, var2, var3, var4);
               panesDrawnThisFrame = true;
            }
         }
      }
   }

   public static void onAfterRender(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      if (isActiveVanillaScreen(var0) && var1 != null) {
         latchPendingAnims();
         NebulaMenuRenderer.ScreenKind var5 = classify(var0);
         computeLayout(var0.field_22789, var0.field_22790, var5, var0);
         UiTheme var6 = ThemeRenderer.getTheme();
         float var7 = animProgress(screenOpenNanos, 0.0F, 280.0F);
         float var8 = -12.0F * (1.0F - var7);
         if (!(var0 instanceof class_525) && var7 > 0.02F) {
            int var9 = var6 == UiTheme.FOX_GLASS
               ? Col.alpha(-16183010, 0.38F * var7)
               : (
                  NebulaTitleScreenRenderer.isNebulaBackgroundActive()
                     ? Col.alpha(Col.lerp(-16117732, ThemeRenderer.getPanelBg(), 0.72F), 0.96F * var7)
                     : Col.alpha(-16249836, 0.92F * var7)
               );
            int var10 = Math.max(0, Math.round(var8));
            int var11 = Math.max(0, Math.round(L.headerH + var8));
            if (var11 > var10) {
               var1.method_25294(0, var10, L.sw, var11, var9);
            }

            if (var6 == UiTheme.FOX_GLASS) {
               Gfx.gradientH(var1, 0.0F, var11, L.sw, 1.0F, Col.alpha(-285250790, var7), Col.alpha(-587662596, var7));
            } else {
               var1.method_25294(0, var11, L.sw, var11 + 1, Col.alpha(ThemeRenderer.getDividerColor(), 0.9F * var7));
            }
         }

         renderScreenForeground(var0, var1, var2, var3, var4);
         renderTopOverlay(var0, var1, var2, var3, var4);
         fgDrawnThisFrame = true;
      }
   }

   public static void onVanillaRenderWithTooltipTail(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      if (!fgDrawnThisFrame && isActiveVanillaScreen(var0) && var1 != null) {
         onAfterRender(var0, var1, var2, var3, var4);
      }
   }

   public static boolean renderScreenBackground(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      if (!isActiveVanillaScreen(var0) || var1 == null) {
         return false;
      }

      if (!NebulaTitleScreenRenderer.isNebulaBackgroundActive()) {
         return false;
      }

      Anim.frame();
      UiTheme var5 = ThemeRenderer.getTheme();
      class_310 var6 = class_310.method_1551();
      if (var6 != null && var6.field_1687 != null) {
         if (var5 == UiTheme.FOX_GLASS) {
            var1.method_25296(0, 0, var0.field_22789, var0.field_22790, 1476989214, 1778847258);
            FoxCollabArt.renderSnowParticles(var1, var0.field_22789, var0.field_22790, 0.88F);
            FoxCollabArt.drawFoxCornerTail(var1, var0.field_22789, var0.field_22790, 0.86F);
         } else {
            int var7 = Col.alpha(-16315630, 0.86F);
            int var8 = Col.alpha(Col.lerp(-15920094, ThemeRenderer.getAccent(), 0.08F), 0.9F);
            var1.method_25296(0, 0, var0.field_22789, var0.field_22790, var7, var8);
         }
      } else if (NebulaTitleScreenRenderer.isAmbientMusicActive()) {
         AmbientMusicBackground.render(var1, var0.field_22789, var0.field_22790, 1.0F);
         if (var5 == UiTheme.FOX_GLASS) {
            FoxCollabArt.renderSnowParticles(var1, var0.field_22789, var0.field_22790, 0.9F);
            FoxCollabArt.drawFoxCornerTail(var1, var0.field_22789, var0.field_22790, 0.88F);
         }
      } else {
         NebulaTitleScreenRenderer.drawThemeBackdrop(var1, var0.field_22789, var0.field_22790, 1.0F, var5);
      }

      return true;
   }

   public static void renderScreenPanes(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      if (isActiveVanillaScreen(var0) && var1 != null) {
         latchPendingAnims();
         NebulaMenuRenderer.ScreenKind var5 = classify(var0);
         Anim.frame();
         computeLayout(var0.field_22789, var0.field_22790, var5, var0);
         UiTheme var6 = ThemeRenderer.getTheme();
         float var7 = animProgress(screenOpenNanos, 0.0F, 280.0F);
         float var8 = animProgress(screenOpenNanos, 20.0F, 300.0F);
         float var9 = animProgress(screenOpenNanos, 45.0F, 300.0F);
         float var10 = animProgress(screenOpenNanos, 75.0F, 320.0F);
         float var11 = (var5 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var5 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) && optTabSwitchNanos != 0L
            ? animProgress(optTabSwitchNanos, 0.0F, 220.0F)
            : 1.0F;
         float var12 = -12.0F * (1.0F - var7);
         float var13 = -20.0F * (1.0F - var8);
         float var14 = 14.0F * (1.0F - var9);
         float var15 = 20.0F * (1.0F - var10);
         float var16 = 10.0F * (1.0F - var11);
         if (var7 > 0.02F) {
            int var17 = Math.max(0, Math.round(var12));
            int var18 = Math.max(0, Math.round(L.headerH + var12));
            if (var18 > var17) {
               if (var6 == UiTheme.FOX_GLASS) {
                  var1.method_25294(0, var17, L.sw, var18, Col.alpha(-16183010, 0.38F * var7));
               } else if (!NebulaTitleScreenRenderer.isNebulaBackgroundActive()) {
                  var1.method_25294(0, var17, L.sw, var18, Col.alpha(-16315630, 0.68F * var7));
               } else {
                  var1.method_25294(0, var17, L.sw, var18, Col.alpha(ThemeRenderer.getPanelBg(), 0.56F * var7));
               }
            }

            if (var6 == UiTheme.FOX_GLASS) {
               Gfx.gradientH(var1, 0.0F, var18, L.sw, 1.0F, Col.alpha(-285250790, var7), Col.alpha(-587662596, var7));
            } else {
               var1.method_25294(0, var18, L.sw, var18 + 1, Col.alpha(ThemeRenderer.getDividerColor(), 0.85F * var7));
            }
         }

         float var23 = ThemeRenderer.radius(10.0F, 3.0F);
         boolean var24 = var6 == UiTheme.FOX_GLASS;
         if (var5 != NebulaMenuRenderer.ScreenKind.SELECT_WORLD && var5 != NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
            if (var5 != NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT && var5 != NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) {
               if (var5 == NebulaMenuRenderer.ScreenKind.CHILD_FORM && var9 > 0.02F) {
                  float var19 = var0 instanceof class_525 ? Math.min(430.0F, L.sw - 24.0F) : Math.min(360.0F, L.sw - 24.0F);
                  float var20 = Math.max(120.0F, L.contentH - 8.0F);
                  float var21 = (L.sw - var19) * 0.5F;
                  float var22 = L.contentTop + 4.0F + var14;
                  ThemeRenderer.drawPanel(var1, var21, var22, var19, var20, ThemeRenderer.radius(14.0F, 4.0F), 0.92F * var9);
                  if (var24) {
                     FoxCollabArt.drawFoxPanelEars(var1, var21, var22, var19, 0.9F * var9);
                  }
               }
            } else {
               if (var8 > 0.02F) {
                  ThemeRenderer.drawGlassContainer(var1, L.sideX + var13, L.sideY, L.sideW, L.sideH, var23, 0.96F * var8);
                  if (var24) {
                     FoxCollabArt.drawFoxPanelEars(var1, L.sideX + var13, L.sideY, L.sideW, 0.92F * var8);
                  }
               }

               if (var10 > 0.02F) {
                  ThemeRenderer.drawGlassContainer(var1, L.optPaneX + var15, L.optPaneY, L.optPaneW, L.optPaneH, var23, 0.96F * var10);
                  if (var24) {
                     FoxCollabArt.drawFoxPanelEars(var1, L.optPaneX + var15, L.optPaneY, L.optPaneW, 0.92F * var10);
                  }
               }

               applyAnimatedPaneWidgets(0, 0, Math.round(var15), Math.round(var16));
            }
         } else {
            if (var8 > 0.02F) {
               ThemeRenderer.drawGlassContainer(var1, L.railX + var13, L.railY, L.railW, L.railH, var23, 0.96F * var8);
               if (var24) {
                  FoxCollabArt.drawFoxPanelEars(var1, L.railX + var13, L.railY, L.railW, 0.92F * var8);
               }
            }

            if (var9 > 0.02F) {
               ThemeRenderer.drawGlassContainer(var1, L.centerX, L.centerY + var14, L.centerW, L.centerH, var23, 0.96F * var9);
               if (var24) {
                  FoxCollabArt.drawFoxPanelEars(var1, L.centerX, L.centerY + var14, L.centerW, 0.92F * var9);
               }
            }

            if (var10 > 0.02F) {
               ThemeRenderer.drawGlassContainer(var1, L.rightX + var15, L.rightY, L.rightW, L.rightH, var23, 0.96F * var10);
               if (var24) {
                  FoxCollabArt.drawFoxPanelEars(var1, L.rightX + var15, L.rightY, L.rightW, 0.92F * var10);
               }
            }

            applyAnimatedPaneWidgets(0, Math.round(var14), Math.round(var15), 0);
         }

         if (var5 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD) {
            syncWorldCache((class_526)var0);
         }
      }
   }

   public static void renderScreenForeground(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      if (isActiveVanillaScreen(var0) && var1 != null) {
         NebulaMenuRenderer.ScreenKind var5 = classify(var0);
         computeLayout(var0.field_22789, var0.field_22790, var5, var0);
         UiTheme var6 = ThemeRenderer.getTheme();
         int var7 = paletteOpen ? -9999 : var2;
         int var8 = paletteOpen ? -9999 : var3;
         float var9 = animProgress(screenOpenNanos, 0.0F, 280.0F);
         float var10 = animProgress(screenOpenNanos, 20.0F, 300.0F);
         float var11 = animProgress(screenOpenNanos, 45.0F, 300.0F);
         float var12 = animProgress(screenOpenNanos, 75.0F, 320.0F);
         float var13 = -12.0F * (1.0F - var9);
         float var14 = -20.0F * (1.0F - var10);
         float var15 = 14.0F * (1.0F - var11);
         float var16 = 20.0F * (1.0F - var12);
         if (var9 > 0.02F) {
            drawHeaderBar(var0, var1, var7, var8, var5, var6, var13, var9);
         }

         if (var5 != NebulaMenuRenderer.ScreenKind.SELECT_WORLD && var5 != NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
            if (var5 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var5 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) {
               float var17 = optTabSwitchNanos != 0L ? animProgress(optTabSwitchNanos, 0.0F, 220.0F) : 1.0F;
               float var18 = var12 * var17;
               if (var18 < 0.985F) {
                  int var19 = (int)Math.floor(L.optPaneX + var16 + 1.0F);
                  int var20 = (int)Math.floor(L.optPaneY + 1.0F);
                  int var21 = (int)Math.ceil(L.optPaneX + var16 + L.optPaneW - 1.0F);
                  int var22 = (int)Math.ceil(L.optPaneY + L.optPaneH - 1.0F);
                  if (var21 > var19 && var22 > var20) {
                     int var23 = NebulaTitleScreenRenderer.isNebulaBackgroundActive() ? Col.lerp(-16117732, ThemeRenderer.getPanelBg(), 0.72F) : -16249836;
                     float var24 = (1.0F - var18) * (NebulaTitleScreenRenderer.isNebulaBackgroundActive() ? 0.78F : 0.65F);
                     var1.method_25294(var19, var20, var21, var22, Col.alpha(var23, var24));
                  }
               }

               if (var6 == UiTheme.FOX_GLASS && var12 > 0.02F) {
                  Gfx.roundGradient(
                     var1,
                     L.optPaneX + L.optPaneW - 7.5F + var16,
                     L.optPaneY + 8.0F,
                     2.5F,
                     Math.max(16.0F, L.optPaneH - 16.0F),
                     1.25F,
                     Col.alpha(-1996526822, var12),
                     Col.alpha(1928919804, var12)
                  );
               }

               if (var10 > 0.02F) {
                  drawStickySidebar(var0, var1, var7, var8, var6, var14, var10);
               }
            }
         } else {
            if (var10 > 0.02F) {
               drawLeftRail(var0, var1, var7, var8, var5, var6, var14, var10);
            }

            if (var5 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
               if (var11 > 0.02F) {
                  drawMultiplayerSearchBox(var1, var7, var8, var6, var15, var11);
               }

               if (var12 > 0.02F) {
                  drawMultiplayerInspector((class_500)var0, var1, var7, var8, var6, var16, var12);
               }
            } else if (var12 > 0.02F) {
               drawSingleplayerInspector((class_526)var0, var1, var7, var8, var6, var16, var12);
            }

            if (var6 == UiTheme.FOX_GLASS && var11 > 0.02F) {
               Gfx.roundGradient(
                  var1,
                  L.centerX + L.centerW - 7.5F,
                  L.centerY + 8.0F + var15,
                  2.5F,
                  Math.max(16.0F, L.centerH - 16.0F),
                  1.25F,
                  Col.alpha(-1996526822, var11),
                  Col.alpha(1928919804, var11)
               );
            }
         }
      }
   }

   public static void renderTopOverlay(class_437 var0, class_332 var1, int var2, int var3, float var4) {
      paletteAnim = Anim.approach(paletteAnim, paletteOpen ? 1.0F : 0.0F, 16.0F);
      if ((paletteOpen || !(paletteAnim <= 0.015F)) && isActiveVanillaScreen(var0) && var1 != null) {
         computeLayout(var0.field_22789, var0.field_22790, classify(var0), var0);
         drawCommandPalette(var1, var2, var3, ThemeRenderer.getTheme(), easeOutQuint(paletteAnim));
      }
   }

   private static void drawHeaderBar(class_437 var0, class_332 var1, int var2, int var3, NebulaMenuRenderer.ScreenKind var4, UiTheme var5, float var6, float var7) {
      var1.method_44379(0, 0, L.sw, (int)L.headerH + 4);

      try {
         int var8 = ThemeRenderer.getAccent();
         int var9 = ThemeRenderer.getTextPrimary();
         if (!(var0 instanceof class_525)) {
            String var10 = screenTitleLabel(var0, var4);
            Gfx.text(var1, "ZYMU", Ui.FB, 10.0F, 11.5F + var6, 7.2F, Col.alpha(var8, var7));
            Gfx.rect(var1, 36.0F, 10.0F + var6, 1.0F, 12.0F, Col.alpha(ThemeRenderer.getDividerColor(), var7));
            float var11 = 0.0F;
            if (var5 == UiTheme.FOX_GLASS) {
               float var12 = FoxCollabArt.measureCollabBadgeW("Nebula × Ozy");
               if (L.jumpX - 48.0F - var12 > 76.0F) {
                  FoxCollabArt.drawCollabBadge(var1, L.jumpX - var12 - 8.0F, 8.5F + var6, 14.5F, "Nebula × Ozy", var7);
                  var11 = var12 + 14.0F;
               }
            }

            float var21 = Math.max(60.0F, L.jumpX - 48.0F - var11);
            Gfx.text(var1, Gfx.ellipsize(var10, Ui.FB, 8.2F, var21), Ui.FB, 43.0F, 11.0F + var6, 8.2F, Col.alpha(var9, var7));
         }

         boolean var19 = Ui.inside(var2, var3, L.jumpX, L.jumpY + var6, L.jumpW, L.jumpH);
         jumpHoverAnim = Anim.approach(jumpHoverAnim, var19 ? 1.0F : 0.0F, 14.0F);
         ThemeRenderer.drawPill(var1, L.jumpX, L.jumpY + var6, L.jumpW, L.jumpH, ThemeRenderer.radius(8.5F, 2.5F), paletteOpen, var19, 0.96F * var7);
         String var20 = var0 instanceof class_525 ? "Jump" : "Search / Jump";
         int var22 = paletteOpen ? ThemeRenderer.getOnAccentText() : Col.lerp(var9, var8, jumpHoverAnim * 0.45F);
         Gfx.textCentered(var1, var20, Ui.FB, L.jumpX + L.jumpW * 0.5F, L.jumpY + var6 + 6.5F, 6.4F, Col.alpha(var22, var7));
         boolean var13 = Ui.inside(var2, var3, L.bgX, L.bgY + var6, L.bgW, L.bgH);
         bgHoverAnim = Anim.approach(bgHoverAnim, var13 ? 1.0F : 0.0F, 14.0F);
         ThemeRenderer.drawPill(var1, L.bgX, L.bgY + var6, L.bgW, L.bgH, ThemeRenderer.radius(8.5F, 2.5F), false, var13, 0.96F * var7);
         String var14 = NebulaTitleScreenRenderer.getBgPillLabel();
         int var15 = Col.lerp(var9, var8, bgHoverAnim * 0.45F);
         Gfx.textCentered(var1, var14, Ui.FB, L.bgX + L.bgW * 0.5F, L.bgY + var6 + 6.5F, 6.2F, Col.alpha(var15, var7));
      } finally {
         var1.method_44380();
      }
   }

   private static String screenTitleLabel(class_437 var0, NebulaMenuRenderer.ScreenKind var1) {
      if (var1 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD) {
         return "SINGLEPLAYER";
      } else if (var1 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
         return "MULTIPLAYER";
      } else if (var0 instanceof class_524) {
         return "EDIT WORLD";
      } else if (var0 instanceof class_422) {
         return "ADD SERVER";
      } else if (var0 instanceof class_420) {
         return "DIRECT CONNECT";
      } else if (var0 instanceof class_429) {
         return "OPTIONS  /  GENERAL";
      } else if (var0 instanceof class_446) {
         return "OPTIONS  /  VIDEO";
      } else if (var0 instanceof class_443) {
         return "OPTIONS  /  AUDIO";
      } else if (var0 instanceof class_458) {
         return "OPTIONS  /  CONTROLS";
      } else if (var0 instanceof class_6599) {
         return "OPTIONS  /  KEYBINDS";
      } else if (var0 instanceof class_4288) {
         return "OPTIONS  /  MOUSE";
      } else if (var0 instanceof class_426) {
         return "OPTIONS  /  LANGUAGE";
      } else if (var0 instanceof class_5375) {
         return "OPTIONS  /  RESOURCE PACKS";
      } else if (var0 instanceof class_404) {
         return "OPTIONS  /  CHAT";
      } else if (var0 instanceof class_4189) {
         return "OPTIONS  /  ACCESSIBILITY";
      } else {
         return var0.method_25440() != null ? var0.method_25440().getString().toUpperCase(Locale.ROOT) : "OPTIONS";
      }
   }

   private static void drawLeftRail(class_437 var0, class_332 var1, int var2, int var3, NebulaMenuRenderer.ScreenKind var4, UiTheme var5, float var6, float var7) {
      float var8 = 5.0F;
      float var9 = L.railW - var8 * 2.0F;
      float var10 = 34.0F;
      int var11 = ThemeRenderer.getAccent();
      int var12 = ThemeRenderer.getTextPrimary();
      int var13 = ThemeRenderer.getTextMuted();
      var1.method_44379((int)Math.floor(L.railX + var6), (int)Math.floor(L.railY), (int)Math.ceil(L.railX + var6 + L.railW), (int)Math.ceil(L.railY + L.railH));

      try {
         int var14 = var4 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD ? 0 : (var4 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER ? 1 : -1);

         for (int var15 = 0; var15 < 2; var15++) {
            float var16 = animProgress(screenOpenNanos, 20.0F + var15 * 22.0F, 290.0F);
            if (!(var16 <= 0.02F)) {
               float var17 = -20.0F * (1.0F - var16);
               float var18 = L.railX + var17 + var8;
               float var19 = L.railY + 8.0F + var15 * (var10 + 5.0F);
               boolean var20 = var15 == var14;
               boolean var21 = Ui.inside(var2, var3, var18, var19, var9, var10);
               RAIL_HOVER[var15] = Anim.approach(RAIL_HOVER[var15], var21 ? 1.0F : 0.0F, 14.0F);
               ThemeRenderer.drawGlassRowCard(var1, var18, var19, var9, var10, ThemeRenderer.radius(7.0F, 2.5F), var20, var21, var11, 0.96F * var16);
               if (!var20 && RAIL_HOVER[var15] > 0.02F) {
                  float var22 = Math.max(6.0F, (var10 - 12.0F) * RAIL_HOVER[var15]);
                  Gfx.round(var1, var18 + 1.0F, var19 + (var10 - var22) * 0.5F, 2.0F, var22, 1.0F, Col.alpha(var11, 0.55F * RAIL_HOVER[var15] * var16));
               }

               int var34 = Col.lerp(var13, var12, RAIL_HOVER[var15]);
               int var23 = var20 ? var11 : Col.lerp(var34, var11, RAIL_HOVER[var15] * 0.4F);
               Icons.draw(var1, var15 == 0 ? "play" : "source", var18 + var9 * 0.5F, var19 + 11.5F, 9.0F, Col.alpha(var23, var16));
               Gfx.textCentered(var1, var15 == 0 ? "Single" : "Multi", Ui.FB, var18 + var9 * 0.5F, var19 + 21.0F, 6.2F, Col.alpha(var20 ? var12 : var34, var16));
            }
         }

         if (var14 >= 0) {
            float var27 = L.railY + 8.0F + var14 * (var10 + 5.0F) + 5.0F;
            if (!(railActiveBarY < 0.0F) && !(Math.abs(railActiveBarY - var27) > L.railH)) {
               railActiveBarY = Anim.approach(railActiveBarY, var27, 15.0F);
            } else {
               railActiveBarY = var27;
            }

            Gfx.round(var1, L.railX + var6 + var8 + 1.0F, railActiveBarY, 2.0F, var10 - 10.0F, 1.0F, Col.alpha(var11, var7));
         }

         float var28 = animProgress(screenOpenNanos, 64.0F, 290.0F);
         if (var28 > 0.02F) {
            float var29 = L.railX + -20.0F * (1.0F - var28) + var8;
            float var30 = 24.0F;
            float var31 = L.railY + L.railH - var30 - 6.0F;
            boolean var32 = Ui.inside(var2, var3, var29, var31, var9, var30);
            RAIL_HOVER[2] = Anim.approach(RAIL_HOVER[2], var32 ? 1.0F : 0.0F, 14.0F);
            ThemeRenderer.drawPill(var1, var29, var31, var9, var30, ThemeRenderer.radius(6.0F, 2.5F), false, var32, 0.96F * var28);
            int var33 = Col.lerp(var12, var11, RAIL_HOVER[2] * 0.45F);
            Gfx.textCentered(var1, "Back", Ui.FB, var29 + var9 * 0.5F, var31 + 8.0F, 6.8F, Col.alpha(var33, var28));
         }
      } finally {
         var1.method_44380();
      }
   }

   private static void drawMultiplayerSearchBox(class_332 var0, int var1, int var2, UiTheme var3, float var4, float var5) {
      int var6 = (int)L.mpSearchX;
      int var7 = (int)(L.mpSearchY + var4);
      int var8 = (int)L.mpSearchW;
      int var9 = (int)L.mpSearchH;
      var0.method_44379(
         (int)Math.floor(L.centerX), (int)Math.floor(L.centerY + var4), (int)Math.ceil(L.centerX + L.centerW), (int)Math.ceil(L.centerY + var4 + L.centerH)
      );

      try {
         int var12 = ThemeRenderer.getAccent();
         int var10;
         int var11;
         if (var3 == UiTheme.TERMINAL) {
            var10 = -335345659;
            var11 = mpSearchFocused ? var12 : ThemeRenderer.getBorder();
         } else {
            var10 = ThemeRenderer.getInputBg();
            var11 = mpSearchFocused ? var12 : ThemeRenderer.getBorder();
         }

         int var13 = Col.alpha(var10, var5);
         int var14 = Col.alpha(var11, var5);
         var0.method_25294(var6 + 1, var7 + 1, var6 + var8 - 1, var7 + var9 - 1, var13);
         var0.method_25294(var6 + 1, var7, var6 + var8 - 1, var7 + 1, var14);
         var0.method_25294(var6 + 1, var7 + var9 - 1, var6 + var8 - 1, var7 + var9, var14);
         var0.method_25294(var6, var7 + 1, var6 + 1, var7 + var9 - 1, var14);
         var0.method_25294(var6 + var8 - 1, var7 + 1, var6 + var8, var7 + var9 - 1, var14);
         if (mpSearchFocused && var8 > 8) {
            var0.method_25294(var6 + 2, var7 + var9 - 2, var6 + var8 - 2, var7 + var9 - 1, Col.alpha(var12, var5));
         }

         String var15 = mpSearchText.isEmpty() ? (mpSearchFocused ? "|" : "Search servers...") : (mpSearchFocused ? mpSearchText + "|" : mpSearchText);
         int var16 = mpSearchText.isEmpty() && !mpSearchFocused ? ThemeRenderer.getTextMuted() : ThemeRenderer.getTextPrimary();
         Gfx.text(
            var0, Gfx.ellipsize(var15, Ui.F, 7.2F, L.mpSearchW - 14.0F), Ui.F, L.mpSearchX + 7.0F, L.mpSearchY + var4 + 6.0F, 7.2F, Col.alpha(var16, var5)
         );
      } finally {
         var0.method_44380();
      }
   }

   private static float updateInspectorTransition(String var0) {
      String var1 = var0 != null ? var0 : "";
      if (lastInspectorKey == null) {
         lastInspectorKey = var1;
         inspectorSwitchNanos = 0L;
         return 1.0F;
      }

      if (!var1.equals(lastInspectorKey)) {
         lastInspectorKey = var1;
         inspectorSwitchNanos = System.nanoTime();
      }

      return inspectorSwitchNanos > 0L ? animProgress(inspectorSwitchNanos, 0.0F, 210.0F) : 1.0F;
   }

   private static void drawSingleplayerInspector(class_526 var0, class_332 var1, int var2, int var3, UiTheme var4, float var5, float var6) {
      class_4272 var7 = getSelectedWorldEntry(var0);
      class_34 var8 = var7 != null ? getFieldVal(F_WORLD_LEVEL, var7) : null;
      String var9 = var7 != null && var8 != null ? "W:" + var8.method_248() : "W:NONE";
      float var10 = updateInspectorTransition(var9);
      float var11 = 9.0F * (1.0F - var10);
      float var12 = var6 * var10;
      float var13 = 9.0F;
      float var14 = L.rightX + var5 + var13;
      float var15 = L.rightY + var13 + var11;
      float var16 = L.rightW - var13 * 2.0F;
      var1.method_44379(
         (int)Math.floor(L.rightX + var5), (int)Math.floor(L.rightY), (int)Math.ceil(L.rightX + var5 + L.rightW), (int)Math.ceil(L.rightY + L.rightH)
      );

      try {
         if (var12 > 0.02F) {
            var1.method_44379(
               (int)Math.floor(L.rightX + var5 + 2.0F),
               (int)Math.floor(L.rightY + 2.0F),
               (int)Math.ceil(L.rightX + var5 + L.rightW - 2.0F),
               (int)Math.floor(L.primaryBtnY - 3.0F)
            );

            try {
               if (var7 != null && var8 != null) {
                  float var38 = 38.0F;
                  ThemeRenderer.drawCard(var1, var14, var15, var38, var38, ThemeRenderer.radius(7.0F, 2.0F), false, 0.9F * var12);
                  class_8573 var18 = getFieldVal(F_WORLD_ICON, var7);
                  class_2960 var19 = var18 != null ? var18.method_52201() : null;
                  if (var19 != null) {
                     Gfx.image(var1, var19, 64, 64, var14 + 2.0F, var15 + 2.0F, var38 - 4.0F, var38 - 4.0F, Col.alpha(-1, var12));
                  }

                  float var20 = var14 + var38 + 8.0F;
                  float var21 = Math.max(40.0F, var16 - var38 - 8.0F);
                  int var22 = ThemeRenderer.getTextPrimary();
                  int var23 = ThemeRenderer.getTextMuted();
                  int var24 = ThemeRenderer.getAccent();
                  String var25 = safeWorldName(var8);
                  Gfx.text(var1, Gfx.ellipsize(var25, Ui.FB, 8.6F, var21), Ui.FB, var20, var15 + 3.0F, 8.6F, Col.alpha(var22, var12));
                  String var26 = var8.method_257() ? "Hardcore" : (var8.method_247() != null ? var8.method_247().method_8383().getString() : "Survival");
                  if (var8.method_259()) {
                     var26 = var26 + " • Cheats";
                  }

                  Gfx.text(var1, Gfx.ellipsize(var26, Ui.F, 6.8F, var21), Ui.F, var20, var15 + 15.0F, 6.8F, Col.alpha(var24, var12));
                  String var27 = safeWorldVersion(var8);
                  if (var27.isEmpty()) {
                     var27 = "1.21.11";
                  }

                  Gfx.text(var1, Gfx.ellipsize("MC " + var27, Ui.F, 6.4F, var21), Ui.F, var20, var15 + 25.5F, 6.4F, Col.alpha(var23, var12));
                  float var28 = var15 + var38 + 8.0F;
                  float var29 = Math.max(26.0F, L.primaryBtnY - 8.0F - (L.rightY + var13 + var38 + 8.0F));
                  ThemeRenderer.drawCard(var1, var14, var28, var16, var29, ThemeRenderer.radius(7.0F, 2.0F), false, 0.72F * var12);
                  Gfx.text(
                     var1,
                     "Folder: " + Gfx.ellipsize(var8.method_248(), Ui.F, 6.5F, var16 - 12.0F),
                     Ui.F,
                     var14 + 6.0F,
                     var28 + 6.0F,
                     6.5F,
                     Col.alpha(var23, var12)
                  );
                  if (var29 >= 38.0F) {
                     Gfx.text(var1, "Played: " + formatLastPlayed(var8.method_249()), Ui.F, var14 + 6.0F, var28 + 17.0F, 6.5F, Col.alpha(var22, var12));
                  }

                  if (var29 >= 52.0F && var8.method_27429() != null) {
                     Gfx.text(
                        var1,
                        Gfx.ellipsize(var8.method_27429().getString(), Ui.F, 6.2F, var16 - 12.0F),
                        Ui.F,
                        var14 + 6.0F,
                        var28 + 28.0F,
                        6.2F,
                        Col.alpha(var23, var12)
                     );
                  }
               } else {
                  float var17 = L.rightX + var5 + L.rightW * 0.5F;
                  Gfx.textCentered(var1, "Select a World", Ui.FB, var17, L.rightY + var11 + 42.0F, 8.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var12));
                  Gfx.textCentered(
                     var1, "Tap a world row to inspect", Ui.F, var17, L.rightY + var11 + 55.0F, 6.6F, Col.alpha(ThemeRenderer.getTextMuted(), var12)
                  );
               }
            } finally {
               var1.method_44380();
            }
         }

         boolean var39 = var8 != null && var8.method_54552();
         float var40 = L.primaryBtnX + var5;
         boolean var41 = var39 && Ui.inside(var2, var3, var40, L.primaryBtnY, L.primaryBtnW, L.primaryBtnH);
         primaryHoverAnim = Anim.approach(primaryHoverAnim, var41 ? 1.0F : 0.0F, 14.0F);
         primaryPressAnim = Anim.approach(primaryPressAnim, pressedControl == 1 && var39 && var41 ? 1.5F : 0.0F, 28.0F);
         ThemeRenderer.drawGlassActionPill(
            var1,
            var40,
            L.primaryBtnY + primaryPressAnim,
            L.primaryBtnW,
            L.primaryBtnH,
            ThemeRenderer.radius(8.0F, 2.5F),
            var39,
            var41,
            false,
            ThemeRenderer.getAccent(),
            (var39 ? 0.98F : 0.45F) * var6
         );
         Gfx.textCentered(
            var1,
            "PLAY WORLD",
            Ui.FB,
            var40 + L.primaryBtnW * 0.5F,
            L.primaryBtnY + primaryPressAnim + 9.0F,
            7.6F,
            Col.alpha(var39 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted(), var6)
         );
         boolean var42 = var8 != null && var8.method_54553();
         boolean var43 = var8 != null && var8.method_54554();
         boolean var44 = var8 != null && var8.method_54555();
         drawSecondaryThumbBtn(var1, 0, "New", true, false, var2, var3, var4, var5, var6);
         drawSecondaryThumbBtn(var1, 1, "Edit", var42, false, var2, var3, var4, var5, var6);
         drawSecondaryThumbBtn(var1, 2, "Re-Create", var43, false, var2, var3, var4, var5, var6);
         drawSecondaryThumbBtn(var1, 3, "Delete", var44, true, var2, var3, var4, var5, var6);
      } finally {
         var1.method_44380();
      }
   }

   private static void drawMultiplayerInspector(class_500 var0, class_332 var1, int var2, int var3, UiTheme var4, float var5, float var6) {
      class_4267 var7 = getMultiplayerList(var0);
      class_504 var8 = var7 != null ? (class_504)var7.method_25334() : null;
      class_642 var9 = var8 instanceof class_4270 ? getFieldVal(F_SRV_INFO, var8) : null;
      class_1131 var10 = var8 instanceof class_4269 ? getFieldVal(F_LAN_INFO, var8) : null;
      String var11 = var9 != null
         ? "S:" + (var9.field_3761 != null ? var9.field_3761 : var9.field_3752)
         : (var10 != null ? "L:" + var10.method_4812() : "S:NONE");
      float var12 = updateInspectorTransition(var11);
      float var13 = 9.0F * (1.0F - var12);
      float var14 = var6 * var12;
      float var15 = 9.0F;
      float var16 = L.rightX + var5 + var15;
      float var17 = L.rightY + var15 + var13;
      float var18 = L.rightW - var15 * 2.0F;
      var1.method_44379(
         (int)Math.floor(L.rightX + var5), (int)Math.floor(L.rightY), (int)Math.ceil(L.rightX + var5 + L.rightW), (int)Math.ceil(L.rightY + L.rightH)
      );

      try {
         if (var14 > 0.02F) {
            var1.method_44379(
               (int)Math.floor(L.rightX + var5 + 2.0F),
               (int)Math.floor(L.rightY + 2.0F),
               (int)Math.ceil(L.rightX + var5 + L.rightW - 2.0F),
               (int)Math.floor(L.primaryBtnY - 3.0F)
            );

            try {
               if (var9 != null) {
                  float var43 = 38.0F;
                  ThemeRenderer.drawCard(var1, var16, var17, var43, var43, ThemeRenderer.radius(7.0F, 2.0F), false, 0.9F * var14);
                  class_8573 var45 = getFieldVal(F_SRV_ICON, var8);
                  class_2960 var47 = var45 != null ? var45.method_52201() : null;
                  if (var47 != null) {
                     Gfx.image(var1, var47, 64, 64, var16 + 2.0F, var17 + 2.0F, var43 - 4.0F, var43 - 4.0F, Col.alpha(-1, var14));
                  }

                  float var22 = var16 + var43 + 8.0F;
                  float var23 = Math.max(40.0F, var18 - var43 - 8.0F);
                  int var24 = ThemeRenderer.getTextPrimary();
                  int var25 = ThemeRenderer.getTextMuted();
                  int var26 = ThemeRenderer.getAccent();
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var9.field_3752 != null ? var9.field_3752 : "Server", Ui.FB, 8.6F, var23),
                     Ui.FB,
                     var22,
                     var17 + 3.0F,
                     8.6F,
                     Col.alpha(var24, var14)
                  );
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var9.field_3761 != null ? var9.field_3761 : "", Ui.F, 6.5F, var23),
                     Ui.F,
                     var22,
                     var17 + 15.0F,
                     6.5F,
                     Col.alpha(var25, var14)
                  );
                  int var27 = serverStatusColor(var9);
                  Gfx.circle(var1, var22 + 3.0F, var17 + 28.0F, 2.5F, Col.alpha(var27, var14));
                  String var28 = serverStatusSummary(var9);
                  Gfx.text(var1, Gfx.ellipsize(var28, Ui.F, 6.4F, var23 - 9.0F), Ui.F, var22 + 8.5F, var17 + 25.0F, 6.4F, Col.alpha(var27, var14));
                  float var29 = var17 + var43 + 8.0F;
                  float var30 = Math.max(26.0F, L.primaryBtnY - 8.0F - (L.rightY + var15 + var43 + 8.0F));
                  ThemeRenderer.drawCard(var1, var16, var29, var18, var30, ThemeRenderer.radius(7.0F, 2.0F), false, 0.72F * var14);
                  String var31 = var9.field_3757 != null ? var9.field_3757.getString() : "Pinging server...";
                  List var32 = Ui.wrap(var31, Ui.F, 6.4F, var18 - 12.0F);
                  int var33 = Math.max(1, (int)((var30 - 10.0F) / 9.5F));

                  for (int var34 = 0; var34 < Math.min(var32.size(), var33); var34++) {
                     Gfx.text(var1, (String)var32.get(var34), Ui.F, var16 + 6.0F, var29 + 6.0F + var34 * 9.5F, 6.4F, Col.alpha(var24, var14));
                  }
               } else if (var10 != null) {
                  Gfx.text(
                     var1,
                     Gfx.ellipsize(var10.method_4813(), Ui.FB, 8.4F, var18),
                     Ui.FB,
                     var16,
                     var17 + 4.0F,
                     8.4F,
                     Col.alpha(ThemeRenderer.getTextPrimary(), var14)
                  );
                  Gfx.text(var1, "LAN World • " + var10.method_4812(), Ui.F, var16, var17 + 18.0F, 6.6F, Col.alpha(ThemeRenderer.getAccent(), var14));
               } else {
                  float var19 = L.rightX + var5 + L.rightW * 0.5F;
                  float var20 = Math.max(60.0F, L.rightW - 16.0F);
                  float var21 = L.rightY + var13 + 40.0F;
                  Gfx.textCentered(var1, "Select a Server", Ui.FB, var19, var21, 8.4F, Col.alpha(ThemeRenderer.getTextPrimary(), var14));
                  Gfx.textCentered(
                     var1,
                     Gfx.ellipsize("Select a server from the list", Ui.F, 6.6F, var20),
                     Ui.F,
                     var19,
                     var21 + 13.5F,
                     6.6F,
                     Col.alpha(ThemeRenderer.getTextMuted(), var14)
                  );
                  Gfx.textCentered(
                     var1,
                     Gfx.ellipsize("to inspect status & latency", Ui.F, 6.6F, var20),
                     Ui.F,
                     var19,
                     var21 + 23.0F,
                     6.6F,
                     Col.alpha(ThemeRenderer.getTextMuted(), var14)
                  );
               }
            } finally {
               var1.method_44380();
            }
         }

         boolean var44 = var9 != null || var10 != null;
         float var46 = L.primaryBtnX + var5;
         boolean var48 = var44 && Ui.inside(var2, var3, var46, L.primaryBtnY, L.primaryBtnW, L.primaryBtnH);
         primaryHoverAnim = Anim.approach(primaryHoverAnim, var48 ? 1.0F : 0.0F, 14.0F);
         primaryPressAnim = Anim.approach(primaryPressAnim, pressedControl == 1 && var44 && var48 ? 1.5F : 0.0F, 28.0F);
         ThemeRenderer.drawGlassActionPill(
            var1,
            var46,
            L.primaryBtnY + primaryPressAnim,
            L.primaryBtnW,
            L.primaryBtnH,
            ThemeRenderer.radius(8.0F, 2.5F),
            var44,
            var48,
            false,
            ThemeRenderer.getAccent(),
            (var44 ? 0.98F : 0.45F) * var6
         );
         Gfx.textCentered(
            var1,
            "JOIN SERVER",
            Ui.FB,
            var46 + L.primaryBtnW * 0.5F,
            L.primaryBtnY + primaryPressAnim + 9.0F,
            7.6F,
            Col.alpha(var44 ? ThemeRenderer.getOnAccentText() : ThemeRenderer.getTextMuted(), var6)
         );
         boolean var49 = var9 != null;
         drawSecondaryThumbBtn(var1, 0, "Add", true, false, var2, var3, var4, var5, var6);
         drawSecondaryThumbBtn(var1, 1, "Edit", var49, false, var2, var3, var4, var5, var6);
         drawSecondaryThumbBtn(var1, 2, "Direct", true, false, var2, var3, var4, var5, var6);
         drawSecondaryThumbBtn(var1, 3, "Refresh / Del", true, false, var2, var3, var4, var5, var6);
      } finally {
         var1.method_44380();
      }
   }

   private static void drawSecondaryThumbBtn(
      class_332 var0, int var1, String var2, boolean var3, boolean var4, int var5, int var6, UiTheme var7, float var8, float var9
   ) {
      int var10 = var1 % 2;
      int var11 = var1 / 2;
      float var12 = L.primaryBtnX + var8 + var10 * (L.secBtnW + L.secGap);
      float var13 = L.secStartY + var11 * (L.secBtnH + L.secGap);
      int var14 = ThemeRenderer.getAccent();
      int var15 = ThemeRenderer.getTextPrimary();
      int var16 = ThemeRenderer.getTextMuted();
      if (activeKind == NebulaMenuRenderer.ScreenKind.MULTIPLAYER && var1 == 3) {
         float var23 = (L.secBtnW - 3.0F) * 0.5F;
         boolean var24 = Ui.inside(var5, var6, var12, var13, var23, L.secBtnH);
         SEC_HOVER[3] = Anim.approach(SEC_HOVER[3], var24 ? 1.0F : 0.0F, 14.0F);
         ThemeRenderer.drawGlassActionPill(var0, var12, var13, var23, L.secBtnH, ThemeRenderer.radius(5.0F, 2.0F), false, var24, false, var14, 0.95F * var9);
         Gfx.textCentered(var0, "Ref", Ui.FB, var12 + var23 * 0.5F, var13 + 6.5F, 6.2F, Col.alpha(Col.lerp(var15, var14, SEC_HOVER[3] * 0.45F), var9));
         boolean var19 = false;
         class_437 var20 = activeScreenRef.get();
         if (var20 instanceof class_500) {
            class_4267 var21 = getMultiplayerList((class_500)var20);
            var19 = var21 != null && var21.method_25334() instanceof class_4270;
         }

         float var25 = var12 + var23 + 3.0F;
         boolean var22 = var19 && Ui.inside(var5, var6, var25, var13, var23, L.secBtnH);
         SEC_HOVER[4] = Anim.approach(SEC_HOVER[4], var22 ? 1.0F : 0.0F, 14.0F);
         ThemeRenderer.drawGlassActionPill(
            var0, var25, var13, var23, L.secBtnH, ThemeRenderer.radius(5.0F, 2.0F), false, var22, var19, var14, (var19 ? 0.95F : 0.45F) * var9
         );
         Gfx.textCentered(var0, "Del", Ui.FB, var25 + var23 * 0.5F, var13 + 6.5F, 6.2F, Col.alpha(var19 ? -219739 : var16, var9));
      } else {
         boolean var17 = var3 && Ui.inside(var5, var6, var12, var13, L.secBtnW, L.secBtnH);
         SEC_HOVER[var1] = Anim.approach(SEC_HOVER[var1], var17 ? 1.0F : 0.0F, 14.0F);
         ThemeRenderer.drawGlassActionPill(
            var0, var12, var13, L.secBtnW, L.secBtnH, ThemeRenderer.radius(5.0F, 2.0F), false, var17, var4 && var3, var14, (var3 ? 0.95F : 0.45F) * var9
         );
         int var18 = !var3 ? var16 : (var4 ? -219739 : Col.lerp(var15, var14, SEC_HOVER[var1] * 0.4F));
         Gfx.textCentered(var0, var2, Ui.FB, var12 + L.secBtnW * 0.5F, var13 + 6.5F, 6.4F, Col.alpha(var18, var9));
      }
   }

   private static void drawStickySidebar(class_437 var0, class_332 var1, int var2, int var3, UiTheme var4, float var5, float var6) {
      int var7 = ThemeRenderer.getAccent();
      int var8 = ThemeRenderer.getTextPrimary();
      int var9 = ThemeRenderer.getTextMuted();
      var1.method_44379((int)Math.floor(L.sideX + var5), (int)Math.floor(L.sideY), (int)Math.ceil(L.sideX + var5 + L.sideW), (int)Math.ceil(L.sideY + L.sideH));

      try {
         Gfx.text(var1, "CATEGORIES", Ui.FB, L.sideX + var5 + 8.0F, L.sideY + 6.0F, 6.0F, Col.alpha(var9, var6));
         int var10 = activeCategoryIndex(var0);
         float var11 = L.sideW - 12.0F;
         float var12 = L.sideY + 18.0F;

         for (int var13 = 0; var13 < SIDEBAR_LABELS.length; var13++) {
            float var14 = animProgress(screenOpenNanos, 20.0F + var13 * 12.0F, 290.0F);
            if (!(var14 <= 0.02F)) {
               float var15 = L.sideX + -20.0F * (1.0F - var14) + 6.0F;
               float var16 = var12 + var13 * (L.sideItemH + 2.0F);
               boolean var17 = var13 == var10;
               boolean var18 = Ui.inside(var2, var3, var15, var16, var11, L.sideItemH);
               SIDE_HOVER[var13] = Anim.approach(SIDE_HOVER[var13], var18 ? 1.0F : 0.0F, 14.0F);
               SIDE_PRESS[var13] = Anim.approach(SIDE_PRESS[var13], pressedControl == 3 && pressedCatIdx == var13 && var18 ? 1.5F : 0.0F, 28.0F);
               float var19 = var16 + SIDE_PRESS[var13];
               ThemeRenderer.drawGlassRowCard(var1, var15, var19, var11, L.sideItemH, ThemeRenderer.radius(6.0F, 2.0F), var17, var18, var7, 0.96F * var14);
               if (!var17 && SIDE_HOVER[var13] > 0.02F) {
                  float var20 = Math.max(3.0F, (L.sideItemH - 6.0F) * SIDE_HOVER[var13]);
                  Gfx.round(var1, var15 + 1.0F, var19 + (L.sideItemH - var20) * 0.5F, 2.0F, var20, 1.0F, Col.alpha(var7, 0.55F * SIDE_HOVER[var13] * var14));
               }

               int var31 = var17 ? var8 : Col.lerp(var9, var8, SIDE_HOVER[var13]);
               int var21 = var17 ? var7 : Col.lerp(var31, var7, SIDE_HOVER[var13] * 0.45F);
               Icons.draw(var1, SIDEBAR_ICONS[var13], var15 + 11.0F, var19 + L.sideItemH * 0.5F, 7.5F, Col.alpha(var21, var14));
               String var22 = Gfx.ellipsize(SIDEBAR_LABELS[var13], var17 ? Ui.FB : Ui.F, 6.8F, var11 - 22.0F);
               Gfx.text(var1, var22, var17 ? Ui.FB : Ui.F, var15 + 19.0F, var19 + (L.sideItemH - 6.8F) * 0.5F, 6.8F, Col.alpha(var31, var14));
            }
         }

         if (var10 >= 0 && var10 < SIDEBAR_LABELS.length) {
            float var26 = var12 + var10 * (L.sideItemH + 2.0F) + 3.0F;
            if (!(sidebarHighlightY < 0.0F) && !(Math.abs(sidebarHighlightY - var26) > L.sideH)) {
               sidebarHighlightY = Anim.approach(sidebarHighlightY, var26, 15.0F);
            } else {
               sidebarHighlightY = var26;
            }

            float var28 = SIDE_PRESS[var10];
            Gfx.round(var1, L.sideX + var5 + 7.0F, sidebarHighlightY + var28, 2.0F, Math.max(4.0F, L.sideItemH - 6.0F), 1.0F, Col.alpha(var7, var6));
         }

         float var27 = animProgress(screenOpenNanos, 100.0F, 290.0F);
         if (var27 > 0.02F) {
            float var29 = L.sideDoneX + -20.0F * (1.0F - var27);
            boolean var30 = Ui.inside(var2, var3, var29, L.sideDoneY, L.sideDoneW, L.sideDoneH);
            doneHoverAnim = Anim.approach(doneHoverAnim, var30 ? 1.0F : 0.0F, 14.0F);
            donePressAnim = Anim.approach(donePressAnim, pressedControl == 2 && var30 ? 1.5F : 0.0F, 28.0F);
            ThemeRenderer.drawGlassActionPill(
               var1, var29, L.sideDoneY + donePressAnim, L.sideDoneW, L.sideDoneH, ThemeRenderer.radius(7.0F, 2.5F), true, var30, false, var7, 0.98F * var27
            );
            Gfx.textCentered(
               var1, "Done", Ui.FB, var29 + L.sideDoneW * 0.5F, L.sideDoneY + donePressAnim + 6.5F, 7.2F, Col.alpha(ThemeRenderer.getOnAccentText(), var27)
            );
         }
      } finally {
         var1.method_44380();
      }
   }

   private static int activeCategoryIndex(class_437 var0) {
      if (var0 instanceof class_429) {
         return 0;
      } else if (var0 instanceof class_446) {
         return 1;
      } else if (var0 instanceof class_443) {
         return 2;
      } else if (var0 instanceof class_458 || var0 instanceof class_4288) {
         return 3;
      } else if (var0 instanceof class_6599) {
         return 4;
      } else if (var0 instanceof class_426) {
         return 5;
      } else if (var0 instanceof class_5375) {
         return 6;
      } else if (var0 instanceof class_404) {
         return 7;
      } else {
         return var0 instanceof class_4189 ? 8 : 0;
      }
   }

   private static void drawCommandPalette(class_332 var0, int var1, int var2, UiTheme var3, float var4) {
      paletteScrollSmooth = Anim.approach(paletteScrollSmooth, paletteScroll, 18.0F);
      if (Math.abs(paletteScrollSmooth - paletteScroll) < 0.08F) {
         paletteScrollSmooth = paletteScroll;
      }

      float var5 = 12.0F * (1.0F - var4);
      var0.method_25294(0, 0, L.sw, L.sh, Col.alpha(-16579061, 0.6F * var4));
      float var6 = L.palY + var5;
      ThemeRenderer.drawPanel(var0, L.palX, var6, L.palW, L.palH, ThemeRenderer.radius(14.0F, 4.0F), 0.98F * var4);
      int var7 = ThemeRenderer.getAccent();
      int var8 = ThemeRenderer.getTextPrimary();
      int var9 = ThemeRenderer.getTextMuted();
      Gfx.text(var0, "QUICK JUMP  /  COMMAND PALETTE", Ui.FB, L.palX + 12.0F, var6 + 10.0F, 7.2F, Col.alpha(var7, var4));
      Gfx.text(var0, "ESC", Ui.F, L.palX + L.palW - 26.0F, var6 + 10.5F, 6.2F, Col.alpha(var9, var4));
      NebulaVanillaThemeRenderer.renderTextFieldBg(var0, (int)L.palInputX, Math.round(L.palInputY + var5), (int)L.palInputW, (int)L.palInputH, true, true);
      String var10 = paletteQuery.isEmpty() ? "Type setting, world, or server..." : paletteQuery + "|";
      Gfx.text(
         var0,
         Gfx.ellipsize(var10, Ui.F, 7.4F, L.palInputW - 14.0F),
         Ui.F,
         L.palInputX + 7.0F,
         L.palInputY + var5 + 7.0F,
         7.4F,
         Col.alpha(paletteQuery.isEmpty() ? var9 : var8, var4)
      );
      float var11 = 22.0F;
      float var12 = 24.0F;
      int var13 = (int)L.palListX;
      int var14 = Math.round(L.palListY + var5);
      int var15 = (int)(L.palListX + L.palListW);
      int var16 = Math.round(L.palListY + var5 + L.palListH);
      var0.method_44379(var13, var14, var15, var16);

      try {
         if (paletteMatchCount == 0) {
            Gfx.textCentered(var0, "No matching commands", Ui.F, L.palListX + L.palListW * 0.5F, L.palListY + var5 + 28.0F, 7.2F, Col.alpha(var9, var4));
         } else {
            for (int var17 = 0; var17 < paletteMatchCount; var17++) {
               float var18 = L.palListY + var5 + var17 * var12 - paletteScrollSmooth;
               if (!(var18 + var11 < L.palListY + var5) && !(var18 > L.palListY + var5 + L.palListH)) {
                  NebulaMenuRenderer.PaletteItem var19 = PALETTE_ALL.get(PALETTE_MATCHES[var17]);
                  boolean var20 = var17 == paletteSelectedIdx;
                  boolean var21 = Ui.inside(var1, var2, L.palListX, var18, L.palListW, var11);
                  ThemeRenderer.drawGlassRowCard(
                     var0, L.palListX, var18, L.palListW - 4.0F, var11, ThemeRenderer.radius(6.0F, 2.0F), var20, var21, var7, 0.95F * var4
                  );
                  String var22 = var19.kind == 1 ? "WORLD" : (var19.kind == 2 ? "SERVER" : (var19.kind == 3 ? "ZYMU" : "SETTING"));
                  int var23 = var19.kind == 1 ? -13058568 : (var19.kind == 2 ? -14490264 : var7);
                  Gfx.text(var0, var22, Ui.FB, L.palListX + 8.0F, var18 + 7.5F, 5.6F, Col.alpha(var23, var4));
                  Gfx.text(
                     var0, Gfx.ellipsize(var19.title, Ui.FB, 7.2F, L.palListW - 115.0F), Ui.FB, L.palListX + 46.0F, var18 + 7.0F, 7.2F, Col.alpha(var8, var4)
                  );
                  Gfx.text(
                     var0, Gfx.ellipsize(var19.subtitle, Ui.F, 6.2F, 64.0F), Ui.F, L.palListX + L.palListW - 72.0F, var18 + 7.5F, 6.2F, Col.alpha(var9, var4)
                  );
               }
            }

            float var27 = L.palListY + var5 + paletteSelectedIdx * var12 - paletteScrollSmooth + 3.0F;
            if (!(paletteSelBarY < 0.0F) && !(Math.abs(paletteSelBarY - var27) > L.palListH)) {
               paletteSelBarY = Anim.approach(paletteSelBarY, var27, 18.0F);
            } else {
               paletteSelBarY = var27;
            }

            Gfx.round(var0, L.palListX + 1.0F, paletteSelBarY, 2.0F, var11 - 6.0F, 1.0F, Col.alpha(var7, var4));
         }
      } finally {
         var0.method_44380();
      }
   }

   private static void drawAnimatedListBar(class_332 var0, Object var1, float var2, float var3, int var4, int var5) {
      if (var1 != lastSelEntryForBar) {
         if (lastSelEntryForBar != null) {
            float var6 = lastSelEntryY - var3;
            if (var6 > 180.0F) {
               var6 = 180.0F;
            } else if (var6 < -180.0F) {
               var6 = -180.0F;
            }

            listBarAnimOffset = var6;
         } else {
            listBarAnimOffset = 0.0F;
         }

         lastSelEntryForBar = var1;
      }

      lastSelEntryY = var3;
      if (listBarAnimOffset != 0.0F) {
         listBarAnimOffset = Anim.approach(listBarAnimOffset, 0.0F, 14.0F);
      }

      Gfx.round(var0, var2 + 1.0F, var3 + 4.0F + listBarAnimOffset, 2.0F, Math.max(4.0F, var4 - 8.0F), 1.0F, var5);
   }

   public static void drawEntrySelection(class_332 var0, class_350<?> var1, class_8021 var2) {
      if (var0 != null && var2 != null) {
         if (!(var2 instanceof class_4272) && !(var2 instanceof class_4270) && !(var2 instanceof class_4269)) {
            float var3 = animProgress(screenOpenNanos, 75.0F, 320.0F);
            float var4 = optTabSwitchNanos != 0L ? animProgress(optTabSwitchNanos, 0.0F, 220.0F) : 1.0F;
            float var5 = var3 * var4;
            if (!(var5 <= 0.02F)) {
               UiTheme var6 = ThemeRenderer.getTheme();
               int var7 = var2.method_46426();
               int var8 = var2.method_46427();
               int var9 = var2.method_25368();
               int var10 = var2.method_25364();
               if (var1 != null) {
                  var0.method_44379(
                     var1.method_46426(), var1.method_46427(), var1.method_46426() + var1.method_25368(), var1.method_46427() + var1.method_25364()
                  );
               }

               try {
                  int var11 = ThemeRenderer.getAccent();
                  ThemeRenderer.drawGlassRowCard(
                     var0, var7, var8 + 1, var9, Math.max(8, var10 - 2), ThemeRenderer.radius(6.0F, 2.0F), true, false, var11, 0.94F * var5
                  );
                  drawAnimatedListBar(var0, var2, var7, var8, var10, Col.alpha(var11, var5));
               } finally {
                  if (var1 != null) {
                     var0.method_44380();
                  }
               }
            }
         }
      }
   }

   public static void prepareAndDrawOptionEntry(class_332 var0, class_350<?> var1, class_8021 var2, int var3, int var4) {
      if (var0 != null && var1 != null && var2 != null) {
         int var5 = var1.method_46426() + 5;
         int var6 = Math.max(110, var1.method_25368() - 16);
         var2.method_46421(var5);
         invokeEntryVoid(var2, "method_73381", var6);
         if (var2 instanceof class_462) {
            int var7 = Math.min(46, Math.max(34, var6 / 5));
            int var8 = Math.min(72, Math.max(48, var6 / 4));
            class_4185 var9 = getFieldVal(F_KE_RESET, var2);
            class_4185 var10 = getFieldVal(F_KE_EDIT, var2);
            if (var9 != null) {
               var9.method_25358(var7);
            }

            if (var10 != null) {
               var10.method_25358(var8);
            }
         }
      }
   }

   public static void renderStyledOptionEntry(class_332 var0, class_8021 var1, int var2, int var3, float var4) {
      if (var0 != null && var1 != null) {
         int var5 = invokeEntryInt(var1, "method_73380");
         int var6 = invokeEntryInt(var1, "method_73382");
         int var7 = Math.max(40, invokeEntryInt(var1, "method_73387"));
         int var8 = Math.max(14, invokeEntryInt(var1, "method_73384"));
         if (OPT_HEADER_CLASS != null && OPT_HEADER_CLASS.isInstance(var1)) {
            class_7842 var18 = getFieldVal(F_HDR_TEXT, var1);
            if (var18 != null) {
               Integer var22 = getFieldVal(F_HDR_YOFF, var1);
               int var26 = var22 != null ? var22 : 0;
               setWidgetBounds(var18, var5, var6 + var26, var7, Math.max(12, var8 - var26));
               var18.method_25394(var0, var2, var3, var4);
            }
         } else if (var1 instanceof class_460) {
            class_8019 var17 = getFieldVal(F_CAT_TEXT, var1);
            if (var17 != null) {
               int var21 = Math.max(20, Math.min(var7, var17.method_25368()));
               int var25 = Math.max(10, Math.min(var8, var17.method_25364()));
               setWidgetBounds(var17, var5 + Math.max(0, (var7 - var21) / 2), var6 + Math.max(0, (var8 - var25) / 2), var21, var25);
               var17.method_25394(var0, var2, var3, var4);
            }
         } else {
            if (OPT_WIDGET_ENTRY_CLASS != null && OPT_WIDGET_ENTRY_CLASS.isInstance(var1)) {
               TEMP_ENTRY_WIDGETS.clear();
               List var9 = getFieldVal(F_WE_WIDGETS, var1);
               if (var9 != null) {
                  for (int var10 = 0; var10 < var9.size(); var10++) {
                     Object var11 = var9.get(var10);
                     if (var11 instanceof class_339) {
                        TEMP_ENTRY_WIDGETS.add((class_339)var11);
                     } else if (var11 instanceof class_12292) {
                        class_339 var12 = ((class_12292)var11).comp_5179();
                        if (var12 != null) {
                           TEMP_ENTRY_WIDGETS.add(var12);
                        }
                     }
                  }
               }

               if (TEMP_ENTRY_WIDGETS.isEmpty() && var1 instanceof class_4069) {
                  List var19 = ((class_4069)var1).method_25396();
                  if (var19 != null) {
                     for (int var23 = 0; var23 < var19.size(); var23++) {
                        Object var27 = var19.get(var23);
                        if (var27 instanceof class_339) {
                           TEMP_ENTRY_WIDGETS.add((class_339)var27);
                        }
                     }
                  }
               }

               int var20 = TEMP_ENTRY_WIDGETS.size();
               int var24 = Math.min(20, Math.max(16, var8));
               int var28 = var6 + Math.max(0, (var8 - var24) / 2);
               if (var20 == 1) {
                  class_339 var29 = TEMP_ENTRY_WIDGETS.get(0);
                  setWidgetBounds(var29, var5, var28, var7, var24);
                  var29.method_25394(var0, var2, var3, var4);
               } else if (var20 > 1) {
                  byte var13 = 6;
                  int var14 = Math.max(36, (var7 - var13 * (var20 - 1)) / var20);

                  for (int var15 = 0; var15 < var20; var15++) {
                     class_339 var16 = TEMP_ENTRY_WIDGETS.get(var15);
                     setWidgetBounds(var16, var5 + var15 * (var14 + var13), var28, var14, var24);
                     var16.method_25394(var0, var2, var3, var4);
                  }
               }

               TEMP_ENTRY_WIDGETS.clear();
            }
         }
      }
   }

   public static void renderWorldEntry(class_332 var0, class_4272 var1, int var2, int var3, boolean var4) {
      if (var0 != null && var1 != null) {
         float var5 = animProgress(screenOpenNanos, 45.0F, 300.0F);
         if (!(var5 <= 0.02F)) {
            float var6 = 14.0F * (1.0F - var5);
            float var7 = var6 - Math.round(var6);
            int var8 = var1.method_46426();
            int var9 = var1.method_46427();
            int var10 = var1.method_25368();
            int var11 = var1.method_25364();
            float var12 = L.centerY + var6 + 32.0F;
            int var13 = Math.max(0, Math.min(7, (int)((var9 + var7 - var12) / Math.max(18, var11))));
            float var14 = animProgress(screenOpenNanos, 45.0F + var13 * 14.0F, 290.0F);
            if (!(var14 <= 0.02F)) {
               float var15 = var9 + var7 + 6.0F * (1.0F - var14);
               UiTheme var16 = ThemeRenderer.getTheme();
               boolean var17 = isWorldSelected(var1);
               int var18 = (int)Math.floor(L.centerX + 2.0F);
               int var19 = (int)Math.floor(L.centerY + var6 + 30.0F);
               int var20 = (int)Math.ceil(L.centerX + L.centerW - 2.0F);
               int var21 = (int)Math.ceil(L.centerY + var6 + L.centerH - 4.0F);
               if (var20 > var18 && var21 > var19) {
                  var0.method_44379(var18, var19, var20, var21);
               }

               try {
                  int var22 = ThemeRenderer.getAccent();
                  ThemeRenderer.drawGlassRowCard(
                     var0, var8, var15 + 1.0F, var10, Math.max(10.0F, var11 - 2.0F), ThemeRenderer.radius(6.0F, 2.0F), var17, var4, var22, 0.94F * var14
                  );
                  if (var17) {
                     drawAnimatedListBar(var0, var1, var8, var15, var11, Col.alpha(var22, var14));
                  }

                  int var23 = Math.min(28, Math.max(18, var11 - 6));
                  float var24 = var8 + 6.0F;
                  float var25 = var15 + ((float)var11 - var23) * 0.5F;
                  class_8573 var26 = getFieldVal(F_WORLD_ICON, var1);
                  class_2960 var27 = var26 != null ? var26.method_52201() : null;
                  if (var27 != null) {
                     Gfx.image(var0, var27, 64, 64, var24, var25, var23, var23, Col.alpha(-1, var14));
                  }

                  class_34 var28 = getFieldVal(F_WORLD_LEVEL, var1);
                  float var29 = var24 + var23 + 7.0F;
                  float var30 = Math.max(30.0F, var10 - (var29 - var8) - 6.0F);
                  String var31 = safeWorldName(var28);
                  Gfx.text(var0, Gfx.ellipsize(var31, Ui.FB, 7.6F, var30), Ui.FB, var29, var15 + 5.0F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var14));
                  if (var28 != null) {
                     String var32 = var28.method_257() ? "Hardcore" : (var28.method_247() != null ? var28.method_247().method_8383().getString() : "Survival");
                     String var33 = safeWorldVersion(var28);
                     String var34 = var33.isEmpty() ? var32 : var32 + " • " + var33;
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(var34, Ui.F, 6.2F, var30),
                        Ui.F,
                        var29,
                        var15 + 16.5F,
                        6.2F,
                        Col.alpha(var17 ? var22 : ThemeRenderer.getTextMuted(), var14)
                     );
                  }
               } finally {
                  if (var20 > var18 && var21 > var19) {
                     var0.method_44380();
                  }
               }
            }
         }
      }
   }

   public static void renderServerEntry(class_332 var0, class_4270 var1, int var2, int var3, boolean var4) {
      if (var0 != null && var1 != null) {
         float var5 = animProgress(screenOpenNanos, 45.0F, 300.0F);
         if (!(var5 <= 0.02F)) {
            float var6 = 14.0F * (1.0F - var5);
            float var7 = var6 - Math.round(var6);
            int var8 = var1.method_46426();
            int var9 = var1.method_46427();
            int var10 = var1.method_25368();
            int var11 = var1.method_25364();
            float var12 = L.centerY + var6 + 32.0F;
            int var13 = Math.max(0, Math.min(7, (int)((var9 + var7 - var12) / Math.max(18, var11))));
            float var14 = animProgress(screenOpenNanos, 45.0F + var13 * 14.0F, 290.0F);
            if (!(var14 <= 0.02F)) {
               float var15 = var9 + var7 + 6.0F * (1.0F - var14);
               UiTheme var16 = ThemeRenderer.getTheme();
               class_642 var17 = getFieldVal(F_SRV_INFO, var1);
               boolean var18 = isServerSelected(var1);
               int var19 = (int)Math.floor(L.centerX + 2.0F);
               int var20 = (int)Math.floor(L.centerY + var6 + 30.0F);
               int var21 = (int)Math.ceil(L.centerX + L.centerW - 2.0F);
               int var22 = (int)Math.ceil(L.centerY + var6 + L.centerH - 4.0F);
               if (var21 > var19 && var22 > var20) {
                  var0.method_44379(var19, var20, var21, var22);
               }

               try {
                  int var23 = ThemeRenderer.getAccent();
                  ThemeRenderer.drawGlassRowCard(
                     var0, var8, var15 + 1.0F, var10, Math.max(10.0F, var11 - 2.0F), ThemeRenderer.radius(6.0F, 2.0F), var18, var4, var23, 0.94F * var14
                  );
                  if (var18) {
                     drawAnimatedListBar(var0, var1, var8, var15, var11, Col.alpha(var23, var14));
                  }

                  int var24 = Math.min(28, Math.max(18, var11 - 6));
                  float var25 = var8 + 6.0F;
                  float var26 = var15 + ((float)var11 - var24) * 0.5F;
                  class_8573 var27 = getFieldVal(F_SRV_ICON, var1);
                  class_2960 var28 = var27 != null ? var27.method_52201() : null;
                  if (var28 != null) {
                     Gfx.image(var0, var28, 64, 64, var25, var26, var24, var24, Col.alpha(-1, var14));
                  }

                  float var29 = var25 + var24 + 7.0F;
                  float var30 = Math.max(30.0F, var10 - (var29 - var8) - 6.0F);
                  String var31 = var17 != null && var17.field_3752 != null ? var17.field_3752 : "Minecraft Server";
                  Gfx.text(var0, Gfx.ellipsize(var31, Ui.FB, 7.6F, var30), Ui.FB, var29, var15 + 5.0F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var14));
                  if (var17 != null) {
                     int var32 = serverStatusColor(var17);
                     Gfx.circle(var0, var29 + 2.5F, var15 + 20.0F, 2.2F, Col.alpha(var32, var14));
                     String var33 = serverStatusSummary(var17);
                     Gfx.text(
                        var0,
                        Gfx.ellipsize(var33, Ui.F, 6.2F, var30 - 9.0F),
                        Ui.F,
                        var29 + 7.5F,
                        var15 + 16.5F,
                        6.2F,
                        Col.alpha(ThemeRenderer.getTextMuted(), var14)
                     );
                  }
               } finally {
                  if (var21 > var19 && var22 > var20) {
                     var0.method_44380();
                  }
               }
            }
         }
      }
   }

   public static void renderLanServerEntry(class_332 var0, class_4269 var1, int var2, int var3, boolean var4) {
      if (var0 != null && var1 != null) {
         float var5 = animProgress(screenOpenNanos, 45.0F, 300.0F);
         if (!(var5 <= 0.02F)) {
            float var6 = 14.0F * (1.0F - var5);
            float var7 = var6 - Math.round(var6);
            int var8 = var1.method_46426();
            int var9 = var1.method_46427();
            int var10 = var1.method_25368();
            int var11 = var1.method_25364();
            float var12 = L.centerY + var6 + 32.0F;
            int var13 = Math.max(0, Math.min(7, (int)((var9 + var7 - var12) / Math.max(18, var11))));
            float var14 = animProgress(screenOpenNanos, 45.0F + var13 * 14.0F, 290.0F);
            if (!(var14 <= 0.02F)) {
               float var15 = var9 + var7 + 6.0F * (1.0F - var14);
               UiTheme var16 = ThemeRenderer.getTheme();
               boolean var17 = isServerSelected(var1);
               int var18 = (int)Math.floor(L.centerX + 2.0F);
               int var19 = (int)Math.floor(L.centerY + var6 + 30.0F);
               int var20 = (int)Math.ceil(L.centerX + L.centerW - 2.0F);
               int var21 = (int)Math.ceil(L.centerY + var6 + L.centerH - 4.0F);
               if (var20 > var18 && var21 > var19) {
                  var0.method_44379(var18, var19, var20, var21);
               }

               try {
                  int var22 = ThemeRenderer.getAccent();
                  ThemeRenderer.drawGlassRowCard(
                     var0, var8, var15 + 1.0F, var10, Math.max(10.0F, var11 - 2.0F), ThemeRenderer.radius(6.0F, 2.0F), var17, var4, var22, 0.94F * var14
                  );
                  if (var17) {
                     drawAnimatedListBar(var0, var1, var8, var15, var11, Col.alpha(var22, var14));
                  }

                  float var23 = var8 + 10.0F;
                  float var24 = Math.max(30.0F, var10 - 16.0F);
                  class_1131 var25 = getFieldVal(F_LAN_INFO, var1);
                  String var26 = var25 != null ? var25.method_4813() : "LAN World";
                  String var27 = var25 != null ? var25.method_4812() : "";
                  Gfx.text(var0, Gfx.ellipsize(var26, Ui.FB, 7.6F, var24), Ui.FB, var23, var15 + 5.0F, 7.6F, Col.alpha(ThemeRenderer.getTextPrimary(), var14));
                  Gfx.circle(var0, var23 + 2.5F, var15 + 20.0F, 2.2F, Col.alpha(-13058568, var14));
                  Gfx.text(
                     var0,
                     Gfx.ellipsize("LAN • " + var27, Ui.F, 6.2F, var24 - 9.0F),
                     Ui.F,
                     var23 + 7.5F,
                     var15 + 16.5F,
                     6.2F,
                     Col.alpha(ThemeRenderer.getTextMuted(), var14)
                  );
               } finally {
                  if (var20 > var18 && var21 > var19) {
                     var0.method_44380();
                  }
               }
            }
         }
      }
   }

   public static void filterServerEntries(class_4267 var0) {
      if (var0 != null) {
         List var1 = getFieldVal(F_LIST_CHILDREN, var0);
         if (var1 != null) {
            if (pendingServerSelect != null) {
               for (Object var3 : var1) {
                  if (var3 instanceof class_4270 var4) {
                     class_642 var5 = getFieldVal(F_SRV_INFO, var4);
                     if (var5 != null && pendingServerSelect.equals(var5.field_3761)) {
                        var0.method_20122(var4);
                        pendingServerSelect = null;
                        break;
                     }
                  }
               }
            }

            String var6 = mpSearchText.trim().toLowerCase(Locale.ROOT);
            if (!var6.isEmpty()) {
               var1.removeIf(var1x -> {
                  if (!(var1x instanceof class_4270)) {
                     if (var1x instanceof class_4269) {
                        class_1131 var5x = getFieldVal(F_LAN_INFO, var1x);
                        if (var5x == null) {
                           return true;
                        }

                        String var6x = var5x.method_4813() == null ? "" : var5x.method_4813().toLowerCase(Locale.ROOT);
                        return !var6x.contains(var6);
                     } else {
                        return false;
                     }
                  } else {
                     class_642 var2 = getFieldVal(F_SRV_INFO, var1x);
                     if (var2 == null) {
                        return true;
                     }

                     String var3x = var2.field_3752 == null ? "" : var2.field_3752.toLowerCase(Locale.ROOT);
                     String var4x = var2.field_3761 == null ? "" : var2.field_3761.toLowerCase(Locale.ROOT);
                     return !var3x.contains(var6) && !var4x.contains(var6);
                  }
               });
               var0.method_65506();
            }
         }
      }
   }

   private static boolean isWorldSelected(class_4272 var0) {
      class_437 var1 = activeScreenRef.get();
      if (!(var1 instanceof class_526)) {
         return false;
      }

      class_528 var2 = getWorldList((class_526)var1);
      return var2 != null && var2.method_25334() == var0;
   }

   private static boolean isServerSelected(class_504 var0) {
      class_437 var1 = activeScreenRef.get();
      if (!(var1 instanceof class_500)) {
         return false;
      }

      class_4267 var2 = getMultiplayerList((class_500)var1);
      return var2 != null && var2.method_25334() == var0;
   }

   private static class_4272 getSelectedWorldEntry(class_526 var0) {
      if (var0 == null) {
         return null;
      }

      class_528 var1 = getWorldList(var0);
      if (var1 == null) {
         return null;
      }

      class_8021 var2 = var1.method_25334();
      return var2 instanceof class_4272 ? (class_4272)var2 : null;
   }

   private static void syncWorldCache(class_526 var0) {
      if (var0 != null) {
         class_528 var1 = getWorldList(var0);
         if (var1 != null) {
            List var2 = getFieldVal(F_LIST_CHILDREN, var1);
            if (var2 != null) {
               if (pendingWorldSelect != null) {
                  for (Object var4 : var2) {
                     if (var4 instanceof class_4272 var5) {
                        class_34 var6 = getFieldVal(F_WORLD_LEVEL, var5);
                        if (var6 != null && pendingWorldSelect.equals(var6.method_248())) {
                           var1.method_20157(var5);
                           if (M_LIST_CENTER != null) {
                              try {
                                 M_LIST_CENTER.invoke(var1, var5);
                              } catch (Throwable var8) {
                              }
                           }

                           pendingWorldSelect = null;
                           break;
                        }
                     }
                  }
               }

               if (var2.size() != CACHED_WORLDS.size()) {
                  CACHED_WORLDS.clear();

                  for (Object var10 : var2) {
                     if (var10 instanceof class_4272) {
                        class_34 var11 = getFieldVal(F_WORLD_LEVEL, var10);
                        if (var11 != null) {
                           CACHED_WORLDS.add(var11);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static int serverStatusColor(class_642 var0) {
      class_9083 var1 = var0.method_55825();
      if (var1 == class_9083.field_47884) {
         return var0.field_3758 < 120L ? -14490264 : -673470;
      } else {
         return var1 != class_9083.field_47881 && var1 != class_9083.field_47880 ? -1096636 : -673470;
      }
   }

   private static String serverStatusSummary(class_642 var0) {
      class_9083 var1 = var0.method_55825();
      if (var1 == class_9083.field_47884) {
         String var2 = var0.field_3753 != null ? var0.field_3753.getString() : "";
         String var3 = var0.field_3758 >= 0L ? var0.field_3758 + "ms" : "";
         if (!var2.isEmpty() && !var3.isEmpty()) {
            return var2 + " • " + var3;
         } else if (!var2.isEmpty()) {
            return var2;
         } else {
            return var3.isEmpty() ? "Online" : var3;
         }
      } else if (var1 == class_9083.field_47881 || var1 == class_9083.field_47880) {
         return "Pinging...";
      } else {
         return var1 == class_9083.field_47883 ? "Incompatible" : "Offline";
      }
   }

   private static String formatLastPlayed(long var0) {
      if (var0 <= 0L) {
         return "Unknown";
      }

      String var2 = DATE_CACHE.get(var0);
      if (var2 != null) {
         return var2;
      }

      if (DATE_CACHE.size() > 192) {
         DATE_CACHE.clear();
      }

      String var3;
      synchronized (DATE_FMT) {
         var3 = DATE_FMT.format(new Date(var0));
      }

      DATE_CACHE.put(var0, var3);
      return var3;
   }

   private static void openCommandPalette(class_437 var0) {
      paletteOpen = true;
      paletteQuery = "";
      paletteScroll = 0.0F;
      paletteScrollSmooth = 0.0F;
      paletteSelBarY = -1.0F;
      paletteSelectedIdx = 0;
      mpSearchFocused = false;
      var0.method_25395(INPUT_LISTENER);
      rebuildPaletteItems();
      filterPalette();
   }

   private static void rebuildPaletteItems() {
      PALETTE_ALL.clear();
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "General Options", "FOV, Difficulty", 0, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Video Settings", "Display, FPS, Sodium", 1, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Audio & Sounds", "Volume sliders", 2, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Controls", "Auto-Jump, Sneak", 3, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Keybinds", "Edit keys", 4, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Mouse Settings", "Sensitivity", 100, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Language", "Locale & font", 5, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Resource Packs", "Manage packs", 6, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Chat Settings", "Scale, opacity", 7, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Accessibility", "Text, narrator", 8, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "FOV", "General Options", 0, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Render Distance / Brightness", "Video Settings", 1, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(3, "Nebula Hub", "Music & Lyrics", 200, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Singleplayer Worlds", "World list", 201, null, null));
      PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(0, "Multiplayer Servers", "Server list", 202, null, null));
      class_310 var0 = class_310.method_1551();
      if (CACHED_WORLDS.isEmpty() && !worldsLoading && var0 != null && var0.method_1586() != null) {
         worldsLoading = true;

         try {
            class_32 var1 = var0.method_1586();
            var1.method_43417(var1.method_235()).thenAccept(var0x -> {
               if (var0x != null) {
                  CACHED_WORLDS.clear();
                  CACHED_WORLDS.addAll(var0x);
                  if (paletteOpen) {
                     rebuildPaletteItems();
                     filterPalette();
                  }
               }

               worldsLoading = false;
            });
         } catch (Throwable var4) {
            worldsLoading = false;
         }
      }

      for (int var6 = 0; var6 < CACHED_WORLDS.size(); var6++) {
         class_34 var2 = CACHED_WORLDS.get(var6);
         String var3 = safeWorldName(var2);
         PALETTE_ALL.add(new NebulaMenuRenderer.PaletteItem(1, var3, "World", 0, var2, null));
      }

      if (var0 != null) {
         try {
            class_641 var7 = new class_641(var0);
            var7.method_2981();

            for (int var8 = 0; var8 < var7.method_2984(); var8++) {
               class_642 var9 = var7.method_2982(var8);
               if (var9 != null) {
                  PALETTE_ALL.add(
                     new NebulaMenuRenderer.PaletteItem(
                        2, var9.field_3752 != null ? var9.field_3752 : var9.field_3761, var9.field_3761 != null ? var9.field_3761 : "Server", 0, null, var9
                     )
                  );
               }
            }
         } catch (Throwable var5) {
         }
      }
   }

   private static void filterPalette() {
      String var0 = paletteQuery.trim().toLowerCase(Locale.ROOT);
      paletteMatchCount = 0;

      for (int var1 = 0; var1 < PALETTE_ALL.size() && paletteMatchCount < PALETTE_MATCHES.length; var1++) {
         if (var0.isEmpty() || PALETTE_ALL.get(var1).searchKey.contains(var0)) {
            PALETTE_MATCHES[paletteMatchCount++] = var1;
         }
      }

      paletteSelectedIdx = paletteMatchCount > 0 ? Math.max(0, Math.min(paletteSelectedIdx, paletteMatchCount - 1)) : 0;
      float var2 = Math.max(0.0F, paletteMatchCount * 24.0F - L.palListH + 4.0F);
      paletteScroll = Math.max(0.0F, Math.min(var2, paletteScroll));
   }

   private static void executePaletteItem(class_437 var0, NebulaMenuRenderer.PaletteItem var1) {
      paletteOpen = false;
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var1 != null) {
         UiSounds.play(UiSounds.CLICK, 1.1F);
         if (var1.kind == 3) {
            var2.method_1507(new NebulaHubScreen(var0));
         } else if (var1.kind == 1 && var1.worldSummary != null) {
            pendingWorldSelect = var1.worldSummary.method_248();
            if (var0 instanceof class_526) {
               syncWorldCache((class_526)var0);
            } else {
               var2.method_1507(new class_526(resolveMenuParent(var0)));
            }
         } else if (var1.kind == 2 && var1.serverInfo != null) {
            pendingServerSelect = var1.serverInfo.field_3761;
            if (var0 instanceof class_500) {
               class_4267 var3 = getFieldVal(F_MP_LIST, var0);
               if (var3 != null) {
                  filterServerEntries(var3);
                  return;
               }
            }

            var2.method_1507(new class_500(resolveMenuParent(var0)));
         } else {
            if (var1.targetId == 100) {
               var2.method_1507(new class_4288(resolveOptionsParent(var0), var2.field_1690));
            } else if (var1.targetId == 201) {
               var2.method_1507(new class_526(resolveMenuParent(var0)));
            } else if (var1.targetId == 202) {
               var2.method_1507(new class_500(resolveMenuParent(var0)));
            } else {
               openOptionCategory(var1.targetId, var0);
            }
         }
      }
   }

   private static void openOptionCategory(int var0, class_437 var1) {
      class_310 var2 = class_310.method_1551();
      if (var2 != null && var2.field_1690 != null) {
         class_315 var3 = var2.field_1690;
         class_437 var4 = resolveOptionsParent(var1);
         switch (var0) {
            case 0:
               var2.method_1507(new class_429(resolveMenuParent(var1), var3));
               break;
            case 1:
               if (cachedVideoButton != null) {
                  pressButton(cachedVideoButton);
               } else {
                  var2.method_1507(new class_446(var4, var2, var3));
               }
               break;
            case 2:
               var2.method_1507(new class_443(var4, var3));
               break;
            case 3:
               var2.method_1507(new class_458(var4, var3));
               break;
            case 4:
               var2.method_1507(new class_6599(var4, var3));
               break;
            case 5:
               var2.method_1507(new class_426(var4, var3, var2.method_1526()));
               break;
            case 6:
               var2.method_1507(new class_5375(var2.method_1520(), var3x -> {
                  var3.method_49598(var3x);
                  var2.method_1507(var4);
               }, var2.method_1479(), tr("resourcePack.title")));
               break;
            case 7:
               var2.method_1507(new class_404(var4, var3));
               break;
            case 8:
               var2.method_1507(new class_4189(var4, var3));
         }
      }
   }

   private static class_437 resolveMenuParent(class_437 var0) {
      return (class_437)(rootMenuParent != null ? rootMenuParent : new class_442(false));
   }

   private static class_437 resolveOptionsParent(class_437 var0) {
      if (var0 instanceof class_429) {
         return var0;
      }

      if (var0 instanceof class_4667) {
         class_437 var1 = getFieldVal(F_GOPT_PARENT, var0);
         if (var1 instanceof class_429) {
            return var1;
         }
      }

      class_310 var2 = class_310.method_1551();
      return (class_437)(var2 != null ? new class_429(resolveMenuParent(var0), var2.field_1690) : var0);
   }

   private static boolean onMouseClicked(class_437 var0, class_11909 var1) {
      if (isActiveVanillaScreen(var0) && var1 != null && var1.method_74245() == 0) {
         lastMouseClick = var1;
         NebulaMenuRenderer.ScreenKind var2 = classify(var0);
         double var3 = var1.comp_4798();
         double var5 = var1.comp_4799();
         computeLayout(var0.field_22789, var0.field_22790, var2, var0);
         if (paletteOpen) {
            if (!Ui.inside(var3, var5, L.palX, L.palY, L.palW, L.palH)) {
               paletteOpen = false;
               UiSounds.play(UiSounds.CLOSE, 1.0F);
               return true;
            } else if (Ui.inside(var3, var5, L.palListX, L.palListY, L.palListW, L.palListH)) {
               paletteDragActive = true;
               paletteDragMoved = false;
               paletteDragStartY = var5;
               paletteDragStartScroll = paletteScroll;
               var0.method_25398(true);
               return true;
            } else {
               return true;
            }
         } else {
            if (Ui.inside(var3, var5, L.jumpX, L.jumpY, L.jumpW, L.jumpH)) {
               UiSounds.play(UiSounds.CLICK, 1.1F);
               openCommandPalette(var0);
               return true;
            }

            if (Ui.inside(var3, var5, L.bgX, L.bgY, L.bgW, L.bgH)) {
               UiSounds.play(UiSounds.TAB, 1.1F);
               NebulaTitleScreenRenderer.toggleNebulaBackground();
               return true;
            }

            if (var2 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD || var2 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
               float var7 = 5.0F;
               float var8 = L.railW - var7 * 2.0F;
               float var9 = 34.0F;
               float var10 = L.railX + var7;

               for (int var11 = 0; var11 < 2; var11++) {
                  float var12 = L.railY + 8.0F + var11 * (var9 + 5.0F);
                  if (Ui.inside(var3, var5, var10, var12, var8, var9)) {
                     UiSounds.play(UiSounds.TAB, 1.08F);
                     class_310 var13 = class_310.method_1551();
                     if (var13 != null) {
                        if (var11 == 0 && var2 != NebulaMenuRenderer.ScreenKind.SELECT_WORLD) {
                           var13.method_1507(new class_526(resolveMenuParent(var0)));
                        } else if (var11 == 1 && var2 != NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
                           var13.method_1507(new class_500(resolveMenuParent(var0)));
                        }
                     }

                     return true;
                  }
               }

               float var19 = 24.0F;
               float var21 = L.railY + L.railH - var19 - 6.0F;
               if (Ui.inside(var3, var5, var10, var21, var8, var19)) {
                  UiSounds.play(UiSounds.CLOSE, 1.0F);
                  class_4185 var22 = var2 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD ? worldCancelButton : mpCancelButton;
                  if (var22 != null) {
                     pressButton(var22, var1);
                  } else {
                     class_310 var14 = class_310.method_1551();
                     if (var14 != null) {
                        var14.method_1507(resolveMenuParent(var0));
                     } else {
                        var0.method_25419();
                     }
                  }

                  return true;
               }

               if (var2 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER && Ui.inside(var3, var5, L.mpSearchX, L.mpSearchY, L.mpSearchW, L.mpSearchH)) {
                  UiSounds.play(UiSounds.CLICK, 1.1F);
                  mpSearchFocused = true;
                  var0.method_25395(INPUT_LISTENER);
                  return true;
               }

               mpSearchFocused = false;
               if (Ui.inside(var3, var5, L.rightX, L.rightY, L.rightW, L.rightH)) {
                  handleRightPaneClick(var0, var2, var3, var5, var1);
                  return true;
               }
            }

            if (var2 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var2 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) {
               float var15 = L.sideX + 6.0F;
               float var16 = L.sideW - 12.0F;
               float var17 = L.sideY + 18.0F;

               for (int var18 = 0; var18 < SIDEBAR_LABELS.length; var18++) {
                  float var20 = var17 + var18 * (L.sideItemH + 2.0F);
                  if (Ui.inside(var3, var5, var15, var20, var16, L.sideItemH)) {
                     pressedControl = 3;
                     pressedCatIdx = var18;
                     return true;
                  }
               }

               if (Ui.inside(var3, var5, L.sideDoneX, L.sideDoneY, L.sideDoneW, L.sideDoneH)) {
                  pressedControl = 2;
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   private static void handleRightPaneClick(class_437 var0, NebulaMenuRenderer.ScreenKind var1, double var2, double var4, class_11909 var6) {
      if (var1 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD) {
         class_526 var21 = (class_526)var0;
         class_4272 var22 = getSelectedWorldEntry(var21);
         class_34 var23 = var22 != null ? getFieldVal(F_WORLD_LEVEL, var22) : null;
         if (Ui.inside(var2, var4, L.primaryBtnX, L.primaryBtnY, L.primaryBtnW, L.primaryBtnH)) {
            if (var22 != null && var23 != null && var23.method_54552()) {
               pressedControl = 1;
            }
         } else {
            for (int var24 = 0; var24 < 4; var24++) {
               int var25 = var24 % 2;
               int var26 = var24 / 2;
               float var27 = L.primaryBtnX + var25 * (L.secBtnW + L.secGap);
               float var28 = L.secStartY + var26 * (L.secBtnH + L.secGap);
               if (Ui.inside(var2, var4, var27, var28, L.secBtnW, L.secBtnH)) {
                  if (var24 == 0 && worldNewButton != null) {
                     UiSounds.play(UiSounds.CLICK, 1.05F);
                     pressButton(worldNewButton, var6);
                  } else if (var24 == 1 && var22 != null && var23 != null && var23.method_54553()) {
                     UiSounds.play(UiSounds.CLICK, 1.05F);
                     if (worldEditButton != null) {
                        pressButton(worldEditButton, var6);
                     } else {
                        var22.method_20171();
                     }
                  } else if (var24 == 2 && var22 != null && var23 != null && var23.method_54554()) {
                     UiSounds.play(UiSounds.CLICK, 1.05F);
                     if (worldRecreateButton != null) {
                        pressButton(worldRecreateButton, var6);
                     } else {
                        var22.method_20173();
                     }
                  } else if (var24 == 3 && var22 != null && var23 != null && var23.method_54555()) {
                     UiSounds.play(UiSounds.CLICK, 0.95F);
                     if (worldDeleteButton != null) {
                        pressButton(worldDeleteButton, var6);
                     } else {
                        var22.method_33685();
                     }
                  }

                  return;
               }
            }
         }
      } else {
         if (var1 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
            class_500 var7 = (class_500)var0;
            class_4267 var8 = getMultiplayerList(var7);
            class_504 var9 = var8 != null ? (class_504)var8.method_25334() : null;
            class_4185 var10 = mpJoinButton != null ? mpJoinButton : getFieldVal(F_MP_JOIN, var7);
            class_4185 var11 = mpEditButton != null ? mpEditButton : getFieldVal(F_MP_EDIT, var7);
            class_4185 var12 = mpDelButton != null ? mpDelButton : getFieldVal(F_MP_DEL, var7);
            if (Ui.inside(var2, var4, L.primaryBtnX, L.primaryBtnY, L.primaryBtnW, L.primaryBtnH)) {
               if (var9 != null && var10 != null) {
                  pressedControl = 1;
               }

               return;
            }

            for (int var13 = 0; var13 < 4; var13++) {
               int var14 = var13 % 2;
               int var15 = var13 / 2;
               float var16 = L.primaryBtnX + var14 * (L.secBtnW + L.secGap);
               float var17 = L.secStartY + var15 * (L.secBtnH + L.secGap);
               if (Ui.inside(var2, var4, var16, var17, L.secBtnW, L.secBtnH)) {
                  if (var13 == 0 && mpAddButton != null) {
                     UiSounds.play(UiSounds.CLICK, 1.05F);
                     pressButton(mpAddButton, var6);
                  } else if (var13 == 1 && var11 != null && var11.field_22763) {
                     UiSounds.play(UiSounds.CLICK, 1.05F);
                     pressButton(var11, var6);
                  } else if (var13 == 2 && mpDirectButton != null) {
                     UiSounds.play(UiSounds.CLICK, 1.05F);
                     pressButton(mpDirectButton, var6);
                  } else if (var13 == 3) {
                     float var18 = (L.secBtnW - 3.0F) * 0.5F;
                     if (var2 < var16 + var18) {
                        UiSounds.play(UiSounds.CLICK, 1.05F);
                        if (mpRefreshButton != null) {
                           pressButton(mpRefreshButton, var6);
                        } else if (M_MP_REFRESH != null) {
                           try {
                              M_MP_REFRESH.invoke(var7);
                           } catch (Throwable var20) {
                           }
                        }
                     } else if (var12 != null && var12.field_22763) {
                        UiSounds.play(UiSounds.CLICK, 0.95F);
                        pressButton(var12, var6);
                     }
                  }

                  return;
               }
            }
         }
      }
   }

   private static boolean onMouseDragged(class_437 var0, class_11909 var1, double var2, double var4) {
      if (!paletteOpen) {
         return pressedControl != 0;
      }

      if (paletteDragActive && var1 != null) {
         double var6 = var1.comp_4799();
         if (Math.abs(var6 - paletteDragStartY) > 4.0) {
            paletteDragMoved = true;
         }

         if (paletteDragMoved) {
            float var8 = Math.max(0.0F, paletteMatchCount * 24.0F - L.palListH + 4.0F);
            paletteScroll = Math.max(0.0F, Math.min(var8, paletteDragStartScroll - (float)(var6 - paletteDragStartY)));
         }

         return true;
      } else {
         return true;
      }
   }

   private static boolean onMouseReleased(class_437 var0, class_11909 var1) {
      if (!paletteOpen) {
         if (pressedControl == 0) {
            return false;
         }

         int var13 = pressedControl;
         int var14 = pressedCatIdx;
         pressedControl = 0;
         pressedCatIdx = -1;
         if (isActiveVanillaScreen(var0) && var1 != null) {
            lastMouseClick = var1;
            double var4 = var1.comp_4798();
            double var6 = var1.comp_4799();
            NebulaMenuRenderer.ScreenKind var8 = classify(var0);
            computeLayout(var0.field_22789, var0.field_22790, var8, var0);
            if (var13 == 1 && Ui.inside(var4, var6, L.primaryBtnX, L.primaryBtnY, L.primaryBtnW, L.primaryBtnH)) {
               if (var8 == NebulaMenuRenderer.ScreenKind.SELECT_WORLD) {
                  class_4272 var15 = getSelectedWorldEntry((class_526)var0);
                  class_34 var17 = var15 != null ? getFieldVal(F_WORLD_LEVEL, var15) : null;
                  if (var15 != null && var17 != null && var17.method_54552()) {
                     UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     if (worldPlayButton != null) {
                        pressButton(worldPlayButton, var1);
                     } else {
                        var15.method_20164();
                     }
                  }
               } else if (var8 == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
                  class_500 var16 = (class_500)var0;
                  class_4267 var18 = getMultiplayerList(var16);
                  class_504 var19 = var18 != null ? (class_504)var18.method_25334() : null;
                  class_4185 var12 = mpJoinButton != null ? mpJoinButton : getFieldVal(F_MP_JOIN, var16);
                  if (var19 != null && var12 != null) {
                     UiSounds.play(UiSounds.TOGGLE_ON, 1.1F);
                     pressButton(var12, var1);
                  }
               }
            } else if (var13 != 2 || var8 != NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT && var8 != NebulaMenuRenderer.ScreenKind.OPTIONS_SUB) {
               if (var13 == 3
                  && (var8 == NebulaMenuRenderer.ScreenKind.OPTIONS_ROOT || var8 == NebulaMenuRenderer.ScreenKind.OPTIONS_SUB)
                  && var14 >= 0
                  && var14 < SIDEBAR_LABELS.length) {
                  float var9 = L.sideX + 6.0F;
                  float var10 = L.sideW - 12.0F;
                  float var11 = L.sideY + 18.0F + var14 * (L.sideItemH + 2.0F);
                  if (Ui.inside(var4, var6, var9, var11, var10, L.sideItemH)) {
                     UiSounds.play(UiSounds.TAB, 1.08F);
                     if (var14 != activeCategoryIndex(var0)) {
                        openOptionCategory(var14, var0);
                     }
                  }
               }
            } else if (Ui.inside(var4, var6, L.sideDoneX, L.sideDoneY, L.sideDoneW, L.sideDoneH)) {
               UiSounds.play(UiSounds.CLOSE, 1.0F);
               if (cachedDoneButton != null) {
                  pressButton(cachedDoneButton, var1);
               } else {
                  var0.method_25419();
               }
            }

            return true;
         } else {
            return true;
         }
      } else {
         if (!paletteDragActive) {
            return true;
         }

         boolean var2 = paletteDragMoved;
         paletteDragActive = false;
         paletteDragMoved = false;
         var0.method_25398(false);
         if (!var2 && var1 != null && Ui.inside(var1.comp_4798(), var1.comp_4799(), L.palListX, L.palListY, L.palListW, L.palListH)) {
            int var3 = (int)Math.floor((var1.comp_4799() - L.palListY + paletteScroll) / 24.0);
            if (var3 >= 0 && var3 < paletteMatchCount) {
               executePaletteItem(var0, PALETTE_ALL.get(PALETTE_MATCHES[var3]));
            }
         }

         return true;
      }
   }

   private static boolean onMouseScrolled(class_437 var0, double var1, double var3, double var5, double var7) {
      if (!paletteOpen) {
         return false;
      }

      if (Ui.inside(var1, var3, L.palListX, L.palListY, L.palListW, L.palListH)) {
         float var9 = Math.max(0.0F, paletteMatchCount * 24.0F - L.palListH + 4.0F);
         paletteScroll = Math.max(0.0F, Math.min(var9, paletteScroll - (float)var7 * 22.0F));
      }

      return true;
   }

   private static class_2561 lit(String var0) {
      return class_2561.method_43470(var0 == null ? "" : var0);
   }

   private static class_2561 tr(String var0) {
      return class_2561.method_43471(var0 == null ? "" : var0);
   }

   private static String safeWorldName(class_34 var0) {
      if (var0 == null) {
         return "World";
      }

      try {
         String var1 = var0.method_252();
         if (var1 != null && !var1.isEmpty()) {
            return var1;
         }
      } catch (Throwable var3) {
      }

      try {
         String var4 = var0.method_248();
         if (var4 != null && !var4.isEmpty()) {
            return var4;
         }
      } catch (Throwable var2) {
      }

      return "World";
   }

   private static String safeWorldVersion(class_34 var0) {
      if (var0 == null) {
         return "";
      }

      try {
         class_5250 var1 = var0.method_258();
         if (var1 != null) {
            return var1.getString();
         }
      } catch (Throwable var3) {
      }

      if (M_LVL_VER != null) {
         try {
            Object var4 = M_LVL_VER.invoke(var0);
            if (var4 instanceof class_2561) {
               return ((class_2561)var4).getString();
            }
         } catch (Throwable var2) {
         }
      }

      return "";
   }

   private static String safeTr(String var0) {
      try {
         return class_1074.method_4662(var0, new Object[0]);
      } catch (Throwable var2) {
         return var0;
      }
   }

   private static void ensurePaletteSelVisible() {
      float var0 = paletteSelectedIdx * 24.0F;
      if (var0 < paletteScroll) {
         paletteScroll = var0;
      } else if (var0 + 22.0F > paletteScroll + L.palListH) {
         paletteScroll = Math.max(0.0F, var0 + 22.0F - L.palListH);
      }
   }

   private static void refreshMultiplayerFilter(class_437 var0) {
      if (var0 instanceof class_500) {
         class_4267 var1 = getMultiplayerList((class_500)var0);
         if (var1 != null && M_SRVLIST_UPDATE != null) {
            try {
               M_SRVLIST_UPDATE.invoke(var1);
            } catch (Throwable var3) {
            }
         }
      }
   }

   private static String getClipboard() {
      class_310 var0 = class_310.method_1551();
      if (var0 != null && var0.field_1774 != null) {
         String var1 = var0.field_1774.method_1460();
         if (var1 != null) {
            return var1.trim().replaceAll("[\\r\\n]", "");
         }
      }

      return "";
   }

   private static String limitStr(String var0, int var1) {
      return var0.length() > var1 ? var0.substring(0, var1) : var0;
   }

   static {
      ScreenEvents.AFTER_INIT
         .register(
            (AfterInit)(var0, var1, var2, var3) -> {
               if (classify(var1) != NebulaMenuRenderer.ScreenKind.NONE) {
                  onScreenInit(var1);
                  ScreenEvents.beforeRender(var1).register(NebulaMenuRenderer::onBeforeRender);
                  ScreenEvents.afterRender(var1).register(NebulaMenuRenderer::onAfterRender);
                  ScreenMouseEvents.allowMouseClick(var1).register((AllowMouseClick)(var0x, var1x) -> !onMouseClicked(var0x, var1x));
                  ScreenMouseEvents.allowMouseDrag(var1).register((AllowMouseDrag)(var0x, var1x, var2x, var4) -> !onMouseDragged(var0x, var1x, var2x, var4));
                  ScreenMouseEvents.allowMouseRelease(var1).register((AllowMouseRelease)(var0x, var1x) -> !onMouseReleased(var0x, var1x));
                  ScreenMouseEvents.allowMouseScroll(var1)
                     .register((AllowMouseScroll)(var0x, var1x, var3x, var5, var7) -> !onMouseScrolled(var0x, var1x, var3x, var5, var7));
               }
            }
         );
   }

   private static final class MenuLayout {
      int sw;
      int sh;
      float headerH = 32.0F;
      float jumpX;
      float jumpY;
      float jumpW;
      float jumpH = 18.0F;
      float bgX;
      float bgY;
      float bgW;
      float bgH = 18.0F;
      float contentTop;
      float contentBottom;
      float contentH;
      float railX;
      float railY;
      float railW;
      float railH;
      float centerX;
      float centerY;
      float centerW;
      float centerH;
      float mpSearchX;
      float mpSearchY;
      float mpSearchW;
      float mpSearchH = 20.0F;
      float rightX;
      float rightY;
      float rightW;
      float rightH;
      float primaryBtnX;
      float primaryBtnY;
      float primaryBtnW;
      float primaryBtnH = 26.0F;
      float secStartY;
      float secBtnW;
      float secBtnH = 20.0F;
      float secGap = 4.0F;
      float sideX;
      float sideY;
      float sideW;
      float sideH;
      float sideItemH;
      float sideDoneX;
      float sideDoneY;
      float sideDoneW;
      float sideDoneH = 22.0F;
      float optPaneX;
      float optPaneY;
      float optPaneW;
      float optPaneH;
      float palX;
      float palY;
      float palW;
      float palH;
      float palInputX;
      float palInputY;
      float palInputW;
      float palInputH = 22.0F;
      float palListX;
      float palListY;
      float palListW;
      float palListH;
   }

   private static final class OverlayInput implements class_364 {
      private boolean focused;

      public boolean method_25405(double var1, double var3) {
         return NebulaMenuRenderer.paletteOpen
            || NebulaMenuRenderer.activeKind == NebulaMenuRenderer.ScreenKind.MULTIPLAYER
               && Ui.inside(var1, var3, NebulaMenuRenderer.L.mpSearchX, NebulaMenuRenderer.L.mpSearchY, NebulaMenuRenderer.L.mpSearchW, NebulaMenuRenderer.L.mpSearchH);
      }

      public boolean method_25401(double var1, double var3, double var5, double var7) {
         return false;
      }

      public boolean method_25403(class_11909 var1, double var2, double var4) {
         return false;
      }

      public boolean method_25406(class_11909 var1) {
         return false;
      }

      public boolean method_25404(class_11908 var1) {
         if (var1 == null) {
            return false;
         }

         int var2 = var1.comp_4795();
         boolean var3 = (var1.comp_4797() & 10) != 0;
         class_437 var4 = NebulaMenuRenderer.activeScreenRef.get();
         if (!NebulaMenuRenderer.paletteOpen && var3 && var2 == 75 && var4 != null && NebulaMenuRenderer.classify(var4) != NebulaMenuRenderer.ScreenKind.NONE) {
            NebulaMenuRenderer.openCommandPalette(var4);
            return true;
         }

         if (NebulaMenuRenderer.paletteOpen) {
            if (var2 == 256) {
               NebulaMenuRenderer.paletteOpen = false;
               return true;
            }

            if (var2 == 264 && NebulaMenuRenderer.paletteMatchCount > 0) {
               NebulaMenuRenderer.paletteSelectedIdx = Math.min(NebulaMenuRenderer.paletteMatchCount - 1, NebulaMenuRenderer.paletteSelectedIdx + 1);
               NebulaMenuRenderer.ensurePaletteSelVisible();
               return true;
            }

            if (var2 == 265 && NebulaMenuRenderer.paletteMatchCount > 0) {
               NebulaMenuRenderer.paletteSelectedIdx = Math.max(0, NebulaMenuRenderer.paletteSelectedIdx - 1);
               NebulaMenuRenderer.ensurePaletteSelVisible();
               return true;
            }

            if ((var2 == 257 || var2 == 335) && NebulaMenuRenderer.paletteMatchCount > 0 && var4 != null) {
               NebulaMenuRenderer.executePaletteItem(
                  var4, NebulaMenuRenderer.PALETTE_ALL.get(NebulaMenuRenderer.PALETTE_MATCHES[NebulaMenuRenderer.paletteSelectedIdx])
               );
               return true;
            }

            if (var2 == 86 && var3) {
               String var6 = NebulaMenuRenderer.getClipboard();
               if (!var6.isEmpty()) {
                  NebulaMenuRenderer.paletteQuery = NebulaMenuRenderer.limitStr(NebulaMenuRenderer.paletteQuery + var6, 60);
                  NebulaMenuRenderer.filterPalette();
               }

               return true;
            } else if (var2 == 259) {
               if (var3) {
                  NebulaMenuRenderer.paletteQuery = "";
               } else if (!NebulaMenuRenderer.paletteQuery.isEmpty()) {
                  NebulaMenuRenderer.paletteQuery = NebulaMenuRenderer.paletteQuery.substring(0, NebulaMenuRenderer.paletteQuery.length() - 1);
               }

               NebulaMenuRenderer.filterPalette();
               return true;
            } else {
               return true;
            }
         } else {
            if (!NebulaMenuRenderer.mpSearchFocused || NebulaMenuRenderer.activeKind != NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
               return false;
            }

            if (var2 == 256 || var2 == 257 || var2 == 335) {
               NebulaMenuRenderer.mpSearchFocused = false;
               return true;
            }

            if (var2 == 86 && var3) {
               String var5 = NebulaMenuRenderer.getClipboard();
               if (!var5.isEmpty()) {
                  NebulaMenuRenderer.mpSearchText = NebulaMenuRenderer.limitStr(NebulaMenuRenderer.mpSearchText + var5, 60);
                  NebulaMenuRenderer.refreshMultiplayerFilter(var4);
               }

               return true;
            } else if (var2 == 259) {
               if (var3) {
                  NebulaMenuRenderer.mpSearchText = "";
               } else if (!NebulaMenuRenderer.mpSearchText.isEmpty()) {
                  NebulaMenuRenderer.mpSearchText = NebulaMenuRenderer.mpSearchText.substring(0, NebulaMenuRenderer.mpSearchText.length() - 1);
               }

               NebulaMenuRenderer.refreshMultiplayerFilter(var4);
               return true;
            } else {
               return true;
            }
         }
      }

      public boolean method_25400(class_11905 var1) {
         if (var1 == null) {
            return false;
         }

         String var2 = var1.method_74226();
         if (var2 != null && !var2.isEmpty() && !Character.isISOControl(var2.charAt(0))) {
            if (NebulaMenuRenderer.paletteOpen) {
               NebulaMenuRenderer.paletteQuery = NebulaMenuRenderer.limitStr(NebulaMenuRenderer.paletteQuery + var2, 60);
               NebulaMenuRenderer.filterPalette();
               return true;
            } else if (NebulaMenuRenderer.mpSearchFocused && NebulaMenuRenderer.activeKind == NebulaMenuRenderer.ScreenKind.MULTIPLAYER) {
               NebulaMenuRenderer.mpSearchText = NebulaMenuRenderer.limitStr(NebulaMenuRenderer.mpSearchText + var2, 60);
               NebulaMenuRenderer.refreshMultiplayerFilter(NebulaMenuRenderer.activeScreenRef.get());
               return true;
            } else {
               return false;
            }
         } else {
            return NebulaMenuRenderer.paletteOpen || NebulaMenuRenderer.mpSearchFocused;
         }
      }

      public void method_25365(boolean var1) {
         this.focused = var1;
         if (!var1) {
            NebulaMenuRenderer.mpSearchFocused = false;
         }
      }

      public boolean method_25370() {
         return this.focused;
      }
   }

   private static final class PaletteItem {
      final int kind;
      final String title;
      final String subtitle;
      final String searchKey;
      final int targetId;
      final class_34 worldSummary;
      final class_642 serverInfo;

      PaletteItem(int var1, String var2, String var3, int var4, class_34 var5, class_642 var6) {
         this.kind = var1;
         this.title = var2;
         this.subtitle = var3;
         this.searchKey = (var2 + " " + var3).toLowerCase(Locale.ROOT);
         this.targetId = var4;
         this.worldSummary = var5;
         this.serverInfo = var6;
      }
   }

   public enum ScreenKind {
      NONE,
      SELECT_WORLD,
      MULTIPLAYER,
      CHILD_FORM,
      OPTIONS_ROOT,
      OPTIONS_SUB;
   }
}
