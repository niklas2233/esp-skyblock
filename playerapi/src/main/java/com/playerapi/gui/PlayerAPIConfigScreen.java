package com.playerapi.gui;

import com.playerapi.PlayerAPIConfig;
import com.playerapi.config.PlayerConfig;
import com.playerapi.config.theme.ConfigThemes;
import net.minecraft.client.gui.screens.Screen;

public final class PlayerAPIConfigScreen {
   private PlayerAPIConfigScreen() {
   }

   public static Screen create(Screen parent) {
      PlayerAPIConfig cfg = PlayerAPIConfig.getInstance();
      return PlayerConfig.createScreen("PlayerAPI", cfg, cfg::save, parent, () -> ConfigThemes.wallpaper(cfg.getWallpaper()));
   }
}
