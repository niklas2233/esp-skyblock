package com.playerapi.mixin;

import com.playerapi.PlayerAPIConfig;
import com.playerapi.debug.Dump;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatComponent.class)
public class ChatCopyMixin {
   @ModifyVariable(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      require = 0
   )
   private Component playerapi$makeCopyable(Component message) {
      if (message != null && PlayerAPIConfig.getInstance().isDevMode()) {
         String copyValue = Dump.escaped(message.getString());
         return message.copy().withStyle(s -> s.getClickEvent() != null ? s : s.withClickEvent(new CopyToClipboard(copyValue)));
      } else {
         return message;
      }
   }
}
