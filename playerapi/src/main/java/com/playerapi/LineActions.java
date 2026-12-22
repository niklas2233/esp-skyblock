package com.playerapi;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class LineActions {
   private static final Map<String, LineActions.Line> byOwner = new HashMap<>();

   private LineActions() {
   }

   public static void setLine(String owner, Vec3 from, Vec3 to, int color, float width) {
      if (from != null && to != null) {
         byOwner.put(owner, new LineActions.Line(from, to, color, Math.max(0.5F, width)));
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
               for (LineActions.Line l : byOwner.values()) {
                  int argb = 0xFF000000 | l.color() & 16777215;
                  Gizmos.line(l.from(), l.to(), argb, l.width()).setAlwaysOnTop();
               }
            } catch (Throwable var7) {
               if (scope != null) {
                  try {
                     scope.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }
               }

               throw var7;
            }

            if (scope != null) {
               scope.close();
            }
         }
      }
   }

   private record Line(Vec3 from, Vec3 to, int color, float width) {
   }
}
