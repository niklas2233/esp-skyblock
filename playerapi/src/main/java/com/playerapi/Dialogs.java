package com.playerapi;

import com.playerapi.gui.PromptScreen;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class Dialogs {
   private Dialogs() {
   }

   public static void confirm(String title, String message, Runnable onConfirm, Runnable onCancel) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null) {
         Screen parent = mc.gui.screen();
         mc.gui.setScreen(new ConfirmScreen(accepted -> {
            mc.gui.setScreen(parent);
            if (accepted) {
               if (onConfirm != null) {
                  onConfirm.run();
               }
            } else if (onCancel != null) {
               onCancel.run();
            }
         }, Component.literal(title), Component.literal(message)));
      }
   }

   public static void confirm(String title, String message, Runnable onConfirm) {
      confirm(title, message, onConfirm, null);
   }

   public static void prompt(String title, String message, String initial, Consumer<String> onSubmit, Runnable onCancel) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null) {
         mc.gui.setScreen(new PromptScreen(mc.gui.screen(), title, message, initial, onSubmit, onCancel));
      }
   }

   public static void prompt(String title, String message, Consumer<String> onSubmit) {
      prompt(title, message, "", onSubmit, null);
   }
}
