package com.esp.block;

import com.esp.core.EspConfig;
import com.esp.gui.BlockEspScreen;
import com.playerapi.config.annotations.Button;
import com.playerapi.config.annotations.ColorPicker;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.Slider;
import com.playerapi.config.annotations.TextField;
import com.playerapi.config.annotations.Toggle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Block;

public class BlockEspGroup {
   public String id = UUID.randomUUID().toString();
   @ConfigOption(name = "Enabled", desc = "Highlight this group's blocks through walls.")
   @Toggle
   public boolean enabled = false;
   @ConfigOption(name = "Name", desc = "Display name for this group (the accordion header).")
   @TextField
   public String name = "";
   public List<String> blocks = new ArrayList<>();
   @ConfigOption(name = "Select Blocks", desc = "Pick which block types this group highlights.")
   @Button(text = "Open block list →")
   public final transient Runnable selectAction = () -> Minecraft.getInstance()
      .gui
      .setScreen(new BlockEspScreen(Minecraft.getInstance().gui.screen(), this.blocks, sel -> {
         this.blocks = sel;
         EspConfig.getInstance().save();
      }));
   @ConfigOption(name = "Highlight Color", desc = "Colour of the box drawn around each block in this group.")
   @ColorPicker
   public int color = 5636095;
   @ConfigOption(name = "Opacity", desc = "Fill opacity of each block box (outline is always stronger).")
   @Slider(min = 0.05, max = 1.0, step = 0.05)
   public double alpha = 0.35;
   @ConfigOption(name = "Beacon Beam", desc = "Vertical beam up from each highlighted block.")
   @Toggle
   public boolean beacon = false;
   @ConfigOption(name = "Scan Radius", desc = "Cube half-extent scanned. Cost grows with the cube; high values on common blocks can lag.")
   @Slider(min = 8.0, max = 128.0, step = 2.0)
   public double scanRadius = 24.0;
   @ConfigOption(name = "Scan Interval (ticks)", desc = "Ticks between scans for this group. 20 = 1s.")
   @Slider(min = 5.0, max = 200.0, step = 5.0)
   public int scanIntervalTicks = 20;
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
   public transient int ticksSinceScan = 0;
   public transient int resolvedKey = 0;
   public transient Set<Block> resolvedTargets = Set.of();
   public transient boolean published = false;

   public String owner() {
      return "esp-blocks-" + this.id;
   }

   public String beaconOwner() {
      return "esp-blocks-beacon-" + this.id;
   }
}
