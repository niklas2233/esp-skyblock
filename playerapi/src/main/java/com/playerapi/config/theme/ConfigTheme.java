package com.playerapi.config.theme;

import net.minecraft.resources.Identifier;

public final class ConfigTheme {
   public int screenBg = -535949806;
   public int sidebarBg = -15263971;
   public int divider = -14013901;
   public int catSelected = -12947803;
   public int catHover = 872415231;
   public int rowHover = 419430399;
   public int rowLine = -14474453;
   public int accBg = -14671830;
   public int accFg = -1513234;
   public int chevronFg = -7362103;
   public int boxBg = -15395557;
   public int boxFocus = -14803416;
   public int border = -12947803;
   public int titleFg = -1;
   public int labelFg = -1;
   public int descFg = -6643546;
   public int catFg = -2236958;
   public int subFg = -5722442;
   public int toggleOn = -12339839;
   public int toggleOff = -11908526;
   public int toggleKnob = -986896;
   public int sliderTrack = -12961212;
   public int sliderFill = -12947803;
   public int sliderKnob = -986896;
   public int buttonBg = -12947803;
   public int buttonHover = -11893820;
   public int buttonFg = -1;
   public int enumArrow = -12947803;
   public int enumBox = -14013901;
   public int widgetFg = -1;
   public Identifier fontId;
   public boolean textShadow = false;
   public int contentScrim = 0;
   public Surface background;
   public Surface sidebar;
   public Surface selection;
   public Surface rowHoverTex;
   public Surface inputBox;
   public Surface accordionHeader;
   public Surface toggleOnTex;
   public Surface toggleOffTex;
   public Surface toggleKnobTex;
   public Surface sliderTrackTex;
   public Surface sliderKnobTex;
   public Surface toggleKnobOnTex;
   public Surface toggleKnobOffTex;
   public Surface buttonTex;
   public Surface buttonHoverTex;
   private static ConfigTheme active = new ConfigTheme();

   public static ConfigTheme active() {
      return active;
   }

   public static void setActive(ConfigTheme theme) {
      active = theme != null ? theme : new ConfigTheme();
   }
}
