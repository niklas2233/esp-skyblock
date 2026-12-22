package com.playerapi;

public final class HumanProfile {
   private static final HumanProfile INSTANCE = new HumanProfile();
   public int reactionMinTicks = 2;
   public int reactionMaxTicks = 5;
   public float lookSpringK = 0.3F;
   public float lookDamping = 0.55F;
   public float lookMaxDegPerTick = 35.0F;
   public float lookNoiseMaxDeg = 0.8F;
   public int lookMaxSettleTicks = 40;
   public boolean enableMicroLook = false;
   public float microLookChancePerTick = 0.012F;
   public float microLookMaxDeg = 0.4F;
   public int keyDelayMinTicks = 1;
   public int keyDelayMaxTicks = 4;
   public int tapHoldJitterTicks = 3;
   public boolean scrollThroughSlots = true;
   public int scrollIntervalTicks = 2;
   public int useItemDelayMinTicks = 1;
   public int useItemDelayMaxTicks = 3;

   private HumanProfile() {
   }

   public static HumanProfile getInstance() {
      return INSTANCE;
   }

   public void resetDefaults() {
      this.reactionMinTicks = 2;
      this.reactionMaxTicks = 5;
      this.lookSpringK = 0.3F;
      this.lookDamping = 0.55F;
      this.lookMaxDegPerTick = 35.0F;
      this.lookNoiseMaxDeg = 0.8F;
      this.lookMaxSettleTicks = 40;
      this.enableMicroLook = false;
      this.microLookChancePerTick = 0.012F;
      this.microLookMaxDeg = 0.4F;
      this.keyDelayMinTicks = 1;
      this.keyDelayMaxTicks = 4;
      this.tapHoldJitterTicks = 3;
      this.scrollThroughSlots = true;
      this.scrollIntervalTicks = 2;
      this.useItemDelayMinTicks = 1;
      this.useItemDelayMaxTicks = 3;
   }

   public void applyFastPreset() {
      this.reactionMinTicks = 1;
      this.reactionMaxTicks = 2;
      this.lookSpringK = 0.48F;
      this.lookDamping = 0.58F;
      this.lookMaxDegPerTick = 50.0F;
      this.lookNoiseMaxDeg = 0.3F;
      this.enableMicroLook = false;
      this.keyDelayMinTicks = 0;
      this.keyDelayMaxTicks = 2;
      this.scrollIntervalTicks = 1;
      this.useItemDelayMinTicks = 0;
      this.useItemDelayMaxTicks = 1;
   }

   public void applyCasualPreset() {
      this.reactionMinTicks = 3;
      this.reactionMaxTicks = 7;
      this.lookSpringK = 0.2F;
      this.lookDamping = 0.5F;
      this.lookMaxDegPerTick = 28.0F;
      this.lookNoiseMaxDeg = 1.5F;
      this.enableMicroLook = true;
      this.microLookChancePerTick = 0.02F;
      this.microLookMaxDeg = 0.7F;
      this.keyDelayMinTicks = 2;
      this.keyDelayMaxTicks = 6;
      this.tapHoldJitterTicks = 5;
      this.scrollIntervalTicks = 3;
      this.useItemDelayMinTicks = 1;
      this.useItemDelayMaxTicks = 4;
   }
}
