package com.playerapi.mixin;

import com.playerapi.impl.KeyStateTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientUseMixin {
   @Inject(method = "handleKeybinds", at = @At("HEAD"))
   private void playerapi$injectUsePress(CallbackInfo ci) {
      if (KeyStateTracker.getInstance().consumeUsePending()) {
         Minecraft client = (Minecraft)(Object)this;
         if (client.gui.screen() == null) {
            if (client.options != null) {
               KeyBindingAccessor kb = (KeyBindingAccessor)client.options.keyUse;
               kb.playerapi$setTimesPressed(kb.playerapi$getTimesPressed() + 1);
            }
         }
      }
   }
}
