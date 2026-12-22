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
public abstract class EntityTeamColorMixin {
   private static long esp$lastDebugLog = 0L;

   @Inject(method = "getTeamColor", at = @At("RETURN"), cancellable = true)
   private void esp$overrideGlowColor(CallbackInfoReturnable<Integer> cir) {
      Entity self = (Entity)(Object)this;
      int id = self.getId();
      EspManager em = EspManager.getInstance();
      EntityEspManager eem = EntityEspManager.getInstance();
      int color;
      if (em.isHighlighted(id)) {
         color = em.getColor(id);
      } else {
         if (!eem.isHighlighted(id)) {
            return;
         }

         color = eem.getColor(id);
      }

      cir.setReturnValue(color);
      if (EspConfig.getInstance().isDebugLogging()) {
         long now = System.currentTimeMillis();
         if (now - esp$lastDebugLog > 1000L) {
            esp$lastDebugLog = now;
            System.out
               .println(
                  "[ESP][DEBUG][Render] getTeamColor forced to "
                     + String.format("#%06X", color)
                     + " for "
                     + self.getType().toShortString()
                     + " (id="
                     + id
                     + ")"
               );
         }
      }
   }
}
