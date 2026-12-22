package com.playerapi.hud;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Matrix3x2fStack;

public final class HudManager {
   private static final Map<String, Map<String, HudManager.Entry>> byOwner = new LinkedHashMap<>();
   private static final Map<String, Runnable> saveByOwner = new LinkedHashMap<>();

   private HudManager() {
   }

   public static void register(String owner, HudElement element, HudTransform transform) {
      byOwner.computeIfAbsent(owner, k -> new LinkedHashMap<>()).put(element.id(), new HudManager.Entry(element, transform));
   }

   public static void unregister(String owner, String elementId) {
      Map<String, HudManager.Entry> m = byOwner.get(owner);
      if (m != null) {
         m.remove(elementId);
      }
   }

   public static void clearOwner(String owner) {
      byOwner.remove(owner);
      saveByOwner.remove(owner);
   }

   public static void onSave(String owner, Runnable callback) {
      saveByOwner.put(owner, callback);
   }

   public static HudTransform transformOf(String owner, String elementId) {
      Map<String, HudManager.Entry> m = byOwner.get(owner);
      HudManager.Entry e = m == null ? null : m.get(elementId);
      return e == null ? null : e.transform();
   }

   public static void render(String owner, GuiGraphicsExtractor ctx) {
      renderAll(owner, ctx, false);
   }

   public static void openEditor(String owner) {
      Minecraft.getInstance().gui.setScreen(new HudEditorScreen(owner));
   }

   static List<HudManager.Entry> enabledEntries(String owner) {
      Map<String, HudManager.Entry> m = byOwner.get(owner);
      if (m == null) {
         return List.of();
      }

      List<HudManager.Entry> out = new ArrayList<>(m.size());

      for (HudManager.Entry e : m.values()) {
         if (e.element().isEnabled()) {
            out.add(e);
         }
      }

      return out;
   }

   static void renderAll(String owner, GuiGraphicsExtractor ctx, boolean preview) {
      Matrix3x2fStack pose = ctx.pose();

      for (HudManager.Entry e : enabledEntries(owner)) {
         pose.pushMatrix();
         e.transform().applyTo(pose);
         e.element().render(ctx, preview);
         pose.popMatrix();
      }
   }

   static void fireSave(String owner) {
      Runnable r = saveByOwner.get(owner);
      if (r != null) {
         r.run();
      }
   }

   record Entry(HudElement element, HudTransform transform) {
   }
}
