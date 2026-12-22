package com.playerapi;

import com.playerapi.types.EffectSnapshot;
import com.playerapi.types.ItemSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.level.GameType;

public final class PlayerInfo {
   private PlayerInfo() {
   }

   public static double getX() {
      LocalPlayer p = player();
      return p != null ? p.getX() : 0.0;
   }

   public static double getY() {
      LocalPlayer p = player();
      return p != null ? p.getY() : 0.0;
   }

   public static double getZ() {
      LocalPlayer p = player();
      return p != null ? p.getZ() : 0.0;
   }

   public static double getEyeY() {
      LocalPlayer p = player();
      return p == null ? 0.0 : p.getY() + p.getEyeHeight(p.getPose());
   }

   public static float getYaw() {
      LocalPlayer p = player();
      return p != null ? p.getYRot() : 0.0F;
   }

   public static float getPitch() {
      LocalPlayer p = player();
      return p != null ? p.getXRot() : 0.0F;
   }

   public static double getVelocityX() {
      LocalPlayer p = player();
      return p != null ? p.getDeltaMovement().x : 0.0;
   }

   public static double getVelocityY() {
      LocalPlayer p = player();
      return p != null ? p.getDeltaMovement().y : 0.0;
   }

   public static double getVelocityZ() {
      LocalPlayer p = player();
      return p != null ? p.getDeltaMovement().z : 0.0;
   }

   public static boolean isOnGround() {
      LocalPlayer p = player();
      return p != null && p.onGround();
   }

   public static boolean isSprinting() {
      LocalPlayer p = player();
      return p != null && p.isSprinting();
   }

   public static boolean isSneaking() {
      LocalPlayer p = player();
      return p != null && p.isShiftKeyDown();
   }

   public static boolean isSwimming() {
      LocalPlayer p = player();
      return p != null && p.isSwimming();
   }

   public static boolean isFlying() {
      LocalPlayer p = player();
      return p != null && p.getAbilities().flying;
   }

   public static boolean isCreativeFlightEnabled() {
      LocalPlayer p = player();
      return p != null && p.getAbilities().mayfly;
   }

   public static boolean isSubmergedInWater() {
      LocalPlayer p = player();
      return p != null && p.isUnderWater();
   }

   public static boolean isInLava() {
      LocalPlayer p = player();
      return p != null && p.isInLava();
   }

   public static double getFallDistance() {
      LocalPlayer p = player();
      return p != null ? p.fallDistance : 0.0;
   }

   public static String getPose() {
      LocalPlayer p = player();
      return p != null && p.getPose() != null ? p.getPose().name() : "UNKNOWN";
   }

   public static boolean isGliding() {
      LocalPlayer p = player();
      return p != null && p.isFallFlying();
   }

   public static boolean isRiding() {
      LocalPlayer p = player();
      return p != null && p.isPassenger();
   }

   public static int getVehicleId() {
      LocalPlayer p = player();
      return p != null && p.getVehicle() != null ? p.getVehicle().getId() : -1;
   }

   public static double getAttribute(String id) {
      LocalPlayer p = player();
      if (p == null) {
         return 0.0;
      }

      try {
         int colon = id.indexOf(58);
         Identifier rl = colon < 0
            ? Identifier.fromNamespaceAndPath("minecraft", id)
            : Identifier.fromNamespaceAndPath(id.substring(0, colon), id.substring(colon + 1));
         Optional<Reference<Attribute>> holderOpt = BuiltInRegistries.ATTRIBUTE.get(rl);
         if (holderOpt.isEmpty()) {
            return 0.0;
         }

         AttributeMap map = p.getAttributes();
         return map.hasAttribute((Holder)holderOpt.get()) ? map.getValue((Holder)holderOpt.get()) : 0.0;
      } catch (Exception e) {
         return 0.0;
      }
   }

   public static double getMovementSpeed() {
      return getAttribute("movement_speed");
   }

