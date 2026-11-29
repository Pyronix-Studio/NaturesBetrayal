package es.pyronixstudio.natures_betrayal.common.entity.custom_phantom;

import es.pyronixstudio.natures_betrayal.common.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.FlyNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;

public class PhantomNodeEvaluator extends FlyNodeEvaluator {

    private final BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
    private int headroom = 1;

    @Override
    public void prepare(PathNavigationRegion level, Mob mob) {
        super.prepare(level, mob);
        this.headroom = PhantomLanding.headroomBlocks(mob);
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z) {
        PathType type = super.getPathType(context, x, y, z);
        if (this.mob.getPathfindingMalus(type) < 0.0F) {
            return type;
        }
        for (int dy = 1; dy < this.headroom; dy++) {
            if (BlockUtils.isSolid(context.level(), this.probe.set(x, y + dy, z))) {
                return PathType.BLOCKED;
            }
        }
        return type;
    }
}
