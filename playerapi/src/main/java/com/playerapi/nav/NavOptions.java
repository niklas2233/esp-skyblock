package com.playerapi.nav;

public final class NavOptions {
   public float turnRate = 14.0F;
   public boolean sprint = false;
   public boolean sneak = false;
   public double arrivalRadius = 0.6;
   public double stuckEpsilon = 0.05;
   public int stuckTicks = 30;
   public boolean allowJump = true;
   public boolean allowJumpGaps = true;
   public int maxJumpGap = 1;
   public int maxStepUp = 1;
   public int maxDrop = 3;
   public boolean allowDiagonals = true;
   public boolean allowSwim = true;
   public boolean avoidHazards = true;
   public int maxSearchNodes = 4000;
   public boolean smooth = true;
   public double nodeSpacing = 1.4;
   public boolean repathOnStuck = true;
   public int repathInterval = 40;

   public static NavOptions defaults() {
      return new NavOptions();
   }
}
