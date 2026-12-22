package com.playerapi.debug;

import com.playerapi.HypixelInfo;
import com.playerapi.PlayerInfo;
import com.playerapi.ScoreboardInfo;
import com.playerapi.TabListInfo;
import com.playerapi.WorldInfo;
import com.playerapi.mixin.AbstractContainerScreenAccessor;
import com.playerapi.types.BlockSnapshot;
import com.playerapi.types.ItemSnapshot;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.AABB;

public final class DebugTools {
   private static final double DUMP_RADIUS = 16.0;

   private DebugTools() {
   }

   public static void run(String[] args) {
      String what = args.length > 0 ? args[0].toLowerCase() : "";
      switch (what) {
         case "labels":
         case "label":
            dumpLabels();
            break;
         case "item":
            dumpItem();
            break;
         case "table":
            dumpTable();
            break;
         case "block":
            dumpBlock();
            break;
         case "entity":
            dumpEntity();
            break;
         case "me":
         case "self":
            dumpSelf();
            break;
         default:
            chat(
               "§b[dump] §7usage: §f/papidump §7<§flabels§7|§fitem§7|§ftable§7|§fblock§7|§fentity§7|§fme§7>  §8(also: Dump Item / Dump Labels keybinds in Controls)"
            );
      }
   }

   public static void dumpLabels() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         StringBuilder out = new StringBuilder("=== PlayerAPI label dump ===\n");
         int count = 0;
         Entity look = mc.crosshairPickEntity;
         if (look != null) {
            out.append("\nLOOKING AT: ")
               .append(look.getType().toShortString())
               .append(" (id=")
               .append(look.getId())
               .append(")\n")
               .append(Dump.describe(textOf(look)));
            count++;
         }

         double px = mc.player.getX();
         double py = mc.player.getY();
         double pz = mc.player.getZ();
         AABB box = new AABB(px - 16.0, py - 16.0, pz - 16.0, px + 16.0, py + 16.0, pz + 16.0);
         out.append("\nNEARBY LABELS (r=").append(16).append("):\n");

         for (Entity e : mc.level.getEntities(mc.player, box)) {
            if (e != look) {
               String t = textOf(e);
               if (t != null && !t.isEmpty()) {
                  out.append("\n[").append(e.getType().toShortString()).append("] id=").append(e.getId()).append("\n").append(Dump.describe(t));
                  count++;
               }
            }
         }

