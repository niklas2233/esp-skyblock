package com.esp.core;

import java.util.List;

public final class MobTypes {
   public static final List<MobTypes.Type> ALL = List.of(
      new MobTypes.Type("Airborne", 57456),
      new MobTypes.Type("Animal", 57457),
      new MobTypes.Type("Aquatic", 57458),
      new MobTypes.Type("Arcane", 57459),
      new MobTypes.Type("Arthropod", 57460),
      new MobTypes.Type("Construct", 57461),
      new MobTypes.Type("Critter", 57479),
      new MobTypes.Type("Cubic", 57462),
      new MobTypes.Type("Elusive", 57463),
      new MobTypes.Type("Ender", 57464),
      new MobTypes.Type("Frozen", 57465),
      new MobTypes.Type("Glacial", 57466),
      new MobTypes.Type("Humanoid", 57467),
      new MobTypes.Type("Infernal", 57468),
      new MobTypes.Type("Magmatic", 57469),
      new MobTypes.Type("Mythological", 57470),
      new MobTypes.Type("Pest", 57368),
      new MobTypes.Type("Shielded", 57472),
      new MobTypes.Type("Skeletal", 57473),
      new MobTypes.Type("Spooky", 57474),
      new MobTypes.Type("Subterranean", 57475),
      new MobTypes.Type("Timid", 57480),
      new MobTypes.Type("Undead", 57476),
      new MobTypes.Type("Wither", 57477),
      new MobTypes.Type("Woodland", 57478)
   );

   private MobTypes() {
   }

   public static MobTypes.Type byName(String name) {
      if (name == null) {
         return null;
      }

      for (MobTypes.Type t : ALL) {
         if (t.name().equalsIgnoreCase(name)) {
            return t;
         }
      }

      return null;
   }

   public static String patternFor(List<String> typeNames) {
      if (typeNames != null && !typeNames.isEmpty()) {
         StringBuilder sb = new StringBuilder();

         for (String name : typeNames) {
            MobTypes.Type t = byName(name);
            if (t != null) {
               if (sb.length() > 0) {
                  sb.append(',');
               }

               sb.append(t.glyph());
            }
         }

         return sb.toString();
      } else {
         return "";
      }
   }

   public record Type(String name, int codepoint) {
      public String glyph() {
         return new String(Character.toChars(this.codepoint));
      }

      public String escape() {
         return String.format("\\u%04X", this.codepoint);
      }

      public String hex() {
         return String.format("U+%04X", this.codepoint);
      }
   }
}
