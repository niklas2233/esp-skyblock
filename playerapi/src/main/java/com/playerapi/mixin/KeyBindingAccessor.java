package com.playerapi.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(KeyMapping.class)
public interface KeyBindingAccessor {
   @Accessor("clickCount")
   int playerapi$getTimesPressed();

   @Accessor("clickCount")
   void playerapi$setTimesPressed(int var1);
}
