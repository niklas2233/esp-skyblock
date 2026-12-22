package com.playerapi;

import com.playerapi.types.EntitySnapshot;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class EntityTracker {
   public static final double DEFAULT_RADIUS = 48.0;

   private EntityTracker() {
   }

   public static List<EntitySnapshot> all(double radius) {
      List<EntitySnapshot> list = new ArrayList<>(WorldInfo.getNearbyEntities(radius));
      list.sort(Comparator.comparingDouble(EntitySnapshot::distance));
      return list;
   }

   public static List<EntitySnapshot> matching(double radius, Predicate<EntitySnapshot> filter) {
      List<EntitySnapshot> list = new ArrayList<>();

      for (EntitySnapshot e : WorldInfo.getNearbyEntities(radius)) {
         if (filter.test(e)) {
            list.add(e);
         }
      }

      list.sort(Comparator.comparingDouble(EntitySnapshot::distance));
      return list;
   }

   public static List<EntitySnapshot> hostiles(double radius) {
      return matching(radius, EntitySnapshot::hostile);
   }

   public static List<EntitySnapshot> passives(double radius) {
      return matching(radius, EntitySnapshot::isPassive);
   }

   public static List<EntitySnapshot> players(double radius) {
      return matching(radius, EntitySnapshot::isPlayer);
   }

   public static List<EntitySnapshot> ofType(double radius, String typeIdSubstring) {
      String needle = typeIdSubstring.toLowerCase();
      return matching(radius, e -> e.typeId().toLowerCase().contains(needle));
   }

   public static int count(double radius, Predicate<EntitySnapshot> filter) {
      int n = 0;

      for (EntitySnapshot e : WorldInfo.getNearbyEntities(radius)) {
         if (filter.test(e)) {
            n++;
         }
      }

      return n;
   }

   public static Optional<EntitySnapshot> nearest(double radius, Predicate<EntitySnapshot> filter) {
      EntitySnapshot best = null;

      for (EntitySnapshot e : WorldInfo.getNearbyEntities(radius)) {
         if (filter.test(e) && (best == null || e.distance() < best.distance())) {
            best = e;
         }
      }

      return Optional.ofNullable(best);
   }

   public static Optional<EntitySnapshot> nearest(Predicate<EntitySnapshot> filter) {
      return nearest(48.0, filter);
   }

   public static Optional<EntitySnapshot> nearestHostile(double radius) {
      return nearest(radius, EntitySnapshot::hostile);
   }

   public static Optional<EntitySnapshot> nearestHostile() {
      return nearestHostile(48.0);
   }

   public static Optional<EntitySnapshot> nearestPlayer(double radius) {
      return nearest(radius, EntitySnapshot::isPlayer);
   }

   public static Optional<EntitySnapshot> nearestPlayer() {
      return nearestPlayer(48.0);
   }

   public static Optional<EntitySnapshot> nearestOfType(double radius, String typeIdSubstring) {
      String needle = typeIdSubstring.toLowerCase();
      return nearest(radius, e -> e.typeId().toLowerCase().contains(needle));
   }

   public static Optional<EntitySnapshot> nearestOfType(String typeIdSubstring) {
      return nearestOfType(48.0, typeIdSubstring);
   }

   public static Optional<EntitySnapshot> byId(int entityId) {
      Minecraft c = Minecraft.getInstance();
      if (c.level != null && c.player != null) {
         Entity e = c.level.getEntity(entityId);
         if (e == null) {
            return Optional.empty();
         }

         Vec3 from = new Vec3(c.player.getX(), c.player.getY(), c.player.getZ());
         return Optional.of(EntitySnapshot.of(e, from));
      } else {
         return Optional.empty();
      }
   }

   public static Optional<EntitySnapshot> byName(double radius, String name) {
      String needle = name.toLowerCase();
      return nearest(radius, e -> e.displayName().toLowerCase().contains(needle) || e.customName().toLowerCase().contains(needle));
   }

   public static Optional<EntitySnapshot> byName(String name) {
      return byName(48.0, name);
   }

   public static Optional<EntitySnapshot> lookedAt() {
      return WorldInfo.getEntityAtCrosshair();
   }

   public static Optional<EntitySnapshot> inCrosshairCone(double radius, double fovDegrees) {
      Minecraft c = Minecraft.getInstance();
      if (c.player == null) {
         return Optional.empty();
      }

      Vec3 eye = c.player.getEyePosition();
      Vec3 look = c.player.getLookAngle().normalize();
      double cosThresh = Math.cos(Math.toRadians(fovDegrees));
      EntitySnapshot best = null;
      double bestDist = Double.MAX_VALUE;

      for (EntitySnapshot e : WorldInfo.getNearbyEntities(radius)) {
         Vec3 to = e.position().add(0.0, e.living() ? 1.0 : 0.5, 0.0).subtract(eye);
         double len = to.length();
         if (!(len < 0.001)) {
            double dot = to.scale(1.0 / len).dot(look);
            if (!(dot < cosThresh) && len < bestDist) {
               bestDist = len;
               best = e;
            }
         }
      }

      return Optional.ofNullable(best);
   }

   public static Optional<EntitySnapshot> inCrosshairCone(double fovDegrees) {
      return inCrosshairCone(48.0, fovDegrees);
   }

   public static boolean any(double radius, Predicate<EntitySnapshot> filter) {
      for (EntitySnapshot e : WorldInfo.getNearbyEntities(radius)) {
         if (filter.test(e)) {
            return true;
         }
      }

      return false;
   }
}
