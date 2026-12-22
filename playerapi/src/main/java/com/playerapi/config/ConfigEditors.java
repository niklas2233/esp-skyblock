package com.playerapi.config;

import com.playerapi.config.editor.Editor;
import com.playerapi.config.editor.EditorFactory;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

public final class ConfigEditors {
   private static final Map<Class<? extends Annotation>, EditorFactory> FACTORIES = new ConcurrentHashMap<>();

   private ConfigEditors() {
   }

   public static void register(Class<? extends Annotation> annotation, EditorFactory factory) {
      FACTORIES.put(annotation, factory);
   }

   public static boolean has(Class<? extends Annotation> annotation) {
      return FACTORIES.containsKey(annotation);
   }

   static Editor tryCustom(Object owner, Field field) {
      for (Entry<Class<? extends Annotation>, EditorFactory> e : FACTORIES.entrySet()) {
         if (field.isAnnotationPresent(e.getKey())) {
            Editor editor = e.getValue().create(owner, field);
            if (editor != null) {
               return editor;
            }
         }
      }

      return null;
   }
}
