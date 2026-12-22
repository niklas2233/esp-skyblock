package com.esp.core;

import com.esp.gui.EntityEspScreen;
import com.playerapi.config.annotations.Button;
import com.playerapi.config.annotations.ColorPicker;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.Slider;
import com.playerapi.config.annotations.TextField;
import com.playerapi.config.annotations.Toggle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;

public class EntityEspGroup {
   @ConfigOption(name = "Enabled", desc = "Highlight every entity of the selected types (glow + overlay), regardless of labels.")
   @Toggle
   public boolean enabled = false;
   @ConfigOption(name = "Name", desc = "Display name for this group (the accordion header).")
   @TextField
   public String name = "";
   public List<String> entities = new ArrayList<>();
   @ConfigOption(name = "Select Entity Types", desc = "Pick which entity types this group highlights.")
   @Button(text = "Open entity list →")
   public final transient Runnable selectAction = () -> Minecraft.getInstance()
      .gui
      .setScreen(new EntityEspScreen(Minecraft.getInstance().gui.screen(), this.entities, sel -> {
         this.entities = sel;
         EspConfig.getInstance().save();
      }));
   @ConfigOption(name = "Highlight Color", desc = "Glow/overlay colour for entities matched by this group.")
   @ColorPicker
   public int color = 16733525;
   @ConfigOption(name = "Beacon Beam", desc = "Draw a vertical beam up from each mob matched by this group.")
   @Toggle
   public boolean beacon = false;
   @ConfigOption(name = "Scan Radius", desc = "How far to scan for matching entities (server tracking ≈ 48).")
   @Slider(min = 8.0, max = 48.0, step = 2.0)
   public double scanRadius = 48.0;
   @ConfigOption(name = "Scan Interval (ticks)", desc = "Ticks between scans. 10 = 0.5s tracks moving mobs smoothly.")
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
   public transient Set<EntityType<?>> resolvedTargets = Set.of();
   public transient int resolvedKey = 0;
}
