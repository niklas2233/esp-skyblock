package com.playerapi.config.theme;

public final class ConfigThemes {
   private ConfigThemes() {
   }

   public static ConfigTheme flat() {
      return new ConfigTheme();
   }

   public static ConfigTheme light() {
      ConfigTheme t = new ConfigTheme();
      t.screenBg = -266330073;
      t.sidebarBg = -13948108;
      t.divider = -12829626;
      t.catSelected = -11761978;
      t.rowLine = -13355970;
      t.accBg = -13487556;
      t.boxBg = -15000798;
      t.boxFocus = -14277072;
      t.catFg = -986892;
      t.subFg = -4012338;
      t.descFg = -4933183;
      return t;
   }

   public static ConfigTheme wallpaper(Wallpaper w) {
      ConfigTheme t = new ConfigTheme();
      t.background = Surface.stretch(Surface.preset(w.texture()), 512);
      t.sidebar = null;
      t.screenBg = -15724010;
      t.sidebarBg = -1945432814;
      t.contentScrim = -1073017582;
      t.textShadow = true;
      int a = w.accent();
      int ah = lighten(a, 28);
      t.catSelected = a;
      t.chevronFg = a;
      t.border = a;
      t.enumArrow = a;
      t.sliderFill = a;
      t.buttonBg = a;
      t.buttonHover = ah;
      t.toggleOn = a;
      t.accBg = -870703578;
      t.boxBg = -871625196;
      t.boxFocus = -870966750;
      t.enumBox = -870966750;
      t.sliderTrack = -870177234;
      t.rowLine = 872415231;
      return t;
   }

   private static int lighten(int argb, int d) {
      int a = argb >>> 24;
      int r = Math.min(255, (argb >> 16 & 0xFF) + d);
      int g = Math.min(255, (argb >> 8 & 0xFF) + d);
      int b = Math.min(255, (argb & 0xFF) + d);
      return a << 24 | r << 16 | g << 8 | b;
   }

   public static ConfigTheme textured() {
      ConfigTheme t = new ConfigTheme();
      t.background = Surface.stretch(Surface.builtin("background"), 64);
      t.sidebar = Surface.stretch(Surface.builtin("sidebar"), 64);
      t.selection = Surface.nineSlice(Surface.builtin("selection"), 16, 5);
      t.inputBox = Surface.nineSlice(Surface.builtin("input"), 16, 5);
      t.accordionHeader = Surface.nineSlice(Surface.builtin("accordion"), 16, 5);
      t.toggleOnTex = Surface.nineSlice(Surface.builtin("toggle_on"), 16, 6);
      t.toggleOffTex = Surface.nineSlice(Surface.builtin("toggle_off"), 16, 6);
      t.toggleKnobTex = Surface.stretch(Surface.builtin("toggle_knob"), 16);
      t.buttonTex = Surface.nineSlice(Surface.builtin("button"), 16, 5);
      t.buttonHoverTex = Surface.nineSlice(Surface.builtin("button_hover"), 16, 5);
      t.catSelected = -1;
      t.rowLine = 872415231;
      return t;
   }
}
