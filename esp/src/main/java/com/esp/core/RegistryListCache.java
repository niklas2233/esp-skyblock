package com.esp.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class RegistryListCache {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("esp/registry-cache.json");
   private static volatile RegistryListCache.CacheData data;

   private RegistryListCache() {
   }

   public static List<RegistryListCache.Entry> blocks() {
      return ensureCurrent().blocks;
   }

   public static List<RegistryListCache.Entry> entities() {
      return ensureCurrent().entities;
   }

   public static synchronized void regenerate() {
      generateAndSave(mcVersion());
   }

   public static int blockCount() {
      return ensureCurrent().blocks.size();
   }

   public static int entityCount() {
      return ensureCurrent().entities.size();
   }

   public static void prewarmAsync() {
      RegistryListCache.CacheData d = data;
      if (d == null || !mcVersion().equals(d.mcVersion)) {
         Thread t = new Thread(() -> {
            try {
               ensureCurrent();
            } catch (Exception e) {
               System.err.println("[ESP] Registry-list prewarm failed: " + e.getMessage());
            }
         }, "esp-registry-cache");
         t.setDaemon(true);
         t.start();
      }
   }

   private static synchronized RegistryListCache.CacheData ensureCurrent() {
      String ver = mcVersion();
      if (data != null && ver.equals(data.mcVersion)) {
         return data;
      } else {
         RegistryListCache.CacheData disk = readDisk();
         if (disk != null && ver.equals(disk.mcVersion) && disk.blocks != null && disk.entities != null) {
            data = disk;
            return data;
         } else {
            return generateAndSave(ver);
         }
      }
   }

   private static RegistryListCache.CacheData generateAndSave(String ver) {
      RegistryListCache.CacheData c = new RegistryListCache.CacheData();
      c.mcVersion = ver;
      c.blocks = buildBlocks();
      c.entities = buildEntities();
      data = c;
      writeDisk(c);
      System.out.println("[ESP] Generated registry list cache for MC " + ver + ": " + c.blocks.size() + " blocks, " + c.entities.size() + " entity types.");
      return c;
   }

   private static List<RegistryListCache.Entry> buildBlocks() {
      List<RegistryListCache.Entry> list = new ArrayList<>();

      for (Block b : BuiltInRegistries.BLOCK) {
         if (b != Blocks.AIR && b != Blocks.CAVE_AIR && b != Blocks.VOID_AIR) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(b);
            if (id != null) {
               list.add(new RegistryListCache.Entry(id.toString(), b.getName().getString()));
            }
         }
      }

      list.sort((a, c) -> a.name.compareToIgnoreCase(c.name));
      return list;
   }

   private static List<RegistryListCache.Entry> buildEntities() {
      List<RegistryListCache.Entry> list = new ArrayList<>();

      for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
         Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
         if (id != null) {
            list.add(new RegistryListCache.Entry(id.toString(), type.getDescription().getString()));
         }
      }

      list.sort((a, c) -> a.name.compareToIgnoreCase(c.name));
      return list;
   }

   private static RegistryListCache.CacheData readDisk() {
      if (!Files.exists(FILE)) {
         return null;
      }

      try {
         return (RegistryListCache.CacheData)GSON.fromJson(Files.readString(FILE), RegistryListCache.CacheData.class);
      } catch (Exception e) {
         System.err.println("[ESP] Failed to read registry cache (will regenerate): " + e.getMessage());
         return null;
      }
   }

   private static void writeDisk(RegistryListCache.CacheData c) {
      try {
         Files.createDirectories(FILE.getParent());
         Files.writeString(FILE, GSON.toJson(c));
      } catch (IOException e) {
         System.err.println("[ESP] Failed to write registry cache: " + e.getMessage());
      }
   }

   private static String mcVersion() {
      return FabricLoader.getInstance().getModContainer("minecraft").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
   }

   private static final class CacheData {
      String mcVersion;
      List<RegistryListCache.Entry> blocks;
      List<RegistryListCache.Entry> entities;
   }

   public static final class Entry {
      public String id;
      public String name;

      public Entry() {
      }

      public Entry(String id, String name) {
         this.id = id;
         this.name = name;
      }
   }
}
