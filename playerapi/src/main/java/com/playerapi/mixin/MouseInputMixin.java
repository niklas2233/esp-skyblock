package com.playerapi.mixin;

import com.playerapi.PlayerAPIEvents;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseInputMixin {
   @Inject(method = "onButton", at = @At("HEAD"), cancellable = true, require = 0)
   private void playerapi$mouseButton(long window, MouseButtonInfo info, int action, CallbackInfo ci) {
      if (info != null) {
         ((PlayerAPIEvents.MouseButton)PlayerAPIEvents.MOUSE_BUTTON.invoker()).onMouseButton(info.button(), action, info.modifiers());
         if (((PlayerAPIEvents.MouseFilter)PlayerAPIEvents.MOUSE_FILTER.invoker()).shouldCancel(info.button(), action, info.modifiers())) {
            ci.cancel();
         }
      }
   }
}
