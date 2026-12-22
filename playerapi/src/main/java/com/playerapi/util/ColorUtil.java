package com.playerapi.util;

public final class ColorUtil {
   private ColorUtil() {
   }

   public static int argb(int a, int r, int g, int b) {
      return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF;
   }

   public static int rgb(int r, int g, int b) {
      return argb(255, r, g, b);
   }

   public static int alpha(int argb) {
      return argb >>> 24 & 0xFF;
   }

   public static int red(int argb) {
      return argb >> 16 & 0xFF;
   }

   public static int green(int argb) {
      return argb >> 8 & 0xFF;
   }

   public static int blue(int argb) {
      return argb & 0xFF;
   }

   public static int withAlpha(int argb, int a) {
      return argb & 16777215 | (a & 0xFF) << 24;
   }

   public static int withAlpha(int argb, float a) {
      return withAlpha(argb, Math.round(clamp01(a) * 255.0F));
   }

   public static int brighten(int argb, int d) {
      return argb(alpha(argb), clamp255(red(argb) + d), clamp255(green(argb) + d), clamp255(blue(argb) + d));
   }

   public static int darken(int argb, int d) {
      return brighten(argb, -d);
   }

   public static int blend(int a, int b, float t) {
      float k = clamp01(t);
      return argb(
         Math.round(alpha(a) + (alpha(b) - alpha(a)) * k),
         Math.round(red(a) + (red(b) - red(a)) * k),
         Math.round(green(a) + (green(b) - green(a)) * k),
         Math.round(blue(a) + (blue(b) - blue(a)) * k)
      );
   }

   public static int fromHex(String hex) {
      if (hex == null) {
         return -16777216;
      }

      String h = hex.trim();
      if (h.startsWith("#")) {
         h = h.substring(1);
      }

      try {
         switch (h.length()) {
            case 3:
               int r = Integer.parseInt(h.substring(0, 1), 16) * 17;
               int g = Integer.parseInt(h.substring(1, 2), 16) * 17;
               int b = Integer.parseInt(h.substring(2, 3), 16) * 17;
               return rgb(r, g, b);
            case 6:
               return 0xFF000000 | (int)(Long.parseLong(h, 16) & 16777215L);
            case 8:
               return (int)(Long.parseLong(h, 16) & 4294967295L);
            default:
               return -16777216;
         }
      } catch (NumberFormatException e) {
         return -16777216;
      }
   }

   public static String toHexRgb(int argb) {
      return String.format("#%06X", argb & 16777215);
   }

   public static String toHexArgb(int argb) {
      return String.format("#%08X", argb);
   }

   private static int clamp255(int v) {
      return Math.max(0, Math.min(255, v));
   }

   private static float clamp01(float v) {
      return Math.max(0.0F, Math.min(1.0F, v));
   }
}
