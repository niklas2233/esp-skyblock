package com.playerapi.types;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public record ItemSnapshot(String itemId, String displayName, int count, int damage, boolean enchanted, String skyblockId) {
   public static final ItemSnapshot EMPTY = new ItemSnapshot("minecraft:air", "Air", 0, 0, false, "");

   public boolean isEmpty() {
      return "minecraft:air".equals(this.itemId) || this.count == 0;
   }

   public boolean hasSkyblockId() {
      return this.skyblockId != null && !this.skyblockId.isEmpty();
   }

   public static ItemSnapshot from(ItemStack stack) {
      return stack != null && !stack.isEmpty()
         ? new ItemSnapshot(
            BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
            stack.getHoverName().getString(),
            stack.getCount(),
            stack.getDamageValue(),
            stack.isEnchanted(),
            readSkyblockId(stack)
         )
         : EMPTY;
   }

   private static String readSkyblockId(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      if (data == null) {
         return "";
      }

      try {
         return data.copyTag().getString("id").orElse("");
      } catch (Exception e) {
         return "";
      }
   }

   @Override
   public String toString() {
      return this.displayName + " x" + this.count + " [" + this.itemId + (this.hasSkyblockId() ? " / " + this.skyblockId : "") + "]";
   }
}
