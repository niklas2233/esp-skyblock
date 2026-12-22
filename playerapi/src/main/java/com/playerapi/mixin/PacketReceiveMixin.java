package com.playerapi.mixin;

import com.playerapi.PlayerAPIEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PacketUtils.class)
public abstract class PacketReceiveMixin {
   @Inject(
      method = "ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
      at = @At("HEAD"),
      require = 0
   )
   private static void playerapi$packet(Packet<?> packet, PacketListener listener, PacketProcessor processor, CallbackInfo ci) {
      if (packet != null && Minecraft.getInstance().isSameThread()) {
         ((PlayerAPIEvents.PacketReceived)PlayerAPIEvents.PACKET_RECEIVED.invoker()).onPacketReceived(packet.getClass().getSimpleName());
      }
   }
}
