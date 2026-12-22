package com.playerapi.config.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ConfigLayout {
   ConfigLayout.Category[] value();

   @Retention(RetentionPolicy.RUNTIME)
   @Target({})
   @interface Category {
      String name();

      int color() default 0;

      String desc() default "";
   }
}
