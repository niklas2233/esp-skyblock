package com.playerapi;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.gizmos.TextGizmo.Style;
import net.minecraft.world.phys.Vec3;

public final class LabelActions {
   private static final Map<String, List<LabelActions.Label>> byOwner = new HashMap<>();

   private LabelActions() {
   }

   public static void setLabels(String owner, Collection<LabelActions.Label> labels) {
      if (labels != null && !labels.isEmpty()) {
         byOwner.put(owner, new ArrayList<>(labels));
      } else {
         byOwner.remove(owner);
      }
   }

   public static void setLabel(String owner, Vec3 pos, String text, int color) {
      if (pos != null && text != null) {
         byOwner.put(owner, List.of(new LabelActions.Label(pos, text, color)));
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
         if (mc.level != null) {
            TemporaryCollection scope = mc.collectPerTickGizmos();

            try {
               for (List<LabelActions.Label> labels : byOwner.values()) {
                  for (LabelActions.Label l : labels) {
                     int argb = 0xFF000000 | l.color() & 16777215;
                     Gizmos.billboardText(l.text(), l.pos(), Style.forColorAndCentered(argb)).setAlwaysOnTop();
                  }
               }
            } catch (Throwable var8) {
               if (scope != null) {
                  try {
                     scope.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (scope != null) {
               scope.close();
            }
         }
      }
   }

   public record Label(Vec3 pos, String text, int color) {
   }
}
