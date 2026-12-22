package com.playerapi.util;

import java.util.regex.Pattern;

public final class TextUtil {
   private static final Pattern FORMAT = Pattern.compile("(?i)[§&][0-9A-FK-OR]");
   private static final Pattern SECTION = Pattern.compile("(?i)§[0-9A-FK-OR]");

   private TextUtil() {
   }

   public static String stripSection(String s) {
      return s == null ? "" : SECTION.matcher(s).replaceAll("");
   }

   public static String stripAll(String s) {
      return s == null ? "" : FORMAT.matcher(s).replaceAll("");
   }

   public static String colorize(String s) {
      if (s == null) {
         return "";
      }

      char[] c = s.toCharArray();

      for (int i = 0; i < c.length - 1; i++) {
         if (c[i] == '&' && "0123456789abcdefklmnorABCDEFKLMNOR".indexOf(c[i + 1]) >= 0) {
            c[i] = 167;
            c[i + 1] = Character.toLowerCase(c[i + 1]);
         }
      }

      return new String(c);
   }

   public static int visibleLength(String s) {
      return stripAll(s).length();
   }

   public static String truncate(String s, int max, String ellipsis) {
      if (s == null) {
         return "";
      } else {
         return s.length() <= max ? s : s.substring(0, Math.max(0, max)) + (ellipsis == null ? "" : ellipsis);
      }
   }

   public static String truncate(String s, int max) {
      return truncate(s, max, "…");
   }

   public static boolean containsIgnoreCase(String haystack, String needle) {
      return haystack != null && needle != null ? stripAll(haystack).toLowerCase().contains(needle.toLowerCase()) : false;
   }

   public static String prettify(String key) {
      if (key != null && !key.isBlank()) {
         String[] parts = key.replace('_', ' ').replace('-', ' ').trim().split("\\s+");
         StringBuilder sb = new StringBuilder();

         for (String p : parts) {
            if (!p.isEmpty()) {
               if (sb.length() > 0) {
                  sb.append(' ');
               }

               sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
            }
         }

         return sb.toString();
      } else {
         return "";
      }
   }
}
