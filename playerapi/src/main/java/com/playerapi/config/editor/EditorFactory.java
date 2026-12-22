package com.playerapi.config.editor;

import java.lang.reflect.Field;

@FunctionalInterface
public interface EditorFactory {
   Editor create(Object var1, Field var2);
}
