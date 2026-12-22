package com.playerapi.config.theme;

import net.minecraft.resources.Identifier;

public record Surface(Identifier texture, int size, int corner) {
   public static Surface stretch(Identifier texture, int size) {
      return new Surface(texture, size, 0);
   }

   public static Surface nineSlice(Identifier texture, int size, int corner) {
      return new Surface(texture, size, corner);
   }

   public static Identifier builtin(String name) {
      return Identifier.fromNamespaceAndPath("playerapi", "textures/config/" + name + ".png");
   }

   public static Identifier preset(String name) {
      return Identifier.fromNamespaceAndPath("playerapi", "textures/config/presets/" + name + ".png");
   }
}
