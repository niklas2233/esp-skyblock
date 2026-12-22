package com.playerapi;

import com.playerapi.nav.Navigator;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public final class Sequence {
   private static final List<Sequence> ACTIVE = new ArrayList<>();
   private final List<Sequence.Step> steps = new ArrayList<>();
   private int index = 0;
   private boolean running = false;
   private Runnable onComplete;
   private Runnable onCancel;

   private static void tickAll() {
      for (Sequence s : new ArrayList<>(ACTIVE)) {
         s.tick();
      }
   }

   public static void cancelAll() {
      for (Sequence s : new ArrayList<>(ACTIVE)) {
         s.cancel();
      }
   }

   private Sequence() {
   }

   public static Sequence create() {
      return new Sequence();
   }

   public Sequence run(Runnable action) {
      this.steps.add(new Sequence.Step(action, () -> true, null));
      return this;
   }

   public Sequence then(Runnable action) {
      return this.run(action);
   }

   public Sequence wait(int ticks) {
      int[] left = new int[1];
      this.steps.add(new Sequence.Step(() -> left[0] = Math.max(0, ticks), () -> left[0]-- <= 0, null));
      return this;
   }

   public Sequence waitMs(long ms) {
      long[] until = new long[1];
      this.steps.add(new Sequence.Step(() -> until[0] = System.currentTimeMillis() + ms, () -> System.currentTimeMillis() >= until[0], null));
      return this;
   }

   public Sequence waitUntil(BooleanSupplier condition) {
      this.steps.add(new Sequence.Step(null, condition, null));
      return this;
   }

   public Sequence waitUntil(BooleanSupplier condition, int timeoutTicks) {
      int[] left = new int[1];
      this.steps.add(new Sequence.Step(() -> left[0] = Math.max(0, timeoutTicks), () -> condition.getAsBoolean() || left[0]-- <= 0, null));
      return this;
   }

   public Sequence look(double x, double y, double z) {
      return this.run(() -> LookActions.lookAt(x, y, z));
   }

   public Sequence smoothLook(double x, double y, double z, int ticks) {
      int[] left = new int[1];
      this.steps.add(new Sequence.Step(() -> {
         LookActions.smoothLookAt(x, y, z, ticks);
         left[0] = Math.max(1, ticks);
      }, () -> left[0]-- <= 0, null));
      return this;
   }

   public Sequence holdKey(String key, int ticks) {
      int[] left = new int[1];
      this.steps.add(new Sequence.Step(() -> {
         MovementActions.setActive(true);
         MovementActions.pressKey(key);
         left[0] = Math.max(1, ticks);
      }, () -> left[0]-- <= 0, () -> MovementActions.releaseKey(key)));
      return this;
   }

   public Sequence tapKey(String key, long ms) {
      return this.run(() -> MovementActions.tapKey(key, ms));
   }

   public Sequence use() {
      return this.run(InteractionActions::useItem);
   }

   public Sequence useHeld(long ms) {
      long[] until = new long[1];
      this.steps.add(new Sequence.Step(() -> {
         InteractionActions.useItemHeld(ms);
         until[0] = System.currentTimeMillis() + ms;
      }, () -> System.currentTimeMillis() >= until[0], null));
      return this;
   }

   public Sequence attack() {
      return this.run(InteractionActions::attackTargeted);
   }

   public Sequence walkTo(double x, double y, double z) {
      this.steps.add(new Sequence.Step(() -> Navigator.walkTo(x, y, z), () -> !Navigator.isNavigating(), null));
      return this;
   }

   public Sequence start() {
      if (this.running) {
         return this;
      }

      this.running = true;
      this.index = 0;
      ACTIVE.add(this);
      return this;
   }

   public Sequence start(Runnable onDone) {
      this.onComplete = onDone;
      return this.start();
   }

   public Sequence onCancel(Runnable cb) {
      this.onCancel = cb;
      return this;
   }

   public boolean isRunning() {
      return this.running;
   }

   public void cancel() {
      if (this.running) {
         this.running = false;
         ACTIVE.remove(this);
         if (this.onCancel != null) {
            this.onCancel.run();
         }
      }
   }

   private void finish() {
      this.running = false;
      ACTIVE.remove(this);
      if (this.onComplete != null) {
         this.onComplete.run();
      }
   }

   private void tick() {
      if (this.running) {
         for (int guard = 0; guard < 256; guard++) {
            if (this.index >= this.steps.size()) {
               this.finish();
               return;
            }

            Sequence.Step s = this.steps.get(this.index);
            if (!s.started) {
               s.started = true;
               if (s.onStart != null) {
                  s.onStart.run();
               }
            }

            if (!s.done.getAsBoolean()) {
               return;
            }

            if (s.onEnd != null) {
               s.onEnd.run();
            }

            this.index++;
         }
      }
   }

   static {
      PlayerAPIEvents.TICK.register(Sequence::tickAll);
      PlayerAPIEvents.WORLD_LEAVE.register(Sequence::cancelAll);
   }

   private static final class Step {
      final Runnable onStart;
      final BooleanSupplier done;
      final Runnable onEnd;
      boolean started;

      Step(Runnable onStart, BooleanSupplier done, Runnable onEnd) {
         this.onStart = onStart;
         this.done = done;
         this.onEnd = onEnd;
      }
   }
}
