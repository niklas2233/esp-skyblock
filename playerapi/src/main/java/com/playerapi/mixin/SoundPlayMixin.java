package com.playerapi.mixin;

import com.playerapi.PlayerAPIEvents;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundEngine.PlayResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public abstract class SoundPlayMixin {
   @Inject(method = "play", at = @At("RETURN"), require = 0)
   private void playerapi$sound(SoundInstance sound, CallbackInfoReturnable<PlayResult> cir) {
      if (sound != null && sound.getIdentifier() != null) {
         PlayResult result = (PlayResult)cir.getReturnValue();
         if (result == PlayResult.STARTED || result == PlayResult.STARTED_SILENTLY) {
            float volume = 1.0F;
            float pitch = 1.0F;

            try {
               volume = sound.getVolume();
               pitch = sound.getPitch();
            } catch (Throwable var7) {
            }

            ((PlayerAPIEvents.SoundPlayed)PlayerAPIEvents.SOUND_PLAYED.invoker())
               .onSoundPlayed(sound.getIdentifier().toString(), sound.getX(), sound.getY(), sound.getZ(), volume, pitch);
         }
      }
   }
}
