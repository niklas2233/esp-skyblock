package com.playerapi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;

public final class ChatActions {
   private ChatActions() {
   }

   public static void printClient(Component message) {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null) {
         client.player.sendSystemMessage(message);
      }
   }

   public static void printClient(String message) {
      printClient(Component.literal(message));
   }

   public static void sendChat(String message) {
      Minecraft client = Minecraft.getInstance();
      ClientPacketListener handler = client.getConnection();
      if (handler != null) {
         handler.sendChat(message);
      }
   }

   public static void sendCommand(String command) {
      Minecraft client = Minecraft.getInstance();
      ClientPacketListener handler = client.getConnection();
      if (handler != null) {
         handler.sendCommand(command);
      }
   }
}
