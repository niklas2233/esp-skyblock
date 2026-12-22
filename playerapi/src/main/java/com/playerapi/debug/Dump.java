package com.playerapi.debug;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public final class Dump {
   private Dump() {
   }

   public static String escaped(String s) {
      if (s == null) {
         return "";
      }

      StringBuilder out = new StringBuilder(s.length());
      s.codePoints().forEach(cp -> {
         if (cp != 32 && (cp < 33 || cp > 126)) {
            out.append(cp <= 65535 ? String.format("\\u%04X", cp) : String.format("\\U%06X", cp));
         } else {
            out.appendCodePoint(cp);
         }
      });
      return out.toString();
   }

   public static String describe(String s) {
      if (s != null && !s.isEmpty()) {
         StringBuilder esc = new StringBuilder();
         Map<Integer, String> special = new LinkedHashMap<>();
         s.codePoints().forEach(cpx -> {
            if (cpx != 32 && (cpx < 33 || cpx > 126)) {
               esc.append(cpx <= 65535 ? String.format("\\u%04X", cpx) : String.format("\\U%06X", cpx));
               special.putIfAbsent(cpx, pua(cpx));
            } else {
               esc.appendCodePoint(cpx);
            }
         });
         StringBuilder map = new StringBuilder();

         for (Entry<Integer, String> en : special.entrySet()) {
            int cp = en.getKey();
            map.append("\n      ")
               .append(cp <= 65535 ? String.format("U+%04X", cp) : String.format("U+%06X", cp))
               .append(" '")
               .appendCodePoint(cp)
               .append("'")
               .append(en.getValue());
         }

         return "  plain:   " + s + "\n  escaped: " + esc + "\n  non-ASCII:" + (special.isEmpty() ? " (none)" : map) + "\n";
      } else {
         return "  (no text)\n";
      }
   }

   private static String pua(int cp) {
      boolean isPua = cp >= 57344 && cp <= 63743 || cp >= 983040 && cp <= 1048573 || cp >= 1048576 && cp <= 1114109;
      return isPua ? "   [PRIVATE-USE — likely a custom pack icon]" : "";
   }
}
