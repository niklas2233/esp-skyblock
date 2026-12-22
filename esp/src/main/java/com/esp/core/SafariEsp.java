package com.esp.core;

import com.playerapi.TabListInfo;
import java.util.List;

public final class SafariEsp {
   public static final List<String> ENTITIES = List.of(
      "minecraft:armadillo",
      "minecraft:bat",
      "minecraft:bee",
      "minecraft:cave_spider",
      "minecraft:creaking",
      "minecraft:dolphin",
      "minecraft:endermite",
      "minecraft:fox",
      "minecraft:frog",
      "minecraft:glow_squid",
      "minecraft:goat",
      "minecraft:interaction",
      "minecraft:item_display",
      "minecraft:panda",
      "minecraft:parrot",
      "minecraft:phantom",
      "minecraft:player",
      "minecraft:polar_bear",
      "minecraft:ravager",
      "minecraft:shulker",
      "minecraft:silverfish",
      "minecraft:slime",
      "minecraft:sniffer",
      "minecraft:snow_golem",
      "minecraft:tropical_fish",
      "minecraft:warden"
   );

   private SafariEsp() {
   }

   public static boolean isInSafari() {
      String area = TabListInfo.findLineContaining("Area:");
      return area != null && area.toLowerCase().contains("safari");
   }
}
