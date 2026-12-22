package com.playerapi.mixin;

import com.playerapi.PlayerAPIEvents;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public abstract class ParticleSpawnMixin {
   @Inject(method = "createParticle", at = @At("HEAD"), require = 0)
   private void playerapi$particle(
      ParticleOptions type, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, CallbackInfoReturnable<Particle> cir
   ) {
      String id = BuiltInRegistries.PARTICLE_TYPE.getKey(type.getType()).toString();
      ((PlayerAPIEvents.ParticleSpawned)PlayerAPIEvents.PARTICLE_SPAWNED.invoker()).onParticleSpawned(id, x, y, z);
   }
}
