package com.playerapi;

import net.minecraft.world.level.block.entity.SignTextSlot;
import com.playerapi.types.BlockSnapshot;
import com.playerapi.types.EntitySnapshot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class WorldInfo {
   private WorldInfo() {
   }

   public static String getDimensionId() {
      ClientLevel level = world();
      return level == null ? "unknown" : level.dimension().identifier().toString();
   }

   public static boolean isInNether() {
      return getDimensionId().contains("nether");
   }

   public static boolean isInEnd() {
      return getDimensionId().contains("the_end");
   }

   public static boolean isInOverworld() {
      return getDimensionId().contains("overworld");
   }

   public static String getServerAddress() {
      Minecraft client = Minecraft.getInstance();
      if (client.hasSingleplayerServer()) {
         return "local";
      } else {
         return client.getCurrentServer() != null ? client.getCurrentServer().ip : "none";
      }
   }

   public static boolean isSinglePlayer() {
      return Minecraft.getInstance().hasSingleplayerServer();
   }

   public static long getTimeOfDay() {
      ClientLevel level = world();
      return level != null ? level.getDefaultClockTime() % 24000L : 0L;
   }

   public static long getWorldAge() {
      ClientLevel level = world();
      return level != null ? level.getGameTime() : 0L;
   }

   public static boolean isDay() {
      long t = getTimeOfDay();
      return t < 13000L;
   }

   public static boolean isNight() {
      return !isDay();
   }

   public static boolean isRaining() {
      ClientLevel level = world();
      return level != null && level.isRaining();
   }

   public static boolean isThundering() {
      ClientLevel level = world();
      return level != null && level.isThundering();
   }

   public static String getBlockId(int x, int y, int z) {
      ClientLevel level = world();
      if (level == null) {
         return "minecraft:air";
      }

      Block block = level.getBlockState(new BlockPos(x, y, z)).getBlock();
      return BuiltInRegistries.BLOCK.getKey(block).toString();
   }

   public static String getBlockIdRelative(int dx, int dy, int dz) {
      LocalPlayer p = player();
      return p == null ? "minecraft:air" : getBlockId((int)Math.floor(p.getX()) + dx, (int)Math.floor(p.getY()) + dy, (int)Math.floor(p.getZ()) + dz);
   }

   public static Map<String, String> getBlockProperties(int x, int y, int z) {
      ClientLevel level = world();
      if (level == null) {
         return Map.of();
      }

      BlockState state = level.getBlockState(new BlockPos(x, y, z));
      Map<String, String> props = new LinkedHashMap<>();

      for (Property<?> prop : state.getProperties()) {
         props.put(prop.getName(), state.getValue(prop).toString());
      }

      return props;
   }

   public static Map<String, String> getBlockProperties(BlockPos pos) {
      return getBlockProperties(pos.getX(), pos.getY(), pos.getZ());
   }

   public static List<String> getSignText(int x, int y, int z) {
      return getSignText(x, y, z, true);
   }

   public static List<String> getSignText(BlockPos pos) {
      return getSignText(pos.getX(), pos.getY(), pos.getZ(), true);
   }

   public static List<String> getSignText(int x, int y, int z, boolean front) {
      ClientLevel level = world();
      if (level == null) {
         return List.of();
      } else if (!(level.getBlockEntity(new BlockPos(x, y, z)) instanceof SignBlockEntity sign)) {
         return List.of();
      } else {
         SignText text = sign.getText(front ? SignTextSlot.FRONT : SignTextSlot.BACK);
         List<String> lines = new ArrayList<>(4);

         for (Component line : text.getMessages(false)) {
            lines.add(line.getString());
         }

         return lines;
      }
   }

   public static boolean isAir(int x, int y, int z) {
      return getBlockId(x, y, z).equals("minecraft:air");
   }

   public static int getSkyLight(int x, int y, int z) {
      ClientLevel level = world();
      return level == null ? 0 : level.getBrightness(LightLayer.SKY, new BlockPos(x, y, z));
   }

   public static int getBlockLight(int x, int y, int z) {
      ClientLevel level = world();
      return level == null ? 0 : level.getBrightness(LightLayer.BLOCK, new BlockPos(x, y, z));
   }

   public static int getLight(int x, int y, int z) {
      return Math.max(getSkyLight(x, y, z), getBlockLight(x, y, z));
   }

   public static String getBiomeId() {
      LocalPlayer p = player();
      ClientLevel level = world();
      if (p != null && level != null) {
         BlockPos pos = p.blockPosition();
         Holder<Biome> biome = level.getBiome(pos);
         return biome.unwrapKey().map(k -> k.identifier().toString()).orElse("unknown");
      } else {
         return "unknown";
      }
   }

   public static List<EntitySnapshot> getNearbyEntities(double radius) {
      LocalPlayer p = player();
      ClientLevel level = world();
      if (p != null && level != null) {
         Vec3 from = new Vec3(p.getX(), p.getY(), p.getZ());
         AABB box = AABB.ofSize(from, radius * 2.0, radius * 2.0, radius * 2.0);
         List<EntitySnapshot> result = new ArrayList<>();

         for (Entity entity : level.getEntitiesOfClass(Entity.class, box, e -> e != p)) {
            result.add(EntitySnapshot.of(entity, from));
         }

         return result;
      } else {
         return List.of();
      }
   }

   public static List<EntitySnapshot> getNearbyPlayers(double radius) {
      LocalPlayer p = player();
      ClientLevel level = world();
      if (p != null && level != null) {
         Vec3 from = new Vec3(p.getX(), p.getY(), p.getZ());
         AABB box = AABB.ofSize(from, radius * 2.0, radius * 2.0, radius * 2.0);
         List<EntitySnapshot> result = new ArrayList<>();

         for (Player other : level.getEntitiesOfClass(Player.class, box, e -> e != p)) {
            result.add(EntitySnapshot.of(other, from));
         }

         return result;
      } else {
         return List.of();
      }
   }

   public static List<EntitySnapshot> getNearbyEntitiesMatching(double radius, Predicate<EntitySnapshot> filter) {
      List<EntitySnapshot> all = getNearbyEntities(radius);
      List<EntitySnapshot> result = new ArrayList<>();

      for (EntitySnapshot e : all) {
         if (filter.test(e)) {
            result.add(e);
         }
      }

      return result;
   }

   public static List<BlockSnapshot> getNearbyBlocks(double radius, String blockId) {
      return getNearbyBlocksMatching(radius, b -> b.blockId().equals(blockId));
   }

   public static List<BlockSnapshot> getNearbyBlocksMatching(double radius, Predicate<BlockSnapshot> filter) {
      LocalPlayer p = player();
      ClientLevel level = world();
      if (p != null && level != null) {
         int r = (int)Math.ceil(radius);
         int cx = (int)Math.floor(p.getX());
         int cy = (int)Math.floor(p.getY());
         int cz = (int)Math.floor(p.getZ());
         double r2 = radius * radius;
         List<BlockSnapshot> result = new ArrayList<>();

         for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
               for (int dz = -r; dz <= r; dz++) {
                  if (!(dx * dx + dy * dy + dz * dz > r2)) {
                     int x = cx + dx;
                     int y = cy + dy;
                     int z = cz + dz;
                     BlockPos pos = new BlockPos(x, y, z);
                     BlockState state = level.getBlockState(pos);
                     String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
                     if (!id.equals("minecraft:air")) {
                        Map<String, String> stateProps = new LinkedHashMap<>();

                        for (Property<?> prop : state.getProperties()) {
                           stateProps.put(prop.getName(), state.getValue(prop).toString());
                        }

                        BlockSnapshot snap = new BlockSnapshot(x, y, z, id, stateProps);
                        if (filter.test(snap)) {
                           result.add(snap);
                        }
                     }
                  }
               }
            }
         }

         return result;
      } else {
         return List.of();
      }
   }

   public static Optional<EntitySnapshot> getEntityAtCrosshair() {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null && client.level != null) {
         if (client.hitResult instanceof EntityHitResult ehr) {
            Entity entity = ehr.getEntity();
            Vec3 from = new Vec3(client.player.getX(), client.player.getY(), client.player.getZ());
            return Optional.of(EntitySnapshot.of(entity, from));
         } else {
            return Optional.empty();
         }
      } else {
         return Optional.empty();
      }
   }

   public static Optional<BlockSnapshot> getBlockAtCrosshair() {
      Minecraft client = Minecraft.getInstance();
      if (client.player != null && client.level != null) {
         if (!(client.hitResult instanceof BlockHitResult bhr)) {
            return Optional.empty();
         } else {
            BlockPos pos = bhr.getBlockPos();
            BlockState state = client.level.getBlockState(pos);
            String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            LinkedHashMap stateProps = new LinkedHashMap();

            for (Property<?> prop : state.getProperties()) {
               stateProps.put(prop.getName(), state.getValue(prop).toString());
            }

            return Optional.of(new BlockSnapshot(pos.getX(), pos.getY(), pos.getZ(), id, stateProps));
         }
      } else {
         return Optional.empty();
      }
   }

   public static Map<String, String> getEntityNbt(int entityId) {
      return Map.of();
   }

   public static Vec3 getEntityPos(int entityId) {
      Minecraft c = Minecraft.getInstance();
      if (c.level == null) {
         return null;
      }

      Entity e = c.level.getEntity(entityId);
      return e == null ? null : new Vec3(e.getX(), e.getY(), e.getZ());
   }

   public static boolean isPassable(int x, int y, int z) {
      Minecraft c = Minecraft.getInstance();
      if (c.level == null) {
         return true;
      }

      BlockPos pos = new BlockPos(x, y, z);
      return c.level.getBlockState(pos).getCollisionShape(c.level, pos).isEmpty();
   }

   public static boolean isSolid(int x, int y, int z) {
      return !isPassable(x, y, z);
   }

   public static boolean isSafeToStand(int x, int y, int z) {
      return isSolid(x, y - 1, z) && isPassable(x, y, z) && isPassable(x, y + 1, z);
   }

   public static boolean isWater(int x, int y, int z) {
      Minecraft c = Minecraft.getInstance();
      return c.level == null ? false : c.level.getFluidState(new BlockPos(x, y, z)).is(FluidTags.WATER);
   }

   public static boolean isLava(int x, int y, int z) {
      Minecraft c = Minecraft.getInstance();
      return c.level == null ? false : c.level.getFluidState(new BlockPos(x, y, z)).is(FluidTags.LAVA);
   }

   public static boolean isHazard(int x, int y, int z) {
      if (isLava(x, y, z)) {
         return true;
      }

      String id = getBlockId(x, y, z);
      return id.contains("fire")
         || id.contains("magma")
         || id.contains("cactus")
         || id.contains("sweet_berry")
         || id.contains("campfire")
         || id.contains("wither_rose")
         || id.contains("lava");
   }

   public static int getTopY(int x, int z) {
      Minecraft c = Minecraft.getInstance();
      return c.level == null ? 0 : c.level.getHeight(Types.WORLD_SURFACE, x, z);
   }

   public static Optional<BlockSnapshot> raycastBlock(double range) {
      Minecraft c = Minecraft.getInstance();
      if (c.player != null && c.level != null) {
         Vec3 from = c.player.getEyePosition(1.0F);
         Vec3 to = from.add(c.player.getViewVector(1.0F).scale(range));
         BlockHitResult hit = c.level.clip(new ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.OUTLINE, Fluid.NONE, c.player));
         return hit.getType() != Type.BLOCK ? Optional.empty() : Optional.of(snapshotAt(c.level, hit.getBlockPos()));
      } else {
         return Optional.empty();
      }
   }

   private static BlockSnapshot snapshotAt(ClientLevel level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
      Map<String, String> props = new LinkedHashMap<>();

      for (Property<?> prop : state.getProperties()) {
         props.put(prop.getName(), state.getValue(prop).toString());
      }

      return new BlockSnapshot(pos.getX(), pos.getY(), pos.getZ(), id, props);
   }

   public static boolean isWorldLoaded() {
      Minecraft client = Minecraft.getInstance();
      return client.level != null && client.player != null;
   }

   public static boolean isChunkLoaded(int x, int z) {
      ClientLevel level = world();
      if (level == null) {
         return false;
      }

      LevelChunk chunk = level.getChunk(x >> 4, z >> 4);
      return !chunk.isEmpty();
   }

   private static ClientLevel world() {
      return Minecraft.getInstance().level;
   }

   private static LocalPlayer player() {
      return Minecraft.getInstance().player;
   }
}