   public static double getAttackDamage() {
      return getAttribute("attack_damage");
   }

   public static double getBlockReach() {
      return getAttribute("block_interaction_range");
   }

   public static double getEntityReach() {
      return getAttribute("entity_interaction_range");
   }

   public static boolean canReachBlock(double x, double y, double z) {
      double dx = x - getX();
      double dy = y - getEyeY();
      double dz = z - getZ();
      double reach = getBlockReach();
      return dx * dx + dy * dy + dz * dz <= reach * reach;
   }

   public static float getHealth() {
      LocalPlayer p = player();
      return p != null ? p.getHealth() : 0.0F;
   }

   public static float getMaxHealth() {
      LocalPlayer p = player();
      return p != null ? p.getMaxHealth() : 20.0F;
   }

   public static float getAbsorptionAmount() {
      LocalPlayer p = player();
      return p != null ? p.getAbsorptionAmount() : 0.0F;
   }

   public static int getFoodLevel() {
      LocalPlayer p = player();
      return p != null ? p.getFoodData().getFoodLevel() : 0;
   }

   public static float getSaturation() {
      LocalPlayer p = player();
      return p != null ? p.getFoodData().getSaturationLevel() : 0.0F;
   }

   public static int getAir() {
      LocalPlayer p = player();
      return p != null ? p.getAirSupply() : 300;
   }

   public static int getMaxAir() {
      LocalPlayer p = player();
      return p != null ? p.getMaxAirSupply() : 300;
   }

   public static int getXpLevel() {
      LocalPlayer p = player();
      return p != null ? p.experienceLevel : 0;
   }

   public static float getXpProgress() {
      LocalPlayer p = player();
      return p != null ? p.experienceProgress : 0.0F;
   }

   public static int getTotalXp() {
      LocalPlayer p = player();
      return p != null ? p.totalExperience : 0;
   }

   public static String getGameMode() {
      Minecraft client = Minecraft.getInstance();
      if (client.gameMode == null) {
         return "UNKNOWN";
      }

      GameType gm = client.gameMode.getPlayerMode();
      return gm != null ? gm.name() : "UNKNOWN";
   }

   public static String getName() {
      LocalPlayer p = player();
      return p != null ? p.getName().getString() : "";
   }

   public static String getUuid() {
      LocalPlayer p = player();
      return p != null ? p.getUUID().toString() : "";
   }

   public static ItemSnapshot getHeldItem() {
      LocalPlayer p = player();
      return p == null ? ItemSnapshot.EMPTY : ItemSnapshot.from(p.getMainHandItem());
   }

   public static ItemSnapshot getOffhandItem() {
      LocalPlayer p = player();
      return p == null ? ItemSnapshot.EMPTY : ItemSnapshot.from(p.getOffhandItem());
   }

   public static EffectSnapshot getEffect(String idSubstring) {
      for (EffectSnapshot e : getActiveEffects()) {
         if (e.effectId().contains(idSubstring)) {
            return e;
         }
      }

      return null;
   }

   public static List<EffectSnapshot> getActiveEffects() {
      LocalPlayer p = player();
      if (p == null) {
         return List.of();
      }

      List<EffectSnapshot> list = new ArrayList<>();

      for (MobEffectInstance inst : p.getActiveEffects()) {
         list.add(EffectSnapshot.from(inst));
      }

      return list;
   }

   public static boolean hasEffect(String effectIdSubstring) {
      for (EffectSnapshot e : getActiveEffects()) {
         if (e.effectId().toLowerCase().contains(effectIdSubstring.toLowerCase())) {
            return true;
         }
      }

      return false;
   }

   public static boolean isInWorld() {
      Minecraft client = Minecraft.getInstance();
      return client.player != null && client.level != null;
   }

   public static boolean isScreenOpen() {
      return Minecraft.getInstance().gui.screen() != null;
   }

   private static LocalPlayer player() {
      return Minecraft.getInstance().player;
   }
}
