package com.playerapi.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;

public final class DataStore {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

   private DataStore() {
   }

   public static Path configPath(String relative) {
      return FabricLoader.getInstance().getConfigDir().resolve(relative);
   }

   public static <T> T load(Class<T> type, String relativePath) {
      Path p = configPath(relativePath);
      if (!Files.exists(p)) {
         return null;
      }

      try (Reader r = Files.newBufferedReader(p)) {
         return (T)GSON.fromJson(r, type);
      } catch (Exception e) {
         System.err.println("[PlayerAPI] DataStore: failed to load " + relativePath + ": " + e.getMessage());
         return null;
      }
   }

   public static <T> T load(Class<T> type, String relativePath, Supplier<T> fallback) {
      T loaded = load(type, relativePath);
      if (loaded != null) {
         return loaded;
      }

      T def = fallback.get();
      save(def, relativePath);
      return def;
   }

   public static boolean save(Object obj, String relativePath) {
      Path p = configPath(relativePath);

      try {
         if (p.getParent() != null) {
            Files.createDirectories(p.getParent());
         }

         try (Writer w = Files.newBufferedWriter(p)) {
            GSON.toJson(obj, w);
         }

         return true;
      } catch (Exception e) {
         System.err.println("[PlayerAPI] DataStore: failed to save " + relativePath + ": " + e.getMessage());
         return false;
      }
   }

   public static boolean exists(String relativePath) {
      return Files.exists(configPath(relativePath));
   }

   public static boolean delete(String relativePath) {
      try {
         return Files.deleteIfExists(configPath(relativePath));
      } catch (Exception e) {
         return false;
      }
   }
}
