package com.playerapi;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public final class InteractionActions {
   private InteractionActions() {
   }

   public static void useItem() {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null && client.gameMode != null) {
         client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
      }
   }

   public static void useOffhandItem() {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null && client.gameMode != null) {
         client.gameMode.useItem(client.player, InteractionHand.OFF_HAND);
      }
   }

   public static void useItemHeld(long durationMs) {
      long endTick = Scheduler.getCurrentTick() + Math.max(1L, durationMs / 50L);
      repeatUse(endTick);
   }

   private static void repeatUse(long endTick) {
      useItem();
      if (Scheduler.getCurrentTick() < endTick) {
         Scheduler.schedule(1, () -> repeatUse(endTick));
      }
   }

   public static void attackTargeted() {
      Minecraft client = Minecraft.getInstance();
      if (client.crosshairPickEntity != null && client.player != null && client.gameMode != null) {
         client.gameMode.attack(client.player, client.crosshairPickEntity);
      }
   }

   public static void attackBlockAtCrosshair() {
      Minecraft client = Minecraft.getInstance();
      if (client.hitResult instanceof BlockHitResult bhr && client.gameMode != null) {
         client.gameMode.startDestroyBlock(bhr.getBlockPos(), bhr.getDirection());
      }
   }

   public static void interactTargeted() {
      Minecraft client = Minecraft.getInstance();
      if (client.crosshairPickEntity != null && client.player != null && client.gameMode != null && client.hitResult instanceof EntityHitResult ehr) {
         client.gameMode.interact(client.player, client.crosshairPickEntity, ehr, InteractionHand.MAIN_HAND);
      }
   }

   public static void closeScreen() {
      Minecraft client = Minecraft.getInstance();
      if (client.gui.screen() != null) {
         client.gui.screen().onClose();
      }
   }

   public static void respawn() {
      Minecraft client = Minecraft.getInstance();
      if (client.getConnection() != null) {
         client.getConnection().send(new ServerboundClientCommandPacket(Action.PERFORM_RESPAWN));
      }
   }
}
