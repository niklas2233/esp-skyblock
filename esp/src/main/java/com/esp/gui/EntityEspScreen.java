package com.esp.gui;

import com.esp.core.EspConfig;
import com.esp.core.RegistryListCache;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EntityEspScreen extends Screen {
   private static final int COLS = 3;
   private static final int ROW_H = 22;
   private final Screen parent;
   private final List<RegistryListCache.Entry> all;
   private final Set<String> selected = new TreeSet<>();
   private final Consumer<List<String>> onApply;
   private List<RegistryListCache.Entry> filtered;
   private String query = "";
   private int scrollRow = 0;
   private int gridTop;
   private int gridLeft;
   private int colWidth;
   private int visibleRows;
   private final List<AbstractWidget> gridWidgets = new ArrayList<>();
   private EditBox searchBox;

   public EntityEspScreen(Screen parent, List<String> current, Consumer<List<String>> onApply) {
      super(Minecraft.getInstance(), Minecraft.getInstance().font, Component.literal("Mob ESP — Select Entity Types"));
      this.parent = parent;
      this.onApply = onApply;
      this.all = RegistryListCache.entities();
      this.filtered = this.all;
      if (current != null) {
         this.selected.addAll(current);
      }
   }

   protected void init() {
      int margin = 20;
      this.gridLeft = margin;
      this.gridTop = 78;
      int gridBottom = this.height - 16;
      this.colWidth = (this.width - margin * 2) / 3;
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
      int sw = Math.min(300, this.width - margin * 2);
      this.searchBox = new EditBox(this.font, (this.width - sw) / 2, 52, sw, 18, Component.literal("Search"));
      this.searchBox.setHint(Component.literal("Search entities…"));
      this.searchBox.setMaxLength(100);
      this.searchBox.setValue(this.query);
      this.searchBox.setResponder(this::applyFilter);
      this.addRenderableWidget(this.searchBox);
      this.setInitialFocus(this.searchBox);
      this.refreshGrid();
   }

   private void applyFilter(String q) {
      this.query = q;
      String needle = q.trim().toLowerCase(Locale.ROOT);
      if (needle.isEmpty()) {
         this.filtered = this.all;
      } else {
         List<RegistryListCache.Entry> out = new ArrayList<>();

         for (RegistryListCache.Entry e : this.all) {
            if (e.name.toLowerCase(Locale.ROOT).contains(needle) || e.id.toLowerCase(Locale.ROOT).contains(needle)) {
               out.add(e);
            }
         }

         this.filtered = out;
      }

      this.scrollRow = 0;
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
      int rows = (this.filtered.size() + 3 - 1) / 3;
      int maxScroll = Math.max(0, rows - this.visibleRows);
      this.scrollRow = Math.max(0, Math.min(this.scrollRow, maxScroll));

      for (int rv = 0; rv < this.visibleRows; rv++) {
         int row = this.scrollRow + rv;

         for (int col = 0; col < 3; col++) {
            int idx = row * 3 + col;
            if (idx >= this.filtered.size()) {
               break;
            }

            RegistryListCache.Entry e = this.filtered.get(idx);
            int x = this.gridLeft + col * this.colWidth;
            int y = this.gridTop + rv * 22;
            Checkbox cb = Checkbox.builder(Component.literal(e.name), this.font)
               .pos(x, y)
               .maxWidth(this.colWidth - 6)
               .selected(this.selected.contains(e.id))
               .onValueChange((box, val) -> this.toggle(e.id, val))
               .build();
            this.gridWidgets.add(cb);
            this.addRenderableWidget(cb);
         }
      }

      StringWidget status = new StringWidget(
         0,
         70,
         this.width,
         10,
         Component.literal(this.selected.size() + " selected  •  " + this.filtered.size() + " shown  •  scroll " + (this.scrollRow + 1) + "/" + (maxScroll + 1)),
         this.font
      );
      this.gridWidgets.add(status);
      this.addRenderableWidget(status);
   }

   private void toggle(String id, boolean on) {
      if (on) {
         this.selected.add(id);
      } else {
         this.selected.remove(id);
      }

      this.commit();
   }

   private void commit() {
      List<String> list = new ArrayList<>(this.selected);
      Collections.sort(list);
      this.onApply.accept(list);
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
