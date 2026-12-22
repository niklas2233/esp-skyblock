package com.esp.mixin;

import com.esp.block.BlockEspManager;
import com.esp.block.GemstoneEspManager;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
   @Inject(method = "handleBlockUpdate", at = @At("RETURN"))
   private void esp$onBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
      BlockEspManager.getInstance().markDirty();
      GemstoneEspManager.getInstance().markDirty();
   }

   @Inject(method = "handleChunkBlocksUpdate", at = @At("RETURN"))
   private void esp$onChunkBlocksUpdate(ClientboundSectionBlocksUpdatePacket packet, CallbackInfo ci) {
      BlockEspManager.getInstance().markDirty();
      GemstoneEspManager.getInstance().markDirty();
   }
}
