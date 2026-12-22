package com.playerapi;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.playerapi.config.annotations.Button;
import com.playerapi.config.annotations.ConfigLayout;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.Dropdown;
import com.playerapi.config.annotations.InfoText;
import com.playerapi.config.annotations.OnChange;
import com.playerapi.config.annotations.Toggle;
import com.playerapi.config.theme.Wallpaper;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

@ConfigLayout(
   {@ConfigLayout.Category(name = "Updates"), @ConfigLayout.Category(name = "Appearance"), @ConfigLayout.Category(name = "Developer", color = -43691)}
)
public final class PlayerAPIConfig {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("playerapi/config.json");
   private static final PlayerAPIConfig INSTANCE = new PlayerAPIConfig();
   @ConfigOption(
      category = "Updates",
      name = "Update Check",
      desc = "On world join, PlayerAPI checks GitHub for a newer release and posts a one-time chat notice with a click-to-hide link. Nothing is downloaded automatically. Disable if offline or unwanted."
   )
   @Toggle
   private boolean updateCheckEnabled = true;
   @ConfigOption(
      category = "Appearance",
      name = "Wallpaper",
      desc = "Demo: switch PlayerAPI's own config background between the bundled starter wallpapers. Any mod can use these via ConfigThemes.wallpaper(Wallpaper.X)."
   )
   @Dropdown
   private Wallpaper wallpaper = Wallpaper.DEFAULT;
   @ConfigOption(category = "Appearance", name = "Reset Appearance", desc = "Restore the default wallpaper.")
   @Button(text = "Reset to default")
   public final transient Runnable resetAppearance = () -> {
      this.wallpaper = Wallpaper.DEFAULT;
      this.save();
   };
   @ConfigOption(
      category = "Developer",
      name = "&c&lDeveloper",
      desc = "&7Testing & diagnostic tools — leave these &loff&r&7 for normal play. Some changes take effect after rejoining a world."
   )
   @InfoText
   private transient String devNote = "";
   @ConfigOption(category = "Developer", name = "Dev Commands", desc = "Unlock PlayerAPI's /papi… self-test commands. Takes effect after rejoining a world.")
   @Toggle
   @OnChange("onDevModeChanged")
   private boolean devMode = false;
   @ConfigOption(
      category = "Developer",
      name = "Force Hypixel Detection",
      desc = "Make every PlayerAPI mod behave as if you're on Hypixel, wherever you are — for local / private-server testing."
   )
   @Toggle
   @OnChange("applyForceHypixel")
   private boolean forceHypixel = false;
   private Map<String, String> dismissedUpdates = new HashMap<>();

   private void onDevModeChanged() {
      this.save();
   }

   private void applyForceHypixel() {
      HypixelInfo.setForceHypixel(this.forceHypixel);
      this.save();
   }

   private PlayerAPIConfig() {
   }

   public static PlayerAPIConfig getInstance() {
      return INSTANCE;
   }

   public void load() {
      if (!Files.exists(CONFIG_FILE)) {
         this.save();
      } else {
         try (Reader reader = Files.newBufferedReader(CONFIG_FILE)) {
            PlayerAPIConfig loaded = (PlayerAPIConfig)GSON.fromJson(reader, PlayerAPIConfig.class);
            if (loaded != null) {
               this.updateCheckEnabled = loaded.updateCheckEnabled;
               if (loaded.wallpaper != null) {
                  this.wallpaper = loaded.wallpaper;
               }

               if (loaded.dismissedUpdates != null) {
                  this.dismissedUpdates = loaded.dismissedUpdates;
               }

               this.devMode = loaded.devMode;
               this.forceHypixel = loaded.forceHypixel;
            }
         } catch (Exception e) {
            System.err.println("[PlayerAPI] Failed to load config: " + e.getMessage());
         }

         HypixelInfo.setForceHypixel(this.forceHypixel);
      }
   }

   public void save() {
      try {
         Files.createDirectories(CONFIG_FILE.getParent());

         try (Writer writer = Files.newBufferedWriter(CONFIG_FILE)) {
            GSON.toJson(this, writer);
         }
      } catch (Exception e) {
         System.err.println("[PlayerAPI] Failed to save config: " + e.getMessage());
      }
   }

   public boolean isUpdateCheckEnabled() {
      return this.updateCheckEnabled;
   }

   public void setUpdateCheckEnabled(boolean v) {
      this.updateCheckEnabled = v;
      this.save();
   }

   public boolean isDevMode() {
      return this.devMode;
   }

   public Wallpaper getWallpaper() {
      return this.wallpaper == null ? Wallpaper.DEFAULT : this.wallpaper;
   }

   public String getDismissedUpdate(String modId) {
      return this.dismissedUpdates.get(modId);
   }

   public void setDismissedUpdate(String modId, String version) {
      this.dismissedUpdates.put(modId, version);
      this.save();
   }
}
