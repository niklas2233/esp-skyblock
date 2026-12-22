package com.esp;

import com.esp.block.BlockEspGroup;
import com.esp.block.BlockEspManager;
import com.esp.block.GemstoneEspManager;
import com.esp.block.MineshaftDetector;
import com.esp.block.SafariBlockEspManager;
import com.esp.core.EntityEspGroup;
import com.esp.core.EntityEspManager;
import com.esp.core.EspConfig;
import com.esp.core.EspManager;
import com.esp.core.MobTypeEspGroup;
import com.esp.core.MobTypes;
import com.esp.core.RegistryListCache;
import com.esp.gui.EspConfigScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.playerapi.DisplayActions;
import com.playerapi.PlayerAPIEvents;
import com.playerapi.PlayerInfo;
import com.playerapi.UpdateChecker;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.AllowCommand;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent.CopyToClipboard;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.resources.Identifier;

public class EspMod implements ClientModInitializer {
   public static boolean openConfigNextTick = false;
   public static KeyMapping keyToggle;
   public static KeyMapping keyOpenConfig;
   public static KeyMapping keyToggleMobEsp;
   public static KeyMapping keyToggleMobTypeEsp;
   public static KeyMapping keyToggleBlockEsp;
   public static KeyMapping keyToggleGemstoneEsp;
   public static KeyMapping keyToggleSafariEsp;
   private static final Category ESP_CATEGORY = Category.register(Identifier.fromNamespaceAndPath("esp", "category"));
   private static final String[] CONFIRMED_GLOW_BREAKERS = new String[]{"xray-entity"};
   private static final String[] POSSIBLE_RENDER_CONFLICTS = new String[]{"sodium", "embeddium", "rubidium", "entityculling"};
   private List<String> confirmedConflicts = List.of();
   private List<String> possibleConflicts = List.of();
   private boolean compatWarningShown = false;
   private static final String GITHUB_RELEASES_URL = "https://api.github.com/repos/noname-mods/ESP/releases/latest";

   public void onInitializeClient() {
      System.out.println("[ESP] Initialising...");
      EspConfig.getInstance().load();
      this.registerKeybinds();
      this.registerCommands();
      this.checkRenderCompatibility();
      PlayerAPIEvents.TICK.register(this::onTick);
      PlayerAPIEvents.WORLD_JOIN.register(this::onWorldJoin);
      System.out.println("[ESP] Ready.");
   }

   private void checkRenderCompatibility() {
      FabricLoader loader = FabricLoader.getInstance();
      boolean irisPresent = loader.isModLoaded("iris");
      List<String> confirmed = new ArrayList<>();

      for (String modId : CONFIRMED_GLOW_BREAKERS) {
         if (loader.isModLoaded(modId)) {
            confirmed.add(modId);
         }
      }

      List<String> possible = new ArrayList<>();

      for (String modId : POSSIBLE_RENDER_CONFLICTS) {
         if (loader.isModLoaded(modId) && (!modId.equals("sodium") && !modId.equals("embeddium") && !modId.equals("rubidium") || !irisPresent)) {
            possible.add(modId);
         }
      }

      this.confirmedConflicts = confirmed;
      this.possibleConflicts = possible;
      if (!confirmed.isEmpty()) {
         System.out
            .println(
               "[ESP] WARNING: "
                  + confirmed
                  + " forces the glow outline OFF on mobs it hasn't selected, so ESP's highlighted mobs won't outline through walls. ESP's Mob ESP now replicates everything it does (highlight entities by type), so removing it loses no capability and restores ESP's glow."
            );
      }

      if (!possible.isEmpty()) {
         System.out
            .println(
               "[ESP] Note: "
                  + possible
                  + " may interfere with the glow outline render pass. If highlights don't appear despite ESP detecting the entity (check Debug Logging), this is a likely cause."
            );
      }
   }

