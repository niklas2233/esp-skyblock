package com.esp.core;

import com.playerapi.BeaconActions;
import com.playerapi.BoxActions;
import com.playerapi.EntityHighlightActions;
import com.playerapi.HypixelInfo;
import com.playerapi.PlayerInfo;
import com.playerapi.BoxActions.Box;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityEspManager {
   private static final EntityEspManager INSTANCE = new EntityEspManager();
   private static final String OVERLAY_OWNER = "esp-entities";
   private static final String BEACON_OWNER = "esp-entities-beacon";
   private static final String BOX_OWNER = "esp-entities-box";
   private volatile Map<Integer, Integer> highlighted = Map.of();
   private int tickCounter = 0;
   private Object lastLevel = null;
   private boolean publishedOverlay = false;
   private boolean publishedBox = false;
   private Set<EntityType<?>> safariTargets = Set.of();

   public static EntityEspManager getInstance() {
      return INSTANCE;
   }

   private EntityEspManager() {
   }

   public boolean isHighlighted(int entityId) {
      return this.highlighted.containsKey(entityId);
   }

   public int getColor(int entityId) {
      return this.highlighted.getOrDefault(entityId, 16777215);
   }

   public void tick() {
      EspConfig cfg = EspConfig.getInstance();
      if (cfg.isGlobalEnabled() && PlayerInfo.isInWorld()) {
         Minecraft mc = Minecraft.getInstance();
         ClientLevel level = mc.level;
         if (mc.player != null && level != null) {
            if (level != this.lastLevel) {
               this.lastLevel = level;
               this.highlighted = Map.of();
               EntityHighlightActions.clearOwner("esp-entities");
               BoxActions.clearOwner("esp-entities-box");
               this.publishedOverlay = false;
               this.publishedBox = false;
            }

            String area = AreaFilter.currentArea();
            EspConfig.SafariEspSettings safari = cfg.getSafariEspSettings();
            boolean safariActive = safari.enabled && HypixelInfo.isOnHypixel() && SafariEsp.isInSafari();
            List<EntityEspManager.Source> sources = new ArrayList<>();
            double maxRadius = 0.0;
            int minInterval = Integer.MAX_VALUE;
            if (safariActive) {
               if (this.safariTargets.isEmpty()) {
                  this.safariTargets = resolveTargets(SafariEsp.ENTITIES);
               }

               if (!this.safariTargets.isEmpty()) {
                  sources.add(new EntityEspManager.Source(this.safariTargets, safari.color, safari.beacon, safari.scanRadius));
                  maxRadius = safari.scanRadius;
                  minInterval = Math.max(1, safari.scanIntervalTicks);
               }
            } else {
               for (EntityEspGroup g : cfg.getEntityGroups()) {
                  if (g.enabled && !g.entities.isEmpty() && AreaFilter.allows(g.areaWhitelist, g.areaBlacklist, area)) {
                     int key = g.entities.hashCode();
                     if (key != g.resolvedKey || g.resolvedTargets.isEmpty()) {
                        g.resolvedTargets = resolveTargets(g.entities);
                        g.resolvedKey = key;
                     }

                     if (!g.resolvedTargets.isEmpty()) {
                        sources.add(new EntityEspManager.Source(g.resolvedTargets, g.color, g.beacon, g.scanRadius));
                        maxRadius = Math.max(maxRadius, g.scanRadius);
                        minInterval = Math.min(minInterval, Math.max(1, g.scanIntervalTicks));
                     }
                  }
               }
            }

            if (sources.isEmpty()) {
               this.clear();
            } else if (++this.tickCounter >= minInterval) {
               this.tickCounter = 0;
               double px = mc.player.getX();
               double py = mc.player.getY();
               double pz = mc.player.getZ();
               AABB box = new AABB(px - maxRadius, py - maxRadius, pz - maxRadius, px + maxRadius, py + maxRadius, pz + maxRadius);
               Map<Integer, Integer> map = new HashMap<>();
               Map<Vec3, Integer> beams = new HashMap<>();
               List<Box> boxes = new ArrayList<>();

               for (Entity e : level.getEntities(mc.player, box)) {
                  EntityType<?> type = e.getType();
                  double dx = Math.abs(e.getX() - px);
                  double dy = Math.abs(e.getY() - py);
                  double dz = Math.abs(e.getZ() - pz);

                  for (EntityEspManager.Source s : sources) {
                     if (s.targets().contains(type)) {
                        double r = s.radius();
                        if (!(dx > r) && !(dy > r) && !(dz > r)) {
                           map.put(e.getId(), s.color());
                           if (s.beacon()) {
                              beams.put(e.position(), s.color());
                           }

                           if (BuiltInRegistries.ENTITY_TYPE.getKey(type).toString().equals("minecraft:interaction")) {
                              boxes.add(new Box(e.getBoundingBox(), s.color()));
                           }
                           break;
                        }
                     }
                  }
               }

               this.highlighted = map;
               if (!map.isEmpty() && cfg.isOverlayEnabled()) {
                  EntityHighlightActions.setHighlights("esp-entities", map, (float)cfg.getOverlayAlpha());
                  this.publishedOverlay = true;
               } else if (this.publishedOverlay) {
                  EntityHighlightActions.clearOwner("esp-entities");
                  this.publishedOverlay = false;
               }

               if (!boxes.isEmpty()) {
                  BoxActions.setBoxes("esp-entities-box", boxes, (float)cfg.getOverlayAlpha(), 2.0F);
                  this.publishedBox = true;
               } else if (this.publishedBox) {
                  BoxActions.clearOwner("esp-entities-box");
                  this.publishedBox = false;
               }

               if (!beams.isEmpty()) {
                  BeaconActions.setBeacons("esp-entities-beacon", beams);
               } else {
                  BeaconActions.clearOwner("esp-entities-beacon");
               }
            }
         } else {
            this.clear();
         }
      } else {
         this.clear();
      }
   }

   private void clear() {
      if (!this.highlighted.isEmpty()) {
         this.highlighted = Map.of();
      }

      if (this.publishedOverlay) {
         EntityHighlightActions.clearOwner("esp-entities");
         this.publishedOverlay = false;
      }

      if (this.publishedBox) {
         BoxActions.clearOwner("esp-entities-box");
         this.publishedBox = false;
      }

      BeaconActions.clearOwner("esp-entities-beacon");
   }

   private static Set<EntityType<?>> resolveTargets(List<String> ids) {
      Set<EntityType<?>> set = new HashSet<>();

      for (String id : ids) {
         Identifier rl = Identifier.tryParse(id);
         if (rl != null) {
            BuiltInRegistries.ENTITY_TYPE.getOptional(rl).ifPresent(set::add);
         }
      }

      return set;
   }

   private record Source(Set<EntityType<?>> targets, int color, boolean beacon, double radius) {
   }
}
