package com.esp.gui;

import com.esp.core.EspConfig;
import com.playerapi.config.PlayerConfig;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.Surface;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

public final class EspConfigScreen {
   private EspConfigScreen() {
   }

   public static Screen create(Screen parent) {
      EspConfig cfg = EspConfig.getInstance();
      return PlayerConfig.createScreen("ESP", cfg, cfg::save, parent, theme());
   }

   private static ConfigTheme theme() {
      ConfigTheme t = new ConfigTheme();
      t.background = Surface.stretch(tex("background"), 512);
      t.sidebar = null;
      t.selection = Surface.nineSlice(tex("selection"), 16, 5);
      t.inputBox = Surface.nineSlice(tex("input"), 16, 5);
      t.accordionHeader = Surface.nineSlice(tex("accordion"), 16, 5);
      t.toggleOnTex = Surface.nineSlice(tex("toggle_on"), 16, 7);
      t.toggleOffTex = Surface.nineSlice(tex("toggle_off"), 16, 7);
      t.toggleKnobTex = Surface.stretch(tex("toggle_knob"), 16);
      t.buttonTex = Surface.nineSlice(tex("button"), 16, 5);
      t.buttonHoverTex = Surface.nineSlice(tex("button_hover"), 16, 5);
      t.screenBg = -16315373;
      t.sidebarBg = -1945168869;
      t.contentScrim = -1509487597;
      t.textShadow = true;
      t.divider = -14405572;
      t.catSelected = -1;
      t.rowLine = 577161440;
      t.labelFg = -1576459;
      t.descFg = -7561043;
      t.catFg = -3153688;
      t.subFg = -5849912;
      t.chevronFg = -10237728;
      t.accFg = -2298638;
      t.widgetFg = -1;
      t.boxBg = -16118253;
      t.boxFocus = -15589334;
      t.border = -11553576;
      t.enumArrow = -13730666;
      t.enumBox = -15327190;
      t.sliderTrack = -14405572;
      t.sliderFill = -12605752;
      t.sliderKnob = -2298638;
      t.buttonBg = -13728090;
      t.buttonHover = -12605752;
      t.buttonFg = -1;
      t.toggleOn = -12605752;
      t.toggleOff = -12959156;
      t.toggleKnob = -1576459;
      return t;
   }

   private static Identifier tex(String name) {
      return Identifier.fromNamespaceAndPath("playerapi", "textures/config/esp/" + name + ".png");
   }
}
