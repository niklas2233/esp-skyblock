package com.esp.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PatternMatcher {
   private final List<PatternMatcher.Token> tokens;

   public PatternMatcher(String patternString) {
      this.tokens = parse(patternString);
   }

   public boolean matches(String text) {
      if (this.tokens.isEmpty()) {
         return false;
      }

      String lower = text.toLowerCase();

      for (PatternMatcher.Token t : this.tokens) {
         if (t.matches(lower)) {
            return true;
         }
      }

      return false;
   }

   public boolean isEmpty() {
      return this.tokens.isEmpty();
   }

   private static List<PatternMatcher.Token> parse(String raw) {
      List<PatternMatcher.Token> result = new ArrayList<>();
      if (raw != null && !raw.isBlank()) {
         raw = unescapeUnicode(raw);

         for (String part : splitByComma(raw)) {
            String trimmed = part.strip();
            if (!trimmed.isEmpty()) {
               if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() > 1) {
                  String inner = trimmed.substring(1, trimmed.length() - 1).strip();
                  List<String> words = Arrays.stream(inner.split("\\s+")).map(String::toLowerCase).filter(w -> !w.isEmpty()).collect(Collectors.toList());
                  if (!words.isEmpty()) {
                     result.add(new PatternMatcher.AndToken(words));
                  }
               } else {
                  result.add(new PatternMatcher.PlainToken(trimmed.toLowerCase()));
               }
            }
         }

         return result;
      } else {
         return result;
      }
   }

   private static String unescapeUnicode(String s) {
      if (s.indexOf(92) < 0) {
         return s;
      }

      StringBuilder out = new StringBuilder(s.length());
      int i = 0;

      while (i < s.length()) {
         char c = s.charAt(i);
         if (c == '\\' && i + 6 <= s.length() && (s.charAt(i + 1) == 'u' || s.charAt(i + 1) == 'U') && isHex(s, i + 2, 4)) {
            out.append((char)Integer.parseInt(s.substring(i + 2, i + 6), 16));
            i += 6;
         } else {
            out.append(c);
            i++;
         }
      }

      return out.toString();
   }

   private static boolean isHex(String s, int from, int count) {
      for (int k = 0; k < count; k++) {
         char h = s.charAt(from + k);
         boolean hex = h >= '0' && h <= '9' || h >= 'a' && h <= 'f' || h >= 'A' && h <= 'F';
         if (!hex) {
            return false;
         }
      }

      return true;
   }

   private static List<String> splitByComma(String s) {
      List<String> parts = new ArrayList<>();
      boolean inQuote = false;
      int start = 0;

      for (int i = 0; i < s.length(); i++) {
         char c = s.charAt(i);
         if (c == '"') {
            inQuote = !inQuote;
         } else if (c == ',' && !inQuote) {
            parts.add(s.substring(start, i));
            start = i + 1;
         }
      }

      parts.add(s.substring(start));
      return parts;
   }

   private record AndToken(List<String> words) implements PatternMatcher.Token {
      @Override
      public boolean matches(String lowerText) {
         for (String w : this.words) {
            if (!lowerText.contains(w)) {
               return false;
            }
         }

         return true;
      }
   }

   private record PlainToken(String term) implements PatternMatcher.Token {
      @Override
      public boolean matches(String lowerText) {
         return lowerText.contains(this.term);
      }
   }

   private interface Token {
      boolean matches(String var1);
   }
}
