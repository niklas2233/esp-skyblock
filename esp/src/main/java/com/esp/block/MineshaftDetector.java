package com.esp.block;

import com.esp.core.EspConfig;
import com.playerapi.HypixelInfo;
import com.playerapi.TabListInfo;
import java.util.ArrayList;
import java.util.List;

public final class MineshaftDetector {
   private static final MineshaftDetector INSTANCE = new MineshaftDetector();
   private static final int LEAVE_CONFIRM_TICKS = 10;
   private volatile String pendingConfirm = null;
   private boolean overrideActive = false;
   private boolean gemOverridden = false;
   private boolean mobOverridden = false;
   private boolean savedGemEnabled = false;
   private List<String> savedGemTypes = new ArrayList<>();
   private int outTicks = 0;

   public static MineshaftDetector getInstance() {
      return INSTANCE;
   }

   private MineshaftDetector() {
   }

   private static EspConfig.MineshaftSettings settings() {
      return EspConfig.getInstance().getGemstoneSettings().mineshaft;
   }

   private static boolean anyFeatureOn() {
      EspConfig.MineshaftSettings ms = settings();
      return ms.autoMineshaftDetect || ms.mineshaftMobEsp;
   }

   public void tick() {
      if (!HypixelInfo.isOnHypixel()) {
         if (this.overrideActive) {
            this.exitMineshaft("Left Hypixel");
         }

         this.outTicks = 0;
      } else if (!anyFeatureOn()) {
         if (this.overrideActive) {
            this.exitMineshaft("Mineshaft detection off");
         }

         this.outTicks = 0;
      } else if (this.overrideActive) {
         if (inMineshaft()) {
            this.outTicks = 0;
         } else if (++this.outTicks >= 10) {
            this.exitMineshaft("Left the mineshaft");
         }
      }
   }

   private static boolean inMineshaft() {
      String area = TabListInfo.findLineContaining("Area:");
      return area != null && area.toLowerCase().contains("mineshaft");
   }

   private void enterMineshaft() {
      if (!this.overrideActive) {
         EspConfig cfg = EspConfig.getInstance();
         EspConfig.GemstoneSettings g = cfg.getGemstoneSettings();
         this.savedGemEnabled = g.enabled;
         this.savedGemTypes = new ArrayList<>(g.types);
         this.overrideActive = true;
         this.outTicks = 0;
      }
   }

   private void exitMineshaft(String reason) {
      GemstoneEspManager.getInstance().setCrystalExclusion(false);
      if (this.overrideActive) {
         EspConfig cfg = EspConfig.getInstance();
         if (this.gemOverridden) {
            EspConfig.GemstoneSettings g = cfg.getGemstoneSettings();
            g.enabled = this.savedGemEnabled;
            g.types = new ArrayList<>(this.savedGemTypes);
         }

         this.overrideActive = false;
         this.gemOverridden = false;
         this.mobOverridden = false;
         this.outTicks = 0;
         cfg.save();
         this.pendingConfirm = "§b[ESP] " + reason + " — restored your previous ESP setup.";
      }
   }

   public void onChatMessage(String raw) {
      if (raw != null && anyFeatureOn()) {
         String norm = raw.replaceAll("(?i)§[0-9A-FK-OR]", "").toLowerCase();
         if (norm.contains("[skyhanni] you entered") && norm.contains("mineshaft")) {
            boolean crystal = norm.contains("crystal");
            GemstoneTypes.Type gem = null;

            for (GemstoneTypes.Type t : GemstoneTypes.ALL) {
               if (norm.contains(t.name().toLowerCase())) {
                  gem = t;
                  break;
               }
            }

            if (gem == null && norm.contains("littlefoot")) {
               gem = GemstoneTypes.byName("Aquamarine");
            }

            this.apply(gem, crystal);
         }
      }
   }

   private void apply(GemstoneTypes.Type gem, boolean crystal) {
      this.enterMineshaft();
      EspConfig cfg = EspConfig.getInstance();
      EspConfig.MineshaftSettings ms = cfg.getGemstoneSettings().mineshaft;
      GemstoneEspManager.getInstance().setCrystalExclusion(crystal);
      StringBuilder msg = new StringBuilder("§b[ESP] ").append(crystal ? "Crystal mineshaft" : "Mineshaft").append(" —");
      if (ms.autoMineshaftDetect) {
         this.gemOverridden = true;
         EspConfig.GemstoneSettings g = cfg.getGemstoneSettings();
         if (gem == null) {
            g.enabled = false;
            g.types = new ArrayList<>();
            msg.append(" no gemstone;");
         } else {
            g.types = new ArrayList<>(List.of(gem.name()));
            g.enabled = true;
            msg.append(" gem §f").append(gem.name()).append("§b;");
         }
      }

      if (ms.mineshaftMobEsp) {
         this.mobOverridden = true;
         msg.append(" highlighting §fGlacial§b mobs;");
      }

      cfg.save();
      if (crystal && this.gemOverridden) {
         msg.append(" (excluding the central structure)");
      }

      this.pendingConfirm = msg.toString().replaceAll(";$", ".");
   }

   public boolean isMineshaftMobActive() {
      return this.overrideActive && this.mobOverridden;
   }

   public int getMineshaftMobColor() {
      return settings().mineshaftMobColor;
   }

   public String takePendingConfirm() {
      String p = this.pendingConfirm;
      this.pendingConfirm = null;
      return p;
   }
}
