package com.playerapi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class SoundActions {
   private SoundActions() {
   }

   public static SoundEvent registerSound(String namespace, String name) {
      Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
      SoundEvent event = SoundEvent.createVariableRangeEvent(id);
      Registry.register(BuiltInRegistries.SOUND_EVENT, id, event);
      return event;
   }

   public static void play(Identifier soundId, float volume, float pitch) {
      Minecraft client = Minecraft.getInstance();
      if (client.getSoundManager() != null) {
         SoundEvent event = (SoundEvent)BuiltInRegistries.SOUND_EVENT.getValue(soundId);
         if (event != null) {
            client.execute(() -> client.getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, volume)));
         }
      }
   }

   public static void play(String namespace, String name, float volume, float pitch) {
      play(Identifier.fromNamespaceAndPath(namespace, name), volume, pitch);
   }

   public static void playById(String fullSoundId, float volume, float pitch) {
      play(parseIdentifier(fullSoundId), volume, pitch);
   }

   public static void playRepeated(Identifier soundId, float volume, float pitch, int times, int intervalTicks) {
      if (times > 0) {
         play(soundId, volume, pitch);
         if (times > 1) {
            Scheduler.schedule(intervalTicks, () -> playRepeated(soundId, volume, pitch, times - 1, intervalTicks));
         }
      }
   }

   public static void playRepeated(Identifier soundId, float volume, float pitch, int times) {
      playRepeated(soundId, volume, pitch, times, 20);
   }

   public static void playByIdRepeated(String fullSoundId, float volume, float pitch, int times, int intervalTicks) {
      playRepeated(parseIdentifier(fullSoundId), volume, pitch, times, intervalTicks);
   }

   public static void stopAll() {
      Minecraft client = Minecraft.getInstance();
      if (client.getSoundManager() != null) {
         client.getSoundManager().stop();
      }
   }

   private static Identifier parseIdentifier(String fullId) {
      if (fullId != null && !fullId.isBlank()) {
         int colon = fullId.indexOf(58);
         return colon < 0
            ? Identifier.fromNamespaceAndPath("minecraft", fullId.trim())
            : Identifier.fromNamespaceAndPath(fullId.substring(0, colon).trim(), fullId.substring(colon + 1).trim());
      } else {
         return Identifier.fromNamespaceAndPath("minecraft", "intentionally.blank");
      }
   }
}
