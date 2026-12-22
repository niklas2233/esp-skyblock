package com.playerapi.mixin;

import com.playerapi.impl.KeyStateTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class MovementInputMixin {
   @Inject(method = "tick", at = @At("TAIL"))
   private void playerapi$overrideMovement(CallbackInfo ci) {
      KeyStateTracker kt = KeyStateTracker.getInstance();
      if (kt.isActive()) {
         if (Minecraft.getInstance().gui.screen() != null) {
            InputAccessor self = (InputAccessor)this;
            self.setPlayerInput(new Input(false, false, false, false, false, false, false));
            self.setMovementVector(Vec2.ZERO);
         } else {
            boolean fwd = kt.isPressed("forward");
            boolean back = kt.isPressed("back");
            boolean left = kt.isPressed("left");
            boolean right = kt.isPressed("right");
            boolean jump = kt.isPressed("jump");
            boolean sneak = kt.isPressed("sneak");
            boolean sprint = kt.isPressed("sprint");
            InputAccessor self = (InputAccessor)this;
            self.setPlayerInput(new Input(fwd, back, left, right, jump, sneak, sprint));
            float f = fwd == back ? 0.0F : (fwd ? 1.0F : -1.0F);
            float g = left == right ? 0.0F : (left ? 1.0F : -1.0F);
            self.setMovementVector(new Vec2(g, f).normalized());
         }
      }
   }
}
