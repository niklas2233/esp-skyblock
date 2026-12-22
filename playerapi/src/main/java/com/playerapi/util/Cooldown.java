package com.playerapi.util;

import com.playerapi.Scheduler;

public final class Cooldown {
   private final long length;
   private final boolean ticks;
   private long last = Long.MIN_VALUE;

   private Cooldown(long length, boolean ticks) {
      this.length = length;
      this.ticks = ticks;
   }

   public static Cooldown ofMs(long ms) {
      return new Cooldown(ms, false);
   }

   public static Cooldown ofTicks(long gameTicks) {
      return new Cooldown(gameTicks, true);
   }

   private long now() {
      return this.ticks ? Scheduler.getCurrentTick() : System.currentTimeMillis();
   }

   public boolean isReady() {
      return this.now() - this.last >= this.length;
   }

   public void trigger() {
      this.last = this.now();
   }

   public boolean use() {
      if (this.isReady()) {
         this.trigger();
         return true;
      } else {
         return false;
      }
   }

   public long remaining() {
      long r = this.length - (this.now() - this.last);
      return Math.max(0L, r);
   }

   public void reset() {
      this.last = Long.MIN_VALUE;
   }
}
