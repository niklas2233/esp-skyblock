package com.playerapi.types;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public record EffectSnapshot(String effectId, String displayName, int amplifier, int remainingTicks) {
   public int level() {
      return this.amplifier + 1;
   }

   public float remainingSeconds() {
      return this.remainingTicks / 20.0F;
   }

   public static EffectSnapshot from(MobEffectInstance inst) {
      Holder<MobEffect> holder = inst.getEffect();
      MobEffect effect = (MobEffect)holder.value();
      String id = BuiltInRegistries.MOB_EFFECT.getKey(effect).toString();
      String name = effect.getDisplayName().getString();
      return new EffectSnapshot(id, name, inst.getAmplifier(), inst.getDuration());
   }

   @Override
   public String toString() {
      return this.displayName + " " + this.level() + " (" + this.remainingSeconds() + "s)";
   }
}
