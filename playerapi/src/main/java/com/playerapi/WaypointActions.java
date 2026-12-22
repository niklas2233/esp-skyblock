package com.playerapi;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.world.phys.Vec3;

public final class WaypointActions {
   private static final double BEAM_HEIGHT = 4.0;
   private static final float BEAM_WIDTH = 3.0F;
   private static final Map<String, List<WaypointActions.Waypoint>> byOwner = new HashMap<>();

   private WaypointActions() {
   }

   public static void setWaypoints(String owner, Collection<WaypointActions.Waypoint> waypoints) {
      if (waypoints != null && !waypoints.isEmpty()) {
         byOwner.put(owner, new ArrayList<>(waypoints));
      } else {
         byOwner.remove(owner);
      }
   }

   public static void setWaypoint(String owner, Vec3 pos, String name, int color) {
      if (pos == null) {
         byOwner.remove(owner);
      } else {
         byOwner.put(owner, List.of(new WaypointActions.Waypoint(pos, name == null ? "" : name, color)));
      }
   }

   public static void clearOwner(String owner) {
      byOwner.remove(owner);
   }

   static void tick() {
      if (!byOwner.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         if (mc.level != null && player != null) {
            TemporaryCollection scope = mc.collectPerTickGizmos();

            try {
               for (List<WaypointActions.Waypoint> list : byOwner.values()) {
                  for (WaypointActions.Waypoint w : list) {
                     int argb = 0xFF000000 | w.color() & 16777215;
                     Vec3 base = w.pos();
                     Vec3 top = base.add(0.0, 4.0, 0.0);
                     Gizmos.line(base, top, argb, 3.0F).setAlwaysOnTop();
                     int dist = (int)Math.round(player.position().distanceTo(base));
                     String text = w.name().isBlank() ? dist + "m" : w.name() + "  (" + dist + "m)";
                     Gizmos.billboardText(text, top.add(0.0, 0.4, 0.0), Style.forColorAndCentered(argb)).setAlwaysOnTop();
                  }
               }
            } catch (Throwable var13) {
               if (scope != null) {
                  try {
                     scope.close();
                  } catch (Throwable var12) {
                     var13.addSuppressed(var12);
                  }
               }

               throw var13;
            }

            if (scope != null) {
               scope.close();
            }
         }
      }
   }

   public record Waypoint(Vec3 pos, String name, int color) {
   }
}
