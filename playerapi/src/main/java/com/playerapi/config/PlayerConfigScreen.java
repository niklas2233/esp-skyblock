package com.playerapi.config;

import com.mojang.blaze3d.platform.InputConstants;
import com.playerapi.config.editor.Editor;
import com.playerapi.config.model.ConfigAccordionNode;
import com.playerapi.config.model.ConfigCategoryNode;
import com.playerapi.config.model.ConfigElement;
import com.playerapi.config.model.ConfigOptionNode;
import com.playerapi.config.model.ConfigSubCategory;
import com.playerapi.config.theme.ConfigTheme;
import com.playerapi.config.theme.Surface;
import com.playerapi.config.theme.ThemeRenderer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class PlayerConfigScreen extends Screen {
   private static final int SIDEBAR_W = 118;
   private static final int PAD = 8;
   private static final int TOP = 30;
   private static final int CAT_H = 20;
   private static final int ROW_H = 28;
   private static final int INDENT = 12;
   private static final int SEARCH_H = 15;
   private static final int ROWS_TOP = 52;
   private final Object root;
   private List<ConfigCategoryNode> categories;
   private final Runnable onSave;
   private final Screen parent;
   private ConfigTheme theme;
   private final Supplier<ConfigTheme> themeSupplier;
   private int selCat;
   private int selSub = -1;
   private int scroll;
   private boolean[] catCollapsed;
   private String query = "";
   private boolean searchFocused;
   private Editor dragging;
   private int dX;
   private int dY;
   private int dW;
   private int dH;
   private Editor focused;
   private int fX;
   private int fY;
   private int fW;
   private int fH;
   private final Map<ConfigOptionNode, Object> openSnapshot = new HashMap<>();

   public PlayerConfigScreen(String title, Object root, Runnable onSave, Screen parent, String initialQuery, ConfigTheme theme) {
      this(title, root, onSave, parent, initialQuery, theme, null);
   }

   public PlayerConfigScreen(
      String title, Object root, Runnable onSave, Screen parent, String initialQuery, ConfigTheme theme, Supplier<ConfigTheme> themeSupplier
   ) {
      super(Component.literal(title));
      this.root = root;
      this.onSave = onSave != null ? onSave : () -> {};
      this.parent = parent;
      this.themeSupplier = themeSupplier;
      ConfigTheme initial = themeSupplier != null ? themeSupplier.get() : theme;
      this.theme = initial != null ? initial : new ConfigTheme();
      this.query = initialQuery == null ? "" : initialQuery;
      this.rebuild();

      for (ConfigOptionNode o : this.allOptions()) {
         if (o.onChange() != null) {
            this.openSnapshot.put(o, o.currentValue().get());
         }
      }

      this.ensureSelectedVisible();
   }

   private void rebuild() {
      this.categories = ConfigProcessor.process(this.root, this::onListChanged);
      if (this.catCollapsed == null || this.catCollapsed.length != this.categories.size()) {
         this.catCollapsed = new boolean[this.categories.size()];
         Arrays.fill(this.catCollapsed, true);
      }

      this.ensureSelectedVisible();
   }

   private void onListChanged() {
      this.onSave.run();
      this.rebuild();
   }

   public boolean isPauseScreen() {
      return false;
   }

   private List<int[]> navEntries() {
      List<int[]> out = new ArrayList<>();
      String q = this.query.toLowerCase(Locale.ROOT);

      for (int c = 0; c < this.categories.size(); c++) {
         ConfigCategoryNode cat = this.categories.get(c);
         if (this.query.isEmpty()) {
            out.add(new int[]{c, -1});
            if (this.subsShown(c)) {
               for (int s = 0; s < cat.subcategories().size(); s++) {
                  out.add(new int[]{c, s});
               }
            }
         } else if (this.categoryHasMatch(cat, q)) {
            out.add(new int[]{c, -1});
         }
      }

      return out;
   }

   private boolean categoryHasMatch(ConfigCategoryNode cat, String q) {
      if (this.anyMatch(cat.elements(), q)) {
         return true;
      }

      for (ConfigSubCategory sub : cat.subcategories()) {
         if (this.anyMatch(sub.elements(), q)) {
            return true;
         }
      }

      return false;
   }

   private boolean anyMatch(List<ConfigElement> elements, String q) {
      for (ConfigElement el : elements) {
         if (el instanceof ConfigOptionNode o) {
            if (o.isVisible() && o.searchText().contains(q)) {
               return true;
            }
         } else if (el instanceof ConfigAccordionNode acc && this.anyMatch(acc.children(), q)) {
            return true;
         }
      }

      return false;
   }

   private boolean subsShown(int c) {
      return !this.catCollapsed[c] || c == this.selCat;
   }

   private void ensureSelectedVisible() {
      List<int[]> nav = this.navEntries();

      for (int[] e : nav) {
         if (e[0] == this.selCat && e[1] == this.selSub) {
            return;
         }
      }

      if (!nav.isEmpty()) {
         this.selCat = nav.get(0)[0];
         this.selSub = nav.get(0)[1];
      }
   }

   private List<ConfigElement> currentElements() {
      if (this.categories.isEmpty()) {
         return List.of();
      }

      ConfigCategoryNode cat = this.categories.get(Math.min(this.selCat, this.categories.size() - 1));
      return this.selSub >= 0 && this.selSub < cat.subcategories().size() ? cat.subcategories().get(this.selSub).elements() : cat.elements();
   }

   private int descWidth(int labelX, int editorWidth) {
      int gap = editorWidth > 0 ? 8 : 0;
      return this.width - 8 - editorWidth - gap - labelX;
   }

   private int rowHeight(ConfigElement el, int depth) {
      if (el instanceof ConfigOptionNode o && !o.desc().isEmpty()) {
         int labelX = 126 + depth * 12;
         int dh = ThemeRenderer.wrappedHeight(this.font, o.desc(), this.descWidth(labelX, o.editor().width()));
         return 28 + Math.max(0, dh - 9);
      } else {
         return 28;
      }
   }

   private List<PlayerConfigScreen.RowBox> layoutRows() {
      List<PlayerConfigScreen.Row> rows = this.visibleRows();
      List<PlayerConfigScreen.RowBox> out = new ArrayList<>(rows.size());
      int y = 52;

      for (PlayerConfigScreen.Row r : rows) {
         int h = this.rowHeight(r.element(), r.depth());
         out.add(new PlayerConfigScreen.RowBox(r.element(), r.depth(), y, h));
         y += h;
      }

      return out;
   }

   private int contentHeight() {
      List<PlayerConfigScreen.RowBox> l = this.layoutRows();
      return l.isEmpty() ? 0 : l.get(l.size() - 1).y() + l.get(l.size() - 1).h() - 52;
   }

   private List<PlayerConfigScreen.Row> visibleRows() {
      List<PlayerConfigScreen.Row> rows = new ArrayList<>();
      if (this.categories.isEmpty()) {
         return rows;
      }

      if (this.query.isEmpty()) {
         this.collect(this.currentElements(), 0, rows);
      } else {
         ConfigCategoryNode cat = this.categories.get(Math.min(this.selCat, this.categories.size() - 1));
         String q = this.query.toLowerCase(Locale.ROOT);
         this.collectMatches(cat.elements(), q, rows);

         for (ConfigSubCategory sub : cat.subcategories()) {
            this.collectMatches(sub.elements(), q, rows);
         }
      }

      return rows;
   }

   private void collect(List<ConfigElement> elements, int depth, List<PlayerConfigScreen.Row> out) {
      for (ConfigElement el : elements) {
         if (el instanceof ConfigOptionNode o) {
            if (o.isVisible()) {
               out.add(new PlayerConfigScreen.Row(o, depth));
            }
         } else if (el instanceof ConfigAccordionNode acc && hasVisibleDescendant(acc)) {
            out.add(new PlayerConfigScreen.Row(acc, depth));
            if (acc.expanded()) {
               this.collect(acc.children(), depth + 1, out);
            }
         }
      }
   }

   private void collectMatches(List<ConfigElement> elements, String q, List<PlayerConfigScreen.Row> out) {
      for (ConfigElement el : elements) {
         if (el instanceof ConfigOptionNode o) {
            if (o.isVisible() && o.searchText().contains(q)) {
               out.add(new PlayerConfigScreen.Row(o, 0));
            }
         } else if (el instanceof ConfigAccordionNode acc) {
            this.collectMatches(acc.children(), q, out);
         }
      }
   }

   private static boolean hasVisibleDescendant(ConfigAccordionNode acc) {
      for (ConfigElement el : acc.children()) {
         if (el instanceof ConfigOptionNode o && o.isVisible()) {
            return true;
         }

         if (el instanceof ConfigAccordionNode a && hasVisibleDescendant(a)) {
            return true;
         }
      }

      return false;
   }

   private List<ConfigOptionNode> allOptions() {
      List<ConfigOptionNode> out = new ArrayList<>();

      for (ConfigCategoryNode cat : this.categories) {
         collectOptions(cat.elements(), out);

         for (ConfigSubCategory sub : cat.subcategories()) {
            collectOptions(sub.elements(), out);
         }
      }

      return out;
   }

   private static void collectOptions(List<ConfigElement> elements, List<ConfigOptionNode> out) {
      for (ConfigElement el : elements) {
         if (el instanceof ConfigOptionNode o) {
            out.add(o);
         } else if (el instanceof ConfigAccordionNode acc) {
            collectOptions(acc.children(), out);
         }
      }
   }

   private void surface(GuiGraphicsExtractor ctx, Surface s, int colour, int x, int y, int w, int h) {
      ThemeRenderer.surface(ctx, s, colour, x, y, w, h);
   }

   public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
      if (this.themeSupplier != null) {
         ConfigTheme s = this.themeSupplier.get();
         if (s != null) {
            this.theme = s;
         }
      }

      ConfigTheme.setActive(this.theme);
      this.surface(ctx, this.theme.background, this.theme.screenBg, 0, 0, this.width, this.height);
      if (this.theme.contentScrim >>> 24 != 0) {
         ctx.fill(119, 0, this.width, this.height, this.theme.contentScrim);
      }

      this.surface(ctx, this.theme.sidebar, this.theme.sidebarBg, 0, 0, 118, this.height);
      ctx.fill(118, 0, 119, this.height, this.theme.divider);
      ThemeRenderer.text(ctx, this.font, this.getTitle().getString(), 8, 10, this.theme.titleFg);
      List<int[]> nav = this.navEntries();

      for (int p = 0; p < nav.size(); p++) {
         int c = nav.get(p)[0];
         int s = nav.get(p)[1];
         int y = 30 + p * 20;
         boolean sel = c == this.selCat && s == this.selSub;
         boolean hot = !sel && inRect(mouseX, mouseY, 0, y, 118, 20);
         if (sel) {
            this.surface(ctx, this.theme.selection, this.theme.catSelected, 0, y, 118, 20);
         } else if (hot) {
            ctx.fill(0, y, 118, y + 20, this.theme.catHover);
         }

         String label;
         int labelX;
         int color;
         if (s == -1) {
            label = this.categories.get(c).name();
            labelX = 8;
            int cc = this.categories.get(c).color();
            color = cc != 0 ? cc : this.theme.catFg;
            if (!this.categories.get(c).subcategories().isEmpty() && this.query.isEmpty()) {
               ThemeRenderer.text(ctx, this.font, this.subsShown(c) ? "v" : ">", 3, y + (20 - 9) / 2, this.theme.chevronFg);
               labelX = 15;
            }
         } else {
            label = this.categories.get(c).subcategories().get(s).name();
            labelX = 20;
            color = this.theme.subFg;
         }

         ThemeRenderer.text(ctx, this.font, label, labelX, y + (20 - 9) / 2, sel ? this.theme.labelFg : color);
      }

      int sx0 = 126;
      int sw = this.width - sx0 - 8;
      this.surface(ctx, this.theme.inputBox, this.searchFocused ? this.theme.boxFocus : this.theme.boxBg, sx0, 30, sw, 15);
      if (this.searchFocused) {
         drawBorder(ctx, sx0 - 1, 29, sx0 + sw + 1, 46, this.theme.border);
      }

      boolean placeholder = this.query.isEmpty() && !this.searchFocused;
      ThemeRenderer.text(
         ctx, this.font, placeholder ? "Search…" : this.query, sx0 + 4, 30 + (15 - 9) / 2 + 1, placeholder ? this.theme.descFg : this.theme.labelFg
      );
      if (this.searchFocused) {
         int cx = sx0 + 4 + ThemeRenderer.width(this.font, this.query);
         ctx.fill(cx, 32, cx + 1, 43, this.theme.labelFg);
      }

      for (PlayerConfigScreen.RowBox rb : this.layoutRows()) {
         int y = rb.y() - this.scroll;
         if (y + rb.h() >= 50 && y <= this.height) {
            int labelX = 126 + rb.depth() * 12;
            boolean hot = inRect(mouseX, mouseY, 119, y, this.width - 118, rb.h());
            if (rb.element() instanceof ConfigAccordionNode acc) {
               this.surface(ctx, this.theme.accordionHeader, hot ? this.theme.catHover : this.theme.accBg, 119, y + 2, this.width - 8 - 119, 24);
               ThemeRenderer.text(ctx, this.font, acc.expanded() ? "v" : ">", labelX, y + (28 - 9) / 2, this.theme.chevronFg);
               ThemeRenderer.text(ctx, this.font, acc.name(), labelX + 10, y + (28 - 9) / 2, this.theme.accFg);
            } else if (rb.element() instanceof ConfigOptionNode o) {
               if (hot) {
                  this.surface(ctx, this.theme.rowHoverTex, this.theme.rowHover, 119, y, this.width - 118 - 1, rb.h());
               }

               ThemeRenderer.richText(ctx, this.font, o.name(), labelX, y + 4, this.theme.labelFg);
               int ew = o.editor().width();
               int ex = this.width - 8 - ew;
               o.editor().render(ctx, this.font, ex, y, ew, 28, mouseX, mouseY);
               if (!o.desc().isEmpty()) {
                  ThemeRenderer.wrappedText(ctx, this.font, o.desc(), labelX, y + 4 + 9 + 1, this.descWidth(labelX, ew), this.theme.descFg);
               }

               ctx.fill(labelX, y + rb.h() - 1, this.width - 8, y + rb.h(), this.theme.rowLine);
            }
         }
      }

      super.extractRenderState(ctx, mouseX, mouseY, delta);
   }

   private static void drawBorder(GuiGraphicsExtractor ctx, int x0, int y0, int x1, int y1, int c) {
      ctx.fill(x0, y0, x1, y0 + 1, c);
      ctx.fill(x0, y1 - 1, x1, y1, c);
      ctx.fill(x0, y0, x0 + 1, y1, c);
      ctx.fill(x1 - 1, y0, x1, y1, c);
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      this.dropFocus();
      this.dragging = null;
      this.searchFocused = false;
      Minecraft.getInstance().textInputManager().stopTextInput(this);
      if (super.mouseClicked(event, doubleClick)) {
         return true;
      }

      double mx = event.x();
      double my = event.y();
      int sx0 = 126;
      int sw = this.width - sx0 - 8;
      if (inRect(mx, my, sx0, 30, sw, 15)) {
         this.searchFocused = true;
         Minecraft.getInstance().textInputManager().startTextInput(this);
         return true;
      }

      if (mx < 118.0) {
         List<int[]> nav = this.navEntries();

         for (int p = 0; p < nav.size(); p++) {
            int y = 30 + p * 20;
            if (inRect(mx, my, 0, y, 118, 20)) {
               int c = nav.get(p)[0];
               int s = nav.get(p)[1];
               boolean hasSubs = !this.categories.get(c).subcategories().isEmpty();
               if (s == -1 && hasSubs && this.query.isEmpty() && mx < 16.0) {
                  this.catCollapsed[c] = !this.catCollapsed[c];
                  this.ensureSelectedVisible();
                  return true;
               }

               this.selCat = c;
               this.selSub = s;
               this.scroll = 0;
               return true;
            }
         }

         return false;
      } else {
         for (PlayerConfigScreen.RowBox rb : this.layoutRows()) {
            int y = rb.y() - this.scroll;
            if (inRect(mx, my, 119, y, this.width - 118, rb.h())) {
               if (rb.element() instanceof ConfigAccordionNode acc) {
                  acc.toggle();
                  return true;
               }

               if (rb.element() instanceof ConfigOptionNode o) {
                  Editor ed = o.editor();
                  int ew = ed.width();
                  int ex = this.width - 8 - ew;
                  if (ed.mouseClicked(mx, my, ex, y, ew, 28, event.button())) {
                     this.dragging = ed;
                     this.dX = ex;
                     this.dY = y;
                     this.dW = ew;
                     this.dH = 28;
                     if (ed.grabsInput()) {
                        this.focused = ed;
                        this.fX = ex;
                        this.fY = y;
                        this.fW = ew;
                        this.fH = 28;
                        ed.setFocused(true);
                        Minecraft.getInstance().textInputManager().startTextInput(this);
                     }

                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      return this.dragging != null && this.dragging.mouseDragged(event.x(), event.y(), this.dX, this.dY, this.dW, this.dH)
         ? true
         : super.mouseDragged(event, dragX, dragY);
   }

   public boolean mouseReleased(MouseButtonEvent event) {
      if (this.dragging != null) {
         this.dragging.mouseReleased();
         this.dragging = null;
         return true;
      } else {
         return super.mouseReleased(event);
      }
   }

   public boolean keyPressed(KeyEvent event) {
      if (this.searchFocused) {
         if (event.key() == InputConstants.KEY_BACKSPACE) {
            if (!this.query.isEmpty()) {
               this.query = this.query.substring(0, this.query.length() - 1);
            }

            this.scroll = 0;
            this.ensureSelectedVisible();
            return true;
         }

         if (event.isConfirmation()) {
            return true;
         }
      }

      return this.focused != null && this.focused.keyPressed(event.key(), event.keycode(), event.modifiers()) ? true : super.keyPressed(event);
   }

   public boolean charTyped(CharacterEvent event) {
      String s = event.codepointAsString();
      if (this.searchFocused) {
         for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= ' ' && c != 127) {
               this.query = this.query + c;
            }
         }

         this.scroll = 0;
         this.ensureSelectedVisible();
         return true;
      } else {
         if (this.focused != null) {
            boolean consumed = false;

            for (int i = 0; i < s.length(); i++) {
               if (this.focused.charTyped(s.charAt(i))) {
                  consumed = true;
               }
            }

            if (consumed) {
               return true;
            }
         }

         return super.charTyped(event);
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (mouseX >= 118.0) {
         int contentH = this.contentHeight();
         int maxScroll = Math.max(0, contentH - (this.height - 52 - 8));
         this.scroll = clamp((int)(this.scroll - scrollY * 28.0), 0, maxScroll);
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      }
   }

   public void onClose() {
      this.dropFocus();
      this.onSave.run();
      this.fireChangeHooks();
      Minecraft.getInstance().gui.setScreen(this.parent);
   }

   private void fireChangeHooks() {
      for (ConfigOptionNode o : this.allOptions()) {
         if (o.onChange() != null && !Objects.equals(this.openSnapshot.get(o), o.currentValue().get())) {
            o.onChange().run();
         }
      }
   }

   private void dropFocus() {
      if (this.focused != null) {
         this.focused.setFocused(false);
         this.focused = null;
      }
   }

   private static boolean inRect(double mx, double my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }

   private static int clamp(int v, int lo, int hi) {
      return Math.max(lo, Math.min(hi, v));
   }

   private record Row(ConfigElement element, int depth) {
   }

   private record RowBox(ConfigElement element, int depth, int y, int h) {
   }
}
