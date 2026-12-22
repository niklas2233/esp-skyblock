package com.playerapi;

import com.playerapi.hud.HudDraw;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class PlayerAPIEvents {
   public static final Event<PlayerAPIEvents.Tick> TICK = EventFactory.createArrayBacked(PlayerAPIEvents.Tick.class, listeners -> () -> {
      for (PlayerAPIEvents.Tick l : listeners) {
         l.onTick();
      }
   });
   public static final Event<PlayerAPIEvents.ChatReceived> CHAT_RECEIVED = EventFactory.createArrayBacked(
      PlayerAPIEvents.ChatReceived.class, listeners -> (sender, message) -> {
         for (PlayerAPIEvents.ChatReceived l : listeners) {
            l.onChatReceived(sender, message);
         }
      }
   );
   public static final Event<PlayerAPIEvents.HealthChanged> HEALTH_CHANGED = EventFactory.createArrayBacked(
      PlayerAPIEvents.HealthChanged.class, listeners -> (oldHealth, newHealth) -> {
         for (PlayerAPIEvents.HealthChanged l : listeners) {
            l.onHealthChanged(oldHealth, newHealth);
         }
      }
   );
   public static final Event<PlayerAPIEvents.InventoryChanged> INVENTORY_CHANGED = EventFactory.createArrayBacked(
      PlayerAPIEvents.InventoryChanged.class, listeners -> (slot, newItemId) -> {
         for (PlayerAPIEvents.InventoryChanged l : listeners) {
            l.onInventoryChanged(slot, newItemId);
         }
      }
   );
   public static final Event<PlayerAPIEvents.PositionChanged> POSITION_CHANGED = EventFactory.createArrayBacked(
      PlayerAPIEvents.PositionChanged.class, listeners -> (x, y, z) -> {
         for (PlayerAPIEvents.PositionChanged l : listeners) {
            l.onPositionChanged(x, y, z);
         }
      }
   );
   public static final Event<PlayerAPIEvents.WorldJoin> WORLD_JOIN = EventFactory.createArrayBacked(PlayerAPIEvents.WorldJoin.class, listeners -> () -> {
      for (PlayerAPIEvents.WorldJoin l : listeners) {
         l.onWorldJoin();
      }
   });
   public static final Event<PlayerAPIEvents.WorldLeave> WORLD_LEAVE = EventFactory.createArrayBacked(PlayerAPIEvents.WorldLeave.class, listeners -> () -> {
      for (PlayerAPIEvents.WorldLeave l : listeners) {
         l.onWorldLeave();
      }
   });
   public static final Event<PlayerAPIEvents.PlayerDeath> PLAYER_DEATH = EventFactory.createArrayBacked(PlayerAPIEvents.PlayerDeath.class, listeners -> () -> {
      for (PlayerAPIEvents.PlayerDeath l : listeners) {
         l.onPlayerDeath();
      }
   });
   public static final Event<PlayerAPIEvents.TabListUpdated> TAB_LIST_UPDATED = EventFactory.createArrayBacked(
      PlayerAPIEvents.TabListUpdated.class, listeners -> () -> {
         for (PlayerAPIEvents.TabListUpdated l : listeners) {
            l.onTabListUpdated();
         }
      }
   );
   public static final Event<PlayerAPIEvents.BlockBroken> BLOCK_BROKEN = EventFactory.createArrayBacked(PlayerAPIEvents.BlockBroken.class, listeners -> () -> {
      for (PlayerAPIEvents.BlockBroken l : listeners) {
         l.onBlockBroken();
      }
   });
   public static final Event<PlayerAPIEvents.HeldItemChanged> HELD_ITEM_CHANGED = EventFactory.createArrayBacked(
      PlayerAPIEvents.HeldItemChanged.class, listeners -> (oldSlot, newSlot) -> {
         for (PlayerAPIEvents.HeldItemChanged l : listeners) {
            l.onHeldItemChanged(oldSlot, newSlot);
         }
      }
   );
   public static final Event<PlayerAPIEvents.DamageTaken> DAMAGE_TAKEN = EventFactory.createArrayBacked(
      PlayerAPIEvents.DamageTaken.class, listeners -> (amount, newHealth) -> {
         for (PlayerAPIEvents.DamageTaken l : listeners) {
            l.onDamageTaken(amount, newHealth);
         }
      }
   );
   public static final Event<PlayerAPIEvents.FoodChanged> FOOD_CHANGED = EventFactory.createArrayBacked(
      PlayerAPIEvents.FoodChanged.class, listeners -> (oldFood, newFood) -> {
         for (PlayerAPIEvents.FoodChanged l : listeners) {
            l.onFoodChanged(oldFood, newFood);
         }
      }
   );
   public static final Event<PlayerAPIEvents.XpChanged> XP_CHANGED = EventFactory.createArrayBacked(
      PlayerAPIEvents.XpChanged.class, listeners -> (oldLevel, newLevel) -> {
         for (PlayerAPIEvents.XpChanged l : listeners) {
            l.onXpChanged(oldLevel, newLevel);
         }
      }
   );
   public static final Event<PlayerAPIEvents.EffectAdded> EFFECT_ADDED = EventFactory.createArrayBacked(
      PlayerAPIEvents.EffectAdded.class, listeners -> effectId -> {
         for (PlayerAPIEvents.EffectAdded l : listeners) {
            l.onEffectAdded(effectId);
         }
      }
   );
   public static final Event<PlayerAPIEvents.EffectRemoved> EFFECT_REMOVED = EventFactory.createArrayBacked(
      PlayerAPIEvents.EffectRemoved.class, listeners -> effectId -> {
         for (PlayerAPIEvents.EffectRemoved l : listeners) {
            l.onEffectRemoved(effectId);
         }
      }
   );
   public static final Event<PlayerAPIEvents.DimensionChanged> DIMENSION_CHANGED = EventFactory.createArrayBacked(
      PlayerAPIEvents.DimensionChanged.class, listeners -> (oldDim, newDim) -> {
         for (PlayerAPIEvents.DimensionChanged l : listeners) {
            l.onDimensionChanged(oldDim, newDim);
         }
      }
   );
   public static final Event<PlayerAPIEvents.EntitySpawn> ENTITY_SPAWN = EventFactory.createArrayBacked(
      PlayerAPIEvents.EntitySpawn.class, listeners -> (entityId, typeId) -> {
         for (PlayerAPIEvents.EntitySpawn l : listeners) {
            l.onEntitySpawn(entityId, typeId);
         }
      }
   );
   public static final Event<PlayerAPIEvents.EntityDespawn> ENTITY_DESPAWN = EventFactory.createArrayBacked(
      PlayerAPIEvents.EntityDespawn.class, listeners -> (entityId, typeId) -> {
         for (PlayerAPIEvents.EntityDespawn l : listeners) {
            l.onEntityDespawn(entityId, typeId);
         }
      }
   );
   public static final Event<PlayerAPIEvents.ContainerOpen> CONTAINER_OPEN = EventFactory.createArrayBacked(
      PlayerAPIEvents.ContainerOpen.class, listeners -> title -> {
         for (PlayerAPIEvents.ContainerOpen l : listeners) {
            l.onContainerOpen(title);
         }
      }
   );
   public static final Event<PlayerAPIEvents.ContainerClose> CONTAINER_CLOSE = EventFactory.createArrayBacked(
      PlayerAPIEvents.ContainerClose.class, listeners -> title -> {
         for (PlayerAPIEvents.ContainerClose l : listeners) {
            l.onContainerClose(title);
         }
      }
   );
   public static final Event<PlayerAPIEvents.ParticleSpawned> PARTICLE_SPAWNED = EventFactory.createArrayBacked(
      PlayerAPIEvents.ParticleSpawned.class, listeners -> (particleId, x, y, z) -> {
         for (PlayerAPIEvents.ParticleSpawned l : listeners) {
            l.onParticleSpawned(particleId, x, y, z);
         }
      }
   );
   public static final Event<PlayerAPIEvents.SoundPlayed> SOUND_PLAYED = EventFactory.createArrayBacked(
      PlayerAPIEvents.SoundPlayed.class, listeners -> (soundId, x, y, z, volume, pitch) -> {
         for (PlayerAPIEvents.SoundPlayed l : listeners) {
            l.onSoundPlayed(soundId, x, y, z, volume, pitch);
         }
      }
   );
   public static final Event<PlayerAPIEvents.KeyInput> KEY_INPUT = EventFactory.createArrayBacked(
      PlayerAPIEvents.KeyInput.class, listeners -> (key, scancode, action, modifiers) -> {
         for (PlayerAPIEvents.KeyInput l : listeners) {
            l.onKeyInput(key, scancode, action, modifiers);
         }
      }
   );
   public static final Event<PlayerAPIEvents.MouseButton> MOUSE_BUTTON = EventFactory.createArrayBacked(
      PlayerAPIEvents.MouseButton.class, listeners -> (button, action, modifiers) -> {
         for (PlayerAPIEvents.MouseButton l : listeners) {
            l.onMouseButton(button, action, modifiers);
         }
      }
   );
   public static final Event<PlayerAPIEvents.PacketReceived> PACKET_RECEIVED = EventFactory.createArrayBacked(
      PlayerAPIEvents.PacketReceived.class, listeners -> packetType -> {
         for (PlayerAPIEvents.PacketReceived l : listeners) {
            l.onPacketReceived(packetType);
         }
      }
   );
   public static final Event<PlayerAPIEvents.ChatFilter> CHAT_FILTER = EventFactory.createArrayBacked(
      PlayerAPIEvents.ChatFilter.class, listeners -> message -> {
         for (PlayerAPIEvents.ChatFilter l : listeners) {
            if (l.shouldHide(message)) {
               return true;
            }
         }

         return false;
      }
   );
   public static final Event<PlayerAPIEvents.KeyFilter> KEY_FILTER = EventFactory.createArrayBacked(
      PlayerAPIEvents.KeyFilter.class, listeners -> (key, scancode, action, modifiers) -> {
         for (PlayerAPIEvents.KeyFilter l : listeners) {
            if (l.shouldCancel(key, scancode, action, modifiers)) {
               return true;
            }
         }

         return false;
      }
   );
   public static final Event<PlayerAPIEvents.MouseFilter> MOUSE_FILTER = EventFactory.createArrayBacked(
      PlayerAPIEvents.MouseFilter.class, listeners -> (button, action, modifiers) -> {
         for (PlayerAPIEvents.MouseFilter l : listeners) {
            if (l.shouldCancel(button, action, modifiers)) {
               return true;
            }
         }

         return false;
      }
   );
   public static final Event<PlayerAPIEvents.HudRender> HUD_RENDER = EventFactory.createArrayBacked(PlayerAPIEvents.HudRender.class, listeners -> draw -> {
      for (PlayerAPIEvents.HudRender l : listeners) {
         l.onHudRender(draw);
      }
   });

   private PlayerAPIEvents() {
   }

   @FunctionalInterface
   public interface BlockBroken {
      void onBlockBroken();
   }

   @FunctionalInterface
   public interface ChatFilter {
      boolean shouldHide(String var1);
   }

   @FunctionalInterface
   public interface ChatReceived {
      void onChatReceived(String var1, String var2);
   }

   @FunctionalInterface
   public interface ContainerClose {
      void onContainerClose(String var1);
   }

   @FunctionalInterface
   public interface ContainerOpen {
      void onContainerOpen(String var1);
   }

   @FunctionalInterface
   public interface DamageTaken {
      void onDamageTaken(float var1, float var2);
   }

   @FunctionalInterface
   public interface DimensionChanged {
      void onDimensionChanged(String var1, String var2);
   }

   @FunctionalInterface
   public interface EffectAdded {
      void onEffectAdded(String var1);
   }

   @FunctionalInterface
   public interface EffectRemoved {
      void onEffectRemoved(String var1);
   }

   @FunctionalInterface
   public interface EntityDespawn {
      void onEntityDespawn(int var1, String var2);
   }

   @FunctionalInterface
   public interface EntitySpawn {
      void onEntitySpawn(int var1, String var2);
   }

   @FunctionalInterface
   public interface FoodChanged {
      void onFoodChanged(int var1, int var2);
   }

   @FunctionalInterface
   public interface HealthChanged {
      void onHealthChanged(float var1, float var2);
   }

   @FunctionalInterface
   public interface HeldItemChanged {
      void onHeldItemChanged(int var1, int var2);
   }

   @FunctionalInterface
   public interface HudRender {
      void onHudRender(HudDraw var1);
   }

   @FunctionalInterface
   public interface InventoryChanged {
      void onInventoryChanged(int var1, String var2);
   }

   @FunctionalInterface
   public interface KeyFilter {
      boolean shouldCancel(int var1, int var2, int var3, int var4);
   }

   @FunctionalInterface
   public interface KeyInput {
      void onKeyInput(int var1, int var2, int var3, int var4);
   }

   @FunctionalInterface
   public interface MouseButton {
      void onMouseButton(int var1, int var2, int var3);
   }

   @FunctionalInterface
   public interface MouseFilter {
      boolean shouldCancel(int var1, int var2, int var3);
   }

   @FunctionalInterface
   public interface PacketReceived {
      void onPacketReceived(String var1);
   }

   @FunctionalInterface
   public interface ParticleSpawned {
      void onParticleSpawned(String var1, double var2, double var4, double var6);
   }

   @FunctionalInterface
   public interface PlayerDeath {
      void onPlayerDeath();
   }

   @FunctionalInterface
   public interface PositionChanged {
      void onPositionChanged(double var1, double var3, double var5);
   }

   @FunctionalInterface
   public interface SoundPlayed {
      void onSoundPlayed(String var1, double var2, double var4, double var6, float var8, float var9);
   }

   @FunctionalInterface
   public interface TabListUpdated {
      void onTabListUpdated();
   }

   @FunctionalInterface
   public interface Tick {
      void onTick();
   }

   @FunctionalInterface
   public interface WorldJoin {
      void onWorldJoin();
   }

   @FunctionalInterface
   public interface WorldLeave {
      void onWorldLeave();
   }

   @FunctionalInterface
   public interface XpChanged {
      void onXpChanged(int var1, int var2);
   }
}
