package com.playerapi.config.theme;

public enum ConfigStyle {
   CUSTOM("Custom"),
   TONED_DOWN("Toned Down"),
   FLAT("Flat");

   private final String label;

   ConfigStyle(String label) {
      this.label = label;
   }

   @Override
   public String toString() {
      return this.label;
   }

   public ConfigTheme apply(ConfigTheme t, Surface tonedBackground) {
      return switch (this) {
         case CUSTOM -> t;
         case TONED_DOWN -> toToned(t, tonedBackground);
         case FLAT -> toFlat(t);
      };
   }

   public ConfigTheme apply(ConfigTheme t) {
      return this.apply(t, null);
   }

   private static ConfigTheme toToned(ConfigTheme t, Surface tonedBackground) {
      if (tonedBackground != null) {
         t.background = tonedBackground;
      }

      t.sidebar = null;
      stripWidgetTextures(t);
      neutralSelection(t);
      t.screenBg = withAlpha(t.screenBg, 200);
      t.sidebarBg = withAlpha(t.sidebarBg, 200);
      return t;
   }

   private static ConfigTheme toFlat(ConfigTheme t) {
      t.background = null;
      t.sidebar = null;
      stripWidgetTextures(t);
      neutralSelection(t);
      t.fontId = null;
      t.textShadow = false;
      t.screenBg = withAlpha(t.screenBg, 192);
      t.sidebarBg = withAlpha(t.sidebarBg, 208);
      return t;
   }

   private static void stripWidgetTextures(ConfigTheme t) {
      t.selection = null;
      t.rowHoverTex = null;
      t.inputBox = null;
      t.accordionHeader = null;
      t.toggleOnTex = null;
      t.toggleOffTex = null;
      t.toggleKnobTex = null;
      t.toggleKnobOnTex = null;
      t.toggleKnobOffTex = null;
      t.sliderTrackTex = null;
      t.sliderKnobTex = null;
      t.buttonTex = null;
      t.buttonHoverTex = null;
   }

   private static void neutralSelection(ConfigTheme t) {
      if ((t.catSelected & 16777215) == 16777215) {
         t.catSelected = t.buttonBg;
      }
   }

   private static int withAlpha(int argb, int alpha) {
      return argb & 16777215 | (alpha & 0xFF) << 24;
   }
}
