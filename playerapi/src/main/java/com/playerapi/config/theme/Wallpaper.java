package com.playerapi.config.theme;

public enum Wallpaper {
   SLATE("Slate", "wp_slate", -10781530),
   MIDNIGHT("Midnight", "wp_midnight", -10848056),
   OCEAN("Ocean", "wp_ocean", -12605752),
   FOREST("Forest", "wp_forest", -11625900),
   SUNSET("Sunset", "wp_sunset", -2066102),
   GRAPE("Grape", "wp_grape", -7315248),
   ROSE("Rose", "wp_rose", -2594144),
   MINT("Mint", "wp_mint", -13649766),
   DOTS("Dots", "wp_dots", -9533792),
   GRID("Grid", "wp_grid", -11553576),
   DIAGONAL("Diagonal", "wp_diagonal", -7696474),
   AURORA("Aurora", "wp_aurora", -11089766),
   PAPER("Paper", "wp_paper", -5207734);

   public static final Wallpaper DEFAULT = SLATE;
   private final String label;
   private final String texture;
   private final int accent;

   Wallpaper(String label, String texture, int accent) {
      this.label = label;
      this.texture = texture;
      this.accent = accent;
   }

   public String texture() {
      return this.texture;
   }

   public int accent() {
      return this.accent;
   }

   @Override
   public String toString() {
      return this.label;
   }
}
