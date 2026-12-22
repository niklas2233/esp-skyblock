package com.playerapi.config.model;

import java.util.List;

public final class ConfigAccordionNode implements ConfigElement {
   private final String name;
   private final String desc;
   private final List<ConfigElement> children;
   private boolean expanded;

   public ConfigAccordionNode(String name, String desc, List<ConfigElement> children, boolean expanded) {
      this.name = name;
      this.desc = desc;
      this.children = children;
      this.expanded = expanded;
   }

   public String name() {
      return this.name;
   }

   public String desc() {
      return this.desc;
   }

   public List<ConfigElement> children() {
      return this.children;
   }

   public boolean expanded() {
      return this.expanded;
   }

   public void toggle() {
      this.expanded = !this.expanded;
   }
}
