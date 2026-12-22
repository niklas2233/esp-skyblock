package com.playerapi;

import com.playerapi.mixin.PlayerTabOverlayAccessor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public final class TabListInfo {
   private TabListInfo() {
   }

   public static List<String> getAllLines() {
      ClientPacketListener handler = handler();
      return handler == null
         ? List.of()
         : handler.getOnlinePlayers()
            .stream()
            .<Component>map(net.minecraft.client.multiplayer.PlayerInfo::getTabListDisplayName)
            .filter(Objects::nonNull)
            .<String>map(Component::getString)
            .toList();
   }

   public static List<String> getAllLinesRaw() {
      ClientPacketListener handler = handler();
      if (handler == null) {
         return new ArrayList<>();
      }

      List<String> lines = new ArrayList<>();

      for (net.minecraft.client.multiplayer.PlayerInfo entry : handler.getOnlinePlayers()) {
         Component name = entry.getTabListDisplayName();
         if (name != null) {
            lines.add(name.getString());
         }
      }

      return lines;
   }

   private static List<net.minecraft.client.multiplayer.PlayerInfo> sortedPlayers() {
      ClientPacketListener h = handler();
      return h == null ? List.of() : h.getOnlinePlayers().stream().sorted(PlayerTabOverlayAccessor.playerapi$getOrdering()).toList();
   }

   public static String strAt(int idx) {
      List<net.minecraft.client.multiplayer.PlayerInfo> list = sortedPlayers();
      if (idx >= 0 && idx < list.size()) {
         Component name = list.get(idx).getTabListDisplayName();
         if (name == null) {
            return null;
         }

         String s = name.getString().trim();
         return s.isEmpty() ? null : s;
      } else {
         return null;
      }
   }

   public static Matcher regexAt(int idx, Pattern pattern) {
      String s = strAt(idx);
      if (s == null) {
         return null;
      }

      Matcher m = pattern.matcher(s);
      return m.matches() ? m : null;
   }

   public static String findLineWithPrefix(String prefix) {
      for (String line : getAllLines()) {
         if (line.startsWith(prefix)) {
            return line;
         }
      }

      return null;
   }

   public static List<String> findLinesWithPrefix(String prefix) {
      List<String> result = new ArrayList<>();

      for (String line : getAllLines()) {
         if (line.startsWith(prefix)) {
            result.add(line);
         }
      }

      return result;
   }

   public static boolean isLineStrikethrough(String substring) {
      ClientPacketListener handler = handler();
      if (handler == null) {
         return false;
      }

      String lower = substring.toLowerCase();

      for (net.minecraft.client.multiplayer.PlayerInfo entry : handler.getOnlinePlayers()) {
         Component name = entry.getTabListDisplayName();
         if (name != null && name.getString().toLowerCase().contains(lower)) {
            return name.visit((style, text) -> style.isStrikethrough() ? Optional.of(true) : Optional.empty(), Style.EMPTY).isPresent();
         }
      }

      return false;
   }

   public static String findLineContaining(String substring) {
      String lower = substring.toLowerCase();

      for (String line : getAllLines()) {
         if (line.toLowerCase().contains(lower)) {
            return line;
         }
      }

      return null;
   }

   public static List<String> findLinesContaining(String substring) {
      String lower = substring.toLowerCase();
      List<String> result = new ArrayList<>();

      for (String line : getAllLines()) {
         if (line.toLowerCase().contains(lower)) {
            result.add(line);
         }
      }

      return result;
   }

   public static String extractValueAfterPrefix(String prefix) {
      String line = findLineWithPrefix(prefix);
      return line == null ? null : line.substring(prefix.length()).trim();
   }

   public static Map<String, String> parseKeyValueLines(String... prefixes) {
      Map<String, String> result = new LinkedHashMap<>();

      for (String prefix : prefixes) {
         result.put(prefix, extractValueAfterPrefix(prefix));
      }

      return result;
   }

   public static int extractInt(String prefix) {
      String value = extractValueAfterPrefix(prefix);
      if (value == null) {
         return -1;
      }

      Matcher m = Pattern.compile("\\d+").matcher(value);
      return m.find() ? Integer.parseInt(m.group()) : -1;
   }

   public static boolean anyLineMatches(String regex) {
      Pattern p = Pattern.compile(regex);

      for (String line : getAllLines()) {
         if (p.matcher(line).find()) {
            return true;
         }
      }

      return false;
   }

   public static List<String> getPlayerUsernames() {
      ClientPacketListener h = handler();
      return h == null ? List.of() : h.getOnlinePlayers().stream().map(e -> e.getProfile().name()).filter(Objects::nonNull).collect(Collectors.toList());
   }

   public static boolean isPlayerOnline(String username) {
      for (String name : getPlayerUsernames()) {
         if (name.equalsIgnoreCase(username)) {
            return true;
         }
      }

      return false;
   }

   public static int getPlayerCount() {
      ClientPacketListener h = handler();
      return h != null ? h.getOnlinePlayers().size() : 0;
   }

   public static String getHeader() {
      PlayerTabOverlay tab = tabOverlay();
      if (tab == null) {
         return "";
      }

      Component h = ((PlayerTabOverlayAccessor)tab).playerapi$getHeader();
      return h == null ? "" : h.getString();
   }

   public static String getFooter() {
      PlayerTabOverlay tab = tabOverlay();
      if (tab == null) {
         return "";
      }

      Component f = ((PlayerTabOverlayAccessor)tab).playerapi$getFooter();
      return f == null ? "" : f.getString();
   }

   private static PlayerTabOverlay tabOverlay() {
      Minecraft mc = Minecraft.getInstance();
      return mc.gui != null ? mc.gui.hud.getTabList() : null;
   }

   private static ClientPacketListener handler() {
      return Minecraft.getInstance().getConnection();
   }
}
