package com.esp.core;

import com.playerapi.HypixelInfo;
import com.playerapi.TabListInfo;

public final class AreaFilter {
   private AreaFilter() {
   }

   public static String currentArea() {
      String line = TabListInfo.findLineContaining("Area:");
      return line == null ? "" : line.toLowerCase();
   }

   public static boolean allows(String whitelist, String blacklist, String areaLower) {
      if (!HypixelInfo.isOnHypixel()) {
         return true;
      }

      if (areaLower == null) {
         areaLower = "";
      }

      String[] wl = split(whitelist);
      if (wl.length > 0) {
         boolean matched = false;

         for (String w : wl) {
            if (areaLower.contains(w)) {
               matched = true;
               break;
            }
         }

         if (!matched) {
            return false;
         }
      }

      for (String b : split(blacklist)) {
         if (areaLower.contains(b)) {
            return false;
         }
      }

      return true;
   }

   private static String[] split(String csv) {
      if (csv != null && !csv.isBlank()) {
         String[] parts = csv.toLowerCase().split(",");
         int n = 0;

         for (String p : parts) {
            if (!p.trim().isEmpty()) {
               n++;
            }
         }

         String[] out = new String[n];
         int i = 0;

         for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) {
               out[i++] = t;
            }
         }

         return out;
      } else {
         return new String[0];
      }
   }
}
