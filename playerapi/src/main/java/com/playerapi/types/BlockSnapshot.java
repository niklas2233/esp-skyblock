package com.playerapi.types;

import java.util.Map;

public record BlockSnapshot(int x, int y, int z, String blockId, Map<String, String> blockState) {
   public String getState(String key) {
      return this.blockState.get(key);
   }

   public boolean hasState(String key) {
      return this.blockState.containsKey(key);
   }

   public boolean stateEquals(String key, String value) {
      String v = this.blockState.get(key);
      return v != null && v.equalsIgnoreCase(value);
   }

   @Override
   public String toString() {
      return this.blockId + " @ " + this.x + "/" + this.y + "/" + this.z + (this.blockState.isEmpty() ? "" : " " + this.blockState);
   }
}
