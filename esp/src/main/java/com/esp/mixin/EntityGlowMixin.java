package com.esp.mixin;

import com.esp.core.EntityEspManager;
import com.esp.core.EspConfig;
import com.esp.core.EspManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityGlowMixin {
   private static long esp$lastDebugLog = 0L;

   @Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true)
   private void esp$forceGlow(CallbackInfoReturnable<Boolean> cir) {
      if (!(Boolean)cir.getReturnValue()) {
         Entity self = (Entity)(Object)this;
         if (EspManager.getInstance().isHighlighted(self.getId()) || EntityEspManager.getInstance().isHighlighted(self.getId())) {
            cir.setReturnValue(true);
            if (EspConfig.getInstance().isDebugLogging()) {
               long now = System.currentTimeMillis();
               if (now - esp$lastDebugLog > 1000L) {
                  esp$lastDebugLog = now;
                  System.out
                     .println("[ESP][DEBUG][Render] isCurrentlyGlowing forced TRUE for " + self.getType().toShortString() + " (id=" + self.getId() + ")");
               }
            }
         }
      }
   }
}
