package com.playerapi;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.network.chat.Component;

public final class Notify {
   private static final Map<String, SystemToastId> KEYED = new HashMap<>();

   private Notify() {
   }

   public static void toast(String title, String message) {
      ToastManager tm = manager();
      if (tm != null) {
         SystemToast.add(tm, new SystemToastId(), Component.literal(title), message != null && !message.isEmpty() ? Component.literal(message) : null);
      }
   }

   public static void toast(String title) {
      toast(title, "");
   }

   public static void update(String key, String title, String message) {
      ToastManager tm = manager();
      if (tm != null) {
         SystemToastId id = KEYED.computeIfAbsent(key, k -> new SystemToastId());
         SystemToast.addOrUpdate(tm, id, Component.literal(title), message != null && !message.isEmpty() ? Component.literal(message) : null);
      }
   }

   public static void hide(String key) {
      ToastManager tm = manager();
      SystemToastId id = KEYED.get(key);
      if (tm != null && id != null) {
         SystemToast.forceHide(tm, id);
      }
   }

   private static ToastManager manager() {
      Minecraft mc = Minecraft.getInstance();
      return mc == null ? null : mc.gui.toastManager();
   }
}
