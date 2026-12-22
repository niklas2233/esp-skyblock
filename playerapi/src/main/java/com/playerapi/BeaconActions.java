package com.playerapi;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class BeaconActions {
   private static final double BEAM_HEIGHT = 300.0;
   private static final float BEAM_WIDTH = 5.0F;
   private static final int MAX_BEAMS = 300;
   private static final Map<String, Map<Vec3, Integer>> byOwner = new HashMap<>();

   private BeaconActions() {
   }

   public static void setBeacons(String owner, Map<Vec3, Integer> pointsToColor) {
      if (pointsToColor != null && !pointsToColor.isEmpty()) {
         byOwner.put(owner, new HashMap<>(pointsToColor));
      } else {
         byOwner.remove(owner);
      }
   }

   public static void clearOwner(String owner) {
      byOwner.remove(owner);
   }

   static void tick() {
      if (!byOwner.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         Level level = mc.level;
         if (level != null) {
            TemporaryCollection scope = mc.collectPerTickGizmos();

            try {
               for (Map<Vec3, Integer> group : byOwner.values()) {
                  int drawn = 0;

                  for (Entry<Vec3, Integer> e : group.entrySet()) {
                     if (drawn++ >= 300) {
                        break;
                     }

                     Vec3 base = e.getKey();
                     int argb = 0xFF000000 | e.getValue() & 16777215;
                     Gizmos.line(base, base.add(0.0, 300.0, 0.0), argb, 5.0F).setAlwaysOnTop();
                  }
               }
            } catch (Throwable var11) {
               if (scope != null) {
                  try {
                     scope.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (scope != null) {
               scope.close();
            }
         }
      }
   }
}
