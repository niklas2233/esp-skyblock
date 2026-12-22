package com.playerapi;

import com.playerapi.impl.KeyStateTracker;
import com.playerapi.impl.SchedulerState;
import java.util.Set;

public final class MovementActions {
   private MovementActions() {
   }

   public static void setActive(boolean active) {
      KeyStateTracker.getInstance().setActive(active);
   }

   public static boolean isActive() {
      return KeyStateTracker.getInstance().isActive();
   }

   public static void pressKey(String key) {
      KeyStateTracker.getInstance().pressKey(key);
   }

   public static void releaseKey(String key) {
      KeyStateTracker.getInstance().releaseKey(key);
   }

   public static boolean isPressed(String key) {
      return KeyStateTracker.getInstance().isPressed(key);
   }

   public static void releaseAll() {
      KeyStateTracker.getInstance().releaseAll();
   }

   public static void tapKey(String key, long durationMs) {
      pressKey(key);
      SchedulerState.getInstance().add(Math.max(1L, durationMs / 50L), () -> releaseKey(key));
   }

   public static void pressKeys(Iterable<String> keys) {
      for (String k : keys) {
         pressKey(k);
      }
   }

   public static void releaseDirectionKeys() {
      releaseKey("forward");
      releaseKey("back");
      releaseKey("left");
      releaseKey("right");
   }

   public static Set<String> getHeldKeys() {
      return KeyStateTracker.getInstance().snapshot();
   }

   public static long randomDelay() {
      return 50L + (long)(Math.random() * 210.0);
   }
}
