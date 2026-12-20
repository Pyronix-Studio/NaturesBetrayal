package es.pyronixstudio.natures_betrayal.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.pathfinder.Path;

public final class GoalPaths {

    private GoalPaths() {
    }

    public static boolean isMounted(Mob mob) {
        return mob.isPassenger();
    }

    public static boolean canReachTarget(Mob mob, LivingEntity target) {
        Path path = mob.getNavigation().getPath();

        return path != null && path.canReach()
                && path.getTarget().distSqr(target.blockPosition()) <= 4;
    }

    public static boolean isNearTheEndNodePath(PathfinderMob mob, int distance){
        Path path = mob.getNavigation().getPath();
        if (path == null || path.getEndNode() == null) {
            return false;
        }
        BlockPos end = path.getEndNode().asBlockPos();
        double endDistance = mob.distanceToSqr(
                end.getX() + 0.5,
                end.getY(),
                end.getZ() + 0.5
        );
        return endDistance < (distance * distance);
    }
}
