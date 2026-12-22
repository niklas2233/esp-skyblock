package com.playerapi.gui;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class PromptScreen extends Screen {
   private static final int DIM = -1341124592;
   private static final int MSG_FG = -2039584;
   private final Screen parent;
   private final String message;
   private final String initial;
   private final Consumer<String> onSubmit;
   private final Runnable onCancel;
   private EditBox input;

   public PromptScreen(Screen parent, String title, String message, String initial, Consumer<String> onSubmit, Runnable onCancel) {
      super(Component.literal(title));
      this.parent = parent;
      this.message = message == null ? "" : message;
      this.initial = initial == null ? "" : initial;
      this.onSubmit = onSubmit;
      this.onCancel = onCancel;
   }

   public boolean isPauseScreen() {
      return false;
   }

   protected void init() {
      int cx = this.width / 2;
      int fieldW = Math.min(280, this.width - 40);
      int cy = this.height / 2;
      this.input = new EditBox(this.font, cx - fieldW / 2, cy - 8, fieldW, 20, Component.literal("input"));
      this.input.setMaxLength(256);
      this.input.setValue(this.initial);
      this.input.moveCursorToEnd(false);
      this.addRenderableWidget(this.input);
      this.setInitialFocus(this.input);
      int bw = 90;
      int bh = 20;
      int gap = 8;
      this.addRenderableWidget(Button.builder(Component.literal("OK"), b -> this.submit()).bounds(cx - bw - gap / 2, cy + 22, bw, bh).build());
      this.addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> this.cancel()).bounds(cx + gap / 2, cy + 22, bw, bh).build());
   }

   private void submit() {
      String value = this.input.getValue();
      this.close();
      if (this.onSubmit != null) {
         this.onSubmit.accept(value);
      }
   }

   private void cancel() {
      this.close();
      if (this.onCancel != null) {
         this.onCancel.run();
      }
   }

   private void close() {
      if (this.minecraft != null) {
         this.minecraft.gui.setScreen(this.parent);
      }
   }

   public boolean keyPressed(KeyEvent event) {
            if (event.isConfirmation()) {
         this.submit();
         return true;
      } else if (event.isEscape()) {
         this.cancel();
         return true;
      } else {
         return super.keyPressed(event);
      }
   }

   public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
      ctx.fill(0, 0, this.width, this.height, -1341124592);
      int cx = this.width / 2;
      int cy = this.height / 2;
      String titleStr = this.getTitle().getString();
      ctx.text(this.font, titleStr, cx - this.font.width(titleStr) / 2, cy - 46, -1, false);
      if (!this.message.isEmpty()) {
         ctx.text(this.font, this.message, cx - this.font.width(this.message) / 2, cy - 28, -2039584, false);
      }

      super.extractRenderState(ctx, mouseX, mouseY, delta);
   }
}
