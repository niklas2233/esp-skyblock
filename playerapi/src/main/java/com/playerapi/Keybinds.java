package com.playerapi;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.resources.Identifier;

public final class Keybinds {
   private static final Map<String, Category> CATEGORIES = new HashMap<>();

   private Keybinds() {
   }

   public static KeyMapping register(String modId, String name, int defaultKey, Runnable onPress) {
      Category category = CATEGORIES.computeIfAbsent(modId, id -> Category.register(Identifier.fromNamespaceAndPath(id, "keybinds")));
      String key = "key." + modId + "." + name.toLowerCase().replace(' ', '_');
      KeyMapping km = KeyMappingHelper.registerKeyMapping(new KeyMapping(key, Type.KEYBOARD, defaultKey, category));
      PlayerAPIEvents.TICK.register((PlayerAPIEvents.Tick)() -> {
         while (km.consumeClick()) {
            try {
               onPress.run();
            } catch (Exception e) {
               System.err.println("[PlayerAPI] keybind '" + name + "' handler threw: " + e);
            }
         }
      });
      return km;
   }

   public static KeyMapping registerUnbound(String modId, String name, Runnable onPress) {
      return register(modId, name, InputConstants.UNKNOWN.getValue(), onPress);
   }
}
