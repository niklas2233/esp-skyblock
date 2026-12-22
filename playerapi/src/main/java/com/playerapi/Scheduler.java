package com.playerapi;

import com.playerapi.impl.SchedulerState;

public final class Scheduler {
   private Scheduler() {
   }

   public static int schedule(int delayTicks, Runnable task) {
      return SchedulerState.getInstance().add(delayTicks, task);
   }

   public static int scheduleMs(long delayMs, Runnable task) {
      return schedule((int)Math.max(1L, delayMs / 50L), task);
   }

   public static int scheduleRepeating(int periodTicks, int times, Runnable task) {
      if (times == 0) {
         int[] token = new int[]{0};
         Runnable[] wrapper = new Runnable[]{null};
         wrapper[0] = () -> {
            task.run();
            token[0] = schedule(periodTicks, wrapper[0]);
         };
         token[0] = schedule(periodTicks, wrapper[0]);
         return token[0];
      } else {
         int[] remaining = new int[]{times};
         Runnable[] wrapper = new Runnable[]{null};
         wrapper[0] = () -> {
            task.run();
            remaining[0]--;
            if (remaining[0] > 0) {
               schedule(periodTicks, wrapper[0]);
            }
         };
         return schedule(periodTicks, wrapper[0]);
      }
   }

   public static void cancel(int token) {
      SchedulerState.getInstance().cancel(token);
   }

   public static void cancelAll() {
      SchedulerState.getInstance().cancelAll();
   }

   public static long getCurrentTick() {
      return SchedulerState.getInstance().getCurrentTick();
   }
}
