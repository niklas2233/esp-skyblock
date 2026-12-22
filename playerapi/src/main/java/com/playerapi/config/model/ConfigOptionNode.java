package com.playerapi.config.model;

import com.playerapi.config.editor.Editor;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public record ConfigOptionNode(
   String name, String desc, Editor editor, String searchText, Supplier<Object> currentValue, Runnable onChange, BooleanSupplier visible
) implements ConfigElement {
   public boolean isVisible() {
      return this.visible == null || this.visible.getAsBoolean();
   }
}
