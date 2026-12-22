package com.esp.core;

import com.playerapi.config.annotations.ColorPicker;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.Slider;
import com.playerapi.config.annotations.TextField;
import com.playerapi.config.annotations.Toggle;
import java.util.HashMap;
import java.util.Map;

public class EspGroup {
   @ConfigOption(name = "Enabled", desc = "Highlight mobs whose label matches this group's patterns.")
   @Toggle
   public boolean enabled = false;
   @ConfigOption(name = "Name", desc = "Display name for this group (shown as the accordion header).")
   @TextField
   public String name = "";
   @ConfigOption(
      name = "Patterns",
      desc = "Comma-separated match terms; any match highlights. Plain term = contains the word; \"quoted\" = all words inside must appear; \\uXXXX = that character (mob-type icons)."
   )
   @TextField
   public String patterns = "";
   @ConfigOption(name = "Glow Color", desc = "Colour of the outline drawn around highlighted mobs.")
   @ColorPicker
   public int color = 16777215;
   @ConfigOption(name = "Scan Radius", desc = "How far to scan for label entities matching this group.")
   @Slider(min = 4.0, max = 48.0, step = 2.0)
   public double scanRadius = 16.0;
   @ConfigOption(name = "Scan Interval (ticks)", desc = "Ticks between scans. 20 = 1s.")
   @Slider(min = 1.0, max = 100.0, step = 1.0)
   public int scanIntervalTicks = 10;
   @ConfigOption(name = "Beacon Beam", desc = "Draw a vertical beam up from each mob matched by this group.")
   @Toggle
   public boolean beacon = false;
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
   public transient int tickCounter = 0;
   public transient PatternMatcher cachedMatcher = null;
   public transient String cachedPatternKey = null;
   public transient Map<Integer, Integer> cachedHighlighted = new HashMap<>();
   public transient Map<Integer, Long> latchExpiry = new HashMap<>();
}
