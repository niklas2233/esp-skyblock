package com.esp.block;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class GemstoneTypes {
   public static final List<GemstoneTypes.Type> ALL = List.of(
      new GemstoneTypes.Type("Ruby", 16726072, (Block)Blocks.STAINED_GLASS.pick(DyeColor.RED), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.RED)),
      new GemstoneTypes.Type("Amber", 16747520, (Block)Blocks.STAINED_GLASS.pick(DyeColor.ORANGE), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.ORANGE)),
      new GemstoneTypes.Type(
         "Sapphire", 4178431, (Block)Blocks.STAINED_GLASS.pick(DyeColor.LIGHT_BLUE), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.LIGHT_BLUE)
      ),
      new GemstoneTypes.Type("Jade", 8191807, (Block)Blocks.STAINED_GLASS.pick(DyeColor.LIME), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.LIME)),
      new GemstoneTypes.Type("Amethyst", 11616255, (Block)Blocks.STAINED_GLASS.pick(DyeColor.PURPLE), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.PURPLE)),
      new GemstoneTypes.Type("Topaz", 16769280, (Block)Blocks.STAINED_GLASS.pick(DyeColor.YELLOW), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.YELLOW)),
      new GemstoneTypes.Type("Jasper", 16728020, (Block)Blocks.STAINED_GLASS.pick(DyeColor.MAGENTA), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.MAGENTA)),
      new GemstoneTypes.Type("Opal", 16777215, (Block)Blocks.STAINED_GLASS.pick(DyeColor.WHITE), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.WHITE)),
      new GemstoneTypes.Type("Onyx", 3815994, (Block)Blocks.STAINED_GLASS.pick(DyeColor.BLACK), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.BLACK)),
      new GemstoneTypes.Type("Aquamarine", 4152575, (Block)Blocks.STAINED_GLASS.pick(DyeColor.BLUE), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.BLUE)),
      new GemstoneTypes.Type("Citrine", 10251056, (Block)Blocks.STAINED_GLASS.pick(DyeColor.BROWN), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.BROWN)),
      new GemstoneTypes.Type("Peridot", 4194135, (Block)Blocks.STAINED_GLASS.pick(DyeColor.GREEN), (Block)Blocks.STAINED_GLASS_PANE.pick(DyeColor.GREEN))
   );
   private static final Map<Block, GemstoneTypes.Type> BY_BLOCK = new HashMap<>();

   private GemstoneTypes() {
   }

   public static GemstoneTypes.Type byName(String name) {
      if (name == null) {
         return null;
      }

      for (GemstoneTypes.Type t : ALL) {
         if (t.name().equalsIgnoreCase(name)) {
            return t;
         }
      }

      return null;
   }

   public static GemstoneTypes.Type byBlock(Block block) {
      return BY_BLOCK.get(block);
   }

   static {
      for (GemstoneTypes.Type t : ALL) {
         BY_BLOCK.put(t.glass(), t);
         BY_BLOCK.put(t.pane(), t);
      }
   }

   public record Type(String name, int color, Block glass, Block pane) {
   }
}
