package com.esp.block;

import com.esp.core.EspConfig;
import com.esp.core.SafariEsp;
import com.playerapi.BlockHighlightActions;
import com.playerapi.HypixelInfo;
import com.playerapi.PlayerInfo;
import com.playerapi.WorldInfo;
import com.playerapi.types.BlockSnapshot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;

public final class SafariBlockEspManager {
   private static final SafariBlockEspManager INSTANCE = new SafariBlockEspManager();
   private static final String OWNER = "esp-safari-block";
   private static final String BEE_NEST_ID = "minecraft:bee_nest";
   private static final int SCAN_INTERVAL = 20;
   private static final float ALPHA = 0.35F;
   private int ticks;
   private boolean published;

   public static SafariBlockEspManager getInstance() {
      return INSTANCE;
   }

   private SafariBlockEspManager() {
   }

   public void tick() {
      EspConfig cfg = EspConfig.getInstance();
      EspConfig.SafariEspSettings safari = cfg.getSafariEspSettings();
      boolean active = cfg.isGlobalEnabled()
         && safari.enabled
         && safari.beeNest
         && PlayerInfo.isInWorld()
         && HypixelInfo.isOnHypixel()
         && SafariEsp.isInSafari();
      if (!active) {
         this.clear();
      } else if (++this.ticks >= 20) {
         this.ticks = 0;
         List<BlockSnapshot> snaps = WorldInfo.getNearbyBlocks(safari.beeNestRadius, "minecraft:bee_nest");
         if (snaps.isEmpty()) {
            this.clear();
         } else {
            List<BlockPos> positions = new ArrayList<>(snaps.size());

            for (BlockSnapshot s : snaps) {
               positions.add(new BlockPos(s.x(), s.y(), s.z()));
            }

            BlockHighlightActions.setHighlights("esp-safari-block", positions, safari.beeNestColor, 0.35F);
            this.published = true;
         }
      }
   }

   private void clear() {
      if (this.published) {
         BlockHighlightActions.clearOwner("esp-safari-block");
         this.published = false;
      }
   }
}