   private void registerKeybinds() {
      keyToggle = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.esp.toggle", InputConstants.UNKNOWN.getValue(), ESP_CATEGORY));
      keyOpenConfig = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.esp.config", InputConstants.UNKNOWN.getValue(), ESP_CATEGORY));
      keyToggleMobEsp = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.esp.mob_esp", InputConstants.UNKNOWN.getValue(), ESP_CATEGORY));
      keyToggleMobTypeEsp = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.esp.mob_type_esp", InputConstants.UNKNOWN.getValue(), ESP_CATEGORY));
      keyToggleBlockEsp = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.esp.block_esp", InputConstants.UNKNOWN.getValue(), ESP_CATEGORY));
      keyToggleGemstoneEsp = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.esp.gemstone_esp", InputConstants.UNKNOWN.getValue(), ESP_CATEGORY));
      keyToggleSafariEsp = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.esp.safari_esp", InputConstants.UNKNOWN.getValue(), ESP_CATEGORY));
   }

   private void registerCommands() {
      ClientCommandRegistrationCallback.EVENT
         .register(
            (ClientCommandRegistrationCallback)(dispatcher, registryAccess) -> dispatcher.register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal("esp").executes(ctx -> {
                  openConfigNextTick = true;
                  return 1;
               })).then(ClientCommands.literal("nowarn").executes(ctx -> {
                  this.dismissCompatWarning();
                  return 1;
               }))).then(ClientCommands.literal("types").executes(ctx -> {
                  printMobTypeCodes();
                  return 1;
               }))
            )
         );
      ClientSendMessageEvents.ALLOW_COMMAND.register((AllowCommand)command -> {
         String c = command.trim();
         if (c.equalsIgnoreCase("esp nowarn")) {
            this.dismissCompatWarning();
            return false;
         } else if (c.equalsIgnoreCase("esp types")) {
            printMobTypeCodes();
            return false;
         } else if (c.equalsIgnoreCase("esp")) {
            openConfigNextTick = true;
            return false;
         } else {
            return true;
         }
      });
   }

   public static void printMobTypeCodes() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.gui != null) {
         ChatComponent chat = mc.gui.hud.getChat();
         chat.addClientSystemMessage(
            Component.literal("[ESP] Mob-type codes — click a line to copy its code, then paste it into a group's Patterns field:")
               .withStyle(ChatFormatting.AQUA)
         );

         for (MobTypes.Type t : MobTypes.ALL) {
            String esc = t.escape();
            chat.addClientSystemMessage(
               Component.literal("  " + t.glyph() + " " + t.name() + "  §8" + esc)
                  .withStyle(
                     s -> s.withColor(ChatFormatting.GRAY)
                        .withClickEvent(new CopyToClipboard(esc))
                        .withHoverEvent(new ShowText(Component.literal("Click to copy " + esc + "  (" + t.hex() + ")")))
                  )
            );
         }
      }
   }

   private void dismissCompatWarning() {
      EspConfig.getInstance().setCompatWarningDismissed(true);
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui != null) {
         mc.gui
            .hud
            .getChat()
            .addClientSystemMessage(Component.literal("[ESP] Renderer-compatibility warnings disabled. Re-enable them in the config (Global tab)."));
      }
   }

   private void onWorldJoin() {
      RegistryListCache.prewarmAsync();
      if (EspConfig.getInstance().isUpdateCheckEnabled()) {
         UpdateChecker.check("esp", "https://api.github.com/repos/noname-mods/ESP/releases/latest");
      }
   }

   private void onTick() {
      if (openConfigNextTick) {
         openConfigNextTick = false;

         try {
            Minecraft.getInstance().gui.setScreen(EspConfigScreen.create(null));
         } catch (Exception e) {
            System.err.println("[ESP] Failed to open config screen: " + e.getMessage());
         }
      }

      if (PlayerInfo.isInWorld()) {
         if (!this.compatWarningShown
            && !EspConfig.getInstance().isCompatWarningDismissed()
            && (!this.confirmedConflicts.isEmpty() || !this.possibleConflicts.isEmpty())) {
            this.compatWarningShown = true;
            String msg;
            if (!this.confirmedConflicts.isEmpty()) {
               msg = "[ESP] "
                  + this.confirmedConflicts
                  + " forces ESP's glow off on non-selected mobs. ESP's Mob ESP now does everything it does, so you lose nothing by removing it — and removing it restores the through-wall glow. ";
            } else {
               msg = "[ESP] Heads up: "
                  + this.possibleConflicts
                  + " may block the glow outline from rendering even when ESP detects a match. See log for details. ";
            }

            Component link = Component.literal("[Click to disable these warnings]")
               .withStyle(
                  s -> s.withColor(ChatFormatting.GRAY)
                     .withUnderlined(true)
                     .withClickEvent(new RunCommand("/esp nowarn"))
                     .withHoverEvent(new ShowText(Component.literal("Stop showing ESP renderer-compatibility warnings")))
               );
            Minecraft.getInstance().gui.hud.getChat().addClientSystemMessage(Component.literal(msg).append(link));
         }

         this.handleKeybinds();
         EspManager.getInstance().tick();
         EntityEspManager.getInstance().tick();
         BlockEspManager.getInstance().tick();
         SafariBlockEspManager.getInstance().tick();
         GemstoneEspManager.getInstance().tick();
         MineshaftDetector.getInstance().tick();
         String mineshaftMsg = MineshaftDetector.getInstance().takePendingConfirm();
         if (mineshaftMsg != null) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
               mc.gui.hud.getChat().addClientSystemMessage(Component.literal(mineshaftMsg));
            }
         }
      }
   }

   private void handleKeybinds() {
      EspConfig cfg = EspConfig.getInstance();
      if (keyToggle.consumeClick()) {
         cfg.setGlobalEnabled(!cfg.isGlobalEnabled());
         toggleFeedback("Global", cfg.isGlobalEnabled());
      }

      if (keyOpenConfig.consumeClick()) {
         openConfigNextTick = true;
      }

      if (keyToggleMobEsp.consumeClick()) {
         List<EntityEspGroup> groups = cfg.getEntityGroups();
         boolean anyOn = groups.stream().anyMatch(g -> g.enabled);
         groups.forEach(g -> g.enabled = !anyOn);
         cfg.save();
         toggleFeedback("Mob ESP", !anyOn);
      }

      if (keyToggleMobTypeEsp.consumeClick()) {
         List<MobTypeEspGroup> groups = cfg.getMobTypeGroups();
         boolean anyOn = groups.stream().anyMatch(g -> g.enabled);
         groups.forEach(g -> g.enabled = !anyOn);
         cfg.save();
         toggleFeedback("Mob Type ESP", !anyOn);
      }

      if (keyToggleBlockEsp.consumeClick()) {
         List<BlockEspGroup> groups = cfg.getBlockGroups();
         boolean anyOn = groups.stream().anyMatch(g -> g.enabled);
         groups.forEach(g -> g.enabled = !anyOn);
         cfg.save();
         toggleFeedback("Block ESP", !anyOn);
      }

      if (keyToggleGemstoneEsp.consumeClick()) {
         EspConfig.GemstoneSettings s = cfg.getGemstoneSettings();
         s.enabled = !s.enabled;
         cfg.save();
         toggleFeedback("Gemstone ESP", s.enabled);
      }

      if (keyToggleSafariEsp.consumeClick()) {
         EspConfig.SafariEspSettings s = cfg.getSafariEspSettings();
         s.enabled = !s.enabled;
         cfg.save();
         toggleFeedback("Safari ESP", s.enabled);
      }
   }

   private static void toggleFeedback(String name, boolean on) {
      DisplayActions.showActionBar("§bESP §7" + name + ": " + (on ? "§aON" : "§cOFF"));
   }
}
