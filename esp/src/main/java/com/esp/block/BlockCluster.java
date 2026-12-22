package com.esp.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class BlockCluster {
   public final BlockPos centroid;
   public final Vec3 exactCenter;
   public final int size;
   public final double distanceToPlayer;

   public BlockCluster(List<BlockPos> members, Vec3 playerPos) {
      this.size = members.size();
      double sx = 0.0;
      double sy = 0.0;
      double sz = 0.0;

      for (BlockPos p : members) {
         sx += p.getX() + 0.5;
         sy += p.getY() + 0.5;
         sz += p.getZ() + 0.5;
      }

      double cx = sx / this.size;
      double cy = sy / this.size;
      double cz = sz / this.size;
      this.exactCenter = new Vec3(cx, cy, cz);
      this.centroid = new BlockPos((int)Math.floor(cx), (int)Math.floor(cy), (int)Math.floor(cz));
      this.distanceToPlayer = this.exactCenter.distanceTo(playerPos);
   }

   @Override
   public String toString() {
      return String.format("BlockCluster{size=%d, centroid=%s, dist=%.1f}", this.size, this.centroid, this.distanceToPlayer);
   }
}
