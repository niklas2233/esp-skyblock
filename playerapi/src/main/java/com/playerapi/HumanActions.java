package com.playerapi;

import com.playerapi.impl.HumanLookState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class HumanActions {
   private HumanActions() {
   }

   public static void lookAt(float yaw, float pitch) {
      HumanLookState.getInstance().setTarget(yaw, pitch);
   }

   public static void lookAt(double x, double y, double z) {
      double dx = x - PlayerInfo.getX();
      double dy = y - PlayerInfo.getEyeY();
      double dz = z - PlayerInfo.getZ();
      double dist = Math.sqrt(dx * dx + dz * dz);
      float yaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
      float pitch = (float)(-Math.toDegrees(Math.atan2(dy, dist)));
      lookAt(yaw, pitch);
   }

   public static void lookAt(int x, int y, int z) {
      lookAt(x + 0.5, y + 0.5, z + 0.5);
   }

   public static void lookAt(BlockPos pos) {
      lookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
   }

   public static void lookAt(int x, int y, int z, Direction face) {
      double tx = x + 0.5 + face.getStepX() * 0.5;
      double ty = y + 0.5 + face.getStepY() * 0.5;
      double tz = z + 0.5 + face.getStepZ() * 0.5;
      lookAt(tx, ty, tz);
   }

   public static void lookAt(BlockPos pos, Direction face) {
      lookAt(pos.getX(), pos.getY(), pos.getZ(), face);
   }

   public static void lookAt(int x, int y, int z, double xOffset, double yOffset, double zOffset) {
      lookAt(x + xOffset, y + yOffset, z + zOffset);
   }

   public static void lookYaw(float yaw) {
      lookAt(yaw, PlayerInfo.getPitch());
   }

   public static void lookPitch(float pitch) {
      lookAt(PlayerInfo.getYaw(), pitch);
   }

   public static void cancelLook() {
      HumanLookState.getInstance().cancel();
   }

   public static boolean isLooking() {
      return HumanLookState.getInstance().isActive();
   }

   public static void pressKey(String key) {
      HumanProfile p = HumanProfile.getInstance();
      Scheduler.schedule(reactionDelay(p), () -> MovementActions.pressKey(key));
   }

   public static void releaseKey(String key) {
      HumanProfile p = HumanProfile.getInstance();
      int delay = p.keyDelayMinTicks + randInt(p.keyDelayMaxTicks - p.keyDelayMinTicks + 1);
      Scheduler.schedule(delay, () -> MovementActions.releaseKey(key));
   }

   public static void tapKey(String key, int holdTicks) {
      HumanProfile p = HumanProfile.getInstance();
      int pressDelay = reactionDelay(p);
      int jitter = randInt(p.tapHoldJitterTicks + 1);
      int releaseDelay = pressDelay + Math.max(1, holdTicks) + jitter;
      Scheduler.schedule(pressDelay, () -> MovementActions.pressKey(key));
      Scheduler.schedule(releaseDelay, () -> MovementActions.releaseKey(key));
   }

   public static void pressKeys(String... keys) {
      HumanProfile p = HumanProfile.getInstance();
      int delay = reactionDelay(p);
      Scheduler.schedule(delay, () -> {
         for (String k : keys) {
            MovementActions.pressKey(k);
         }
      });
   }

   public static void releaseAll() {
      Scheduler.schedule(1 + randInt(2), MovementActions::releaseAll);
   }

   public static void switchToSlot(int targetSlot) {
      if (targetSlot >= 0 && targetSlot <= 8) {
         HumanProfile p = HumanProfile.getInstance();
         Scheduler.schedule(reactionDelay(p), () -> {
            if (p.scrollThroughSlots) {
               scrollStep(targetSlot, p);
            } else {
               InventoryActions.switchToSlot(targetSlot);
            }
         });
      }
   }

   public static void switchToItem(String displayName) {
      Scheduler.schedule(reactionDelay(HumanProfile.getInstance()), () -> InventoryActions.switchToItem(displayName));
   }

   public static void switchToItemId(String idSubstring) {
      Scheduler.schedule(reactionDelay(HumanProfile.getInstance()), () -> InventoryActions.switchToItemId(idSubstring));
   }

   public static void useItem() {
      HumanProfile p = HumanProfile.getInstance();
      int delay = p.useItemDelayMinTicks + randInt(p.useItemDelayMaxTicks - p.useItemDelayMinTicks + 1);
      Scheduler.schedule(delay, InteractionActions::useItem);
   }

   public static void useOffhandItem() {
      HumanProfile p = HumanProfile.getInstance();
      int delay = p.useItemDelayMinTicks + randInt(p.useItemDelayMaxTicks - p.useItemDelayMinTicks + 1);
      Scheduler.schedule(delay, InteractionActions::useOffhandItem);
   }

   public static void attackTargeted() {
      Scheduler.schedule(reactionDelay(HumanProfile.getInstance()), InteractionActions::attackTargeted);
   }

   public static void interactTargeted() {
      Scheduler.schedule(reactionDelay(HumanProfile.getInstance()), InteractionActions::interactTargeted);
   }

   public static void lookThenDo(double x, double y, double z, Runnable callback) {
      lookAt(x, y, z);
      pollUntilLookDone(callback);
   }

   public static void lookThenDo(int x, int y, int z, Runnable callback) {
      lookAt(x, y, z);
      pollUntilLookDone(callback);
   }

   public static void lookThenDo(BlockPos pos, Runnable callback) {
      lookAt(pos);
      pollUntilLookDone(callback);
   }

   public static void lookThenDo(BlockPos pos, Direction face, Runnable callback) {
      lookAt(pos, face);
      pollUntilLookDone(callback);
   }

   public static void lookThenDo(float yaw, float pitch, Runnable callback) {
      lookAt(yaw, pitch);
      pollUntilLookDone(callback);
   }

   public static HumanProfile getProfile() {
      return HumanProfile.getInstance();
   }

   private static int reactionDelay(HumanProfile p) {
      int range = p.reactionMaxTicks - p.reactionMinTicks;
      return p.reactionMinTicks + randInt(range + 1);
   }

   private static int randInt(int bound) {
      return bound > 0 ? (int)(Math.random() * bound) : 0;
   }

   private static void scrollStep(int target, HumanProfile p) {
      int current = InventoryInfo.getSelectedSlot();
      if (current != target) {
         int direction = target > current ? 1 : -1;
         InventoryActions.switchToSlot(current + direction);
         if (current + direction != target) {
            Scheduler.schedule(p.scrollIntervalTicks, () -> scrollStep(target, p));
         }
      }
   }

   private static void pollUntilLookDone(Runnable callback) {
      pollUntilLookDone(callback, 0);
   }

   private static void pollUntilLookDone(Runnable callback, int elapsed) {
      if (isLooking() && elapsed <= 60) {
         Scheduler.schedule(1, () -> pollUntilLookDone(callback, elapsed + 1));
      } else {
         callback.run();
      }
   }
}
