package com.playerapi.impl;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class SchedulerState {
   private static final SchedulerState INSTANCE = new SchedulerState();
   private long currentTick = 0L;
   private final List<SchedulerState.Task> pending = new ArrayList<>();
   private final AtomicInteger nextToken = new AtomicInteger(1);

   private SchedulerState() {
   }

   public static SchedulerState getInstance() {
      return INSTANCE;
   }

   public void tick() {
      this.currentTick++;
      if (!this.pending.isEmpty()) {
         List<Runnable> toRun = new ArrayList<>();
         Iterator<SchedulerState.Task> it = this.pending.iterator();

         while (it.hasNext()) {
            SchedulerState.Task t = it.next();
            if (!t.cancelled && this.currentTick >= t.executeAt) {
               toRun.add(t.action);
               it.remove();
            } else if (t.cancelled) {
               it.remove();
            }
         }

         for (Runnable r : toRun) {
            try {
               r.run();
            } catch (Exception e) {
               System.err.println("[PlayerAPI] Scheduler task error: " + e.getMessage());
            }
         }
      }
   }

   public int add(long delayTicks, Runnable action) {
      int token = this.nextToken.getAndIncrement();
      this.pending.add(new SchedulerState.Task(this.currentTick + Math.max(1L, delayTicks), action, token));
      return token;
   }

   public void cancel(int token) {
      for (SchedulerState.Task t : this.pending) {
         if (t.token == token) {
            t.cancelled = true;
            break;
         }
      }
   }

   public void cancelAll() {
      this.pending.clear();
   }

   public long getCurrentTick() {
      return this.currentTick;
   }

   private static final class Task {
      final long executeAt;
      final Runnable action;
      final int token;
      boolean cancelled = false;

      Task(long executeAt, Runnable action, int token) {
         this.executeAt = executeAt;
         this.action = action;
         this.token = token;
      }
   }
}
