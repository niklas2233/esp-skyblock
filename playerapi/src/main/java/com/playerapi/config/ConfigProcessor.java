package com.playerapi.config;

import com.playerapi.config.annotations.Button;
import com.playerapi.config.annotations.ColorPicker;
import com.playerapi.config.annotations.ConfigAccordion;
import com.playerapi.config.annotations.ConfigCategory;
import com.playerapi.config.annotations.ConfigLayout;
import com.playerapi.config.annotations.ConfigList;
import com.playerapi.config.annotations.ConfigMapToggles;
import com.playerapi.config.annotations.ConfigOption;
import com.playerapi.config.annotations.Dropdown;
import com.playerapi.config.annotations.InfoText;
import com.playerapi.config.annotations.KeyBind;
import com.playerapi.config.annotations.OnChange;
import com.playerapi.config.annotations.SearchTags;
import com.playerapi.config.annotations.ShowIf;
import com.playerapi.config.annotations.SinceVersion;
import com.playerapi.config.annotations.Slider;
import com.playerapi.config.annotations.TextField;
import com.playerapi.config.annotations.Toggle;
import com.playerapi.config.editor.BooleanEditor;
import com.playerapi.config.editor.ButtonEditor;
import com.playerapi.config.editor.ColorEditor;
import com.playerapi.config.editor.Editor;
import com.playerapi.config.editor.EnumEditor;
import com.playerapi.config.editor.InfoTextEditor;
import com.playerapi.config.editor.KeybindEditor;
import com.playerapi.config.editor.MapToggleEditor;
import com.playerapi.config.editor.SliderEditor;
import com.playerapi.config.editor.TextEditor;
import com.playerapi.config.model.ConfigAccordionNode;
import com.playerapi.config.model.ConfigCategoryNode;
import com.playerapi.config.model.ConfigElement;
import com.playerapi.config.model.ConfigOptionNode;
import com.playerapi.config.model.ConfigSubCategory;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class ConfigProcessor {
   private ConfigProcessor() {
   }

   public static List<ConfigCategoryNode> process(Object root) {
      return process(root, null);
   }

   public static List<ConfigCategoryNode> process(Object root, Runnable onListChanged) {
      List<ConfigCategoryNode> nested = new ArrayList<>();
      Map<String, ConfigProcessor.FlatCat> flat = new LinkedHashMap<>();
      ConfigLayout layout = root.getClass().getAnnotation(ConfigLayout.class);
      if (layout != null) {
         for (ConfigLayout.Category c : layout.value()) {
            flat.put(c.name(), new ConfigProcessor.FlatCat(c.name(), c.desc(), c.color()));
         }
      }

      for (Field f : root.getClass().getDeclaredFields()) {
         ConfigCategory cat = f.getAnnotation(ConfigCategory.class);
         if (cat != null) {
            if (categoryVisible(root, cat.visibleWhen())) {
               Object catInstance = read(root, f);
               if (catInstance != null) {
                  nested.add(new ConfigCategoryNode(cat.name(), cat.desc(), elements(catInstance), cat.color(), List.of()));
               }
            }
         } else {
            ConfigOption opt = f.getAnnotation(ConfigOption.class);
            if (opt != null && !opt.category().isEmpty()) {
               f.setAccessible(true);
               ConfigProcessor.FlatCat fc = flat.computeIfAbsent(opt.category(), n -> new ConfigProcessor.FlatCat(n, "", 0));
               if (f.isAnnotationPresent(ConfigAccordion.class)) {
                  Object child = read(root, f);
                  if (child != null) {
                     fc.addElement(
                        opt.subcategory(), new ConfigAccordionNode(opt.name(), opt.desc(), elements(child), f.getAnnotation(ConfigAccordion.class).expanded())
                     );
                  }
               } else {
                  Editor ed = editorFor(root, f);
                  if (ed != null) {
                     fc.add(
                        opt.subcategory(),
                        opt.group(),
                        new ConfigOptionNode(opt.name(), opt.desc(), ed, searchText(opt, f), valueOf(root, f), onChangeFor(root, f), visibilityOf(root, f))
                     );
                  }
               }
            } else {
               ConfigList cl = f.getAnnotation(ConfigList.class);
               if (cl == null) {
                  ConfigMapToggles mt = f.getAnnotation(ConfigMapToggles.class);
                  if (mt != null) {
                     f.setAccessible(true);
                     if (read(root, f) instanceof Map<?, ?> raw) {
                        Map<String, Boolean> map = (Map<String, Boolean>)raw;
                        ConfigProcessor.FlatCat fc = flat.computeIfAbsent(mt.category(), n -> new ConfigProcessor.FlatCat(n, "", 0));

                        for (String key : map.keySet()) {
                           String name = prettify(key);
                           String search = (name + " " + mt.category() + " " + mt.subcategory() + " " + mt.group()).toLowerCase(Locale.ROOT);
                           fc.add(
                              mt.subcategory(),
                              mt.group(),
                              new ConfigOptionNode(name, "", new MapToggleEditor(map, key), search, () -> map.get(key), null, null)
                           );
                        }
                     }
                  }
               } else if (categoryVisible(root, cl.visibleWhen())) {
                  f.setAccessible(true);
                  if (read(root, f) instanceof List<?> raw) {
                     List<Object> list = (List<Object>)raw;
                     Class<?> itemType = listElementType(f);
                     ConfigProcessor.FlatCat fc = flat.computeIfAbsent(cl.category(), n -> new ConfigProcessor.FlatCat(n, "", 0));

                     for (Object item : list) {
                        List<ConfigElement> kids = new ArrayList<>(elements(item));
                        Runnable remove = () -> {
                           list.remove(item);
                           if (onListChanged != null) {
                              onListChanged.run();
                           }
                        };
                        kids.add(new ConfigOptionNode("", "", new ButtonEditor(remove, cl.removeLabel()), "remove", () -> null, null, null));
                        fc.addElement(
                           cl.subcategory(), new ConfigAccordionNode(itemHeader(item, cl.nameField(), cl.itemLabel(), list.indexOf(item)), "", kids, false)
                        );
                     }

                     if (itemType != null) {
                        Runnable add = () -> {
                           try {
                              list.add(itemType.getDeclaredConstructor().newInstance());
                              if (onListChanged != null) {
                                 onListChanged.run();
                              }
                           } catch (ReflectiveOperationException ex) {
                              System.err
                                 .println(
                                    "[PlayerAPI] @ConfigList cannot create a new " + itemType.getSimpleName() + " (needs a public no-arg constructor): " + ex
                                 );
                           }
                        };
                        fc.add(
                           cl.subcategory(),
                           "",
                           new ConfigOptionNode(
                              cl.addLabel(),
                              "",
                              new ButtonEditor(add, cl.addLabel()),
                              (cl.addLabel() + " " + cl.category()).toLowerCase(Locale.ROOT),
                              () -> null,
                              null,
                              null
                           )
                        );
                     }
                  }
               }
            }
         }
      }

      List<ConfigCategoryNode> result = new ArrayList<>(nested);

      for (ConfigProcessor.FlatCat fc : flat.values()) {
         if (!fc.isEmpty()) {
            result.add(fc.build());
         }
      }

      if (layout != null) {
         List<String> order = new ArrayList<>();

         for (ConfigLayout.Category c : layout.value()) {
            order.add(c.name());
         }

         result.sort((a, b) -> Integer.compare(rank(order, a.name()), rank(order, b.name())));
      }

      return result;
   }

   private static int rank(List<String> order, String name) {
      int i = order.indexOf(name);
      return i < 0 ? Integer.MAX_VALUE : i;
   }

   private static List<ConfigElement> elements(Object owner) {
      List<ConfigElement> out = new ArrayList<>();

      for (Field f : owner.getClass().getDeclaredFields()) {
         ConfigOption opt = f.getAnnotation(ConfigOption.class);
         ConfigAccordion acc = f.getAnnotation(ConfigAccordion.class);
         if (acc != null) {
            Object child = read(owner, f);
            if (child != null) {
               String name = opt != null ? opt.name() : f.getName();
               String desc = opt != null ? opt.desc() : "";
               out.add(new ConfigAccordionNode(name, desc, elements(child), acc.expanded()));
            }
         } else if (opt != null) {
            f.setAccessible(true);
            Editor editor = editorFor(owner, f);
            if (editor != null) {
               out.add(
                  new ConfigOptionNode(opt.name(), opt.desc(), editor, searchText(opt, f), valueOf(owner, f), onChangeFor(owner, f), visibilityOf(owner, f))
               );
            }
         }
      }

      return out;
   }

   private static Class<?> listElementType(Field f) {
      return f.getGenericType() instanceof ParameterizedType pt && pt.getActualTypeArguments()[0] instanceof Class<?> c ? c : null;
   }

   private static String itemHeader(Object item, String nameField, String itemLabel, int index) {
      if (nameField != null && !nameField.isEmpty()) {
         Field nf = findField(item.getClass(), nameField);
         if (nf != null) {
            nf.setAccessible(true);

            try {
               Object val = nf.get(item);
               if (val != null && !val.toString().isBlank()) {
                  return val.toString();
               }
            } catch (ReflectiveOperationException var6) {
            }
         }
      }

      return itemLabel + " " + (index + 1);
   }

   private static BooleanSupplier visibilityOf(Object owner, Field f) {
      ShowIf s = f.getAnnotation(ShowIf.class);
      if (s == null) {
         return null;
      }

      Field ctrl = findField(owner.getClass(), s.value());
      if (ctrl == null) {
         return null;
      }

      ctrl.setAccessible(true);
      boolean negate = s.negate();
      return () -> {
         try {
            return ctrl.getBoolean(owner) != negate;
         } catch (ReflectiveOperationException e) {
            return true;
         }
      };
   }

   private static String prettify(String key) {
      String[] parts = key.replace('_', ' ').replace('-', ' ').trim().split("\\s+");
      StringBuilder sb = new StringBuilder();

      for (String p : parts) {
         if (!p.isEmpty()) {
            if (sb.length() > 0) {
               sb.append(' ');
            }

            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
         }
      }

      return sb.length() == 0 ? key : sb.toString();
   }

   private static Field findField(Class<?> type, String name) {
      for (Class<?> c = type; c != null; c = c.getSuperclass()) {
         try {
            return c.getDeclaredField(name);
         } catch (NoSuchFieldException var4) {
         }
      }

      return null;
   }

   private static Supplier<Object> valueOf(Object owner, Field f) {
      return () -> {
         try {
            return f.get(owner);
         } catch (ReflectiveOperationException e) {
            return null;
         }
      };
   }

   private static Runnable onChangeFor(Object owner, Field f) {
      OnChange oc = f.getAnnotation(OnChange.class);
      if (oc == null) {
         return null;
      }

      Method m = findMethod(owner.getClass(), oc.value());
      if (m == null) {
         return null;
      }

      m.setAccessible(true);
      return () -> {
         try {
            m.invoke(owner);
         } catch (Exception e) {
            System.err.println("[PlayerAPI] config @OnChange hook '" + m.getName() + "' threw: " + e.getCause());
         }
      };
   }

   private static boolean categoryVisible(Object root, String methodName) {
      if (methodName != null && !methodName.isEmpty()) {
         Method m = findMethod(root.getClass(), methodName);
         if (m == null) {
            return true;
         }

         m.setAccessible(true);

         try {
            Object r = m.invoke(root);
            return !(r instanceof Boolean) || (Boolean)r;
         } catch (Exception e) {
            System.err.println("[PlayerAPI] config visibleWhen '" + methodName + "' threw: " + e.getCause());
            return true;
         }
      } else {
         return true;
      }
   }

   private static Method findMethod(Class<?> type, String name) {
      for (Class<?> c = type; c != null; c = c.getSuperclass()) {
         try {
            return c.getDeclaredMethod(name);
         } catch (NoSuchMethodException var4) {
         }
      }

      return null;
   }

   private static String searchText(ConfigOption opt, Field f) {
      StringBuilder sb = new StringBuilder(opt.name())
         .append(' ')
         .append(opt.desc())
         .append(' ')
         .append(opt.category())
         .append(' ')
         .append(opt.subcategory())
         .append(' ')
         .append(opt.group());
      SearchTags tags = f.getAnnotation(SearchTags.class);
      if (tags != null) {
         for (String t : tags.value()) {
            sb.append(' ').append(t);
         }
      }

      SinceVersion since = f.getAnnotation(SinceVersion.class);
      if (since != null) {
         sb.append(' ').append(since.value());
      }

      return sb.toString().toLowerCase(Locale.ROOT);
   }

   private static Editor editorFor(Object owner, Field f) {
      if (f.isAnnotationPresent(Toggle.class)) {
         return new BooleanEditor(owner, f);
      } else {
         Slider s = f.getAnnotation(Slider.class);
         if (s != null) {
            return new SliderEditor(owner, f, s.min(), s.max(), s.step());
         } else if (f.isAnnotationPresent(Dropdown.class) && f.getType().isEnum()) {
            return new EnumEditor(owner, f);
         } else if (f.isAnnotationPresent(TextField.class)) {
            return new TextEditor(owner, f);
         } else if (f.isAnnotationPresent(KeyBind.class)) {
            return new KeybindEditor(owner, f);
         } else if (f.isAnnotationPresent(ColorPicker.class)) {
            return new ColorEditor(owner, f);
         } else {
            Button b = f.getAnnotation(Button.class);
            if (b != null) {
               return new ButtonEditor(owner, f, b.text());
            } else {
               return f.isAnnotationPresent(InfoText.class) ? new InfoTextEditor() : ConfigEditors.tryCustom(owner, f);
            }
         }
      }
   }

   private static Object read(Object owner, Field f) {
      f.setAccessible(true);

      try {
         return f.get(owner);
      } catch (IllegalAccessException e) {
         return null;
      }
   }

   private static final class Bucket {
      final List<ConfigElement> elements = new ArrayList<>();
      private final Map<String, ConfigAccordionNode> groups = new LinkedHashMap<>();

      void add(String group, ConfigOptionNode node) {
         if (group != null && !group.isEmpty()) {
            ConfigAccordionNode acc = this.groups.get(group);
            if (acc == null) {
               acc = new ConfigAccordionNode(group, "", new ArrayList<>(), true);
               this.groups.put(group, acc);
               this.elements.add(acc);
            }

            acc.children().add(node);
         } else {
            this.elements.add(node);
         }
      }
   }

   private static final class FlatCat {
      final String name;
      final String desc;
      final int color;
      final ConfigProcessor.Bucket direct = new ConfigProcessor.Bucket();
      final Map<String, ConfigProcessor.Bucket> subs = new LinkedHashMap<>();

      FlatCat(String name, String desc, int color) {
         this.name = name;
         this.desc = desc;
         this.color = color;
      }

      void add(String subcategory, String group, ConfigOptionNode node) {
         this.bucket(subcategory).add(group, node);
      }

      void addElement(String subcategory, ConfigElement element) {
         this.bucket(subcategory).elements.add(element);
      }

      private ConfigProcessor.Bucket bucket(String subcategory) {
         return subcategory != null && !subcategory.isEmpty() ? this.subs.computeIfAbsent(subcategory, k -> new ConfigProcessor.Bucket()) : this.direct;
      }

      boolean isEmpty() {
         return this.direct.elements.isEmpty() && this.subs.isEmpty();
      }

      ConfigCategoryNode build() {
         List<ConfigSubCategory> subList = new ArrayList<>();

         for (Entry<String, ConfigProcessor.Bucket> e : this.subs.entrySet()) {
            subList.add(new ConfigSubCategory(e.getKey(), e.getValue().elements));
         }

         return new ConfigCategoryNode(this.name, this.desc, this.direct.elements, this.color, subList);
      }
   }
}
