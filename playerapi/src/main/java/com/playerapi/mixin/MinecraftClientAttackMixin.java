package com.playerapi.mixin;

import com.playerapi.impl.KeyStateTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftClientAttackMixin {
   @ModifyArg(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;continueAttack(Z)V"), index = 0)
   private boolean playerapi$injectAttackState(boolean attacking) {
      Minecraft client = (Minecraft)(Object)this;
      return client.gui.screen() != null ? attacking : attacking || KeyStateTracker.getInstance().isPressed("attack");
   }

   @Inject(method = "handleKeybinds", at = @At("HEAD"))
   private void playerapi$injectAttackEdge(CallbackInfo ci) {
      if (KeyStateTracker.getInstance().consumeAttackPending()) {
         Minecraft client = (Minecraft)(Object)this;
         if (client.gui.screen() == null && client.options != null) {
            KeyBindingAccessor kb = (KeyBindingAccessor)client.options.keyAttack;
            kb.playerapi$setTimesPressed(kb.playerapi$getTimesPressed() + 1);
         }
      }
   }
}
