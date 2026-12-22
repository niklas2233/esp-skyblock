package com.playerapi.impl;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class KeyStateTracker {
   private static final KeyStateTracker INSTANCE = new KeyStateTracker();
   public static final Set<String> VALID_KEYS = Set.of("forward", "back", "left", "right", "sprint", "sneak", "jump", "attack", "use");
   private final Set<String> heldKeys = new HashSet<>();
   private volatile boolean active = false;
   private volatile boolean usePending = false;
   private boolean usePreviouslyHeld = false;
   private volatile boolean attackPending = false;

   private KeyStateTracker() {
   }

   public static KeyStateTracker getInstance() {
      return INSTANCE;
   }

   public void setActive(boolean active) {
      this.active = active;
      if (!active) {
         this.heldKeys.clear();
         this.usePending = false;
         this.usePreviouslyHeld = false;
         this.attackPending = false;
      }
   }

   public boolean isActive() {
      return this.active;
   }

   public void pressKey(String key) {
      if (VALID_KEYS.contains(key)) {
         this.heldKeys.add(key);
         if ("use".equals(key) && !this.usePreviouslyHeld) {
            this.usePending = true;
            this.usePreviouslyHeld = true;
         }

         if ("attack".equals(key)) {
            this.attackPending = true;
         }
      }
   }

   public void releaseKey(String key) {
      this.heldKeys.remove(key);
      if ("use".equals(key)) {
         this.usePreviouslyHeld = false;
      }
   }

   public boolean isPressed(String key) {
      return this.heldKeys.contains(key);
   }

   public void releaseAll() {
      this.heldKeys.clear();
      this.usePreviouslyHeld = false;
   }

   public boolean consumeUsePending() {
      if (this.usePending) {
         this.usePending = false;
         return true;
      } else {
         return false;
      }
   }

   public boolean consumeAttackPending() {
      if (this.attackPending) {
         this.attackPending = false;
         return true;
      } else {
         return false;
      }
   }

   public Set<String> snapshot() {
      return Collections.unmodifiableSet(this.heldKeys);
   }
}
