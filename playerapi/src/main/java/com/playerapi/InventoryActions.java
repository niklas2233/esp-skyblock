package com.playerapi;

import com.playerapi.mixin.PlayerInventoryAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class InventoryActions {
   private InventoryActions() {
   }

   public static void switchToSlot(int slot) {
      if (slot >= 0 && slot <= 8) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            ((PlayerInventoryAccessor)player.getInventory()).setSelected(slot);
         }
      }
   }

   public static boolean switchToItem(String displayName) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return false;
      }

      Inventory inv = player.getInventory();

      for (int i = 0; i < 9; i++) {
         ItemStack stack = inv.getItem(i);
         if (!stack.isEmpty() && stack.getHoverName().getString().equalsIgnoreCase(displayName)) {
            ((PlayerInventoryAccessor)inv).setSelected(i);
            return true;
         }
      }

      return false;
   }

   public static boolean switchToItemStartingWith(String prefix) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return false;
      }

      String lowerPrefix = prefix.toLowerCase();
      Inventory inv = player.getInventory();

      for (int i = 0; i < 9; i++) {
         ItemStack stack = inv.getItem(i);
         if (!stack.isEmpty() && stack.getHoverName().getString().toLowerCase().startsWith(lowerPrefix)) {
            ((PlayerInventoryAccessor)inv).setSelected(i);
            return true;
         }
      }

      return false;
   }

   public static boolean switchToItemId(String idSubstring) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player == null) {
         return false;
      }

      Inventory inv = player.getInventory();

      for (int i = 0; i < 9; i++) {
         ItemStack stack = inv.getItem(i);
         if (!stack.isEmpty()) {
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (id.toLowerCase().contains(idSubstring.toLowerCase())) {
               ((PlayerInventoryAccessor)inv).setSelected(i);
               return true;
            }
         }
      }

      return false;
   }

   public static void dropItem() {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         Minecraft.getInstance().gameMode.dropItem(player, false);
      }
   }

   public static void dropStack() {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         Minecraft.getInstance().gameMode.dropItem(player, true);
      }
   }

   public static void dropAllInHotbar(String displayName) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         Inventory inv = player.getInventory();
         PlayerInventoryAccessor acc = (PlayerInventoryAccessor)inv;
         int original = acc.getSelected();

         for (int i = 0; i < 9; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.getHoverName().getString().equalsIgnoreCase(displayName)) {
               acc.setSelected(i);
               Minecraft.getInstance().gameMode.dropItem(player, true);
            }
         }

         acc.setSelected(original);
      }
   }
}
