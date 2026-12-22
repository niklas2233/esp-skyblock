package com.playerapi.mixin;

import java.util.Comparator;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerTabOverlay.class)
public interface PlayerTabOverlayAccessor {
   @Accessor("PLAYER_COMPARATOR")
   static Comparator<PlayerInfo> playerapi$getOrdering() {
      throw new UnsupportedOperationException();
   }

   @Accessor("header")
   Component playerapi$getHeader();

   @Accessor("footer")
   Component playerapi$getFooter();
}
