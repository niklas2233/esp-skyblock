package com.playerapi;

import com.playerapi.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class LookActions {
   private LookActions() {
   }

   public static void setYaw(float yaw) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         player.setYRot(yaw);
      }
   }

   public static void setPitch(float pitch) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         player.setXRot(Math.max(-90.0F, Math.min(90.0F, pitch)));
      }
   }

   public static void lookAt(double x, double y, double z) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         double dx = x - player.getX();
         double dy = y - (player.getY() + player.getEyeHeight(player.getPose()));
         double dz = z - player.getZ();
         double dist = Math.sqrt(dx * dx + dz * dz);
         float yaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
         float pitch = (float)(-Math.toDegrees(Math.atan2(dy, dist)));
         player.setYRot(yaw);
         player.setXRot(Math.max(-90.0F, Math.min(90.0F, pitch)));
      }
   }

   public static void lookAtBlock(int x, int y, int z) {
      lookAt(x + 0.5, y + 0.5, z + 0.5);
   }

   public static void lookAtBlock(BlockPos pos) {
      lookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
   }

   public static void lookAtBlock(int x, int y, int z, Direction face) {
      double tx = x + 0.5 + face.getStepX() * 0.5;
      double ty = y + 0.5 + face.getStepY() * 0.5;
      double tz = z + 0.5 + face.getStepZ() * 0.5;
      lookAt(tx, ty, tz);
   }

   public static void lookAtBlock(BlockPos pos, Direction face) {
      lookAtBlock(pos.getX(), pos.getY(), pos.getZ(), face);
   }

   public static void lookAtBlock(int x, int y, int z, double xOffset, double yOffset, double zOffset) {
      lookAt(x + xOffset, y + yOffset, z + zOffset);
   }

   public static void snapToNearestCardinal() {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         float yaw = player.getYRot();
         float snapped = Math.round(yaw / 90.0F) * 90.0F;
         player.setYRot(snapped);
      }
   }

   public static int getSnappedYaw() {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return 0;
      }

      float yaw = (player.getYRot() % 360.0F + 360.0F) % 360.0F;
      return (int)Math.round(yaw / 90.0) * 90 % 360;
   }

   public static void smoothLookAt(double x, double y, double z, int ticks) {
      if (ticks <= 1) {
         lookAt(x, y, z);
      } else {
         LocalPlayer p = Minecraft.getInstance().player;
         if (p != null) {
            double eyeY = p.getY() + p.getEyeHeight(p.getPose());
            float targetYaw = MathUtil.yawTo(p.getX(), p.getZ(), x, z);
            float targetPitch = MathUtil.pitchTo(p.getX(), eyeY, p.getZ(), x, y, z);
            smoothLookAngles(targetYaw, targetPitch, ticks);
         }
      }
   }

   public static void smoothLookAngles(float targetYaw, float targetPitch, int ticks) {
      LocalPlayer p = Minecraft.getInstance().player;
      if (p != null && ticks > 0) {
         float startYaw = p.getYRot();
         float startPitch = p.getXRot();
         float dYaw = MathUtil.angleDiff(startYaw, targetYaw);
         float dPitch = MathUtil.clampPitch(targetPitch) - startPitch;
         int n = ticks;

         for (int i = 1; i <= n; i++) {
            float t = (float)i / n;
            Scheduler.schedule(i, () -> {
               setYaw(startYaw + dYaw * t);
               setPitch(MathUtil.clampPitch(startPitch + dPitch * t));
            });
         }
      }
   }
}
