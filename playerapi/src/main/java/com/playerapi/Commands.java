package com.playerapi;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

public final class Commands {
   private Commands() {
   }

   public static void register(String name, Runnable action) {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, access) -> dispatcher.register(
               (LiteralArgumentBuilder)ClientCommands.literal(name).executes(ctx -> {
                  run(name, () -> action.run());
                  return 1;
               })
            )
         );
   }

   public static void register(String name, Consumer<String[]> withArgs) {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, access) -> dispatcher.register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal(name).executes(ctx -> {
                  run(name, () -> withArgs.accept(new String[0]));
                  return 1;
               })).then(ClientCommands.argument("args", StringArgumentType.greedyString()).executes(ctx -> {
                  String raw = StringArgumentType.getString(ctx, "args").trim();
                  String[] parts = raw.isEmpty() ? new String[0] : raw.split("\\s+");
                  run(name, () -> withArgs.accept(parts));
                  return 1;
               }))
            )
         );
   }

   public static void register(BooleanSupplier enabled, String name, Runnable action) {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(dispatcher, access) -> {
         if (enabled.getAsBoolean()) {
            dispatcher.register((LiteralArgumentBuilder)ClientCommands.literal(name).executes(ctx -> {
               run(name, () -> action.run());
               return 1;
            }));
         }
      });
   }

   public static void register(BooleanSupplier enabled, String name, Consumer<String[]> withArgs) {
      ClientCommandRegistrationCallback.EVENT.register((ClientCommandRegistrationCallback)(dispatcher, access) -> {
         if (enabled.getAsBoolean()) {
            dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal(name).executes(ctx -> {
               run(name, () -> withArgs.accept(new String[0]));
               return 1;
            })).then(ClientCommands.argument("args", StringArgumentType.greedyString()).executes(ctx -> {
               String raw = StringArgumentType.getString(ctx, "args").trim();
               String[] parts = raw.isEmpty() ? new String[0] : raw.split("\\s+");
               run(name, () -> withArgs.accept(parts));
               return 1;
            })));
         }
      });
   }

   private static void run(String name, Runnable r) {
      try {
         r.run();
      } catch (Exception e) {
         System.err.println("[PlayerAPI] client command /" + name + " threw: " + e);
      }
   }
}
