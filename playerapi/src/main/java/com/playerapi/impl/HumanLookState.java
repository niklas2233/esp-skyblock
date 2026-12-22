package com.playerapi.impl;

import com.playerapi.HumanProfile;
import com.playerapi.LookActions;
import com.playerapi.PlayerInfo;

public final class HumanLookState {
   private static final HumanLookState INSTANCE = new HumanLookState();
   private boolean active = false;
   private float currentYaw;
   private float currentPitch;
   private float velYaw;
   private float velPitch;
   private float targetYaw;
   private float targetPitch;
   private int reactionTicks = 0;
   private int settleTicks = 0;

   private HumanLookState() {
   }

   public static HumanLookState getInstance() {
      return INSTANCE;
   }

   public void setTarget(float yaw, float pitch) {
      HumanProfile p = HumanProfile.getInstance();
      this.targetYaw = yaw;
      this.targetPitch = clampPitch(pitch);
      this.currentYaw = PlayerInfo.getYaw();
      this.currentPitch = PlayerInfo.getPitch();
      this.velYaw = 0.0F;
      this.velPitch = 0.0F;
      this.settleTicks = 0;
      int range = p.reactionMaxTicks - p.reactionMinTicks;
      this.reactionTicks = p.reactionMinTicks + (range > 0 ? randInt(range + 1) : 0);
      this.active = true;
   }

   public void cancel() {
      this.active = false;
      this.velYaw = 0.0F;
      this.velPitch = 0.0F;
   }

   public boolean isActive() {
      return this.active;
   }

   public void tick() {
      if (!this.active) {
         this.tickMicroLook();
      } else if (this.reactionTicks > 0) {
         this.reactionTicks--;
      } else {
         HumanProfile p = HumanProfile.getInstance();
         float errorYaw = shortAngle(this.currentYaw, this.targetYaw);
         float errorPitch = this.targetPitch - this.currentPitch;
         this.velYaw = this.velYaw * p.lookDamping + errorYaw * p.lookSpringK;
         this.velPitch = this.velPitch * p.lookDamping + errorPitch * p.lookSpringK;
         this.velYaw = clamp(this.velYaw, -p.lookMaxDegPerTick, p.lookMaxDegPerTick);
         this.velPitch = clamp(this.velPitch, -p.lookMaxDegPerTick, p.lookMaxDegPerTick);
         this.currentYaw = this.currentYaw + this.velYaw;
         this.currentPitch = clampPitch(this.currentPitch + this.velPitch);
         LookActions.setYaw(this.currentYaw);
         LookActions.setPitch(this.currentPitch);
         this.settleTicks++;
         boolean settled = Math.abs(errorYaw) < 0.5F && Math.abs(errorPitch) < 0.5F && Math.abs(this.velYaw) < 0.3F && Math.abs(this.velPitch) < 0.3F;
         boolean timedOut = this.settleTicks >= p.lookMaxSettleTicks;
         if (settled || timedOut) {
            float noiseY = (float)((Math.random() * 2.0 - 1.0) * p.lookNoiseMaxDeg);
            float noiseP = (float)((Math.random() * 2.0 - 1.0) * p.lookNoiseMaxDeg * 0.6F);
            LookActions.setYaw(this.targetYaw + noiseY);
            LookActions.setPitch(clampPitch(this.targetPitch + noiseP));
            this.active = false;
            this.velYaw = 0.0F;
            this.velPitch = 0.0F;
         }
      }
   }

   private void tickMicroLook() {
      HumanProfile p = HumanProfile.getInstance();
      if (p.enableMicroLook) {
         if (PlayerInfo.isInWorld()) {
            if (Math.random() < p.microLookChancePerTick) {
               float dy = (float)((Math.random() * 2.0 - 1.0) * p.microLookMaxDeg);
               float dp = (float)((Math.random() * 2.0 - 1.0) * p.microLookMaxDeg * 0.5);
               LookActions.setYaw(PlayerInfo.getYaw() + dy);
               LookActions.setPitch(clampPitch(PlayerInfo.getPitch() + dp));
            }
         }
      }
   }

   private static float shortAngle(float from, float to) {
      float diff = to - from;

      while (diff > 180.0F) {
         diff -= 360.0F;
      }

      while (diff < -180.0F) {
         diff += 360.0F;
      }

      return diff;
   }

   private static float clamp(float v, float lo, float hi) {
      return Math.max(lo, Math.min(hi, v));
   }

   private static float clampPitch(float p) {
      return clamp(p, -90.0F, 90.0F);
   }

   private static int randInt(int bound) {
      return bound > 0 ? (int)(Math.random() * bound) : 0;
   }
}
