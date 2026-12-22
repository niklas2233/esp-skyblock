package com.playerapi.hud;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class HudDraw {
   private final GuiGraphicsExtractor ctx;
   private final Font font;

   public HudDraw(GuiGraphicsExtractor ctx) {
      this.ctx = ctx;
      this.font = Minecraft.getInstance().font;
   }

   public int width() {
      return this.ctx.guiWidth();
   }

   public int height() {
      return this.ctx.guiHeight();
   }

   public int lineHeight() {
      return 9;
   }

   public int textWidth(String s) {
      return this.font.width(s);
   }

   public void text(String s, int x, int y, int color) {
      this.text(s, x, y, color, true);
   }

   public void text(String s, int x, int y, int color, boolean shadow) {
      this.ctx.text(this.font, Component.literal(s), x, y, color, shadow);
   }

   public void textCentered(String s, int cx, int y, int color) {
      this.text(s, cx - this.font.width(s) / 2, y, color, true);
   }

   public void textRight(String s, int rightX, int y, int color) {
      this.text(s, rightX - this.font.width(s), y, color, true);
   }

   public void fill(int x0, int y0, int x1, int y1, int color) {
      this.ctx.fill(x0, y0, x1, y1, color);
   }

   public void rect(int x, int y, int w, int h, int color) {
      this.ctx.fill(x, y, x + w, y + h, color);
   }

   public void outline(int x, int y, int w, int h, int color) {
      this.ctx.fill(x, y, x + w, y + 1, color);
      this.ctx.fill(x, y + h - 1, x + w, y + h, color);
      this.ctx.fill(x, y, x + 1, y + h, color);
      this.ctx.fill(x + w - 1, y, x + w, y + h, color);
   }

   public void itemIcon(String itemId, int x, int y) {
      int colon = itemId.indexOf(58);
      Identifier rl = colon < 0
         ? Identifier.fromNamespaceAndPath("minecraft", itemId)
         : Identifier.fromNamespaceAndPath(itemId.substring(0, colon), itemId.substring(colon + 1));
      Optional<Reference<Item>> holder = BuiltInRegistries.ITEM.get(rl);
      if (!holder.isEmpty()) {
         this.ctx.item(new ItemStack((Holder)holder.get()), x, y);
      }
   }

   public GuiGraphicsExtractor raw() {
      return this.ctx;
   }
}
