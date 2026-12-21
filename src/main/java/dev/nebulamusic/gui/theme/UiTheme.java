package dev.nebulamusicmusic.gui.theme;

public enum UiTheme {
   OBSIDIAN_GOLD(
      "obsidian_gold",
      "Obsidian Gold",
      "Panel gelap obsidian solid dengan aksen garis emas hangat",
      -234156265,
      -167310833,
      -267248853,
      -266721475,
      -680437,
      -2525434,
      1727372811,
      -571105781,
      -460036,
      -7035976,
      0,
      905289227,
      false,
      false
   ),
   FROSTED_CYAN(
      "frosted_cyan",
      "Frosted Mint",
      "Panel navy frosted gelap dengan slider mint-cyan & tombol es terang",
      -401993955,
      -267578074,
      -535618512,
      -350607810,
      -9964072,
      -12071240,
      -868528012,
      -9964072,
      -1116673,
      -6311215,
      1442840575,
      1147663832,
      false,
      false
   ),
   RE_GLASS(
      "re_glass",
      "Re Glass",
      "Kaca bening modern dengan kustomisasi warna bebas, specular rim & efek Re Glass Ripple",
      -1945168086,
      -1643573734,
      1477383978,
      2048796987,
      -13058568,
      -8530948,
      -939524097,
      -1,
      -460036,
      -3418655,
      -952582664,
      372817400,
      true,
      false
   ),
   FOX_GLASS(
      "fox_glass",
      "Fox Glass (Ozy)",
      "Official Nebula x Ozy Liquid Glass bening bernuansa oranye rubah & salju",
      1627984158,
      1913064728,
      1209146414,
      1679501634,
      -38118,
      -460036,
      -419468518,
      -460036,
      -460036,
      -3418655,
      -520131814,
      654273306,
      true,
      false
   ),
   MINIMALIST_LITE(
      "minimalist_lite",
      "Minimalist Lite",
      "Tampilan datar ultra-ringan tanpa gradasi atau animasi untuk performa FPS maksimal",
      -15657438,
      -15657438,
      -15196370,
      -14537923,
      -7035976,
      -10193781,
      858997077,
      -7035976,
      -920071,
      -10193781,
      0,
      0,
      false,
      true
   ),
   TERMINAL(
      "terminal",
      "Terminal",
      "Antarmuka konsol CRT futuristik bernuansa phosphor hijau & cyan tajam",
      -335345402,
      -234748669,
      -536473333,
      -351592940,
      -14483576,
      -14494738,
      1998782344,
      -14483576,
      -2490392,
      -10569595,
      -1440546936,
      1143144328,
      false,
      false
   );

   public final String id;
   public final String displayName;
   public final String description;
   public final int panelBg;
   public final int panelBgBottom;
   public final int cardBg;
   public final int cardBgHover;
   public final int accentPrimary;
   public final int accentSecondary;
   public final int borderNormal;
   public final int borderHover;
   public final int textPrimary;
   public final int textMuted;
   public final int specularRim;
   public final int glowColor;
   public final boolean supportsRipple;
   public final boolean isFlat;

   UiTheme(
      String nullxx,
      String nullxxx,
      String nullxxxx,
      int nullxxxxx,
      int nullxxxxxx,
      int nullxxxxxxx,
      int nullxxxxxxxx,
      int nullxxxxxxxxx,
      int nullxxxxxxxxxx,
      int nullxxxxxxxxxxx,
      int nullxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxxxx,
      int nullxxxxxxxxxxxxxxxx,
      boolean nullxxxxxxxxxxxxxxxxx,
      boolean nullxxxxxxxxxxxxxxxxxx
   ) {
      this.id = nullxx;
      this.displayName = nullxxx;
      this.description = nullxxxx;
      this.panelBg = nullxxxxx;
      this.panelBgBottom = nullxxxxxx;
      this.cardBg = nullxxxxxxx;
      this.cardBgHover = nullxxxxxxxx;
      this.accentPrimary = nullxxxxxxxxx;
      this.accentSecondary = nullxxxxxxxxxx;
      this.borderNormal = nullxxxxxxxxxxx;
      this.borderHover = nullxxxxxxxxxxxx;
      this.textPrimary = nullxxxxxxxxxxxxx;
      this.textMuted = nullxxxxxxxxxxxxxx;
      this.specularRim = nullxxxxxxxxxxxxxxx;
      this.glowColor = nullxxxxxxxxxxxxxxxx;
      this.supportsRipple = nullxxxxxxxxxxxxxxxxx;
      this.isFlat = nullxxxxxxxxxxxxxxxxxx;
   }

   public UiTheme next() {
      UiTheme[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }

   public boolean isSelectableForUser(boolean var1) {
      return true;
   }

   public UiTheme nextForUser(boolean var1) {
      return this.next();
   }

   public static UiTheme fromId(String var0) {
      if (var0 != null) {
         String var1 = var0.trim().replace(' ', '_');
         if ("liquid_glass".equalsIgnoreCase(var1) || "clear_liquid_glass".equalsIgnoreCase(var1) || "re_glass".equalsIgnoreCase(var1)) {
            return RE_GLASS;
         }

         if ("fox_glass".equalsIgnoreCase(var1) || "ozy_fox".equalsIgnoreCase(var1) || "fox_glass_(ozy)".equalsIgnoreCase(var1)) {
            return FOX_GLASS;
         }

         for (UiTheme var5 : values()) {
            if (var5.id.equalsIgnoreCase(var1) || var5.name().equalsIgnoreCase(var1)) {
               return var5;
            }
         }
      }

      return RE_GLASS;
   }
}
