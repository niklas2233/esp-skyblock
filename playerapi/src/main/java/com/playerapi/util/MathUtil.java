package com.playerapi.util;

import com.playerapi.PlayerInfo;

public final class MathUtil {
   private MathUtil() {
   }

   public static float yawTo(double fromX, double fromZ, double toX, double toZ) {
      return (float)Math.toDegrees(Math.atan2(toZ - fromZ, toX - fromX)) - 90.0F;
   }

   public static float pitchTo(double fromX, double fromEyeY, double fromZ, double toX, double toY, double toZ) {
      double dx = toX - fromX;
      double dz = toZ - fromZ;
      double dist = Math.sqrt(dx * dx + dz * dz);
      float pitch = (float)(-Math.toDegrees(Math.atan2(toY - fromEyeY, dist)));
      return clampPitch(pitch);
   }

   public static float yawToTarget(double toX, double toZ) {
      return yawTo(PlayerInfo.getX(), PlayerInfo.getZ(), toX, toZ);
   }

   public static float pitchToTarget(double toX, double toY, double toZ) {
      return pitchTo(PlayerInfo.getX(), PlayerInfo.getEyeY(), PlayerInfo.getZ(), toX, toY, toZ);
   }

   public static float wrapDegrees(float deg) {
      float d = deg % 360.0F;
      if (d >= 180.0F) {
         d -= 360.0F;
      }

      if (d < -180.0F) {
         d += 360.0F;
      }

      return d;
   }

   public static float angleDiff(float from, float to) {
      return wrapDegrees(to - from);
   }

   public static float angleBetween(float a, float b) {
      return Math.abs(angleDiff(a, b));
   }

   public static float clampPitch(float pitch) {
      return Math.max(-90.0F, Math.min(90.0F, pitch));
   }

   public static float snapYaw(float yaw, float step) {
      return wrapDegrees(Math.round(yaw / step) * step);
   }

   public static double distanceSq(double x1, double y1, double z1, double x2, double y2, double z2) {
      double dx = x2 - x1;
      double dy = y2 - y1;
      double dz = z2 - z1;
      return dx * dx + dy * dy + dz * dz;
   }

   public static double distance(double x1, double y1, double z1, double x2, double y2, double z2) {
      return Math.sqrt(distanceSq(x1, y1, z1, x2, y2, z2));
   }

   public static double horizontalDistance(double x1, double z1, double x2, double z2) {
      double dx = x2 - x1;
      double dz = z2 - z1;
      return Math.sqrt(dx * dx + dz * dz);
   }

   public static double distanceToTarget(double x, double y, double z) {
      return distance(PlayerInfo.getX(), PlayerInfo.getY(), PlayerInfo.getZ(), x, y, z);
   }

   public static double lerp(double a, double b, double t) {
      return a + (b - a) * t;
   }

   public static double clamp(double v, double lo, double hi) {
      return Math.max(lo, Math.min(hi, v));
   }

   public static int clamp(int v, int lo, int hi) {
      return Math.max(lo, Math.min(hi, v));
   }

   public static float approachAngle(float current, float target, float maxStep) {
      float diff = angleDiff(current, target);
      return Math.abs(diff) <= maxStep ? wrapDegrees(target) : wrapDegrees(current + Math.signum(diff) * maxStep);
   }
}
