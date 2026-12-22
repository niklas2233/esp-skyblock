package com.playerapi;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.HoverEvent.ShowText;

public final class UpdateChecker {
   public static final String DISMISS_COMMAND = "playerapi";
   private static final Map<String, String> latestNotified = new HashMap<>();

   private UpdateChecker() {
   }

   public static void check(String modId, String releasesApiUrl) {
      String displayName = FabricLoader.getInstance().getModContainer(modId).map(c -> c.getMetadata().getName()).orElse(modId);
      String current = FabricLoader.getInstance().getModContainer(modId).map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
      String currentMc = FabricLoader.getInstance().getModContainer("minecraft").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
      Thread thread = new Thread(
         () -> {
            try {
               HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).build();
               HttpRequest request = HttpRequest.newBuilder()
                  .uri(URI.create(releasesApiUrl))
                  .header("Accept", "application/vnd.github.v3+json")
                  .header("User-Agent", "PlayerAPI-UpdateCheck/1.0")
                  .timeout(Duration.ofSeconds(5L))
                  .build();
               HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
               if (response.statusCode() != 200) {
                  return;
               }

               String tag = parseTag(response.body());
               if (tag == null) {
                  return;
               }

               String modVer = modVersion(tag);
               String mcVer = mcVersion(tag);
               if (!isNewer(modVer, current)) {
                  return;
               }

               if (modVer.equals(PlayerAPIConfig.getInstance().getDismissedUpdate(modId))) {
                  return;
               }

               String webUrl = toWebUrl(releasesApiUrl);
               Scheduler.schedule(60, () -> notify(modId, displayName, current, modVer, mcVer, currentMc, webUrl));
            } catch (Exception e) {
               System.out.println("[" + modId + "] Update check failed (offline?): " + e.getMessage());
            }
         },
         modId + "-update-check"
      );
      thread.setDaemon(true);
      thread.start();
   }

   public static void dismiss(String modId) {
      String v = latestNotified.get(modId);
      Minecraft mc = Minecraft.getInstance();
      if (v == null) {
         if (mc.player != null) {
            mc.player.sendSystemMessage(Component.literal("[" + modId + "] No update notification to hide.").withStyle(ChatFormatting.GRAY));
         }
      } else {
         PlayerAPIConfig.getInstance().setDismissedUpdate(modId, v);
         if (mc.player != null) {
            mc.player.sendSystemMessage(Component.literal("[" + modId + "] Hidden — won't notify about v" + v + " again.").withStyle(ChatFormatting.GRAY));
         }
      }
   }

   private static void notify(String modId, String displayName, String current, String modVer, String mcVer, String currentMc, String webUrl) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         latestNotified.put(modId, modVer);
         boolean mismatch = mcVer != null && !mcVer.isBlank() && !mcVer.equals(currentMc);
         MutableComponent msg = Component.literal("[" + displayName + "] ").withStyle(ChatFormatting.AQUA);
         if (!mismatch) {
            msg.append(Component.literal("Update available! ").withStyle(ChatFormatting.GREEN))
               .append(Component.literal("v" + modVer).withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}))
               .append(Component.literal(" (you have v" + current + ") ").withStyle(ChatFormatting.GRAY))
               .append(Component.literal("— " + webUrl).withStyle(ChatFormatting.YELLOW));
         } else {
            msg.append(Component.literal("v" + modVer + " is out").withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}))
               .append(
                  Component.literal(" but it targets Minecraft " + mcVer + ", not your " + currentMc + ". Update Minecraft (or wait for a matching build). ")
                     .withStyle(ChatFormatting.GRAY)
               )
               .append(Component.literal("— " + webUrl).withStyle(ChatFormatting.YELLOW));
         }

         msg.append(Component.literal("  ")).append(hideLink(modId));
         mc.player.sendSystemMessage(msg);
         System.out.println("[" + modId + "] Update " + (mismatch ? "(MC " + mcVer + ") " : "") + "available: v" + modVer + " (current: v" + current + ")");
      }
   }

   private static Component hideLink(String modId) {
      return Component.literal("[Hide]")
         .withStyle(
            s -> s.withColor(ChatFormatting.DARK_GRAY)
               .withUnderlined(true)
               .withClickEvent(new RunCommand("/playerapi dismissupdate " + modId))
               .withHoverEvent(new ShowText(Component.literal("Click to stop showing this update notification")))
         );
   }

   private static String parseTag(String json) {
      try {
         JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
         String tag = obj.get("tag_name").getAsString();
         if (tag.startsWith("v") || tag.startsWith("V")) {
            tag = tag.substring(1);
         }

         return tag;
      } catch (Exception e) {
         return null;
      }
   }

   private static String modVersion(String tag) {
      int plus = tag.indexOf(43);
      return plus >= 0 ? tag.substring(0, plus) : tag;
   }

   private static String mcVersion(String tag) {
      int plus = tag.indexOf(43);
      return plus >= 0 && plus + 1 < tag.length() ? tag.substring(plus + 1) : null;
   }

   private static boolean isNewer(String remote, String local) {
      try {
         String[] r = remote.replaceAll("[^0-9.]", "").split("\\.");
         String[] l = local.replaceAll("[^0-9.]", "").split("\\.");
         int len = Math.max(r.length, l.length);

         for (int i = 0; i < len; i++) {
            int rv = i < r.length && !r[i].isEmpty() ? Integer.parseInt(r[i]) : 0;
            int lv = i < l.length && !l[i].isEmpty() ? Integer.parseInt(l[i]) : 0;
            if (rv > lv) {
               return true;
            }

            if (rv < lv) {
               return false;
            }
         }
      } catch (Exception var8) {
      }

      return false;
   }

   private static String toWebUrl(String apiUrl) {
      return apiUrl.replace("api.github.com/repos", "github.com").replace("/releases/latest", "/releases");
   }
}
