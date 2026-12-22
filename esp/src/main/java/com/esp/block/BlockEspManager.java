package com.esp.block;

import com.esp.core.AreaFilter;
import com.esp.core.EspConfig;
import com.playerapi.BeaconActions;
import com.playerapi.BlockHighlightActions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;

public class BlockEspManager {
   private static BlockEspManager INSTANCE;
   private static final double RESCAN_DIST_SQ = 64.0;
   private static final int MIN_RESCAN_INTERVAL = 5;
   private static final int BLOCK_CHANGE_DEBOUNCE = 8;
   private static final int MAX_HIGHLIGHTS = 3000;
   private int ticksSinceLastScan = 0;
   private int dirtyCountdown = 0;
   private ClientLevel lastLevel = null;
   private Vec3 lastScanOrigin = null;
   private Set<String> activeIds = new HashSet<>();

   private BlockEspManager() {
   }

   public static BlockEspManager getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new BlockEspManager();
      }

      return INSTANCE;
   }

   public void markDirty() {
      if (this.dirtyCountdown <= 0) {
         this.dirtyCountdown = 8;
      }
   }

   public void tick() {
      EspConfig root = EspConfig.getInstance();
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      LocalPlayer player = mc.player;
      if (level != this.lastLevel) {
         this.lastLevel = level;
         this.lastScanOrigin = null;

         for (BlockEspGroup g : root.getBlockGroups()) {
            g.published = false;
            g.ticksSinceScan = g.scanIntervalTicks;
            g.resolvedTargets = Set.of();
            g.resolvedKey = 0;
         }
      }

      boolean off = !root.isGlobalEnabled() || level == null || player == null;
      List<BlockEspGroup> active = new ArrayList<>();
      Set<String> nowActive = new HashSet<>();
      if (!off) {
         String area = AreaFilter.currentArea();

         for (BlockEspGroup g : root.getBlockGroups()) {
            if (g.enabled && !g.blocks.isEmpty() && AreaFilter.allows(g.areaWhitelist, g.areaBlacklist, area)) {
               int key = g.blocks.hashCode();
               if (key != g.resolvedKey || g.resolvedTargets.isEmpty()) {
                  g.resolvedTargets = resolveTargets(g.blocks);
                  g.resolvedKey = key;
               }

               if (g.resolvedTargets.isEmpty()) {
                  g.published = false;
               } else {
                  active.add(g);
                  nowActive.add(g.id);
               }
            } else {
               g.published = false;
            }
         }
      }

      this.ticksSinceLastScan++;
      boolean scanNow = false;
      if (!active.isEmpty()) {
         int interval = Integer.MAX_VALUE;

         for (BlockEspGroup g : active) {
            interval = Math.min(interval, g.scanIntervalTicks);
         }

         interval = Math.max(interval, 5);
         Vec3 pos = player.position();
         boolean setChanged = !nowActive.equals(this.activeIds);
         boolean movedFar = this.lastScanOrigin == null || this.lastScanOrigin.distanceToSqr(pos) > 64.0;
         boolean dirtyFired = this.dirtyCountdown > 0 && --this.dirtyCountdown == 0;
         if (this.ticksSinceLastScan >= 5 && (setChanged || movedFar || dirtyFired || this.ticksSinceLastScan >= interval)) {
            scanNow = true;
            this.ticksSinceLastScan = 0;
            this.lastScanOrigin = pos;
         }
      }

      if (scanNow) {
         Set<Block> union = new HashSet<>();
         int maxRadius = 0;

         for (BlockEspGroup g : active) {
            union.addAll(g.resolvedTargets);
            maxRadius = Math.max(maxRadius, (int)g.scanRadius);
         }

         List<BlockEspManager.Hit> hits = this.scanAll(level, player, maxRadius, union);
         BlockPos origin = player.blockPosition();

         for (BlockEspGroup g : active) {
            int r = (int)g.scanRadius;
            List<BlockPos> found = new ArrayList<>();

            for (BlockEspManager.Hit h : hits) {
               if (g.resolvedTargets.contains(h.block())
                  && Math.abs(h.pos().getX() - origin.getX()) <= r
                  && Math.abs(h.pos().getY() - origin.getY()) <= r
                  && Math.abs(h.pos().getZ() - origin.getZ()) <= r) {
                  found.add(h.pos());
               }
            }

            if (!found.isEmpty()) {
               BlockHighlightActions.setHighlights(g.owner(), found, g.color, (float)g.alpha);
               g.published = true;
               if (!g.beacon) {
                  BeaconActions.clearOwner(g.beaconOwner());
               } else {
                  Map<Vec3, Integer> beams = new HashMap<>();

                  for (BlockPos p : found) {
                     beams.put(new Vec3(p.getX() + 0.5, p.getY(), p.getZ() + 0.5), g.color);
                  }

                  BeaconActions.setBeacons(g.beaconOwner(), beams);
               }
            } else if (g.published) {
               BlockHighlightActions.clearOwner(g.owner());
               BeaconActions.clearOwner(g.beaconOwner());
               g.published = false;
            }
         }
      }

      for (String id : this.activeIds) {
         if (!nowActive.contains(id)) {
            BlockHighlightActions.clearOwner("esp-blocks-" + id);
            BeaconActions.clearOwner("esp-blocks-beacon-" + id);
         }
      }

      this.activeIds = nowActive;
   }

   private static Set<Block> resolveTargets(List<String> ids) {
      Set<Block> set = new HashSet<>();

      for (String id : ids) {
         Identifier rl = Identifier.tryParse(id);
         if (rl != null) {
            Block b = (Block)BuiltInRegistries.BLOCK.getValue(rl);
            if (b != null && b != Blocks.AIR) {
               set.add(b);
            }
         }
      }

      return set;
   }

   private List<BlockEspManager.Hit> scanAll(ClientLevel level, LocalPlayer player, int r, Set<Block> targets) {
      BlockPos origin = player.blockPosition();
      int minCX = origin.getX() - r >> 4;
      int maxCX = origin.getX() + r >> 4;
      int minCZ = origin.getZ() - r >> 4;
      int maxCZ = origin.getZ() + r >> 4;
      int minBuildY = level.getMinY();
      int sectionCount = level.getSectionsCount();
      int minSY = Math.max(origin.getY() - r - minBuildY >> 4, 0);
      int maxSY = Math.min(origin.getY() + r - minBuildY >> 4, sectionCount - 1);
      List<BlockEspManager.Hit> found = new ArrayList<>();

      for (int cx = minCX; cx <= maxCX; cx++) {
         for (int cz = minCZ; cz <= maxCZ; cz++) {
            if (level.hasChunk(cx, cz)) {
               LevelChunk chunk = level.getChunk(cx, cz);

               for (int sy = minSY; sy <= maxSY; sy++) {
                  LevelChunkSection section = chunk.getSection(sy);
                  if (!section.hasOnlyAir() && section.getStates().maybeHas(s -> targets.contains(s.getBlock()))) {
                     int baseX = cx << 4;
                     int baseY = minBuildY + (sy << 4);
                     int baseZ = cz << 4;

                     for (int lx = 0; lx < 16; lx++) {
                        int bx = baseX + lx;
                        if (bx >= origin.getX() - r && bx <= origin.getX() + r) {
                           for (int ly = 0; ly < 16; ly++) {
                              int by = baseY + ly;
                              if (by >= origin.getY() - r && by <= origin.getY() + r) {
                                 for (int lz = 0; lz < 16; lz++) {
                                    int bz = baseZ + lz;
                                    if (bz >= origin.getZ() - r && bz <= origin.getZ() + r) {
                                       Block b = section.getBlockState(lx, ly, lz).getBlock();
                                       if (targets.contains(b)) {
                                          found.add(new BlockEspManager.Hit(new BlockPos(bx, by, bz), b));
                                          if (found.size() >= 3000) {
                                             return found;
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return found;
   }

   private record Hit(BlockPos pos, Block block) {
   }
}
