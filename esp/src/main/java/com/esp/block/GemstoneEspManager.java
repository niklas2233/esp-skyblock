package com.esp.block;

import com.esp.core.EspConfig;
import com.playerapi.BeaconActions;
import com.playerapi.BlockHighlightActions;
import com.playerapi.HypixelInfo;
import com.playerapi.LineActions;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;

public class GemstoneEspManager {
   private static GemstoneEspManager INSTANCE;
   private static final double RESCAN_DIST_SQ = 64.0;
   private static final int MIN_RESCAN_INTERVAL = 5;
   private static final int BLOCK_CHANGE_DEBOUNCE = 8;
   private static final String OWNER = "esp-gemstone";
   private static final String LINE_OWNER = "esp-gemstone-line";
   private static final String BEACON_OWNER = "esp-gemstone-beacon";
   private static final double LINE_HIDE_DISTANCE = 5.0;
   private static final int CRYSTAL_X_MIN = -125;
   private static final int CRYSTAL_X_MAX = -117;
   private static final int CRYSTAL_Z_MIN = -179;
   private static final int CRYSTAL_Z_MAX = -171;
   private static final int CRYSTAL_Y_MIN = 5;
   private static final int CRYSTAL_Y_MAX = 21;
   private volatile List<BlockCluster> clusters = List.of();
   private boolean excludeCrystal = false;
   private boolean published = false;
   private int ticksSinceLastScan = 0;
   private int dirtyCountdown = 0;
   private ClientLevel lastLevel = null;
   private Vec3 lastScanOrigin = null;

   private GemstoneEspManager() {
   }

