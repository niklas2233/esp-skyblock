package com.playerapi;

import java.net.URI;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import net.minecraft.network.chat.ClickEvent.OpenUrl;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.ClickEvent.SuggestCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;

public final class ChatBuilder {
   private final MutableComponent root = Component.empty();
   private MutableComponent last;

   private ChatBuilder() {
   }

   public static ChatBuilder create() {
      return new ChatBuilder();
   }

   public ChatBuilder text(String s) {
      this.last = Component.literal(s);
      this.root.append(this.last);
      return this;
   }

   public ChatBuilder color(ChatFormatting c) {
      return this.format(c);
   }

   public ChatBuilder format(ChatFormatting... f) {
      this.ensure();
      this.last.withStyle(f);
      return this;
   }

   public ChatBuilder bold() {
      return this.format(ChatFormatting.BOLD);
   }

   public ChatBuilder italic() {
      return this.format(ChatFormatting.ITALIC);
   }

   public ChatBuilder underline() {
      return this.format(ChatFormatting.UNDERLINE);
   }

   public ChatBuilder runCommand(String command) {
      this.ensure();
      this.last.withStyle(s -> s.withClickEvent(new RunCommand(command)));
      return this;
   }

   public ChatBuilder suggestCommand(String command) {
      this.ensure();
      this.last.withStyle(s -> s.withClickEvent(new SuggestCommand(command)));
      return this;
   }

   public ChatBuilder openUrl(String url) {
      this.ensure();
      this.last.withStyle(s -> s.withClickEvent(new OpenUrl(URI.create(url))));
      return this;
   }

   public ChatBuilder copyToClipboard(String text) {
      this.ensure();
      this.last.withStyle(s -> s.withClickEvent(new CopyToClipboard(text)));
      return this;
   }

   public ChatBuilder hover(String text) {
      return this.hover(Component.literal(text));
   }

   public ChatBuilder hover(Component tooltip) {
      this.ensure();
      this.last.withStyle(s -> s.withHoverEvent(new ShowText(tooltip)));
      return this;
   }

   public ChatBuilder append(Component c) {
      this.root.append(c);
      this.last = null;
      return this;
   }

   public Component build() {
      return this.root;
   }

   public void send() {
      ChatActions.printClient(this.root);
   }

   private void ensure() {
      if (this.last == null) {
         this.text("");
      }
   }
}
