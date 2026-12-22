package com.playerapi;

import com.playerapi.mixin.PlayerInventoryAccessor;
import com.playerapi.types.ItemSnapshot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class InventoryInfo {
   private InventoryInfo() {
   }

   public static int getSelectedSlot() {
      LocalPlayer p = player();
      return p != null ? ((PlayerInventoryAccessor)p.getInventory()).getSelected() : 0;
   }

   public static ItemSnapshot getHotbarSlot(int slot) {
      if (slot >= 0 && slot <= 8) {
         LocalPlayer p = player();
         return p == null ? ItemSnapshot.EMPTY : ItemSnapshot.from(p.getInventory().getItem(slot));
      } else {
         return ItemSnapshot.EMPTY;
      }
   }

   public static List<ItemSnapshot> getHotbar() {
      LocalPlayer p = player();
      if (p == null) {
         return emptyList(9);
      }

      Inventory inv = p.getInventory();
      List<ItemSnapshot> result = new ArrayList<>(9);

      for (int i = 0; i < 9; i++) {
         result.add(ItemSnapshot.from(inv.getItem(i)));
      }

      return result;
   }

   public static boolean hasItemInHotbar(String displayName) {
      return findHotbarSlotByName(displayName) >= 0;
   }

   public static boolean hasItemIdInHotbar(String idSubstring) {
      return findHotbarSlotById(idSubstring) >= 0;
   }

   public static int findHotbarSlotByName(String displayName) {
      LocalPlayer p = player();
      if (p == null) {
         return -1;
      }

      Inventory inv = p.getInventory();

      for (int i = 0; i < 9; i++) {
         ItemStack stack = inv.getItem(i);
         if (!stack.isEmpty() && stack.getHoverName().getString().equalsIgnoreCase(displayName)) {
            return i;
         }
      }

      return -1;
   }

   public static int findHotbarSlotById(String idSubstring) {
      LocalPlayer p = player();
      if (p == null) {
         return -1;
      }

      Inventory inv = p.getInventory();

      for (int i = 0; i < 9; i++) {
         ItemStack stack = inv.getItem(i);
         if (!stack.isEmpty()) {
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (id.toLowerCase().contains(idSubstring.toLowerCase())) {
               return i;
            }
         }
      }

      return -1;
   }

   public static ItemSnapshot getMainSlot(int slot) {
      if (slot >= 0 && slot <= 35) {
         LocalPlayer p = player();
         return p == null ? ItemSnapshot.EMPTY : ItemSnapshot.from(p.getInventory().getItem(slot));
      } else {
         return ItemSnapshot.EMPTY;
      }
   }

   public static List<ItemSnapshot> getMainInventory() {
      LocalPlayer p = player();
      if (p == null) {
         return emptyList(36);
      }

      Inventory inv = p.getInventory();
      List<ItemSnapshot> result = new ArrayList<>(36);

      for (int i = 0; i < 36; i++) {
         result.add(ItemSnapshot.from(inv.getItem(i)));
      }

      return result;
   }

   public static ItemSnapshot getArmorSlot(int armorIndex) {
      if (armorIndex >= 0 && armorIndex <= 3) {
         LocalPlayer p = player();
         return p == null ? ItemSnapshot.EMPTY : ItemSnapshot.from(p.getInventory().getItem(36 + armorIndex));
      } else {
         return ItemSnapshot.EMPTY;
      }
   }

   public static List<ItemSnapshot> getArmor() {
      LocalPlayer p = player();
      if (p == null) {
         return emptyList(4);
      }

      Inventory inv = p.getInventory();
      List<ItemSnapshot> result = new ArrayList<>(4);

      for (int i = 0; i < 4; i++) {
         result.add(ItemSnapshot.from(inv.getItem(36 + i)));
      }

      return result;
   }

   public static ItemSnapshot getOffhandItem() {
      LocalPlayer p = player();
      return p == null ? ItemSnapshot.EMPTY : ItemSnapshot.from(p.getInventory().getItem(40));
   }

   public static int countByName(String displayName) {
      LocalPlayer p = player();
      if (p == null) {
         return 0;
      }

      int count = 0;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = p.getInventory().getItem(i);
         if (!stack.isEmpty() && stack.getHoverName().getString().equalsIgnoreCase(displayName)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   public static int countById(String idSubstring) {
      LocalPlayer p = player();
      if (p == null) {
         return 0;
      }

      int count = 0;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = p.getInventory().getItem(i);
         if (!stack.isEmpty()) {
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            if (id.toLowerCase().contains(idSubstring.toLowerCase())) {
               count += stack.getCount();
            }
         }
      }

      return count;
   }

   public static boolean hasEmptySlot() {
      LocalPlayer p = player();
      if (p == null) {
         return false;
      }

      for (int i = 0; i < 36; i++) {
         if (p.getInventory().getItem(i).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static int emptySlotCount() {
      LocalPlayer p = player();
      if (p == null) {
         return 0;
      }

      int count = 0;

      for (int i = 0; i < 36; i++) {
         if (p.getInventory().getItem(i).isEmpty()) {
            count++;
         }
      }

      return count;
   }

   public static List<ItemSnapshot> getHotbarSnapshot() {
      return getHotbar();
   }

   private static LocalPlayer player() {
      return Minecraft.getInstance().player;
   }

   private static List<ItemSnapshot> emptyList(int size) {
      List<ItemSnapshot> list = new ArrayList<>(size);

      for (int i = 0; i < size; i++) {
         list.add(ItemSnapshot.EMPTY);
      }

      return list;
   }
}
