package com.playerapi;

import com.playerapi.types.ItemSnapshot;
import com.playerapi.util.TextUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

public final class ScreenInfo {
   private ScreenInfo() {
   }

   public static boolean isContainerOpen() {
      return Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen;
   }

   public static String getContainerTitle() {
      return Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?> acs ? acs.getTitle().getString() : "";
   }

   public static int getSlotCount() {
      AbstractContainerMenu m = menu();
      return m != null ? m.slots.size() : 0;
   }

   public static ItemSnapshot getSlot(int index) {
      AbstractContainerMenu m = menu();
      return m != null && index >= 0 && index < m.slots.size() ? ItemSnapshot.from(((Slot)m.slots.get(index)).getItem()) : ItemSnapshot.EMPTY;
   }

   public static List<ItemSnapshot> getSlots() {
      List<ItemSnapshot> out = new ArrayList<>();
      AbstractContainerMenu m = menu();
      if (m == null) {
         return out;
      }

      for (int i = 0; i < m.slots.size(); i++) {
         out.add(ItemSnapshot.from(((Slot)m.slots.get(i)).getItem()));
      }

      return out;
   }

   public static int findSlot(Predicate<ItemSnapshot> filter) {
      AbstractContainerMenu m = menu();
      if (m == null) {
         return -1;
      }

      for (int i = 0; i < m.slots.size(); i++) {
         if (filter.test(ItemSnapshot.from(((Slot)m.slots.get(i)).getItem()))) {
            return i;
         }
      }

      return -1;
   }

   public static int findSlotByName(String namePart) {
      return findSlot(it -> !it.isEmpty() && TextUtil.containsIgnoreCase(it.displayName(), namePart));
   }

   public static int findSlotById(String idPart) {
      return findSlot(it -> !it.isEmpty() && (it.itemId().contains(idPart) || it.skyblockId().contains(idPart)));
   }

   static AbstractContainerMenu menu() {
      LocalPlayer p = Minecraft.getInstance().player;
      return p != null ? p.containerMenu : null;
   }
}
