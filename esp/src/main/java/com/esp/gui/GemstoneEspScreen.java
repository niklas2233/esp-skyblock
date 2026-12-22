package com.esp.gui;

import com.esp.block.GemstoneTypes;
import com.esp.core.EspConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

public class GemstoneEspScreen extends Screen {
   private static final int COLS = 2;
   private static final int ROW_H = 22;
   private final Screen parent;
   private final Set<String> selected = new TreeSet<>();
   private int gridTop;
   private int gridLeft;
   private int colWidth;
   private int visibleRows;
   private int scrollRow = 0;
   private final List<AbstractWidget> gridWidgets = new ArrayList<>();

   public GemstoneEspScreen(Screen parent) {
      super(Minecraft.getInstance(), Minecraft.getInstance().font, Component.literal("Gemstone ESP — Select Gemstones"));
      this.parent = parent;
      this.selected.addAll(EspConfig.getInstance().getGemstoneSettings().types);
   }

   protected void init() {
      int margin = 20;
      this.gridLeft = margin;
      this.gridTop = 60;
      int gridBottom = this.height - 16;
      this.colWidth = (this.width - margin * 2) / 2;
      this.visibleRows = Math.max(1, (gridBottom - this.gridTop) / 22);
      this.addRenderableWidget(new StringWidget(0, 8, this.width, 12, this.getTitle(), this.font));
      int by = 26;
      int wClear = 90;
      int wScroll = 36;
      int wDone = 80;
      int gap = 6;
      int total = wClear + wScroll + wScroll + wDone + gap * 3;
      int x = (this.width - total) / 2;
      this.addRenderableWidget(Button.builder(Component.literal("Clear All"), b -> {
         this.selected.clear();
         this.commit();
         this.refreshGrid();
      }).bounds(x, by, wClear, 20).build());
      x += wClear + gap;
      this.addRenderableWidget(Button.builder(Component.literal("▲"), b -> this.scrollBy(-this.visibleRows)).bounds(x, by, wScroll, 20).build());
      x += wScroll + gap;
      this.addRenderableWidget(Button.builder(Component.literal("▼"), b -> this.scrollBy(this.visibleRows)).bounds(x, by, wScroll, 20).build());
      x += wScroll + gap;
      this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose()).bounds(x, by, wDone, 20).build());
      this.refreshGrid();
   }

   private void scrollBy(int rows) {
      this.scrollRow += rows;
      this.refreshGrid();
   }

   private void refreshGrid() {
      for (AbstractWidget w : this.gridWidgets) {
         this.removeWidget(w);
      }

      this.gridWidgets.clear();
      List<GemstoneTypes.Type> all = GemstoneTypes.ALL;
      int rows = (all.size() + 2 - 1) / 2;
      int maxScroll = Math.max(0, rows - this.visibleRows);
      this.scrollRow = Math.max(0, Math.min(this.scrollRow, maxScroll));

      for (int rv = 0; rv < this.visibleRows; rv++) {
         int row = this.scrollRow + rv;

         for (int col = 0; col < 2; col++) {
            int idx = row * 2 + col;
            if (idx >= all.size()) {
               break;
            }

            GemstoneTypes.Type t = all.get(idx);
            int x = this.gridLeft + col * this.colWidth;
            int y = this.gridTop + rv * 22;
            Component label = Component.literal(t.name()).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(t.color())));
            Checkbox cb = Checkbox.builder(label, this.font)
               .pos(x, y)
               .maxWidth(this.colWidth - 6)
               .selected(this.selected.contains(t.name()))
               .onValueChange((box, val) -> this.toggle(t.name(), val))
               .build();
            this.gridWidgets.add(cb);
            this.addRenderableWidget(cb);
         }
      }

      StringWidget status = new StringWidget(
         0,
         46,
         this.width,
         10,
         Component.literal(this.selected.size() + " selected  •  " + all.size() + " gemstones  •  scroll " + (this.scrollRow + 1) + "/" + (maxScroll + 1)),
         this.font
      );
      this.gridWidgets.add(status);
      this.addRenderableWidget(status);
   }

   private void toggle(String name, boolean on) {
      if (on) {
         this.selected.add(name);
      } else {
         this.selected.remove(name);
      }

      this.commit();
   }

   private void commit() {
      EspConfig.getInstance().getGemstoneSettings().types = new ArrayList<>(this.selected);
      EspConfig.getInstance().save();
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (scrollY != 0.0) {
         this.scrollBy(scrollY > 0.0 ? -2 : 2);
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      }
   }

   public void onClose() {
      this.commit();
      this.minecraft.gui.setScreen(this.parent);
   }
}
