package com.esp.core;

import com.esp.EspMod;
import com.esp.block.BlockEspGroup;
import com.esp.gui.GemstoneEspScreen;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.playerapi.HypixelInfo;
import com.playerapi.PlayerInfo;
import com.playerapi.config.annotations.Button;
import com.playerapi.config.annotations.ColorPicker;
import com.playerapi.config.annotations.ConfigAccordion;
import com.playerapi.config.annotations.ConfigCategory;
import com.playerapi.config.annotations.ConfigLayout;
import com.playerapi.config.annotations.ConfigList;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.InfoText;
import com.playerapi.config.annotations.ShowIf;
import com.playerapi.config.annotations.Slider;
import com.playerapi.config.annotations.Toggle;
import com.playerapi.config.annotations.ConfigLayout.Category;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

@ConfigLayout(
   {
         @Category(name = "Global"),
         @Category(name = "Label Groups"),
         @Category(name = "Mob ESP"),
         @Category(name = "Safari ESP"),
         @Category(name = "Mob Type ESP"),
         @Category(name = "Block ESP"),
         @Category(name = "Gemstone ESP"),
         @Category(name = "Developer", color = -43691)
   }
)
public class EspConfig {
   private static EspConfig INSTANCE;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("esp/config.json");
   private static final int[] DEFAULT_COLORS = new int[]{16733525, 5635925, 5592575, 16777045, 16733695, 5636095, 16746496, 16746666, 11206536, 16777215};
   @ConfigOption(category = "Global", name = "Enabled", desc = "Master toggle. When off, nothing is highlighted (all features gated by this).")
   @Toggle
   public boolean globalEnabled = false;
   @ConfigOption(
      category = "Global",
      name = "Label Search Radius",
      desc = "How far below/around a matching label to look for its mob. Labels sit 1–3 blocks above."
   )
   @Slider(min = 1.0, max = 10.0, step = 0.5)
   public double labelSearchRadius = 4.0;
   @ConfigOption(
      category = "Global",
      name = "Highlight Overlay",
      desc = "Depth-tested translucent box matching the mob's hitbox (line-of-sight; complements the through-wall glow)."
   )
   @Toggle
   public boolean overlayEnabled = true;
   @ConfigOption(category = "Global", name = "Overlay Opacity", desc = "How opaque the highlight overlay box is.")
   @Slider(min = 0.05, max = 1.0, step = 0.05)
   public double overlayAlpha = 0.35;
   @ConfigOption(
      category = "Global",
      name = "Update Check",
      desc = "On world join, check GitHub for a newer ESP release (one-time chat notice). Nothing is downloaded."
   )
   @Toggle
   public boolean updateCheckEnabled = true;
   @ConfigOption(
      category = "Global",
      name = "Suppress Conflict Warnings",
      desc = "Hide the one-time warning shown when a glow-breaking mod (e.g. xray-entity) is installed."
   )
   @Toggle
   public boolean compatWarningDismissed = false;
   @ConfigOption(
      category = "Global",
      name = "Regenerate Block/Entity Lists",
      desc = "Rebuild the block/entity picker lists from the registries (press after adding/removing mods)."
   )
   @Button(text = "Regenerate now")
   public final transient Runnable regenAction = () -> {
      RegistryListCache.regenerate();
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         mc.gui
            .hud
            .getChat()
            .addClientSystemMessage(
               Component.literal(
                  "[ESP] Rebuilt picker lists: " + RegistryListCache.blockCount() + " blocks, " + RegistryListCache.entityCount() + " entity types."
               )
            );
      }
   };
   @ConfigOption(
      category = "Global",
      name = "Mob Type Codes",
      desc = "Print every bestiary type + its icon code to chat (click a line to copy). Also /esp types."
   )
   @Button(text = "List to chat →")
   public final transient Runnable mobTypeCodesAction = () -> EspMod.printMobTypeCodes();
   @ConfigList(category = "Label Groups", nameField = "name", itemLabel = "Group", addLabel = "+ Add Group", removeLabel = "× Remove group")
   public List<EspGroup> groups = new ArrayList<>();
   @ConfigCategory(name = "Gemstone ESP", desc = "Highlights + clumps gemstone blocks, each gem in its own colour.", visibleWhen = "showHypixelFeatures")
   public EspConfig.GemstoneSettings gemstone = new EspConfig.GemstoneSettings();
   @ConfigList(category = "Block ESP", nameField = "name", itemLabel = "Group", addLabel = "+ Add Block Group", removeLabel = "× Remove group")
   public List<BlockEspGroup> blockGroups = new ArrayList<>();
   public EspConfig.BlockEspSettings blockEsp = new EspConfig.BlockEspSettings();
   @ConfigList(category = "Mob ESP", nameField = "name", itemLabel = "Group", addLabel = "+ Add Mob Group", removeLabel = "× Remove group")
   public List<EntityEspGroup> entityGroups = new ArrayList<>();
   public EspConfig.EntityEspSettings entityEsp = new EspConfig.EntityEspSettings();
   @ConfigList(
      category = "Mob Type ESP",
      nameField = "name",
      itemLabel = "Group",
      addLabel = "+ Add Mob Type Group",
      removeLabel = "× Remove group",
      visibleWhen = "showHypixelFeatures"
   )
   public List<MobTypeEspGroup> mobTypeGroups = new ArrayList<>();
   public EspConfig.MobTypeEspSettings mobTypeEsp = new EspConfig.MobTypeEspSettings();
   @ConfigCategory(name = "Safari ESP", desc = "Critter Safari preset — overrides Mob ESP inside the Safari zone.", visibleWhen = "showHypixelFeatures")
   public EspConfig.SafariEspSettings safariEsp = new EspConfig.SafariEspSettings();
   private boolean legacyLabelGroupsPruned = false;
   @ConfigOption(category = "Developer", name = "&c&lDeveloper", desc = "&7Testing & diagnostic options — leave these &loff&r&7 for normal play.")
   @InfoText
   public transient String devNote = "";
   @ConfigOption(category = "Developer", name = "Debug Logging", desc = "Print scan diagnostics to the game log (noisy — for testing pattern configs).")
   @Toggle
   public boolean debugLogging = false;
   @ConfigOption(
      category = "Developer",
      name = "Force Spatial Mob Binding",
      desc = "Always bind name plates to mobs by the nearest-below spatial scan. Off: on Hypixel, bind by entity-id adjacency (better for stacked mobs). Affects Label + Mob Type ESP."
   )
   @Toggle
   public boolean forceSpatialBinding = false;

   private EspConfig() {
   }

   public static EspConfig getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new EspConfig();
      }

      return INSTANCE;
   }

   public void load() {
      if (Files.exists(CONFIG_PATH)) {
         try {
            String json = Files.readString(CONFIG_PATH);
            EspConfig loaded = (EspConfig)GSON.fromJson(json, EspConfig.class);
            if (loaded != null) {
               this.globalEnabled = loaded.globalEnabled;
               this.labelSearchRadius = loaded.labelSearchRadius > 0.0 ? loaded.labelSearchRadius : 4.0;
               if (loaded.groups != null) {
                  this.groups = loaded.groups;
               }

               if (loaded.gemstone != null) {
                  this.gemstone = loaded.gemstone;
                  if (this.gemstone.types == null) {
                     this.gemstone.types = new ArrayList<>();
                  }

                  if (this.gemstone.alpha <= 0.0) {
                     this.gemstone.alpha = 0.35;
                  }

                  if (this.gemstone.color == 0) {
                     this.gemstone.color = 16777215;
                  }

                  if (this.gemstone.clusterMergeDistance <= 0.0) {
                     this.gemstone.clusterMergeDistance = 3.0;
                  }

                  if (this.gemstone.lineWidth <= 0.0) {
                     this.gemstone.lineWidth = 4.0;
                  }

                  JsonObject gemObj = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("gemstone");
                  if (gemObj == null || !gemObj.has("clumpCenterOnly")) {
                     this.gemstone.clumpCenterOnly = true;
                  }

                  if (this.gemstone.mineshaft == null) {
                     this.gemstone.mineshaft = new EspConfig.MineshaftSettings();
                  }

                  JsonObject msObj = gemObj != null && gemObj.has("mineshaft") ? gemObj.getAsJsonObject("mineshaft") : null;
                  if (msObj == null || !msObj.has("mineshaftMobEsp")) {
                     this.gemstone.mineshaft.mineshaftMobEsp = true;
                  }

                  if (this.gemstone.mineshaft.mineshaftMobColor == 0) {
                     this.gemstone.mineshaft.mineshaftMobColor = 3386111;
                  }

                  if (msObj == null && gemObj != null && gemObj.has("autoMineshaftDetect")) {
                     this.gemstone.mineshaft.autoMineshaftDetect = gemObj.get("autoMineshaftDetect").getAsBoolean();
                  }
               }

               if (loaded.blockEsp != null) {
                  this.blockEsp = loaded.blockEsp;
                  if (this.blockEsp.blocks == null) {
                     this.blockEsp.blocks = new ArrayList<>();
                  }
               }

               if (loaded.blockGroups != null) {
                  this.blockGroups = loaded.blockGroups;
               }

               if (loaded.entityEsp != null) {
                  this.entityEsp = loaded.entityEsp;
                  if (this.entityEsp.entities == null) {
                     this.entityEsp.entities = new ArrayList<>();
                  }
               }

               if (loaded.entityGroups != null) {
                  this.entityGroups = loaded.entityGroups;
               }

               if (loaded.mobTypeEsp != null) {
                  this.mobTypeEsp = loaded.mobTypeEsp;
                  if (this.mobTypeEsp.types == null) {
                     this.mobTypeEsp.types = new ArrayList<>();
                  }
               }

               if (loaded.mobTypeGroups != null) {
                  this.mobTypeGroups = loaded.mobTypeGroups;
               }

               if (loaded.safariEsp != null) {
                  this.safariEsp = loaded.safariEsp;
                  if (this.safariEsp.beeNestColor == 0) {
                     this.safariEsp.beeNestColor = 16762880;
                     this.safariEsp.beeNest = true;
                  }

                  if (this.safariEsp.beeNestRadius <= 0.0) {
                     this.safariEsp.beeNestRadius = 32.0;
                  }
               }

               this.legacyLabelGroupsPruned = loaded.legacyLabelGroupsPruned;
               this.debugLogging = loaded.debugLogging;
               this.forceSpatialBinding = loaded.forceSpatialBinding;
               this.overlayEnabled = loaded.overlayEnabled;
               this.overlayAlpha = loaded.overlayAlpha > 0.0 ? loaded.overlayAlpha : 0.35;
               this.compatWarningDismissed = loaded.compatWarningDismissed;
               JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
               this.updateCheckEnabled = !obj.has("updateCheckEnabled") || obj.get("updateCheckEnabled").getAsBoolean();
               if (obj.has("labelBeacon") && obj.get("labelBeacon").getAsBoolean()) {
                  for (EspGroup g : this.groups) {
                     g.beacon = true;
                  }
               }
            }
         } catch (Exception e) {
            System.err.println("[ESP] Failed to load config: " + e.getMessage());
         }
      }

      this.pruneLegacyLabelGroups();
      this.ensureGroups();
      this.migrateBlockGroups();
      this.migrateMobTypeGroups();
      this.migrateEntityGroups();
      this.save();
   }

   private void pruneLegacyLabelGroups() {
      if (!this.legacyLabelGroupsPruned) {
         List<EspGroup> kept = new ArrayList<>();

         for (int i = 0; i < this.groups.size(); i++) {
            EspGroup g = this.groups.get(i);
            if (i == 0 || isConfigured(g)) {
               if (!hasCustomName(g.name)) {
                  g.name = "";
               }

               kept.add(g);
            }
         }

         this.groups = kept;
         this.legacyLabelGroupsPruned = true;
      }
   }

   private static boolean isConfigured(EspGroup g) {
      return hasCustomName(g.name)
         || g.patterns != null && !g.patterns.isBlank()
         || g.enabled
         || g.beacon
         || g.areaWhitelist != null && !g.areaWhitelist.isBlank()
         || g.areaBlacklist != null && !g.areaBlacklist.isBlank();
   }

   private static boolean hasCustomName(String name) {
      return name != null && !name.isBlank() && !name.trim().matches("(?i)group\\s+\\d+");
   }

   private void migrateBlockGroups() {
      if (this.blockGroups.isEmpty() && this.blockEsp != null && this.blockEsp.blocks != null && !this.blockEsp.blocks.isEmpty()) {
         BlockEspGroup g = new BlockEspGroup();
         g.enabled = this.blockEsp.enabled;
         g.blocks = new ArrayList<>(this.blockEsp.blocks);
         g.color = this.blockEsp.color;
         g.alpha = this.blockEsp.alpha;
         g.beacon = this.blockEsp.beacon;
         g.scanRadius = this.blockEsp.scanRadius;
         g.scanIntervalTicks = this.blockEsp.scanIntervalTicks;
         this.blockGroups.add(g);
      }

      this.blockEsp = null;

      for (BlockEspGroup g : this.blockGroups) {
         if (g.id == null || g.id.isEmpty()) {
            g.id = UUID.randomUUID().toString();
         }
      }

      if (this.blockGroups.isEmpty()) {
         this.blockGroups.add(new BlockEspGroup());
      }
   }

   private void migrateMobTypeGroups() {
      if (this.mobTypeGroups.isEmpty() && this.mobTypeEsp != null && this.mobTypeEsp.types != null && !this.mobTypeEsp.types.isEmpty()) {
         MobTypeEspGroup g = new MobTypeEspGroup();
         g.enabled = this.mobTypeEsp.enabled;
         g.types = new ArrayList<>(this.mobTypeEsp.types);
         g.color = this.mobTypeEsp.color;
         g.beacon = this.mobTypeEsp.beacon;
         g.scanRadius = this.mobTypeEsp.scanRadius;
         g.scanIntervalTicks = this.mobTypeEsp.scanIntervalTicks;
         this.mobTypeGroups.add(g);
      }

      this.mobTypeEsp = null;
      if (this.mobTypeGroups.isEmpty()) {
         this.mobTypeGroups.add(new MobTypeEspGroup());
      }
   }

   private void migrateEntityGroups() {
      if (this.entityGroups.isEmpty() && this.entityEsp != null && this.entityEsp.entities != null && !this.entityEsp.entities.isEmpty()) {
         EntityEspGroup g = new EntityEspGroup();
         g.enabled = this.entityEsp.enabled;
         g.entities = new ArrayList<>(this.entityEsp.entities);
         g.color = this.entityEsp.color;
         g.beacon = this.entityEsp.beacon;
         g.scanRadius = this.entityEsp.scanRadius;
         g.scanIntervalTicks = this.entityEsp.scanIntervalTicks;
         this.entityGroups.add(g);
      }

      this.entityEsp = null;
      if (this.entityGroups.isEmpty()) {
         this.entityGroups.add(new EntityEspGroup());
      }
   }

   public void save() {
      try {
         Files.createDirectories(CONFIG_PATH.getParent());
         Files.writeString(CONFIG_PATH, GSON.toJson(this));
      } catch (IOException e) {
         System.err.println("[ESP] Failed to save config: " + e.getMessage());
      }
   }

   private void ensureGroups() {
      if (this.groups.isEmpty()) {
         EspGroup g = new EspGroup();
         g.color = DEFAULT_COLORS[0];
         this.groups.add(g);
      }
   }

   public int nextGroupColor() {
      return DEFAULT_COLORS[this.groups.size() % DEFAULT_COLORS.length];
   }

   public boolean isGlobalEnabled() {
      return this.globalEnabled;
   }

   public void setGlobalEnabled(boolean v) {
      this.globalEnabled = v;
      this.save();
   }

   public double getLabelSearchRadius() {
      return this.labelSearchRadius;
   }

   public void setLabelSearchRadius(double v) {
      this.labelSearchRadius = v;
      this.save();
   }

   public List<EspGroup> getGroups() {
      return this.groups;
   }

   public EspConfig.GemstoneSettings getGemstoneSettings() {
      return this.gemstone;
   }

   public List<BlockEspGroup> getBlockGroups() {
      return this.blockGroups;
   }

   public List<EntityEspGroup> getEntityGroups() {
      return this.entityGroups;
   }

   public List<MobTypeEspGroup> getMobTypeGroups() {
      return this.mobTypeGroups;
   }

   public EspConfig.SafariEspSettings getSafariEspSettings() {
      return this.safariEsp;
   }

   public boolean isDebugLogging() {
      return this.debugLogging;
   }

   public void setDebugLogging(boolean v) {
      this.debugLogging = v;
      this.save();
   }

   public boolean isForceSpatialBinding() {
      return this.forceSpatialBinding;
   }

   public void setForceSpatialBinding(boolean v) {
      this.forceSpatialBinding = v;
      this.save();
   }

   public boolean showHypixelFeatures() {
      return !PlayerInfo.isInWorld() || HypixelInfo.isOnHypixel();
   }

   public boolean isOverlayEnabled() {
      return this.overlayEnabled;
   }

   public void setOverlayEnabled(boolean v) {
      this.overlayEnabled = v;
      this.save();
   }

   public double getOverlayAlpha() {
      return this.overlayAlpha;
   }

   public void setOverlayAlpha(double v) {
      this.overlayAlpha = v;
      this.save();
   }

   public boolean isCompatWarningDismissed() {
      return this.compatWarningDismissed;
   }

   public void setCompatWarningDismissed(boolean v) {
      this.compatWarningDismissed = v;
      this.save();
   }

   public boolean isUpdateCheckEnabled() {
      return this.updateCheckEnabled;
   }

   public void setUpdateCheckEnabled(boolean v) {
      this.updateCheckEnabled = v;
      this.save();
   }

   public static class BlockEspSettings {
      public boolean enabled = false;
      public List<String> blocks = new ArrayList<>();
      @ConfigOption(name = "Highlight Color", desc = "Colour of the box drawn around each approved block.")
      @ColorPicker
      public int color = 5636095;
      @ConfigOption(name = "Opacity", desc = "Fill opacity of each block box (outline is always stronger).")
      @Slider(min = 0.05, max = 1.0, step = 0.05)
      public double alpha = 0.35;
      @ConfigOption(name = "Beacon Beam", desc = "Vertical beam up from each highlighted block (many blocks = many beams).")
      @Toggle
      public boolean beacon = false;
      @ConfigOption(name = "Scan Radius", desc = "Cube half-extent scanned. Cost grows with the cube; high values on common blocks can lag.")
      @Slider(min = 8.0, max = 128.0, step = 2.0)
      public double scanRadius = 24.0;
      @ConfigOption(name = "Scan Interval (ticks)", desc = "Fallback ticks between scans (also rescans on movement/block change). 20 = 1s.")
      @Slider(min = 5.0, max = 200.0, step = 5.0)
      public int scanIntervalTicks = 20;
   }

   public static class EntityEspSettings {
      public boolean enabled = false;
      public List<String> entities = new ArrayList<>();
      public int color = 16733525;
      public boolean beacon = false;
      public double scanRadius = 48.0;
      public int scanIntervalTicks = 10;
   }

   public static class GemstoneSettings {
      @ConfigOption(name = "Enabled", desc = "Toggle gemstone block scanning on/off.")
      @Toggle
      public boolean enabled = false;
      @ConfigOption(name = "Select Gemstones", desc = "Pick which of the 12 gemstones to highlight (each in its own colour).")
      @Button(text = "Open gemstone list →")
      public final transient Runnable selectAction = () -> Minecraft.getInstance().gui.setScreen(new GemstoneEspScreen(Minecraft.getInstance().gui.screen()));
      @ConfigOption(name = "Scan Radius", desc = "Cube half-extent scanned around you. Cost grows with the cube of this.")
      @Slider(min = 10.0, max = 32.0, step = 2.0)
      public double scanRadius = 30.0;
      @ConfigOption(name = "Scan Interval (ticks)", desc = "How often the block scan runs. 40 = 2s.")
      @Slider(min = 5.0, max = 200.0, step = 5.0)
      public int scanIntervalTicks = 40;
      @ConfigOption(name = "Clump Merge Distance", desc = "Blocks within this distance join one clump. Raise to merge looser veins.")
      @Slider(min = 1.0, max = 15.0, step = 0.5)
      public double clusterMergeDistance = 3.0;
      public List<String> types = new ArrayList<>();
      @ConfigOption(name = "Opacity", desc = "Fill opacity of each gem box (outline is always stronger).")
      @Slider(min = 0.05, max = 1.0, step = 0.05)
      public double alpha = 0.35;
      @ConfigOption(name = "Highlight Clump Center Only", desc = "One box per clump instead of a box on every gem block.")
      @Toggle
      public boolean clumpCenterOnly = true;
      @ConfigOption(name = "Line to Nearest Clump", desc = "Draw a through-wall guide line to the nearest clump (hidden within 5 blocks).")
      @Toggle
      public boolean drawLineToNearest = false;
      @ConfigOption(name = "Line Color", desc = "Colour of the guide line. (Gem blocks use each gem's own colour.)")
      @ColorPicker
      @ShowIf("drawLineToNearest")
      public int color = 16777215;
      @ConfigOption(name = "Line Width", desc = "Thickness of the guide line.")
      @Slider(min = 1.0, max = 12.0, step = 0.5)
      @ShowIf("drawLineToNearest")
      public double lineWidth = 4.0;
      @ConfigOption(name = "Beacon Beam", desc = "Draw a vertical beam up from each clump.")
      @Toggle
      public boolean beacon = false;
      @ConfigOption(name = "Mineshaft", desc = "Automatic ESP adjustments while inside a Crystal-Hollows mineshaft.")
      @ConfigAccordion(expanded = false)
      public EspConfig.MineshaftSettings mineshaft = new EspConfig.MineshaftSettings();
   }

   public static class MineshaftSettings {
      @ConfigOption(name = "Auto Mineshaft Detection", desc = "&eEnable before entering:&r reads SkyHanni's mineshaft message and highlights only that gem.")
      @Toggle
      public boolean autoMineshaftDetect = false;
      @ConfigOption(name = "Highlight Mineshaft Mobs", desc = "Inside a mineshaft, force Mob Type ESP for Glacial mobs (restored when you leave).")
      @Toggle
      public boolean mineshaftMobEsp = true;
      @ConfigOption(name = "Mineshaft Mob Color", desc = "Highlight colour for Glacial mobs inside a mineshaft.")
      @ColorPicker
      @ShowIf("mineshaftMobEsp")
      public int mineshaftMobColor = 3386111;
   }

   public static class MobTypeEspSettings {
      public boolean enabled = false;
      public List<String> types = new ArrayList<>();
      public int color = 5635925;
      public boolean beacon = false;
      public double scanRadius = 16.0;
      public int scanIntervalTicks = 10;
   }

   public static class SafariEspSettings {
      @ConfigOption(name = "Enabled", desc = "In the Critter Safari zone, override Mob ESP to highlight the built-in critter list. Needs the global toggle.")
      @Toggle
      public boolean enabled = false;
      @ConfigOption(name = "Highlight Color", desc = "Colour of the glow/overlay (and the box on formless Interaction entities).")
      @ColorPicker
      public int color = 5636095;
      @ConfigOption(name = "Beacon Beam", desc = "Vertical beam up from each highlighted critter.")
      @Toggle
      public boolean beacon = false;
      @ConfigOption(name = "Scan Radius", desc = "How far to scan (bounded by server tracking ≈ 48).")
      @Slider(min = 8.0, max = 48.0, step = 2.0)
      public double scanRadius = 48.0;
      public int scanIntervalTicks = 10;
      @ConfigOption(name = "Highlight Bee Nests", desc = "While in the Safari zone, also outline Bee Nest blocks (own colour below).")
      @Toggle
      public boolean beeNest = true;
      @ConfigOption(name = "Bee Nest Color", desc = "Colour of the Bee Nest block highlight (separate from the critter colour).")
      @ColorPicker
      @ShowIf("beeNest")
      public int beeNestColor = 16762880;
      @ConfigOption(name = "Bee Nest Scan Radius", desc = "How far to scan for Bee Nest blocks (separate from the critter radius).")
      @Slider(min = 8.0, max = 48.0, step = 2.0)
      @ShowIf("beeNest")
      public double beeNestRadius = 32.0;
   }
}
