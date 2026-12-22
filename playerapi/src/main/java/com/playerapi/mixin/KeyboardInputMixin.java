package com.playerapi.mixin;

import com.playerapi.PlayerAPIEvents;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardInputMixin {
   @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true, require = 0)
   private void playerapi$keyPress(long window, int action, KeyEvent event, CallbackInfo ci) {
      if (event != null) {
         ((PlayerAPIEvents.KeyInput)PlayerAPIEvents.KEY_INPUT.invoker()).onKeyInput(event.key(), event.keycode(), action, event.modifiers());
         if (((PlayerAPIEvents.KeyFilter)PlayerAPIEvents.KEY_FILTER.invoker()).shouldCancel(event.key(), event.keycode(), action, event.modifiers())) {
            ci.cancel();
         }
      }
   }
}
