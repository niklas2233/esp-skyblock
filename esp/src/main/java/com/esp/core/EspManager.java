package com.esp.core;

import com.esp.block.MineshaftDetector;
import com.playerapi.BeaconActions;
import com.playerapi.EntityHighlightActions;
import com.playerapi.HypixelInfo;
import com.playerapi.PlayerInfo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EspManager {
   private static final EspManager INSTANCE = new EspManager();
   private static final long LATCH_TIMEOUT_MS = 15000L;
   private static final String OVERLAY_OWNER = "esp";
   private static final String LABEL_BEACON_OWNER = "esp-label-beacon";
   private static final String MOBTYPE_BEACON_OWNER = "esp-mobtype-beacon";
   private Object lastLevel = null;
   private final EspGroup mineshaftSynthetic = new EspGroup();
   private volatile Map<Integer, Integer> highlighted = Map.of();
   private static final int ID_ADJACENCY_SPAN = 4;

   public static EspManager getInstance() {
      return INSTANCE;
   }

   private EspManager() {
   }

   public void tick() {
      EspConfig cfg = EspConfig.getInstance();
      if (cfg.isGlobalEnabled() && PlayerInfo.isInWorld()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && mc.level != null) {
            if (mc.level != this.lastLevel) {
               this.lastLevel = mc.level;
               this.wipeAllLatches(cfg);
               this.highlighted = Map.of();
               EntityHighlightActions.clearOwner("esp");
            }

            String area = AreaFilter.currentArea();
            List<EspGroup> activeGroups = new ArrayList<>();
            List<EspGroup> labelActive = new ArrayList<>();
            double maxRadius = 0.0;

            for (EspGroup g : cfg.getGroups()) {
               if (g.enabled && !g.patterns.isBlank() && AreaFilter.allows(g.areaWhitelist, g.areaBlacklist, area)) {
                  activeGroups.add(g);
                  labelActive.add(g);
                  if (g.scanRadius > maxRadius) {
                     maxRadius = g.scanRadius;
                  }
               } else {
                  g.cachedHighlighted.clear();
                  g.latchExpiry.clear();
               }
            }

            List<EspGroup> mobTypeActive = this.syncMobTypeGroups(cfg, area);

            for (EspGroup g : mobTypeActive) {
               activeGroups.add(g);
               if (g.scanRadius > maxRadius) {
                  maxRadius = g.scanRadius;
               }
            }

            if (activeGroups.isEmpty()) {
               if (!this.highlighted.isEmpty()) {
                  this.highlighted = Map.of();
               }

               this.wipeAllLatches(cfg);
               EntityHighlightActions.clearOwner("esp");
               this.clearBeacons();
            } else {
               double px = mc.player.getX();
               double py = mc.player.getY();
               double pz = mc.player.getZ();
               AABB searchBox = new AABB(px - maxRadius, py - maxRadius, pz - maxRadius, px + maxRadius, py + maxRadius, pz + maxRadius);
               List<Entity> nearby = mc.level.getEntities(mc.player, searchBox);
               List<EspManager.LabelCandidate> labels = new ArrayList<>();
               List<Entity> mobPool = new ArrayList<>();

               for (Entity e : nearby) {
                  String text = getLabelText(e);
                  if (text != null) {
                     labels.add(new EspManager.LabelCandidate(e, text));
                  } else if (e instanceof LivingEntity && !(e instanceof ArmorStand) && !(e instanceof Display)) {
                     mobPool.add(e);
                  }
               }

               double labelSearchRadius = cfg.getLabelSearchRadius();
               boolean debug = cfg.isDebugLogging();
               boolean idAdjacency = HypixelInfo.isOnHypixel() && !cfg.isForceSpatialBinding();
               boolean willScan = false;

               for (EspGroup g : activeGroups) {
                  if (g.tickCounter + 1 >= g.scanIntervalTicks) {
                     willScan = true;
                     break;
                  }
               }

               if (debug && willScan) {
                  System.out
                     .println(
                        "[ESP][DEBUG] Scan tick: "
                           + nearby.size()
                           + " entities in range ("
                           + (int)maxRadius
                           + " blocks), "
                           + labels.size()
                           + " labels, "
                           + mobPool.size()
                           + " mob candidates."
                     );
               }

               for (EspGroup group : activeGroups) {
                  group.tickCounter++;
                  if (group.tickCounter >= group.scanIntervalTicks) {
                     group.tickCounter = 0;
                     if (group.cachedMatcher == null || !group.patterns.equals(group.cachedPatternKey)) {
                        group.cachedMatcher = new PatternMatcher(group.patterns);
                        group.cachedPatternKey = group.patterns;
                     }

                     PatternMatcher matcher = group.cachedMatcher;
                     if (matcher.isEmpty()) {
                        group.cachedHighlighted.clear();
                        group.latchExpiry.clear();
                        if (debug) {
                           System.out.println("[ESP][DEBUG] Group '" + group.name + "': pattern string is empty/unparseable — skipped.");
                        }
                     } else {
                        double r = group.scanRadius;
                        long now = System.currentTimeMillis();
                        int inRadius = 0;
                        int matchedCount = 0;
                        int resolvedCount = 0;
                        EspManager.LabelCandidate firstMatch = null;
                        Entity firstMatchMob = null;

                        for (EspManager.LabelCandidate label : labels) {
                           double lx = label.entity.getX();
                           double ly = label.entity.getY();
                           double lz = label.entity.getZ();
                           if (!(Math.abs(lx - px) > r) && !(Math.abs(ly - py) > r) && !(Math.abs(lz - pz) > r)) {
                              inRadius++;
                              if (matcher.matches(label.text)) {
                                 matchedCount++;
                                 Entity mob = idAdjacency
                                    ? findMobByIdAdjacency(label.entity, mc.level, labelSearchRadius)
                                    : findMobNearLabel(label.entity.position(), mobPool, labelSearchRadius);
                                 if (mob != null) {
                                    group.cachedHighlighted.put(mob.getId(), group.color);
                                    group.latchExpiry.put(mob.getId(), now + 15000L);
                                    resolvedCount++;
                                 }

                                 if (firstMatch == null) {
                                    firstMatch = label;
                                    firstMatchMob = mob;
                                 }
                              }
                           }
                        }

                        if (debug) {
                           System.out
                              .println(
                                 "[ESP][DEBUG] Group '"
                                    + group.name
                                    + "' (pattern=\""
                                    + group.patterns
                                    + "\", radius="
                                    + r
                                    + "): "
                                    + inRadius
                                    + " labels in radius, "
                                    + matchedCount
                                    + " matched pattern, "
                                    + resolvedCount
                                    + " resolved to a mob."
                              );
                           if (matchedCount == 0 && inRadius > 0) {
                              StringBuilder samples = new StringBuilder();
                              int shown = 0;
                              Iterator var64 = labels.iterator();

                              while (true) {
                                 if (var64.hasNext()) {
                                    EspManager.LabelCandidate l = (EspManager.LabelCandidate)var64.next();
                                    double lx = l.entity.getX();
                                    double ly = l.entity.getY();
                                    double lz = l.entity.getZ();
                                    if (Math.abs(lx - px) > r || Math.abs(ly - py) > r || Math.abs(lz - pz) > r) {
                                       continue;
                                    }

                                    if (shown > 0) {
                                       samples.append(" | ");
                                    }

                                    samples.append('"').append(l.text).append('"');
                                    if (++shown < 5) {
                                       continue;
                                    }
                                 }

                                 System.out.println("[ESP][DEBUG]   No matches. Sample label text seen: " + (samples.length() > 0 ? samples : "(none)"));
                                 break;
                              }
                           } else if (matchedCount > 0 && firstMatch != null) {
                              Vec3 lp = firstMatch.entity.position();
                              String coords = String.format("(%.1f, %.1f, %.1f)", lp.x, lp.y, lp.z);
                              if (firstMatchMob != null) {
                                 Vec3 mp = firstMatchMob.position();
                                 double dist = mp.distanceTo(mc.player.position());
                                 System.out
                                    .println(
                                       "[ESP][DEBUG]   First match: text=\""
                                          + firstMatch.text
                                          + "\" at "
                                          + coords
                                          + " -> resolved mob "
                                          + firstMatchMob.getType().toShortString()
                                          + " (id="
                                          + firstMatchMob.getId()
                                          + ") at distance "
                                          + String.format("%.1f", dist)
                                          + " blocks."
                                    );
                              } else {
                                 System.out
                                    .println(
                                       "[ESP][DEBUG]   First match: text=\""
                                          + firstMatch.text
                                          + "\" at "
                                          + coords
                                          + " -> NO mob found within "
                                          + labelSearchRadius
                                          + " blocks (XZ) / 0-6 blocks below label (Y). "
                                          + mobPool.size()
                                          + " mob candidates were in the full scan pool."
                                    );
                              }
                           } else if (inRadius == 0) {
                              System.out
                                 .println(
                                    "[ESP][DEBUG]   No labels at all within " + r + " blocks of player. Total labels found anywhere in scan: " + labels.size()
                                 );
                           }
                        }
                     }
                  }
               }

               long nowMerge = System.currentTimeMillis();
               Map<Integer, Integer> merged = new HashMap<>();

               for (EspGroup group : activeGroups) {
                  Iterator<Entry<Integer, Integer>> it = group.cachedHighlighted.entrySet().iterator();

                  while (it.hasNext()) {
                     Entry<Integer, Integer> entry = it.next();
                     int id = entry.getKey();
                     if (mc.level.getEntity(id) == null) {
                        it.remove();
                        group.latchExpiry.remove(id);
                     } else {
                        Long expiry = group.latchExpiry.get(id);
                        if (expiry != null && nowMerge <= expiry) {
                           merged.putIfAbsent(id, entry.getValue());
                        } else {
                           it.remove();
                           group.latchExpiry.remove(id);
                        }
                     }
                  }
               }

               this.highlighted = merged;
               if (cfg.isOverlayEnabled()) {
                  EntityHighlightActions.setHighlights("esp", merged, (float)cfg.getOverlayAlpha());
               } else {
                  EntityHighlightActions.clearOwner("esp");
               }

               this.publishBeacons(mc, cfg, labelActive, mobTypeActive);
            }
         }
      } else {
         if (!this.highlighted.isEmpty()) {
            this.highlighted = Map.of();
            this.wipeAllLatches(cfg);
         }

         this.lastLevel = null;
         EntityHighlightActions.clearOwner("esp");
         this.clearBeacons();
      }
   }

   private void publishBeacons(Minecraft mc, EspConfig cfg, List<EspGroup> labelActive, List<EspGroup> mobTypeActive) {
      Map<Vec3, Integer> beams = new HashMap<>();

      for (EspGroup g : labelActive) {
         if (g.beacon) {
            for (Entry<Integer, Integer> e : g.cachedHighlighted.entrySet()) {
               Entity ent = mc.level.getEntity(e.getKey());
               if (ent != null) {
                  beams.put(ent.position(), e.getValue());
               }
            }
         }
      }

      if (beams.isEmpty()) {
         BeaconActions.clearOwner("esp-label-beacon");
      } else {
         BeaconActions.setBeacons("esp-label-beacon", beams);
      }

      Map<Vec3, Integer> mtBeams = new HashMap<>();

      for (EspGroup g : mobTypeActive) {
         if (g.beacon) {
            for (Entry<Integer, Integer> e : g.cachedHighlighted.entrySet()) {
               Entity ent = mc.level.getEntity(e.getKey());
               if (ent != null) {
                  mtBeams.put(ent.position(), e.getValue());
               }
            }
         }
      }

      if (mtBeams.isEmpty()) {
         BeaconActions.clearOwner("esp-mobtype-beacon");
      } else {
         BeaconActions.setBeacons("esp-mobtype-beacon", mtBeams);
      }
   }

   private void clearBeacons() {
      BeaconActions.clearOwner("esp-label-beacon");
      BeaconActions.clearOwner("esp-mobtype-beacon");
   }

   public boolean isHighlighted(int entityId) {
      return this.highlighted.containsKey(entityId);
   }

   public int getColor(int entityId) {
      return this.highlighted.getOrDefault(entityId, 16777215);
   }

   private void wipeAllLatches(EspConfig cfg) {
      for (EspGroup g : cfg.getGroups()) {
         g.cachedHighlighted.clear();
         g.latchExpiry.clear();
      }

      for (MobTypeEspGroup g : cfg.getMobTypeGroups()) {
         g.synthetic.cachedHighlighted.clear();
         g.synthetic.latchExpiry.clear();
      }

      this.mineshaftSynthetic.cachedHighlighted.clear();
      this.mineshaftSynthetic.latchExpiry.clear();
   }

   private List<EspGroup> syncMobTypeGroups(EspConfig cfg, String area) {
      List<EspGroup> out = new ArrayList<>();
      boolean hypixel = HypixelInfo.isOnHypixel();

      for (MobTypeEspGroup g : cfg.getMobTypeGroups()) {
         EspGroup syn = g.synthetic;
         if (hypixel && g.enabled && g.types != null && !g.types.isEmpty() && AreaFilter.allows(g.areaWhitelist, g.areaBlacklist, area)) {
            if (!g.types.equals(g.patternKey)) {
               syn.patterns = MobTypes.patternFor(g.types);
               g.patternKey = new ArrayList<>(g.types);
            }

            if (syn.patterns.isEmpty()) {
               syn.cachedHighlighted.clear();
               syn.latchExpiry.clear();
            } else {
               syn.enabled = true;
               syn.name = g.name;
               syn.color = g.color;
               syn.beacon = g.beacon;
               syn.scanRadius = g.scanRadius;
               syn.scanIntervalTicks = g.scanIntervalTicks;
               out.add(syn);
            }
         } else {
            syn.cachedHighlighted.clear();
            syn.latchExpiry.clear();
         }
      }

      MineshaftDetector md = MineshaftDetector.getInstance();
      if (md.isMineshaftMobActive()) {
         if (this.mineshaftSynthetic.patterns.isEmpty()) {
            this.mineshaftSynthetic.patterns = MobTypes.patternFor(List.of("Glacial"));
         }

         if (!this.mineshaftSynthetic.patterns.isEmpty()) {
            this.mineshaftSynthetic.enabled = true;
            this.mineshaftSynthetic.name = "Mineshaft";
            this.mineshaftSynthetic.color = md.getMineshaftMobColor();
            this.mineshaftSynthetic.beacon = false;
            this.mineshaftSynthetic.scanRadius = 24.0;
            this.mineshaftSynthetic.scanIntervalTicks = 10;
            out.add(this.mineshaftSynthetic);
         }
      } else {
         this.mineshaftSynthetic.cachedHighlighted.clear();
         this.mineshaftSynthetic.latchExpiry.clear();
      }

      return out;
   }

   private static String getLabelText(Entity e) {
      if (e instanceof TextDisplay td) {
         Component c = td.getText();
         return c != null ? c.getString() : null;
      } else {
         Component name = e.getCustomName();
         return name != null ? name.getString() : null;
      }
   }

   private static Entity findMobNearLabel(Vec3 labelPos, List<Entity> mobPool, double searchRadius) {
      Entity closest = null;
      double closestDist = Double.MAX_VALUE;
      double r2 = searchRadius * searchRadius;

      for (Entity e : mobPool) {
         double dx = labelPos.x - e.getX();
         double dy = labelPos.y - e.getY();
         double dz = labelPos.z - e.getZ();
         if (!(dy < 0.0) && !(dy > 6.0)) {
            double xzDist2 = dx * dx + dz * dz;
            if (xzDist2 < r2 && xzDist2 < closestDist) {
               closestDist = xzDist2;
               closest = e;
            }
         }
      }

      return closest;
   }

   private static Entity findMobByIdAdjacency(Entity label, Level level, double searchRadius) {
      if (level == null) {
         return null;
      }

      int id = label.getId();
      double r2 = searchRadius * searchRadius;

      for (int i = 1; i <= 4; i++) {
         Entity e = level.getEntity(id - i);
         if (e != null && e instanceof LivingEntity && !(e instanceof ArmorStand) && !(e instanceof Display)) {
            double dx = label.getX() - e.getX();
            double dy = label.getY() - e.getY();
            double dz = label.getZ() - e.getZ();
            if (!(dx * dx + dz * dz > r2) && !(dy < -1.0) && !(dy > 6.0)) {
               return e;
            }
         }
      }

      return null;
   }

   private record LabelCandidate(Entity entity, String text) {
   }
}
