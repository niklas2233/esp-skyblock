package com.playerapi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.FixedFormat;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public final class ScoreboardInfo {
   private ScoreboardInfo() {
   }

   public static String getTitle() {
      Objective obj = sidebarObjective();
      return obj == null ? "" : strip(obj.getDisplayName().getString());
   }

   public static List<String> getLines() {
      List<String> out = new ArrayList<>();
      Level level = Minecraft.getInstance().level;
      Objective obj = sidebarObjective();
      if (level != null && obj != null) {
         Scoreboard sb = level.getScoreboard();
         List<PlayerScoreEntry> entries = new ArrayList<>(sb.listPlayerScores(obj));
         entries.sort(Comparator.comparingInt(PlayerScoreEntry::value).reversed());

         for (PlayerScoreEntry e : entries) {
            if (!e.isHidden()) {
               PlayerTeam team = sb.getPlayersTeam(e.owner());
               Component ownerName = e.ownerName();
               String ownerText = strip(team != null ? PlayerTeam.formatNameForTeam(team, ownerName).getString() : ownerName.getString());
               String numberText = "";
               if (e.numberFormatOverride() instanceof FixedFormat ff && ff.value() != null) {
                  numberText = strip(ff.value().getString());
               }

               String line;
               if (ownerText.isEmpty()) {
                  line = numberText;
               } else if (numberText.isEmpty()) {
                  line = ownerText;
               } else {
                  line = ownerText + " " + numberText;
               }

               out.add(line);
            }
         }

         return out;
      } else {
         return out;
      }
   }

   public static String findLineContaining(String substring) {
      String lower = substring.toLowerCase();

      for (String line : getLines()) {
         if (line.toLowerCase().contains(lower)) {
            return line;
         }
      }

      return null;
   }

   private static Objective sidebarObjective() {
      Level level = Minecraft.getInstance().level;
      return level == null ? null : level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR);
   }

   private static String strip(String s) {
      return s == null ? "" : s.replaceAll("§.", "").trim();
   }
}