   public static GemstoneEspManager getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new GemstoneEspManager();
      }

      return INSTANCE;
   }

   public List<BlockCluster> getClusters() {
      return this.clusters;
   }

   public BlockCluster getNearest() {
      List<BlockCluster> snap = this.clusters;
      return snap.isEmpty() ? null : snap.get(0);
   }

   public void markDirty() {
      if (this.dirtyCountdown <= 0) {
         this.dirtyCountdown = 8;
      }
   }

   public void setCrystalExclusion(boolean v) {
      this.excludeCrystal = v;
   }

   private static boolean inCrystalStructure(int x, int y, int z) {
      return x >= -125 && x <= -117 && z >= -179 && z <= -171 && y >= 5 && y <= 21;
   }

   public void tick() {
      EspConfig.GemstoneSettings cfg = EspConfig.getInstance().getGemstoneSettings();
      Set<Block> targets = new HashSet<>();

      for (String name : cfg.types) {
         GemstoneTypes.Type t = GemstoneTypes.byName(name);
         if (t != null) {
            targets.add(t.glass());
            targets.add(t.pane());
         }
      }

      if (EspConfig.getInstance().isGlobalEnabled() && cfg.enabled && !targets.isEmpty() && HypixelInfo.isOnHypixel()) {
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         LocalPlayer player = mc.player;
         if (level != null && player != null) {
            if (level != this.lastLevel) {
               this.lastLevel = level;
               this.lastScanOrigin = null;
               this.clusters = List.of();
               this.ticksSinceLastScan = cfg.scanIntervalTicks;
               this.dirtyCountdown = 0;
               if (this.published) {
                  this.clearAllHighlights();
               }

               LineActions.clearOwner("esp-gemstone-line");
               this.excludeCrystal = false;
            }

            this.updateLine(player, cfg);
            this.ticksSinceLastScan++;
            if (this.ticksSinceLastScan >= 5) {
               Vec3 pos = player.position();
               boolean movedFar = this.lastScanOrigin == null || this.lastScanOrigin.distanceToSqr(pos) > 64.0;
               boolean dirtyFired = false;
               if (this.dirtyCountdown > 0 && --this.dirtyCountdown == 0) {
                  dirtyFired = true;
               }

               boolean timerFired = this.ticksSinceLastScan >= cfg.scanIntervalTicks;
               if (movedFar || dirtyFired || timerFired) {
                  this.ticksSinceLastScan = 0;
                  this.lastScanOrigin = pos;
                  Map<GemstoneTypes.Type, List<BlockPos>> byGem = this.scan(level, player, cfg, targets);
                  List<BlockPos> all = new ArrayList<>();
                  boolean any = false;

                  for (GemstoneTypes.Type t : GemstoneTypes.ALL) {
                     List<BlockPos> ps = byGem.get(t);
                     if (ps != null && !ps.isEmpty()) {
                        all.addAll(ps);
                        List<BlockPos> toHighlight = ps;
                        if (cfg.clumpCenterOnly) {
                           List<BlockCluster> perType = this.cluster(ps, player.position(), cfg);
                           List<BlockPos> centers = new ArrayList<>(perType.size());

                           for (BlockCluster c : perType) {
                              centers.add(c.centroid);
                           }

                           toHighlight = centers;
                        }

                        BlockHighlightActions.setHighlights(owner(t), toHighlight, t.color(), (float)cfg.alpha);
                        any = true;
                     } else {
                        BlockHighlightActions.clearOwner(owner(t));
                     }
                  }

                  this.published = any;
                  this.clusters = all.isEmpty() ? List.of() : this.cluster(all, player.position(), cfg);
                  if (cfg.beacon && !this.clusters.isEmpty()) {
                     Map<Vec3, Integer> beams = new HashMap<>();

                     for (BlockCluster c : this.clusters) {
                        beams.put(c.exactCenter, cfg.color);
                     }

                     BeaconActions.setBeacons("esp-gemstone-beacon", beams);
                  } else {
                     BeaconActions.clearOwner("esp-gemstone-beacon");
                  }
               }
            }
         }
      } else {
         if (!this.clusters.isEmpty()) {
            this.clusters = List.of();
            this.lastScanOrigin = null;
         }

         if (this.published) {
            this.clearAllHighlights();
         }

         LineActions.clearOwner("esp-gemstone-line");
         BeaconActions.clearOwner("esp-gemstone-beacon");
         this.dirtyCountdown = 0;
      }
   }

   private static String owner(GemstoneTypes.Type t) {
      return "esp-gemstone-" + t.name();
   }

   private void clearAllHighlights() {
      for (GemstoneTypes.Type t : GemstoneTypes.ALL) {
         BlockHighlightActions.clearOwner(owner(t));
      }

      this.published = false;
   }

   private void updateLine(LocalPlayer player, EspConfig.GemstoneSettings cfg) {
      if (!cfg.drawLineToNearest) {
         LineActions.clearOwner("esp-gemstone-line");
      } else {
         List<BlockCluster> snap = this.clusters;
         if (snap.isEmpty()) {
            LineActions.clearOwner("esp-gemstone-line");
         } else {
            Vec3 from = player.getEyePosition().subtract(0.0, 1.0, 0.0);
            BlockCluster nearest = null;
            double best = Double.MAX_VALUE;

            for (BlockCluster c : snap) {
               double d = from.distanceTo(c.exactCenter);
               if (d < best) {
                  best = d;
                  nearest = c;
               }
            }

            if (nearest != null && !(best < 5.0)) {
               LineActions.setLine("esp-gemstone-line", from, nearest.exactCenter, cfg.color, (float)cfg.lineWidth);
            } else {
               LineActions.clearOwner("esp-gemstone-line");
            }
         }
      }
   }

   private Map<GemstoneTypes.Type, List<BlockPos>> scan(ClientLevel level, LocalPlayer player, EspConfig.GemstoneSettings cfg, Set<Block> targets) {
      BlockPos origin = player.blockPosition();
      int r = (int)cfg.scanRadius;
      int minCX = origin.getX() - r >> 4;
      int maxCX = origin.getX() + r >> 4;
      int minCZ = origin.getZ() - r >> 4;
      int maxCZ = origin.getZ() + r >> 4;
      int minBuildY = level.getMinY();
      int sectionCount = level.getSectionsCount();
      int minSY = Math.max(origin.getY() - r - minBuildY >> 4, 0);
      int maxSY = Math.min(origin.getY() + r - minBuildY >> 4, sectionCount - 1);
      Map<GemstoneTypes.Type, List<BlockPos>> byGem = new HashMap<>();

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
                                       if (targets.contains(b) && (!this.excludeCrystal || !inCrystalStructure(bx, by, bz))) {
                                          GemstoneTypes.Type t = GemstoneTypes.byBlock(b);
                                          if (t != null) {
                                             byGem.computeIfAbsent(t, k -> new ArrayList<>()).add(new BlockPos(bx, by, bz));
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

      return byGem;
   }

   private List<BlockCluster> cluster(List<BlockPos> found, Vec3 playerVec, EspConfig.GemstoneSettings cfg) {
      double mergeDistSq = cfg.clusterMergeDistance * cfg.clusterMergeDistance;
      Set<BlockPos> unvisited = new HashSet<>(found);
      List<BlockCluster> result = new ArrayList<>();

      while (!unvisited.isEmpty()) {
         BlockPos seed = unvisited.iterator().next();
         unvisited.remove(seed);
         List<BlockPos> members = new ArrayList<>();
         members.add(seed);
         Queue<BlockPos> queue = new ArrayDeque<>();
         queue.add(seed);

         while (!queue.isEmpty()) {
            BlockPos current = queue.poll();
            Iterator<BlockPos> it = unvisited.iterator();

            while (it.hasNext()) {
               BlockPos candidate = it.next();
               if (current.distSqr(candidate) <= mergeDistSq) {
                  it.remove();
                  members.add(candidate);
                  queue.add(candidate);
               }
            }
         }

         result.add(new BlockCluster(members, playerVec));
      }

      result.sort(Comparator.comparingDouble(c -> c.distanceToPlayer));
      return Collections.unmodifiableList(result);
   }
}
