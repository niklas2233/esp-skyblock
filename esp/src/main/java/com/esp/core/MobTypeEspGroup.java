package com.esp.core;

import com.esp.gui.MobTypeEspScreen;
import com.playerapi.config.annotations.Button;
import com.playerapi.config.annotations.ColorPicker;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.Slider;
import com.playerapi.config.annotations.TextField;
import com.playerapi.config.annotations.Toggle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

public class MobTypeEspGroup {
   @ConfigOption(
      name = "Enabled",
      desc = "Highlight mobs whose name plate carries one of this group's bestiary-type glyphs. &e(needs Hypixel's resource pack)"
   )
   @Toggle
   public boolean enabled = false;
   @ConfigOption(name = "Name", desc = "Display name for this group (the accordion header).")
   @TextField
   public String name = "";
   public List<String> types = new ArrayList<>();
   @ConfigOption(name = "Select Mob Types", desc = "Pick which of the bestiary types this group highlights.")
   @Button(text = "Open type list →")
   public final transient Runnable selectAction = () -> Minecraft.getInstance()
      .gui
      .setScreen(new MobTypeEspScreen(Minecraft.getInstance().gui.screen(), this.types, sel -> {
         this.types = sel;
         EspConfig.getInstance().save();
      }));
   @ConfigOption(name = "Highlight Color", desc = "Glow/overlay colour for mobs matched by this group.")
   @ColorPicker
   public int color = 5635925;
   @ConfigOption(name = "Beacon Beam", desc = "Draw a vertical beam up from each mob matched by this group.")
   @Toggle
   public boolean beacon = false;
   @ConfigOption(name = "Scan Radius", desc = "How far to scan for name-plate labels carrying a selected type icon.")
   @Slider(min = 4.0, max = 48.0, step = 2.0)
   public double scanRadius = 16.0;
   @ConfigOption(name = "Scan Interval (ticks)", desc = "Ticks between scans. 10 = 0.5s.")
   @Slider(min = 1.0, max = 100.0, step = 1.0)
   public int scanIntervalTicks = 10;
   @ConfigOption(
      name = "Area Whitelist",
      desc = "&eHypixel only&r (ignored on other servers). Comma-separated items (e.g. Dwarven Mines, Hub); this group only runs when the tab Area line contains one. Empty = always."
   )
   @TextField
   public String areaWhitelist = "";
   @ConfigOption(
      name = "Area Blacklist",
      desc = "&eHypixel only&r (ignored on other servers). Comma-separated items (e.g. Dwarven Mines, Hub); this group is disabled when the tab Area line contains one. Empty = none."
   )
   @TextField
   public String areaBlacklist = "";
   public final transient EspGroup synthetic = new EspGroup();
   public transient List<String> patternKey = null;
}
