package com.playerapi.nav;

import com.playerapi.LookActions;
import com.playerapi.MovementActions;
import com.playerapi.PlayerAPIEvents;
import com.playerapi.PlayerInfo;
import com.playerapi.WorldInfo;
import com.playerapi.util.MathUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class Navigator {
   private static NavOptions opts = NavOptions.defaults();
   private static NavState state = NavState.IDLE;
   private static Vec3 target;
   private static Runnable onArrive;
   private static Runnable onFail;
   private static List<Vec3> pathPoints;
   private static int pathIndex;
   private static BlockPos goalBlock;
   private static int repathAttempts;
   private static int softRepathTimer;
   private static final int MAX_REPATHS = 3;
   private static int followEntityId = -1;
   private static double followWithin;
   private static int followRepathTimer;
   private static List<Vec3> route;
   private static int routeIndex;
   private static double lastDistToTarget = Double.MAX_VALUE;
   private static int noProgressTicks = 0;

   private Navigator() {
   }

   public static void setOptions(NavOptions options) {
      if (options != null) {
         opts = options;
      }
   }

   public static NavOptions getOptions() {
      return opts;
   }

   public static NavState getState() {
      return state;
   }

   public static boolean isNavigating() {
      return state == NavState.WALKING || state == NavState.PATHING || state == NavState.STUCK;
   }

   public static List<Vec3> getPath() {
      return pathPoints == null ? List.of() : List.copyOf(pathPoints);
   }

   public static double remainingDistance() {
      return target == null ? 0.0 : MathUtil.distance(PlayerInfo.getX(), PlayerInfo.getY(), PlayerInfo.getZ(), target.x, target.y, target.z);
   }

   public static boolean moveToward(double x, double y, double z) {
      if (PlayerInfo.getName().isEmpty()) {
         return false;
      }

      double px = PlayerInfo.getX();
      double py = PlayerInfo.getY();
      double pz = PlayerInfo.getZ();
      float targetYaw = MathUtil.yawTo(px, pz, x, z);
      float newYaw = opts.turnRate > 0.0F ? MathUtil.approachAngle(PlayerInfo.getYaw(), targetYaw, opts.turnRate) : MathUtil.wrapDegrees(targetYaw);
      LookActions.setYaw(newYaw);
      LookActions.setPitch(MathUtil.clampPitch(MathUtil.approachAngle(PlayerInfo.getPitch(), 0.0F, Math.max(3.0F, opts.turnRate))));
      MovementActions.setActive(true);
      MovementActions.pressKey("forward");
      if (opts.sneak) {
         MovementActions.pressKey("sneak");
      } else {
         MovementActions.releaseKey("sneak");
      }

      if (opts.sprint && !opts.sneak) {
         MovementActions.pressKey("sprint");
      } else {
         MovementActions.releaseKey("sprint");
      }

      boolean submerged = PlayerInfo.isSubmergedInWater();
      boolean onGround = PlayerInfo.isOnGround();
      boolean stepUp = y - py > 0.5 && onGround;
      double vx = PlayerInfo.getVelocityX();
      double vz = PlayerInfo.getVelocityZ();
      boolean blocked = vx * vx + vz * vz < 0.0016;
      boolean obstacle = onGround && blocked && obstacleAhead(px, py, pz, x, z);
      boolean jump = submerged || opts.allowJump && (stepUp || obstacle);
      if (jump) {
         MovementActions.pressKey("jump");
      } else {
         MovementActions.releaseKey("jump");
      }

      double h = MathUtil.horizontalDistance(px, pz, x, z);
      return h <= opts.arrivalRadius && Math.abs(y - py) <= 1.5;
   }

   private static boolean obstacleAhead(double px, double py, double pz, double tx, double tz) {
      double dx = tx - px;
      double dz = tz - pz;
      double len = Math.sqrt(dx * dx + dz * dz);
      if (len < 0.001) {
         return false;
      }

      int fx = (int)Math.floor(px + dx / len * 0.75);
      int fz = (int)Math.floor(pz + dz / len * 0.75);
      int fy = (int)Math.floor(py);
      return WorldInfo.isSolid(fx, fy, fz) && !WorldInfo.isSolid(fx, fy + 1, fz) && !WorldInfo.isSolid(fx, fy + 2, fz);
   }

   public static void walkStraight(double x, double y, double z, Runnable onArrive, Runnable onFail) {
      resetModes();
      target = new Vec3(x, y, z);
      Navigator.onArrive = onArrive;
      Navigator.onFail = onFail;
      lastDistToTarget = Double.MAX_VALUE;
      noProgressTicks = 0;
      state = NavState.WALKING;
      MovementActions.setActive(true);
   }

   public static void walkTo(double x, double y, double z, Runnable onArrive, Runnable onFail) {
      resetModes();
      Navigator.onArrive = onArrive;
      Navigator.onFail = onFail;
      goalBlock = BlockPos.containing(x, y, z);
      repathAttempts = 0;
      state = NavState.PATHING;
      List<BlockPos> blocks = PathFinder.find(playerBlock(), goalBlock, opts);
      if (blocks != null && !blocks.isEmpty()) {
         pathPoints = densifyLine(blocks);
         pathIndex = 0;
         softRepathTimer = opts.repathInterval;
         lastDistToTarget = Double.MAX_VALUE;
         noProgressTicks = 0;
         state = NavState.WALKING;
         MovementActions.setActive(true);
      } else {
         fail();
      }
   }

   public static void walkTo(double x, double y, double z) {
      walkTo(x, y, z, null, null);
   }

   private static List<Vec3> densifyLine(List<BlockPos> blocks) {
      List<Vec3> pts = new ArrayList<>();
      if (blocks != null && !blocks.isEmpty()) {
         double spacing = opts.nodeSpacing > 0.0 ? opts.nodeSpacing : 1.4;
         pts.add(center(blocks.get(0)));

         for (int i = 1; i < blocks.size(); i++) {
            Vec3 a = center(blocks.get(i - 1));
            Vec3 b = center(blocks.get(i));
            int steps = Math.max(1, (int)Math.round(a.distanceTo(b) / spacing));

            for (int s = 1; s <= steps; s++) {
               double t = (double)s / steps;
               pts.add(new Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t));
            }
         }

         return pts;
      } else {
         return pts;
      }
   }

   private static Vec3 center(BlockPos b) {
      return new Vec3(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
   }

   public static void follow(int entityId, double keepWithin, Runnable onLost) {
      resetModes();
      followEntityId = entityId;
      followWithin = keepWithin;
      followRepathTimer = 0;
      onArrive = null;
      onFail = onLost;
      state = NavState.WALKING;
      MovementActions.setActive(true);
   }

   public static void follow(int entityId, double keepWithin) {
      follow(entityId, keepWithin, null);
   }

   public static void followPath(List<Vec3> points, Runnable onDone, Runnable onFail) {
      if (points != null && !points.isEmpty()) {
         resetModes();
         route = new ArrayList<>(points);
         routeIndex = 0;
         onArrive = onDone;
         Navigator.onFail = onFail;
         lastDistToTarget = Double.MAX_VALUE;
         noProgressTicks = 0;
         state = NavState.WALKING;
         MovementActions.setActive(true);
      } else {
         Navigator.onFail = onFail;
         fail();
      }
   }

   public static void stop() {
      deactivate();
      state = NavState.IDLE;
      target = null;
      resetModes();
      onArrive = null;
      onFail = null;
   }

   private static void tick() {
      if (state == NavState.WALKING) {
         if (PlayerInfo.getName().isEmpty()) {
            fail();
         } else {
            if (followEntityId >= 0) {
               executeFollow();
            } else if (route != null) {
               executeRoute();
            } else if (pathPoints != null) {
               executePath();
            } else if (target != null) {
               executeStraight();
            }
         }
      }
   }

   private static void executeFollow() {
      Vec3 ep = WorldInfo.getEntityPos(followEntityId);
      if (ep == null) {
         fail();
      } else {
         double d = MathUtil.distance(PlayerInfo.getX(), PlayerInfo.getY(), PlayerInfo.getZ(), ep.x, ep.y, ep.z);
         if (d <= followWithin) {
            releaseKeys();
            pathPoints = null;
         } else {
            if (pathPoints == null || --followRepathTimer <= 0) {
               pathPoints = densifyLine(PathFinder.find(playerBlock(), BlockPos.containing(ep.x, ep.y, ep.z), opts));
               pathIndex = 0;
               followRepathTimer = 10;
               if (pathPoints.isEmpty()) {
                  releaseKeys();
                  pathPoints = null;
                  return;
               }
            }

            walkCurrentNode();
         }
      }
   }

   private static void executeRoute() {
      Vec3 pt = route.get(Math.min(routeIndex, route.size() - 1));
      if (moveToward(pt.x, pt.y, pt.z)) {
         routeIndex++;
         noProgressTicks = 0;
         lastDistToTarget = Double.MAX_VALUE;
         if (routeIndex >= route.size()) {
            arrive();
         }
      } else {
         double d = MathUtil.horizontalDistance(PlayerInfo.getX(), PlayerInfo.getZ(), pt.x, pt.z);
         if (lastDistToTarget - d < opts.stuckEpsilon) {
            noProgressTicks++;
         } else {
            noProgressTicks = 0;
         }

         lastDistToTarget = d;
         if (noProgressTicks >= opts.stuckTicks) {
            fail();
         }
      }
   }

   private static void walkCurrentNode() {
      double px = PlayerInfo.getX();
      double py = PlayerInfo.getY();
      double pz = PlayerInfo.getZ();
      Vec3 node = pathPoints.get(Math.min(pathIndex, pathPoints.size() - 1));
      moveToward(node.x, node.y, node.z);
      if (MathUtil.horizontalDistance(px, pz, node.x, node.z) <= Math.max(opts.arrivalRadius, 0.8) && Math.abs(node.y - py) <= 1.5) {
         pathIndex++;
         if (pathIndex >= pathPoints.size()) {
            pathPoints = null;
         }
      }
   }

   private static void executeStraight() {
      if (moveToward(target.x, target.y, target.z)) {
         arrive();
      } else {
         double d = MathUtil.horizontalDistance(PlayerInfo.getX(), PlayerInfo.getZ(), target.x, target.z);
         if (lastDistToTarget - d < opts.stuckEpsilon) {
            noProgressTicks++;
         } else {
            noProgressTicks = 0;
         }

         lastDistToTarget = d;
         if (noProgressTicks >= opts.stuckTicks) {
            fail();
         }
      }
   }

   private static void executePath() {
      if (opts.repathInterval > 0 && --softRepathTimer <= 0) {
         softRepathTimer = opts.repathInterval;
         softRepath();
      }

      double px = PlayerInfo.getX();
      double py = PlayerInfo.getY();
      double pz = PlayerInfo.getZ();
      Vec3 node = pathPoints.get(Math.min(pathIndex, pathPoints.size() - 1));
      double nx = node.x;
      double ny = node.y;
      double nz = node.z;
      moveToward(nx, ny, nz);
      double h = MathUtil.horizontalDistance(px, pz, nx, nz);
      boolean lastNode = pathIndex >= pathPoints.size() - 1;
      double reach = lastNode ? opts.arrivalRadius : Math.max(opts.arrivalRadius, 0.8);
      if (h <= reach && Math.abs(ny - py) <= 1.5) {
         pathIndex++;
         noProgressTicks = 0;
         lastDistToTarget = Double.MAX_VALUE;
         if (pathIndex >= pathPoints.size()) {
            double gd = MathUtil.horizontalDistance(px, pz, goalBlock.getX() + 0.5, goalBlock.getZ() + 0.5);
            if (gd <= opts.arrivalRadius + 1.0) {
               arrive();
            } else {
               repath();
            }
         }
      } else {
         if (lastDistToTarget - h < opts.stuckEpsilon) {
            noProgressTicks++;
         } else {
            noProgressTicks = 0;
         }

         lastDistToTarget = h;
         if (noProgressTicks >= opts.stuckTicks) {
            repath();
         }
      }
   }

   private static void softRepath() {
      List<BlockPos> blocks = PathFinder.find(playerBlock(), goalBlock, opts);
      if (blocks != null && !blocks.isEmpty()) {
         pathPoints = densifyLine(blocks);
         pathIndex = 0;
         noProgressTicks = 0;
         lastDistToTarget = Double.MAX_VALUE;
      }
   }

   private static void repath() {
      if (opts.repathOnStuck && repathAttempts < 3) {
         repathAttempts++;
         List<BlockPos> blocks = PathFinder.find(playerBlock(), goalBlock, opts);
         if (blocks != null && !blocks.isEmpty()) {
            pathPoints = densifyLine(blocks);
            pathIndex = 0;
            noProgressTicks = 0;
            lastDistToTarget = Double.MAX_VALUE;
         } else {
            fail();
         }
      } else {
         fail();
      }
   }

   private static BlockPos playerBlock() {
      return BlockPos.containing(PlayerInfo.getX(), PlayerInfo.getY(), PlayerInfo.getZ());
   }

   private static void resetModes() {
      target = null;
      pathPoints = null;
      goalBlock = null;
      pathIndex = 0;
      repathAttempts = 0;
      followEntityId = -1;
      followRepathTimer = 0;
      route = null;
      routeIndex = 0;
   }

   private static void arrive() {
      deactivate();
      state = NavState.ARRIVED;
      Runnable cb = onArrive;
      target = null;
      resetModes();
      onArrive = null;
      onFail = null;
      if (cb != null) {
         cb.run();
      }
   }

   private static void fail() {
      deactivate();
      state = NavState.FAILED;
      Runnable cb = onFail;
      target = null;
      resetModes();
      onArrive = null;
      onFail = null;
      if (cb != null) {
         cb.run();
      }
   }

   private static void deactivate() {
      releaseKeys();
      MovementActions.setActive(false);
   }

   private static void releaseKeys() {
      MovementActions.releaseKey("forward");
      MovementActions.releaseKey("jump");
      MovementActions.releaseKey("sprint");
      MovementActions.releaseKey("sneak");
   }

   static {
      PlayerAPIEvents.TICK.register(Navigator::tick);
      PlayerAPIEvents.WORLD_LEAVE.register(Navigator::stop);
   }
}
