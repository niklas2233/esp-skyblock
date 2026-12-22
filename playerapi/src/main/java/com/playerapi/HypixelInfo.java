package com.playerapi;

import net.minecraft.client.Minecraft;

public final class HypixelInfo {
   private static final String HYPIXEL_DOMAIN = "hypixel.net";
   private static volatile boolean forceHypixel = false;

   private HypixelInfo() {
   }

   public static void setForceHypixel(boolean v) {
      forceHypixel = v;
   }

   public static boolean isForceHypixel() {
      return forceHypixel;
   }

   public static boolean isOnHypixel() {
      return forceHypixel || matchesHypixel(WorldInfo.getServerAddress());
   }

   public static boolean isConnectedToServer() {
      return Minecraft.getInstance().getCurrentServer() != null;
   }

   public static boolean isOnOtherServer() {
      return isConnectedToServer() && !isOnHypixel();
   }

   public static boolean matchesHypixel(String address) {
      if (address == null) {
         return false;
      }

      String host = address.toLowerCase().trim();
      if (!host.isEmpty() && !host.equals("local") && !host.equals("none")) {
         int colon = host.indexOf(58);
         if (colon >= 0) {
            host = host.substring(0, colon);
         }

         int slash = host.indexOf(47);
         if (slash >= 0) {
            host = host.substring(0, slash);
         }

         return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
      } else {
         return false;
      }
   }
}
