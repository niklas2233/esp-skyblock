package com.playerapi.modmenu;

import com.playerapi.gui.PlayerAPIConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class PlayerAPIModMenuPlugin implements ModMenuApi {
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      return PlayerAPIConfigScreen::create;
   }
}
