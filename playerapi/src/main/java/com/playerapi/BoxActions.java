package com.playerapi;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class BoxActions {
   private static final int MAX_BOXES = 400;
   private static final Map<String, BoxActions.Group> byOwner = new HashMap<>();

   private BoxActions() {
   }

   public static void setBoxes(String owner, Collection<BoxActions.Box> boxes, float fillAlpha, float strokeWidth) {
      if (boxes != null && !boxes.isEmpty()) {
         byOwner.put(owner, new BoxActions.Group(new ArrayList<>(boxes), clamp01(fillAlpha), strokeWidth));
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
               for (BoxActions.Group g : byOwner.values()) {
                  int drawn = 0;

                  for (BoxActions.Box b : g.boxes()) {
                     if (drawn++ >= 400) {
                        break;
                     }

                     int stroke = 0xFF000000 | b.rgb() & 16777215;
                     GizmoStyle style = g.fillAlpha() > 0.0F
                        ? GizmoStyle.strokeAndFill(stroke, g.strokeWidth(), packArgb(b.rgb(), g.fillAlpha()))
                        : GizmoStyle.stroke(stroke, g.strokeWidth());
                     Gizmos.cuboid(b.box(), style).setAlwaysOnTop();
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

   private static int packArgb(int rgb, float alpha) {
      int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
      return a << 24 | rgb & 16777215;
   }

   private static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   public record Box(AABB box, int rgb) {
   }

   private record Group(List<BoxActions.Box> boxes, float fillAlpha, float strokeWidth) {
   }
}
