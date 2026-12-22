package com.playerapi.nav;

import com.playerapi.WorldInfo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;

public final class PathFinder {
   private static final int[][] DIRS = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

   private PathFinder() {
   }

   public static List<BlockPos> find(BlockPos start, BlockPos goal, NavOptions o) {
      BlockPos s = snapToGround(start, o);
      BlockPos g = snapToGround(goal, o);
      if (s == null) {
         return null;
      }

      if (g == null) {
         g = goal;
      }

      BlockPos goalPos = g;
      Map<Long, Long> cameFrom = new HashMap<>();
      Map<Long, Double> gScore = new HashMap<>();
      Set<Long> closed = new HashSet<>();
      PriorityQueue<PathFinder.Node> open = new PriorityQueue<>();
      long sKey = s.asLong();
      gScore.put(sKey, 0.0);
      open.add(new PathFinder.Node(s, 0.0, heuristic(s, goalPos)));
      long bestKey = sKey;
      double bestH = heuristic(s, goalPos);
      int explored = 0;

      while (!open.isEmpty()) {
         PathFinder.Node cur = open.poll();
         long ck = cur.pos.asLong();
         if (!closed.contains(ck)) {
            closed.add(ck);
            explored++;
            double curH = heuristic(cur.pos, goalPos);
            if (curH < bestH) {
               bestH = curH;
               bestKey = ck;
            }

            if (cur.pos.getX() == goalPos.getX() && cur.pos.getZ() == goalPos.getZ() && Math.abs(cur.pos.getY() - goalPos.getY()) <= 1) {
               return smooth(reconstruct(cameFrom, ck, s), o);
            }

            if (explored >= o.maxSearchNodes) {
               break;
            }

            double curG = gScore.getOrDefault(ck, Double.MAX_VALUE);

            for (BlockPos nb : neighbours(cur.pos, o)) {
               long nk = nb.asLong();
               if (!closed.contains(nk)) {
                  double tentative = curG + moveCost(cur.pos, nb);
                  if (tentative < gScore.getOrDefault(nk, Double.MAX_VALUE)) {
                     cameFrom.put(nk, ck);
                     gScore.put(nk, tentative);
                     open.add(new PathFinder.Node(nb, tentative, tentative + heuristic(nb, goalPos)));
                  }
               }
            }
         }
      }

      return smooth(reconstruct(cameFrom, bestKey, s), o);
   }

   static boolean isNavigable(int x, int y, int z, NavOptions o) {
      if (!o.avoidHazards || !WorldInfo.isHazard(x, y, z) && !WorldInfo.isHazard(x, y - 1, z)) {
         return WorldInfo.isSafeToStand(x, y, z) ? true : o.allowSwim && WorldInfo.isWater(x, y, z) && !WorldInfo.isSolid(x, y + 1, z);
      } else {
         return false;
      }
   }

   private static BlockPos snapToGround(BlockPos p, NavOptions o) {
      int x = p.getX();
      int z = p.getZ();

      for (int dy = 0; dy <= o.maxDrop + 2; dy++) {
         if (isNavigable(x, p.getY() - dy, z, o)) {
            return new BlockPos(x, p.getY() - dy, z);
         }
      }

      for (int dy = 1; dy <= 2; dy++) {
         if (isNavigable(x, p.getY() + dy, z, o)) {
            return new BlockPos(x, p.getY() + dy, z);
         }
      }

      return null;
   }

   private static List<BlockPos> neighbours(BlockPos p, NavOptions o) {
      List<BlockPos> out = new ArrayList<>(8);
      int x = p.getX();
      int y = p.getY();
      int z = p.getZ();

      for (int[] d : DIRS) {
         boolean diag = d[0] != 0 && d[1] != 0;
         if (!diag || o.allowDiagonals) {
            int nx = x + d[0];
            int nz = z + d[1];
            if (!diag
               || WorldInfo.isPassable(x + d[0], y, z)
                  && WorldInfo.isPassable(x, y, z + d[1])
                  && WorldInfo.isPassable(x + d[0], y + 1, z)
                  && WorldInfo.isPassable(x, y + 1, z + d[1])) {
               Integer ty = landingY(nx, y, z, o);
               if (ty != null && (!diag || ty <= y) && (ty <= y || WorldInfo.isPassable(x, y + 2, z))) {
                  if (ty < y) {
                     boolean clear = true;

                     for (int yy = y; yy > ty; yy--) {
                        if (!WorldInfo.isPassable(nx, yy, nz)) {
                           clear = false;
                           break;
                        }
                     }

                     if (!clear) {
                        continue;
                     }
                  }

                  out.add(new BlockPos(nx, ty, nz));
               }
            }
         }
      }

      if (o.allowJump && o.allowJumpGaps && o.maxJumpGap >= 1) {
         for (int[] d : DIRS) {
            if (d[0] == 0 || d[1] == 0) {
               int mx = x + d[0];
               int mz = z + d[1];
               int lx = x + 2 * d[0];
               int lz = z + 2 * d[1];
               boolean midGap = landingY(mx, y, mz, o) == null && WorldInfo.isPassable(mx, y, mz) && WorldInfo.isPassable(mx, y + 1, mz);
               if (midGap) {
                  Integer lty = isNavigable(lx, y, lz, o) ? y : isNavigable(lx, y - 1, lz, o) ? y - 1 : null;
                  if (lty != null) {
                     boolean headClear = WorldInfo.isPassable(x, y + 1, z)
                        && WorldInfo.isPassable(x, y + 2, z)
                        && WorldInfo.isPassable(mx, y + 1, mz)
                        && WorldInfo.isPassable(mx, y + 2, mz)
                        && WorldInfo.isPassable(lx, lty + 1, lz)
                        && WorldInfo.isPassable(lx, lty + 2, lz);
                     if (headClear) {
                        out.add(new BlockPos(lx, lty, lz));
                     }
                  }
               }
            }
         }
      }

      return out;
   }

