package com.playerapi;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class EntityHighlightActions {
   private static final Map<String, Map<Integer, EntityHighlightActions.Highlight>> highlightsByOwner = new HashMap<>();

   private EntityHighlightActions() {
   }

   public static void setHighlights(String owner, Map<Integer, Integer> idToColor, float alpha) {
      if (idToColor.isEmpty()) {
         highlightsByOwner.remove(owner);
      } else {
         Map<Integer, EntityHighlightActions.Highlight> copy = new HashMap<>();

         for (Entry<Integer, Integer> e : idToColor.entrySet()) {
            copy.put(e.getKey(), new EntityHighlightActions.Highlight(e.getValue(), alpha));
         }

         highlightsByOwner.put(owner, copy);
      }
   }

   public static void setHighlight(String owner, int entityId, int color, float alpha) {
      highlightsByOwner.computeIfAbsent(owner, k -> new HashMap<>()).put(entityId, new EntityHighlightActions.Highlight(color, alpha));
   }

   public static void clearHighlight(String owner, int entityId) {
      Map<Integer, EntityHighlightActions.Highlight> m = highlightsByOwner.get(owner);
      if (m != null) {
         m.remove(entityId);
      }
   }

   public static void clearOwner(String owner) {
      highlightsByOwner.remove(owner);
   }

   static void tick() {
      if (!highlightsByOwner.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         Level level = mc.level;
         if (level != null) {
            TemporaryCollection scope = mc.collectPerTickGizmos();

            try {
               for (Map<Integer, EntityHighlightActions.Highlight> ownerMap : highlightsByOwner.values()) {
                  for (Entry<Integer, EntityHighlightActions.Highlight> entry : ownerMap.entrySet()) {
                     Entity entity = level.getEntity(entry.getKey());
                     if (entity != null) {
                        EntityHighlightActions.Highlight h = entry.getValue();
                        Gizmos.cuboid(entity.getBoundingBox(), GizmoStyle.fill(packArgb(h.color(), h.alpha())));
                     }
                  }
               }
            } catch (Throwable var10) {
               if (scope != null) {
                  try {
                     scope.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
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

   private record Highlight(int color, float alpha) {
   }
}
