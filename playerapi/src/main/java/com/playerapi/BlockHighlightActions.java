package com.playerapi;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.Gizmos.TemporaryCollection;
import net.minecraft.world.level.Level;

public final class BlockHighlightActions {
   private static final Map<String, BlockHighlightActions.Group> byOwner = new HashMap<>();

   private BlockHighlightActions() {
   }

   public static void setHighlights(String owner, Collection<BlockPos> positions, int color, float alpha) {
      if (positions != null && !positions.isEmpty()) {
         byOwner.put(owner, new BlockHighlightActions.Group(new HashSet<>(positions), color, alpha));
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
               for (BlockHighlightActions.Group g : byOwner.values()) {
                  int fill = packArgb(g.color(), g.alpha());
                  int stroke = packArgb(g.color(), Math.min(1.0F, g.alpha() + 0.4F));
                  GizmoStyle style = GizmoStyle.strokeAndFill(stroke, 2.0F, fill);

                  for (BlockPos pos : g.positions()) {
                     Gizmos.cuboid(pos, style).setAlwaysOnTop();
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

   private record Group(Set<BlockPos> positions, int color, float alpha) {
   }
}