   private static Integer landingY(int x, int y, int z, NavOptions o) {
      if (isNavigable(x, y, z, o)) {
         return y;
      }

      if (o.allowJump && o.maxStepUp >= 1 && isNavigable(x, y + 1, z, o)) {
         return y + 1;
      }

      for (int ty = y - 1; ty >= y - o.maxDrop; ty--) {
         if (isNavigable(x, ty, z, o)) {
            return ty;
         }
      }

      return null;
   }

   private static double moveCost(BlockPos a, BlockPos b) {
      int dx = b.getX() - a.getX();
      int dz = b.getZ() - a.getZ();
      int dy = b.getY() - a.getY();
      double horiz = Math.sqrt(dx * dx + dz * dz);
      double jumpPenalty = horiz > 1.5 ? 0.6 : 0.0;
      double vert = dy > 0 ? 0.6 * dy : (dy < 0 ? 0.35 * -dy : 0.0);
      return horiz + jumpPenalty + vert;
   }

   private static double heuristic(BlockPos a, BlockPos goal) {
      double dxa = Math.abs(goal.getX() - a.getX());
      double dza = Math.abs(goal.getZ() - a.getZ());
      double octile = dxa + dza - 0.586 * Math.min(dxa, dza);
      return octile + Math.abs(goal.getY() - a.getY()) * 0.5;
   }

   private static List<BlockPos> reconstruct(Map<Long, Long> cameFrom, long endKey, BlockPos start) {
      List<BlockPos> path = new ArrayList<>();
      long k = endKey;

      while (true) {
         path.add(BlockPos.of(k));
         Long prev = cameFrom.get(k);
         if (prev == null) {
            Collections.reverse(path);
            if (path.isEmpty()) {
               path.add(start);
            }

            return path;
         }

         k = prev;
      }
   }

   private static List<BlockPos> smooth(List<BlockPos> path, NavOptions o) {
      if (o.smooth && path.size() >= 3) {
         List<BlockPos> out = new ArrayList<>();
         int i = 0;
         out.add(path.get(0));

         while (i < path.size() - 1) {
            int j = path.size() - 1;

            while (j > i + 1 && !straightWalkable(path.get(i), path.get(j), o)) {
               j--;
            }

            out.add(path.get(j));
            i = j;
         }

         return out;
      } else {
         return path;
      }
   }

   private static boolean straightWalkable(BlockPos a, BlockPos b, NavOptions o) {
      int dx = b.getX() - a.getX();
      int dz = b.getZ() - a.getZ();
      int dy = b.getY() - a.getY();
      int steps = Math.max(1, (int)Math.ceil(Math.sqrt(dx * dx + dz * dz) * 2.0));

      for (int s = 1; s < steps; s++) {
         double t = (double)s / steps;
         int bx = (int)Math.floor(a.getX() + dx * t + 0.5);
         int bz = (int)Math.floor(a.getZ() + dz * t + 0.5);
         int by = (int)Math.round(a.getY() + dy * t);
         if (!isNavigable(bx, by, bz, o) && !isNavigable(bx, by + 1, bz, o) && !isNavigable(bx, by - 1, bz, o)) {
            return false;
         }
      }

      return true;
   }

   private static final class Node implements Comparable<PathFinder.Node> {
      final BlockPos pos;
      final double g;
      final double f;

      Node(BlockPos pos, double g, double f) {
         this.pos = pos;
         this.g = g;
         this.f = f;
      }

      public int compareTo(PathFinder.Node other) {
         return Double.compare(this.f, other.f);
      }
   }
}
