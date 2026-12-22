package com.playerapi;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

public final class Http {
   private static final ExecutorService POOL = Executors.newCachedThreadPool(r -> {
      Thread t = new Thread(r, "PlayerAPI-Http");
      t.setDaemon(true);
      return t;
   });
   private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();

   private Http() {
   }

   public static void get(String url, Consumer<String> onSuccess) {
      get(url, onSuccess, null);
   }

   public static void get(String url, Consumer<String> onSuccess, Consumer<Throwable> onError) {
      POOL.submit(() -> {
         try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).header("User-Agent", "PlayerAPI").timeout(Duration.ofSeconds(20L)).GET().build();
            HttpResponse<String> resp = CLIENT.send(req, BodyHandlers.ofString());
            String body = resp.body();
            mainThread(() -> onSuccess.accept(body));
         } catch (Exception e) {
            mainThread(() -> {
               if (onError != null) {
                  onError.accept(e);
               }
            });
         }
      });
   }

   public static void postJson(String url, String json, Consumer<String> onSuccess, Consumer<Throwable> onError) {
      POOL.submit(
         () -> {
            try {
               HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                  .header("User-Agent", "PlayerAPI")
                  .header("Content-Type", "application/json")
                  .timeout(Duration.ofSeconds(20L))
                  .POST(BodyPublishers.ofString(json))
                  .build();
               HttpResponse<String> resp = CLIENT.send(req, BodyHandlers.ofString());
               String body = resp.body();
               mainThread(() -> onSuccess.accept(body));
            } catch (Exception e) {
               mainThread(() -> {
                  if (onError != null) {
                     onError.accept(e);
                  }
               });
            }
         }
      );
   }

   private static void mainThread(Runnable r) {
      Minecraft.getInstance().execute(r);
   }
}
