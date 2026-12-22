package com.playerapi.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TimeUtil {
   public static final int TICKS_PER_SECOND = 20;
   private static final Pattern PART = Pattern.compile("(?i)(\\d+)\\s*([hms])");

   private TimeUtil() {
   }

   public static int parseToSeconds(String text) {
      if (text != null && !text.isBlank()) {
         String t = text.trim();
         if (t.matches("\\d+")) {
            try {
               return Integer.parseInt(t);
            } catch (NumberFormatException e) {
               return 0;
            }
         } else {
            int total = 0;
            boolean any = false;
            Matcher m = PART.matcher(t);

            while (m.find()) {
               any = true;
               int v = Integer.parseInt(m.group(1));
               switch (Character.toLowerCase(m.group(2).charAt(0))) {
                  case 'h':
                     total += v * 3600;
                     break;
                  case 'm':
                     total += v * 60;
                     break;
                  case 's':
                     total += v;
               }
            }

            return any ? total : 0;
         }
      } else {
         return 0;
      }
   }

   public static int parseToTicks(String text) {
      return parseToSeconds(text) * 20;
   }

   public static String formatSeconds(int totalSeconds) {
      if (totalSeconds <= 0) {
         return "0s";
      }

      int h = totalSeconds / 3600;
      int m = totalSeconds % 3600 / 60;
      int s = totalSeconds % 60;
      StringBuilder sb = new StringBuilder();
      if (h > 0) {
         sb.append(h).append("h ");
      }

      if (h > 0 || m > 0) {
         sb.append(m).append("m ");
      }

      sb.append(s).append("s");
      return sb.toString();
   }

   public static String formatClock(int totalSeconds) {
      if (totalSeconds < 0) {
         totalSeconds = 0;
      }

      int h = totalSeconds / 3600;
      int m = totalSeconds % 3600 / 60;
      int s = totalSeconds % 60;
      return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
   }

   public static int ticksToSeconds(int ticks) {
      return ticks / 20;
   }

   public static int secondsToTicks(int seconds) {
      return seconds * 20;
   }

   public static long msToTicks(long ms) {
      return ms / 50L;
   }

   public static long ticksToMs(long ticks) {
      return ticks * 50L;
   }
}
