package com.playerapi.types;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public record EntitySnapshot(
   int entityId,
   String typeId,
   String displayName,
   Vec3 position,
   float health,
   float maxHealth,
   String uuid,
   String customName,
   Vec3 velocity,
   float yaw,
   float pitch,
   double distance,
   String category,
   boolean hostile,
   boolean isPlayer,
   boolean living,
   boolean baby,
   boolean onGround,
   boolean inWater,
   boolean glowing,
   boolean invisible
) {
   public static EntitySnapshot of(Entity e, Vec3 from) {
      boolean living = e instanceof LivingEntity;
      LivingEntity le = living ? (LivingEntity)e : null;
      boolean player = e instanceof Player;
      MobCategory cat = e.getType().getCategory();
      String category = player ? "player" : (cat == null ? "misc" : cat.getName());
      boolean hostile = e instanceof Enemy || cat == MobCategory.MONSTER;
      Vec3 pos = new Vec3(e.getX(), e.getY(), e.getZ());
      double dist = from == null ? -1.0 : pos.distanceTo(from);
      return new EntitySnapshot(
         e.getId(),
         BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(),
         e.getDisplayName() != null ? e.getDisplayName().getString() : e.getType().toString(),
         pos,
         le != null ? le.getHealth() : 0.0F,
         le != null ? le.getMaxHealth() : 0.0F,
         e.getUUID().toString(),
         e.hasCustomName() && e.getCustomName() != null ? e.getCustomName().getString() : "",
         e.getDeltaMovement(),
         e.getYRot(),
         e.getXRot(),
         dist,
         category,
         hostile,
         player,
         living,
         le != null && le.isBaby(),
         e.onGround(),
         e.isInWater(),
         e.isCurrentlyGlowing(),
         e.isInvisible()
      );
   }

   public boolean isPassive() {
      return this.living && !this.hostile && !this.isPlayer;
   }

   public double healthFraction() {
      return this.maxHealth <= 0.0F ? 1.0 : Math.max(0.0F, Math.min(1.0F, this.health / this.maxHealth));
   }

   public double horizontalSpeed() {
      return Math.sqrt(this.velocity.x * this.velocity.x + this.velocity.z * this.velocity.z);
   }

   @Override
   public String toString() {
      return this.displayName + " (" + this.typeId + ") @ " + String.format("%.1f/%.1f/%.1f", this.position.x, this.position.y, this.position.z);
   }
}
