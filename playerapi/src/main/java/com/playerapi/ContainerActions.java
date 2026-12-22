package com.playerapi;

import com.playerapi.types.ItemSnapshot;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;

public final class ContainerActions {
   private ContainerActions() {
   }

   public static void leftClick(int slot) {
      click(slot, 0, ContainerInput.PICKUP);
   }

   public static void rightClick(int slot) {
      click(slot, 1, ContainerInput.PICKUP);
   }

   public static void shiftClick(int slot) {
      click(slot, 0, ContainerInput.QUICK_MOVE);
   }

   public static boolean clickItem(Predicate<ItemSnapshot> filter) {
      int s = ScreenInfo.findSlot(filter);
      if (s < 0) {
         return false;
      }

      leftClick(s);
      return true;
   }

   public static boolean clickItemByName(String namePart) {
      int s = ScreenInfo.findSlotByName(namePart);
      if (s < 0) {
         return false;
      }

      leftClick(s);
      return true;
   }

   public static boolean shiftClickItemByName(String namePart) {
      int s = ScreenInfo.findSlotByName(namePart);
      if (s < 0) {
         return false;
      }

      shiftClick(s);
      return true;
   }

   public static void close() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         mc.player.closeContainer();
      }
   }

   private static void click(int slot, int button, ContainerInput input) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.gameMode != null) {
         AbstractContainerMenu menu = mc.player.containerMenu;
         if (menu != null && slot >= 0 && slot < menu.slots.size()) {
            mc.gameMode.handleContainerInput(menu.containerId, slot, button, input, mc.player);
         }
      }
   }
}
