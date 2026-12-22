package com.playerapi.config.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ConfigList {
   String category();

   String subcategory() default "";

   String group() default "";

   String nameField() default "name";

   String itemLabel() default "Item";

   String addLabel() default "+ Add";

   String removeLabel() default "× Remove";

   String visibleWhen() default "";
}