         deliver(out.toString(), "§a[dump] Copied " + count + " label(s) to clipboard (full dump in the log).");
      } else {
         chat("§c[dump] Not in a world.");
      }
   }

   public static void dumpItem() {
      Minecraft mc = Minecraft.getInstance();
      ItemStack stack = null;
      String source = null;
      if (mc.gui != null && mc.gui.screen() instanceof AbstractContainerScreen<?> cs) {
         Slot slot = ((AbstractContainerScreenAccessor)cs).playerapi$getHoveredSlot();
         if (slot != null && slot.hasItem()) {
            stack = slot.getItem();
            source = "hovered slot #" + slot.index;
         }
      }

      if (stack == null && mc.player != null) {
         stack = mc.player.getMainHandItem();
         source = "main hand";
      }

      if (stack != null && !stack.isEmpty()) {
         StringBuilder out = new StringBuilder("=== PlayerAPI item dump (").append(source).append(") ===\n");
         Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
         out.append("id:   ").append(id).append("  x").append(stack.getCount()).append("\n");
         out.append("name:\n").append(Dump.describe(stack.getHoverName().getString()));
         ItemLore lore = (ItemLore)stack.get(DataComponents.LORE);
         if (lore != null && !lore.lines().isEmpty()) {
            List<Component> lines = lore.lines();

            for (int i = 0; i < lines.size(); i++) {
               out.append("lore[").append(i).append("]:\n").append(Dump.describe(lines.get(i).getString()));
            }
         } else {
            out.append("lore: (none)\n");
         }

         CustomData custom = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
         out.append("\ncustom NBT (minecraft:custom_data):\n  ").append(custom != null ? custom.copyTag() : "(none)").append("\n");
         out.append("\ncomponents (patch from defaults):\n  ").append(stack.getComponentsPatch()).append("\n");
         deliver(out.toString(), "§a[dump] Copied item data (§e" + id + "§a) to clipboard.");
      } else {
         chat("§c[dump] No item — hover one in a container, or hold one.");
      }
   }

   public static void dumpTable() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         StringBuilder out = new StringBuilder("=== PlayerAPI table dump ===\n");
         out.append("\nSIDEBAR:\n");
         String title = ScoreboardInfo.getTitle();
         out.append("title:\n").append(Dump.describe(title));
         List<String> lines = ScoreboardInfo.getLines();
         if (lines.isEmpty()) {
            out.append("  (no sidebar)\n");
         }

         int i = 0;

         for (String line : lines) {
            out.append("line[").append(i++).append("]:\n").append(Dump.describe(line));
         }

         out.append("\nTAB LIST:\n");
         String header = TabListInfo.getHeader();
         String footer = TabListInfo.getFooter();
         if (!header.isEmpty()) {
            out.append("header:\n").append(Dump.describe(header));
         }

         if (!footer.isEmpty()) {
            out.append("footer:\n").append(Dump.describe(footer));
         }

         int p = 0;

         for (String line : TabListInfo.getAllLines()) {
            out.append("player[").append(p++).append("]:\n").append(Dump.describe(line));
         }

         deliver(out.toString(), "§a[dump] Copied sidebar + tab list to clipboard.");
      } else {
         chat("§c[dump] Not in a world.");
      }
   }

   public static void dumpBlock() {
      Optional<BlockSnapshot> hit = WorldInfo.getBlockAtCrosshair();
      if (hit.isEmpty()) {
         chat("§c[dump] Not looking at a block.");
      } else {
         BlockSnapshot b = hit.get();
         StringBuilder out = new StringBuilder("=== PlayerAPI block dump ===\n");
         out.append("pos:   ").append(b.x()).append(", ").append(b.y()).append(", ").append(b.z()).append("\n");
         out.append("id:    ").append(b.blockId()).append("\n");
         Map<String, String> state = b.blockState();
         out.append("state: ").append(state.isEmpty() ? "(no properties)" : state).append("\n");
         List<String> sign = WorldInfo.getSignText(b.x(), b.y(), b.z());
         if (!sign.isEmpty()) {
            out.append("sign text:\n");

            for (int i = 0; i < sign.size(); i++) {
               out.append("line[").append(i).append("]:\n").append(Dump.describe(sign.get(i)));
            }
         }

         deliver(out.toString(), "§a[dump] Copied block data (§e" + b.blockId() + "§a) to clipboard.");
      }
   }

   public static void dumpEntity() {
      Minecraft mc = Minecraft.getInstance();
      Entity e = mc.crosshairPickEntity;
      if (e == null) {
         chat("§c[dump] Not looking at an entity.");
      } else {
         StringBuilder out = new StringBuilder("=== PlayerAPI entity dump ===\n");
         Identifier type = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
         out.append("type:  ").append(type).append("\n");
         out.append("id:    ").append(e.getId()).append("  uuid: ").append(e.getUUID()).append("\n");
         out.append("pos:   ").append(String.format("%.2f, %.2f, %.2f", e.getX(), e.getY(), e.getZ())).append("\n");
         out.append("flags: glowing=")
            .append(e.isCurrentlyGlowing())
            .append(" invisible=")
            .append(e.isInvisible())
            .append(" inWater=")
            .append(e.isInWater())
            .append("\n");
         if (e instanceof LivingEntity le) {
            out.append("health: ").append(String.format("%.1f/%.1f", le.getHealth(), le.getMaxHealth())).append("\n");
         }

         if (e.getVehicle() != null) {
            out.append("vehicle id: ").append(e.getVehicle().getId()).append("\n");
         }

         String name = textOf(e);
         out.append("name:\n").append(Dump.describe(name));
         deliver(out.toString(), "§a[dump] Copied entity data (§e" + type + "§a) to clipboard.");
      }
   }

   public static void dumpSelf() {
      StringBuilder out = new StringBuilder("=== PlayerAPI self dump ===\n");
      out.append("server:    ").append(WorldInfo.getServerAddress()).append("  onHypixel=").append(HypixelInfo.isOnHypixel()).append("\n");
      out.append("dimension: ").append(WorldInfo.getDimensionId()).append("\n");
      out.append("pose:      ")
         .append(PlayerInfo.getPose())
         .append("  food ")
         .append(PlayerInfo.getFoodLevel())
         .append("  blockReach ")
         .append(String.format("%.2f", PlayerInfo.getBlockReach()))
         .append("\n");
      ItemSnapshot held = PlayerInfo.getHeldItem();
      out.append("held:      ").append(held == null ? "(none)" : held).append("\n");
      out.append("effects:   ").append(PlayerInfo.getActiveEffects()).append("\n");
      deliver(out.toString(), "§a[dump] Copied self state to clipboard.");
   }

   private static String textOf(Entity e) {
      if (e instanceof TextDisplay td) {
         Component c = td.getText();
         if (c != null) {
            return c.getString();
         }
      }

      Component name = e.getCustomName();
      return name != null ? name.getString() : null;
   }

   private static void deliver(String full, String chatMsg) {
      Minecraft mc = Minecraft.getInstance();
      mc.keyboardHandler.setClipboard(full);
      System.out.println(full);
      chat(chatMsg);
   }

   private static void chat(String msg) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui != null) {
         mc.gui.hud.getChat().addClientSystemMessage(Component.literal(msg));
      }
   }
}
