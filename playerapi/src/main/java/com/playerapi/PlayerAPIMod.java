package com.playerapi;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.playerapi.config.ConfigDemo;
import com.playerapi.debug.DebugTools;
import com.playerapi.hud.HudDraw;
import com.playerapi.hud.HudEditorDemo;
import com.playerapi.impl.HumanLookState;
import com.playerapi.impl.KeyStateTracker;
import com.playerapi.impl.SchedulerState;
import com.playerapi.nav.Navigator;
import com.playerapi.nav.PathFinder;
import com.playerapi.types.BlockSnapshot;
import com.playerapi.types.EffectSnapshot;
import com.playerapi.types.EntitySnapshot;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.Unload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.AllowChat;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.AllowGame;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Chat;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.Game;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.AllowCommand;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.AfterKeyPress;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents.After;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public class PlayerAPIMod implements ClientModInitializer {
   private static final String GITHUB_RELEASES_URL = "https://api.github.com/repos/noname-mods/PlayerAPI/releases/latest";
   private static final BooleanSupplier DEV = () -> PlayerAPIConfig.getInstance().isDevMode();
   private float lastHealth = -1.0F;
   private double lastX = Double.MAX_VALUE;
   private double lastY = Double.MAX_VALUE;
   private double lastZ = Double.MAX_VALUE;
   private static final double POSITION_THRESHOLD = 0.1;
   private boolean primed = false;
   private int lastSlot = -1;
   private int lastFood = -1;
   private int lastXpLevel = -1;
   private String lastDimension = null;
   private String lastContainerTitle = null;
   private Set<String> lastEffects = new HashSet<>();
   private static boolean echoInput = false;
   private static long particlesSeen = 0L;
   private static long soundsSeen = 0L;
   private static long packetsSeen = 0L;
   private static volatile String hideChatWord = null;
   private static boolean hudDemo = false;

   public void onInitializeClient() {
      PlayerAPIConfig.getInstance().load();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)client -> {
         SchedulerState.getInstance().tick();
         HumanLookState.getInstance().tick();
         this.tickEvents(client);
         ((PlayerAPIEvents.Tick)PlayerAPIEvents.TICK.invoker()).onTick();
         EntityHighlightActions.tick();
         BlockHighlightActions.tick();
         LineActions.tick();
         BeaconActions.tick();
         BoxActions.tick();
         LabelActions.tick();
         WaypointActions.tick();
      });
      ClientPlayConnectionEvents.JOIN.register((Join)(handler, sender, client) -> {
         this.lastHealth = -1.0F;
         this.lastX = Double.MAX_VALUE;
         this.primed = false;
         ((PlayerAPIEvents.WorldJoin)PlayerAPIEvents.WORLD_JOIN.invoker()).onWorldJoin();
         if (PlayerAPIConfig.getInstance().isUpdateCheckEnabled()) {
            UpdateChecker.check("playerapi", "https://api.github.com/repos/noname-mods/PlayerAPI/releases/latest");
         }
      });
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> {
               LiteralArgumentBuilder<FabricClientCommandSource> root = (LiteralArgumentBuilder<FabricClientCommandSource>)ClientCommands.literal("playerapi")
                  .then(ClientCommands.literal("dismissupdate").then(ClientCommands.argument("modid", StringArgumentType.word()).executes(ctx -> {
                     UpdateChecker.dismiss(StringArgumentType.getString(ctx, "modid"));
                     return 1;
                  })));
               if (PlayerAPIConfig.getInstance().isDevMode()) {
                  ((LiteralArgumentBuilder)root.then(ClientCommands.literal("hudeditor").executes(ctx -> {
                     Minecraft.getInstance().execute(HudEditorDemo::open);
                     return 1;
                  }))).then(ClientCommands.literal("configdemo").executes(ctx -> {
                     Minecraft.getInstance().execute(ConfigDemo::open);
                     return 1;
                  }));
               }

               dispatcher.register(root);
            }
         );
      ClientSendMessageEvents.ALLOW_COMMAND.register((AllowCommand)command -> {
         String c = command.trim();
         String prefix = "playerapi dismissupdate ";
         if (c.toLowerCase().startsWith(prefix)) {
            String modid = c.substring(prefix.length()).trim();
            if (!modid.isEmpty()) {
               UpdateChecker.dismiss(modid);
               return false;
            }
         }

         return true;
      });
      ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, client) -> {
         KeyStateTracker.getInstance().releaseAll();
         HumanLookState.getInstance().cancel();
         ((PlayerAPIEvents.WorldLeave)PlayerAPIEvents.WORLD_LEAVE.invoker()).onWorldLeave();
      });
      ClientReceiveMessageEvents.CHAT.register((Chat)(message, signedMessage, sender, params, receptionTimestamp) -> {
         String senderName = sender != null ? sender.name() : "";
         String text = message.getString();
         ((PlayerAPIEvents.ChatReceived)PlayerAPIEvents.CHAT_RECEIVED.invoker()).onChatReceived(senderName, text);
      });
      ClientReceiveMessageEvents.GAME.register((Game)(message, overlay) -> {
         if (!overlay) {
            ((PlayerAPIEvents.ChatReceived)PlayerAPIEvents.CHAT_RECEIVED.invoker()).onChatReceived("", message.getString());
         }
      });
      ClientReceiveMessageEvents.ALLOW_GAME
         .register(
            (AllowGame)(message, overlay) -> overlay || !((PlayerAPIEvents.ChatFilter)PlayerAPIEvents.CHAT_FILTER.invoker()).shouldHide(message.getString())
         );
      ClientReceiveMessageEvents.ALLOW_CHAT
         .register(
            (AllowChat)(message, signed, sender, params, timestamp) -> !((PlayerAPIEvents.ChatFilter)PlayerAPIEvents.CHAT_FILTER.invoker())
               .shouldHide(message.getString())
         );
      ClientPlayerBlockBreakEvents.AFTER
         .register((After)(world, player, pos, blockState) -> ((PlayerAPIEvents.BlockBroken)PlayerAPIEvents.BLOCK_BROKEN.invoker()).onBlockBroken());
      Commands.register(DEV, "papiwalk", args -> {
         if (args.length < 3) {
            ChatActions.printClient("§eUsage: /papiwalk <x> <y> <z>");
         } else {
            try {
               double x = Double.parseDouble(args[0]);
               double y = Double.parseDouble(args[1]);
               double z = Double.parseDouble(args[2]);
               Navigator.walkTo(x, y, z, () -> {
                  ChatActions.printClient("§a[nav] arrived");
                  BeaconActions.clearOwner("papi-path");
               }, () -> {
                  ChatActions.printClient("§c[nav] failed / stuck");
                  BeaconActions.clearOwner("papi-path");
               });
               List<Vec3> pth = Navigator.getPath();
               if (pth.isEmpty()) {
                  ChatActions.printClient("§c[nav] no path");
                  return;
               }

               Map<Vec3, Integer> viz = new LinkedHashMap<>();

               for (Vec3 v : pth) {
                  viz.put(v, 5635925);
               }

               BeaconActions.setBeacons("papi-path", viz);
               ChatActions.printClient("§b[nav] walking (" + pth.size() + " nodes) …");
            } catch (NumberFormatException e) {
               ChatActions.printClient("§cBad coordinates.");
            }
         }
      });
      Commands.register(DEV, "papiwalkstop", () -> {
         Navigator.stop();
         ChatActions.printClient("§7[nav] stopped");
      });
      Commands.register(DEV, "papipath", args -> {
         if (args.length < 3) {
            ChatActions.printClient("§eUsage: /papipath <x> <y> <z>");
         } else {
            try {
               BlockPos start = Minecraft.getInstance().player.blockPosition();
               BlockPos goal = BlockPos.containing(Double.parseDouble(args[0]), Double.parseDouble(args[1]), Double.parseDouble(args[2]));
               List<BlockPos> path = PathFinder.find(start, goal, Navigator.getOptions());
               if (path == null || path.isEmpty()) {
                  ChatActions.printClient("§c[path] no path found");
                  return;
               }

               Map<Vec3, Integer> pts = new LinkedHashMap<>();

               for (BlockPos b : path) {
                  pts.put(new Vec3(b.getX() + 0.5, b.getY(), b.getZ() + 0.5), 5636095);
               }

               BeaconActions.setBeacons("papi-path", pts);
               ChatActions.printClient("§b[path] " + path.size() + " nodes (beamed cyan). §7/papipathclear to hide.");
            } catch (NumberFormatException e) {
               ChatActions.printClient("§cBad coordinates.");
            }
         }
      });
      Commands.register(DEV, "papipathclear", () -> {
         BeaconActions.clearOwner("papi-path");
         ChatActions.printClient("§7[path] cleared");
      });
      Commands.register(DEV, "papifollow", () -> {
         Optional<EntitySnapshot> hit = WorldInfo.getEntityAtCrosshair();
         if (hit.isEmpty()) {
            ChatActions.printClient("§eLook at an entity first.");
         } else {
            int id = hit.get().entityId();
            Navigator.follow(id, 3.0, () -> ChatActions.printClient("§7[nav] follow target lost"));
            ChatActions.printClient("§b[nav] following " + hit.get().displayName() + " …");
         }
      });
      Commands.register(
         DEV,
         "papientities",
         args -> {
            double radius = 24.0;
            if (args.length >= 1) {
               try {
                  radius = Double.parseDouble(args[0]);
               } catch (NumberFormatException var8) {
               }
            }

            List<EntitySnapshot> all = EntityTracker.all(radius);
            ChatActions.printClient(
               "§b[entities] "
                  + all.size()
                  + " within "
                  + (int)radius
                  + " blocks — "
                  + EntityTracker.count(radius, EntitySnapshot::hostile)
                  + " hostile, "
                  + EntityTracker.count(radius, EntitySnapshot::isPlayer)
                  + " players"
            );
            int shown = 0;

            for (EntitySnapshot e : all) {
               if (shown++ >= 8) {
                  break;
               }

               String tag = e.hostile() ? "§c" : (e.isPlayer() ? "§a" : "§7");
               ChatActions.printClient(
                  String.format("%s• %s §8[%s] §7%.1fm hp %.0f/%.0f", tag, e.displayName(), e.category(), e.distance(), e.health(), e.maxHealth())
               );
            }

            EntityTracker.nearestHostile(radius)
               .ifPresent(h -> ChatActions.printClient("§enearest hostile: " + h.displayName() + " @ " + String.format("%.1fm", h.distance())));
         }
      );
      PlayerAPIEvents.PARTICLE_SPAWNED.register((PlayerAPIEvents.ParticleSpawned)(id, x, y, z) -> particlesSeen++);
      PlayerAPIEvents.SOUND_PLAYED.register((PlayerAPIEvents.SoundPlayed)(id, x, y, z, vol, pit) -> soundsSeen++);
      PlayerAPIEvents.KEY_INPUT.register((PlayerAPIEvents.KeyInput)(key, scancode, action, mods) -> {
         if (echoInput && action == 1) {
            ChatActions.printClient("§d[key] " + key + (mods != 0 ? " §8mods " + mods : ""));
         }
      });
      PlayerAPIEvents.MOUSE_BUTTON.register((PlayerAPIEvents.MouseButton)(button, action, mods) -> {
         if (echoInput && action == 1) {
            ChatActions.printClient("§d[mouse] btn " + button);
         }
      });
      PlayerAPIEvents.PACKET_RECEIVED.register((PlayerAPIEvents.PacketReceived)type -> packetsSeen++);
      PlayerAPIEvents.CHAT_FILTER.register((PlayerAPIEvents.ChatFilter)msg -> {
         String w = hideChatWord;
         return w != null && msg.toLowerCase().contains(w);
      });
      Commands.register(
         DEV,
         "papievents",
         () -> {
            echoInput = !echoInput;
            ChatActions.printClient(
               "§b[events] particles "
                  + particlesSeen
                  + ", sounds "
                  + soundsSeen
                  + ", packets "
                  + packetsSeen
                  + " §7| key/mouse echo "
                  + (echoInput ? "§aON" : "§cOFF")
            );
         }
      );
      Commands.register(DEV, "papihidechat", args -> {
         if (args.length == 0) {
            hideChatWord = null;
            ChatActions.printClient("§7[filter] chat filter cleared");
         } else {
            hideChatWord = args[0].toLowerCase();
            ChatActions.printClient("§a[filter] now hiding chat lines containing \"" + hideChatWord + "\"");
         }
      });
      PlayerAPIEvents.HUD_RENDER.register((PlayerAPIEvents.HudRender)draw -> {
         if (hudDemo) {
            int w = 150;
            int h = 40;
            int x = draw.width() - w - 6;
            int y = 6;
            draw.rect(x, y, w, h, -1341122528);
            draw.outline(x, y, w, h, -13246272);
            draw.text("§bPlayerAPI HUD_RENDER", x + 6, y + 5, -1);
            draw.textRight("pose " + PlayerInfo.getPose(), x + w - 6, y + 17, -5181216);
            draw.text(String.format("reach %.1f  fall %.1f", PlayerInfo.getBlockReach(), PlayerInfo.getFallDistance()), x + 6, y + 28, -5181216);
         }
      });
      Commands.register(DEV, "papihud", () -> {
         hudDemo = !hudDemo;
         ChatActions.printClient("§b[hud] demo overlay " + (hudDemo ? "§aON" : "§cOFF"));
      });
      Commands.register(
         DEV,
         "papistats",
         () -> {
            ChatActions.printClient(
               String.format(
                  "§b[stats] pose %s | reach blk %.2f ent %.2f | fall %.2f | speed %.3f | riding %s(%d)",
                  PlayerInfo.getPose(),
                  PlayerInfo.getBlockReach(),
                  PlayerInfo.getEntityReach(),
                  PlayerInfo.getFallDistance(),
                  PlayerInfo.getMovementSpeed(),
                  PlayerInfo.isRiding(),
                  PlayerInfo.getVehicleId()
               )
            );
            Optional<BlockSnapshot> look = WorldInfo.getBlockAtCrosshair();
            look.ifPresent(b -> {
               List<String> sign = WorldInfo.getSignText(b.x(), b.y(), b.z());
               if (!sign.isEmpty()) {
                  ChatActions.printClient("§7sign: " + String.join(" | ", sign));
               }
            });
         }
      );
      Commands.register(
         DEV,
         "papiseq",
         () -> {
            ChatActions.printClient("§b[seq] starting…");
            Sequence.create()
               .run(() -> ChatActions.printClient("§7step 1: wait 20t"))
               .wait(20)
               .run(() -> ChatActions.printClient("§7step 2: tap sneak"))
               .tapKey("sneak", 200L)
               .wait(10)
               .run(() -> ChatActions.printClient("§7step 3: waitUntil sprinting (5s timeout)"))
               .waitUntil(() -> PlayerInfo.isSprinting(), 100)
               .start(() -> ChatActions.printClient("§a[seq] complete"));
         }
      );
      Commands.register(DEV, "papihypixel", () -> {
         String addr = WorldInfo.getServerAddress();
         boolean hyp = HypixelInfo.isOnHypixel();
         ChatActions.printClient("§b[hypixel] server=§f" + addr + "§b onHypixel=" + (hyp ? "§aYES" : "§cNO"));
      });
      Commands.register(DEV, "papidump", args -> DebugTools.run(args));
      KeyMapping dumpItemKey = Keybinds.registerUnbound("playerapi", "Dump Item", () -> {
         if (DEV.getAsBoolean()) {
            DebugTools.dumpItem();
         }
      });
      Keybinds.registerUnbound("playerapi", "Dump Labels", () -> {
         if (DEV.getAsBoolean()) {
            DebugTools.dumpLabels();
         }
      });
      ScreenEvents.AFTER_INIT
         .register((AfterInit)(client, screen, w, h) -> ScreenKeyboardEvents.afterKeyPress(screen).register((AfterKeyPress)(scr, keyEvent) -> {
            if (DEV.getAsBoolean() && dumpItemKey.matches(keyEvent)) {
               DebugTools.dumpItem();
            }
         }));
      Commands.register(
         DEV,
         "papiarea",
         () -> {
            String line = TabListInfo.findLineContaining("Area:");
            boolean hyp = HypixelInfo.isOnHypixel();
            if (line == null) {
               ChatActions.printClient("§b[area] §7no tab 'Area:' line found §8(onHypixel=" + (hyp ? "§aYES§8" : "§cNO§8") + ")");
            } else {
               ChatActions.printClient(
                  "§b[area] §f\"" + line + "\" §8(match text: §7" + line.toLowerCase() + "§8, onHypixel=" + (hyp ? "§aYES§8" : "§cNO§8") + ")"
               );
            }
         }
      );
      Commands.register(DEV, "papitoast", args -> {
         String msg = args.length > 0 ? String.join(" ", args) : "This is a PlayerAPI toast.";
         Notify.toast("§bPlayerAPI", msg);
      });
      Commands.register(
         DEV,
         "papidialog",
         () -> Minecraft.getInstance()
            .execute(
               () -> Dialogs.confirm(
                  "Confirm?",
                  "Open a text prompt next?",
                  () -> Dialogs.prompt(
                     "Prompt",
                     "Type something:",
                     "hello",
                     v -> ChatActions.printClient("§a[dialog] you typed: " + v),
                     () -> ChatActions.printClient("§7[dialog] prompt cancelled")
                  ),
                  () -> ChatActions.printClient("§7[dialog] confirm declined")
               )
            )
      );
      ClientEntityEvents.ENTITY_LOAD
         .register(
            (Load)(entity, world) -> ((PlayerAPIEvents.EntitySpawn)PlayerAPIEvents.ENTITY_SPAWN.invoker())
               .onEntitySpawn(entity.getId(), BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString())
         );
      ClientEntityEvents.ENTITY_UNLOAD
         .register(
            (Unload)(entity, world) -> ((PlayerAPIEvents.EntityDespawn)PlayerAPIEvents.ENTITY_DESPAWN.invoker())
               .onEntityDespawn(entity.getId(), BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString())
         );
      HudElementRegistry.addLast(
         Identifier.fromNamespaceAndPath("playerapi", "overlay"),
         (ctx, tick) -> ((PlayerAPIEvents.HudRender)PlayerAPIEvents.HUD_RENDER.invoker()).onHudRender(new HudDraw(ctx))
      );
      System.out.println("[PlayerAPI] Initialized — client-side player library ready.");
   }

   private void tickEvents(Minecraft client) {
      LocalPlayer player = client.player;
      if (player != null) {
         float health = player.getHealth();
         if (this.lastHealth >= 0.0F && health != this.lastHealth) {
            if (health <= 0.0F && this.lastHealth > 0.0F) {
               ((PlayerAPIEvents.PlayerDeath)PlayerAPIEvents.PLAYER_DEATH.invoker()).onPlayerDeath();
            }

            if (health < this.lastHealth) {
               ((PlayerAPIEvents.DamageTaken)PlayerAPIEvents.DAMAGE_TAKEN.invoker()).onDamageTaken(this.lastHealth - health, health);
            }

            ((PlayerAPIEvents.HealthChanged)PlayerAPIEvents.HEALTH_CHANGED.invoker()).onHealthChanged(this.lastHealth, health);
         }

         this.lastHealth = health;
         double x = player.getX();
         double y = player.getY();
         double z = player.getZ();
         if (this.lastX != Double.MAX_VALUE) {
            double dx = x - this.lastX;
            double dy = y - this.lastY;
            double dz = z - this.lastZ;
            if (dx * dx + dy * dy + dz * dz > 0.010000000000000002) {
               ((PlayerAPIEvents.PositionChanged)PlayerAPIEvents.POSITION_CHANGED.invoker()).onPositionChanged(x, y, z);
               this.lastX = x;
               this.lastY = y;
               this.lastZ = z;
            }
         } else {
            this.lastX = x;
            this.lastY = y;
            this.lastZ = z;
         }

         int slot = InventoryInfo.getSelectedSlot();
         int food = PlayerInfo.getFoodLevel();
         int xp = PlayerInfo.getXpLevel();
         String dim = WorldInfo.getDimensionId();
         String container = client.gui.screen() instanceof AbstractContainerScreen<?> acs ? acs.getTitle().getString() : null;
         Set<String> effects = new HashSet<>();

         for (EffectSnapshot e : PlayerInfo.getActiveEffects()) {
            effects.add(e.effectId());
         }

         if (this.primed) {
            if (slot != this.lastSlot) {
               ((PlayerAPIEvents.HeldItemChanged)PlayerAPIEvents.HELD_ITEM_CHANGED.invoker()).onHeldItemChanged(this.lastSlot, slot);
            }

            if (food != this.lastFood) {
               ((PlayerAPIEvents.FoodChanged)PlayerAPIEvents.FOOD_CHANGED.invoker()).onFoodChanged(this.lastFood, food);
            }

            if (xp != this.lastXpLevel) {
               ((PlayerAPIEvents.XpChanged)PlayerAPIEvents.XP_CHANGED.invoker()).onXpChanged(this.lastXpLevel, xp);
            }

            if (!dim.equals(this.lastDimension)) {
               ((PlayerAPIEvents.DimensionChanged)PlayerAPIEvents.DIMENSION_CHANGED.invoker()).onDimensionChanged(this.lastDimension, dim);
            }

            if (!Objects.equals(container, this.lastContainerTitle)) {
               if (this.lastContainerTitle != null) {
                  ((PlayerAPIEvents.ContainerClose)PlayerAPIEvents.CONTAINER_CLOSE.invoker()).onContainerClose(this.lastContainerTitle);
               }

               if (container != null) {
                  ((PlayerAPIEvents.ContainerOpen)PlayerAPIEvents.CONTAINER_OPEN.invoker()).onContainerOpen(container);
               }
            }

            for (String id : effects) {
               if (!this.lastEffects.contains(id)) {
                  ((PlayerAPIEvents.EffectAdded)PlayerAPIEvents.EFFECT_ADDED.invoker()).onEffectAdded(id);
               }
            }

            for (String id : this.lastEffects) {
               if (!effects.contains(id)) {
                  ((PlayerAPIEvents.EffectRemoved)PlayerAPIEvents.EFFECT_REMOVED.invoker()).onEffectRemoved(id);
               }
            }
         }

         this.lastSlot = slot;
         this.lastFood = food;
         this.lastXpLevel = xp;
         this.lastDimension = dim;
         this.lastContainerTitle = container;
         this.lastEffects = effects;
         this.primed = true;
      }
   }
}
