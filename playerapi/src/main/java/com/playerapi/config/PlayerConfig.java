package com.playerapi.config;

import com.playerapi.config.theme.ConfigTheme;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class PlayerConfig {
   private static final Map<String, PlayerConfig.Entry> REGISTRY = new ConcurrentHashMap<>();

   private PlayerConfig() {
   }

   public static void open(String title, Object configInstance, Runnable onSave) {
      Minecraft.getInstance().gui.setScreen(createScreen(title, configInstance, onSave, null, null, (ConfigTheme)null));
   }

   public static void open(String title, Object configInstance) {
      open(title, configInstance, null);
   }

   public static void open(String title, Object configInstance, Runnable onSave, String searchQuery) {
      Minecraft.getInstance().gui.setScreen(createScreen(title, configInstance, onSave, null, searchQuery, (ConfigTheme)null));
   }

   public static void open(String title, Object configInstance, Runnable onSave, ConfigTheme theme) {
      Minecraft.getInstance().gui.setScreen(createScreen(title, configInstance, onSave, null, null, theme));
   }

   public static Screen createScreen(String title, Object configInstance, Runnable onSave, Screen parent) {
      return createScreen(title, configInstance, onSave, parent, null, (ConfigTheme)null);
   }

   public static Screen createScreen(String title, Object configInstance, Runnable onSave, Screen parent, ConfigTheme theme) {
      return createScreen(title, configInstance, onSave, parent, null, theme);
   }

   public static Screen createScreen(String title, Object configInstance, Runnable onSave, Screen parent, String searchQuery, ConfigTheme theme) {
      Runnable save = onSave == null ? () -> {} : onSave;
      return new PlayerConfigScreen(title, configInstance, save, parent, searchQuery, theme);
   }

   public static Screen createScreen(String title, Object configInstance, Runnable onSave, Screen parent, Supplier<ConfigTheme> themeSupplier) {
      return createScreen(title, configInstance, onSave, parent, null, themeSupplier);
   }

   public static Screen createScreen(
      String title, Object configInstance, Runnable onSave, Screen parent, String searchQuery, Supplier<ConfigTheme> themeSupplier
   ) {
      Runnable save = onSave == null ? () -> {} : onSave;
      return new PlayerConfigScreen(title, configInstance, save, parent, searchQuery, null, themeSupplier);
   }

   public static void register(String id, String title, Object configInstance, Runnable onSave) {
      register(id, title, configInstance, onSave, null);
   }

   public static void register(String id, String title, Object configInstance, Runnable onSave, ConfigTheme theme) {
      REGISTRY.put(id, new PlayerConfig.Entry(title, configInstance, onSave == null ? () -> {} : onSave, theme));
   }

   public static boolean isRegistered(String id) {
      return REGISTRY.containsKey(id);
   }

   public static void openById(String id) {
      openById(id, null);
   }

   public static void openById(String id, String searchQuery) {
      PlayerConfig.Entry e = REGISTRY.get(id);
      if (e != null) {
         Minecraft.getInstance().gui.setScreen(createScreen(e.title(), e.instance(), e.onSave(), null, searchQuery, e.theme()));
      }
   }

   private record Entry(String title, Object instance, Runnable onSave, ConfigTheme theme) {
   }
}
