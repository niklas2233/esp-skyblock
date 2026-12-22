package com.playerapi.config;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.annotations.Button;
import com.playerapi.config.annotations.ColorPicker;
import com.playerapi.config.annotations.ConfigAccordion;
import com.playerapi.config.annotations.ConfigCategory;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.Dropdown;
import com.playerapi.config.annotations.InfoText;
import com.playerapi.config.annotations.KeyBind;
import com.playerapi.config.annotations.SearchTags;
import com.playerapi.config.annotations.Slider;
import com.playerapi.config.annotations.TextField;
import com.playerapi.config.annotations.Toggle;
import com.playerapi.config.theme.ConfigThemes;
import com.playerapi.hud.HudEditorDemo;

public final class ConfigDemo {
   @ConfigCategory(name = "General", desc = "Basic toggles and values")
   public final ConfigDemo.General general = new ConfigDemo.General();
   @ConfigCategory(name = "Alerts", desc = "Notification options")
   public final ConfigDemo.Alerts alerts = new ConfigDemo.Alerts();
   private static final ConfigDemo INSTANCE = new ConfigDemo();

   public static void open() {
      PlayerConfig.open("PlayerAPI Config Demo", INSTANCE, null, ConfigThemes.textured());
   }

   public static final class Alerts {
      @ConfigOption(name = "Note", desc = "These control on-screen and sound notifications.")
      @InfoText
      public final String note = "";
      @ConfigOption(name = "Sound alerts", desc = "Play a sound on events")
      @Toggle
      public boolean sound = true;
      @ConfigOption(name = "Sound settings", desc = "Fine-tune the alert sound")
      @ConfigAccordion(expanded = true)
      public final ConfigDemo.SoundSettings soundSettings = new ConfigDemo.SoundSettings();
      @ConfigOption(name = "Title alerts", desc = "Flash an on-screen title")
      @Toggle
      public boolean title = false;
   }

   public static final class General {
      @ConfigOption(name = "Enable mod", desc = "Master switch for everything")
      @Toggle
      public boolean enabled = true;
      @ConfigOption(name = "Show HUD", desc = "Draw the on-screen overlay")
      @Toggle
      public boolean showHud = true;
      @ConfigOption(name = "Detection radius", desc = "Blocks around the target")
      @Slider(min = 1.0, max = 8.0, step = 0.5)
      @SearchTags({"range", "distance", "blocks"})
      public double radius = 3.0;
      @ConfigOption(name = "Highlight colour", desc = "Colour of the overlay")
      @ColorPicker
      public int color = -22016;
      @ConfigOption(name = "Mode", desc = "How much automation to apply")
      @Dropdown
      public ConfigDemo.Mode mode = ConfigDemo.Mode.SIMPLE;
      @ConfigOption(name = "Label", desc = "Free-text label for the overlay")
      @TextField
      public String label = "Player";
      @ConfigOption(name = "Quick key", desc = "Bind a key (stored as a code)")
      @KeyBind
      public int quickKey = InputConstants.KEY_G;
      @ConfigOption(name = "Edit HUD", desc = "Open the HUD editor")
      @Button(text = "Open")
      public final Runnable editHud = () -> HudEditorDemo.open();
   }

   public enum Mode {
      OFF,
      SIMPLE,
      ADVANCED;
   }

   public static final class SoundSettings {
      @ConfigOption(name = "Volume", desc = "Alert sound volume (%)")
      @Slider(min = 0.0, max = 100.0, step = 5.0)
      public int volume = 80;
      @ConfigOption(name = "Pitch", desc = "Playback pitch")
      @Slider(min = 0.5, max = 2.0, step = 0.1)
      public double pitch = 1.0;
      @ConfigOption(name = "Repeat", desc = "Play the sound repeatedly")
      @Toggle
      public boolean repeat = false;
   }
}
