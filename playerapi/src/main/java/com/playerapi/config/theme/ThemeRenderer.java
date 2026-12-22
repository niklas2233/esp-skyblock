package com.playerapi.config.theme;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.FontDescription.Resource;
import net.minecraft.resources.Identifier;

public final class ThemeRenderer {
   private ThemeRenderer() {
   }

   public static void text(GuiGraphicsExtractor ctx, Font font, String s, int x, int y, int color) {
      ConfigTheme t = ConfigTheme.active();
      if (t.fontId != null) {
         ctx.text(font, styled(s, t), x, y, color, t.textShadow);
      } else {
         ctx.text(font, s, x, y, color, t.textShadow);
      }
   }

   public static int width(Font font, String s) {
      ConfigTheme t = ConfigTheme.active();
      return t.fontId != null ? font.width(styled(s, t)) : font.width(s);
   }

   private static Component styled(String s, ConfigTheme t) {
      return Component.literal(s).setStyle(Style.EMPTY.withFont(new Resource(t.fontId)));
   }

   public static Component rich(String s) {
      ConfigTheme t = ConfigTheme.active();
      Style base = t.fontId != null ? Style.EMPTY.withFont(new Resource(t.fontId)) : Style.EMPTY;
      return parse(s == null ? "" : s, base);
   }

   public static void richText(GuiGraphicsExtractor ctx, Font font, String s, int x, int y, int color) {
      ctx.text(font, rich(s), x, y, color, ConfigTheme.active().textShadow);
   }

   public static int wrappedHeight(Font font, String s, int width) {
      return s != null && !s.isEmpty() && width > 0 ? font.wordWrapHeight(rich(s), width) : 0;
   }

   public static int wrappedText(GuiGraphicsExtractor ctx, Font font, String s, int x, int y, int width, int color) {
      if (s != null && !s.isEmpty() && width > 0) {
         Component c = rich(s);
         int lineY = y;
         for (net.minecraft.util.FormattedCharSequence line : font.split(c, width)) {
            ctx.text(font, line, x, lineY, color, ConfigTheme.active().textShadow);
            lineY += font.lineHeight;
         }

         return font.wordWrapHeight(c, width);
      } else {
         return 0;
      }
   }

   private static Component parse(String s, Style base) {
      MutableComponent out = Component.empty().setStyle(base);
      Style cur = base;
      StringBuilder buf = new StringBuilder();
      int i = 0;
      int n = s.length();

      while (i < n) {
         char c = s.charAt(i);
         if ((c == '&' || c == 167) && i + 1 < n) {
            Style ns = applyCode(cur, base, Character.toLowerCase(s.charAt(i + 1)));
            if (ns != null) {
               flush(out, buf, cur);
               cur = ns;
               i += 2;
               continue;
            }
         } else if (c == '[') {
            int close = s.indexOf(93, i);
            if (close > i) {
               String tag = s.substring(i + 1, close);
               if (tag.equals("/")) {
                  flush(out, buf, cur);
                  cur = base;
                  i = close + 1;
                  continue;
               }

               if (tag.length() == 7 && tag.charAt(0) == '#') {
                  try {
                     int rgb = Integer.parseInt(tag.substring(1), 16);
                     flush(out, buf, cur);
                     cur = cur.withColor(TextColor.fromRgb(rgb));
                     i = close + 1;
                     continue;
                  } catch (NumberFormatException var11) {
                  }
               }
            }
         }

         buf.append(c);
         i++;
      }

      flush(out, buf, cur);
      return out;
   }

   private static void flush(MutableComponent out, StringBuilder buf, Style style) {
      if (buf.length() != 0) {
         out.append(Component.literal(buf.toString()).setStyle(style));
         buf.setLength(0);
      }
   }

   private static Style applyCode(Style cur, Style base, char code) {
      if (code == 'r') {
         return base;
      }

      ChatFormatting f = ChatFormatting.getByCode(code);
      if (f == null) {
         return null;
      }

      return switch (f) {
         case RESET -> base;
         case BOLD -> cur.withBold(true);
         case ITALIC -> cur.withItalic(true);
         case UNDERLINE -> cur.withUnderlined(true);
         case STRIKETHROUGH -> cur.withStrikethrough(true);
         case OBFUSCATED -> cur.withObfuscated(true);
         default -> cur.withColor(f);
      };
   }

   public static void surface(GuiGraphicsExtractor ctx, Surface surface, int colour, int x, int y, int w, int h) {
      if (w > 0 && h > 0) {
         if (surface != null && surface.texture() != null) {
            nineSlice(ctx, surface, x, y, w, h);
         } else {
            ctx.fill(x, y, x + w, y + h, colour);
         }
      }
   }

   private static void nineSlice(GuiGraphicsExtractor ctx, Surface s, int x, int y, int w, int h) {
      RenderPipeline p = RenderPipelines.GUI_TEXTURED;
      Identifier tex = s.texture();
      int t = s.size();
      int c = s.corner();
      if (c > 0 && 2 * c < Math.min(w, h) && 2 * c < t) {
         int m = t - 2 * c;
         int iw = w - 2 * c;
         int ih = h - 2 * c;
         ctx.blit(p, tex, x, y, 0.0F, 0.0F, c, c, c, c, t, t);
         ctx.blit(p, tex, x + w - c, y, t - c, 0.0F, c, c, c, c, t, t);
         ctx.blit(p, tex, x, y + h - c, 0.0F, t - c, c, c, c, c, t, t);
         ctx.blit(p, tex, x + w - c, y + h - c, t - c, t - c, c, c, c, c, t, t);
         ctx.blit(p, tex, x + c, y, c, 0.0F, iw, c, m, c, t, t);
         ctx.blit(p, tex, x + c, y + h - c, c, t - c, iw, c, m, c, t, t);
         ctx.blit(p, tex, x, y + c, 0.0F, c, c, ih, c, m, t, t);
         ctx.blit(p, tex, x + w - c, y + c, t - c, c, c, ih, c, m, t, t);
         ctx.blit(p, tex, x + c, y + c, c, c, iw, ih, m, m, t, t);
      } else {
         ctx.blit(p, tex, x, y, 0.0F, 0.0F, w, h, t, t, t, t);
      }
   }
}
