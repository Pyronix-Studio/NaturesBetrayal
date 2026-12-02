package es.pyronixstudio.natures_betrayal.common.entity.goals;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.Path;

import java.util.EnumSet;

public abstract class MoveToNearBlock extends Goal {
    private static final int GIVE_UP_TICKS = 1200;
    private static final int STAY_TICKS = 1200;
    private static final int INTERVAL_TICKS = 200;
    protected final PathfinderMob mob;
    public final double speedModifier;
    /**
     * Controls task execution delay
     */
    protected int nextStartTick;
    protected int tryTicks;
    private int maxStayTicks;
    /**
     * Block to move to
     */
    protected BlockPos blockPos = BlockPos.ZERO;
    /**
     * Position next to the block (one above it, in the air) where the mob will stand
     */
    protected BlockPos standPos = BlockPos.ZERO;
    private boolean reachedTarget;
    private final int searchRange;
    private final int verticalSearchRange;
    protected int verticalSearchStart;

    public MoveToNearBlock(PathfinderMob mob, double speedModifier, int searchRange) {
        this(mob, speedModifier, searchRange, 1);
    }

    public MoveToNearBlock(PathfinderMob mob, double speedModifier, int searchRange, int verticalSearchRange) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.searchRange = searchRange;
        this.verticalSearchStart = 0;
        this.verticalSearchRange = verticalSearchRange;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (this.nextStartTick > 0) {
            this.nextStartTick--;
            return false;
        } else {
            this.nextStartTick = this.nextStartTick(this.mob);
            return this.findNearestBlock();
        }
    }

    protected int nextStartTick(PathfinderMob creature) {
        return reducedTickDelay(200 + creature.getRandom().nextInt(200));
    }

    @Override
    public boolean canContinueToUse() {
        return this.tryTicks >= -this.maxStayTicks && this.tryTicks <= 1200 && this.isValidTarget(this.mob.level(), this.blockPos);
    }

    @Override
    public void start() {
        this.blockPos = this.blockPos.immutable();
        this.reachedTarget = false;

        BlockPos found = this.findStandPos();
        if (found != null) {
            this.standPos = found;
        } else {
            double dx = this.mob.getX() - (this.blockPos.getX() + 0.5);
            double dz = this.mob.getZ() - (this.blockPos.getZ() + 0.5);
            Direction side;
            if (Math.abs(dx) > Math.abs(dz)) {
                side = dx > 0 ? Direction.EAST : Direction.WEST;
            } else {
                side = dz > 0 ? Direction.SOUTH : Direction.NORTH;
            }
            BlockPos fb = this.blockPos.relative(side);
            this.standPos = new BlockPos(fb.getX(), this.mob.blockPosition().getY(), fb.getZ());
        }

        this.moveMobToBlock();
        this.tryTicks = 0;
        this.maxStayTicks = this.mob.getRandom().nextInt(this.mob.getRandom().nextInt(1200) + 1200) + 1200;
    }

    @Override
    public void stop() {
        this.mob.getNavigation().stop();
    }

    protected BlockPos findStandPos() {
        int[] yOffsets = {1, 0, -1};
        BlockPos best = null;
        int bestNodes = Integer.MAX_VALUE;

        for (int yOffset : yOffsets) {
            BlockPos base = this.blockPos.offset(0, yOffset, 0);
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockPos candidate = base.relative(dir);
                if (!this.canStandAt(candidate)) {
                    continue;
                }
                Path path = this.mob.getNavigation().createPath(candidate, 0);
                if (path != null && path.canReach() && path.getNodeCount() < bestNodes) {
                    bestNodes = path.getNodeCount();
                    best = candidate;
                }
            }
        }
        return best;
    }

    protected boolean canStandAt(BlockPos pos) {
        LevelReader level = this.mob.level();
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
                && !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty();
    }

    protected void moveMobToBlock() {
        BlockPos target = this.getMoveToTarget();
        this.mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, this.speedModifier);
    }

    public double acceptedDistance() {
        return 1.0;
    }

    protected BlockPos getMoveToTarget() {
        return this.standPos;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    protected boolean isNearStandPos() {
        BlockPos target = this.getMoveToTarget();
        double dx = this.mob.getX() - (target.getX() + 0.5);
        double dz = this.mob.getZ() - (target.getZ() + 0.5);
        double dy = this.mob.getY() - target.getY();
        double range = this.acceptedDistance();
        return dx * dx + dz * dz <= range * range && Math.abs(dy) < 1.0;
    }

    @Override
    public void tick() {
        BlockPos target = this.getMoveToTarget();
        if (!this.isNearStandPos()) {
            this.reachedTarget = false;
            this.tryTicks++;
            if (this.shouldRecalculatePath()) {
                this.mob.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, this.speedModifier);
            }
        } else {
            this.reachedTarget = true;
            this.mob.getNavigation().stop();
            this.tryTicks--;
        }
    }

    public boolean shouldRecalculatePath() {
        return this.tryTicks % 40 == 0;
    }

    protected boolean isReachedTarget() {
        return this.reachedTarget;
    }

    /**
     * Searches and sets new destination block and returns true if a suitable block (specified in {@link #isValidTarget(net.minecraft.world.level.LevelReader, net.minecraft.core.BlockPos)}) can be found.
     */
    protected boolean findNearestBlock() {
        BlockPos blockPos = this.mob.blockPosition();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int k = this.verticalSearchStart; k <= this.verticalSearchRange; k = k > 0 ? -k : 1 - k) {
            for (int l = 0; l < this.searchRange; l++) {
                for (int m = 0; m <= l; m = m > 0 ? -m : 1 - m) {
                    for (int n = m < l && m > -l ? l : 0; n <= l; n = n > 0 ? -n : 1 - n) {
                        mutableBlockPos.setWithOffset(blockPos, m, k - 1, n);
                        if (this.mob.isWithinRestriction(mutableBlockPos) && this.isValidTarget(this.mob.level(), mutableBlockPos)) {
                            this.blockPos = mutableBlockPos;
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * Return {@code true} to set given position as destination
     */
    protected abstract boolean isValidTarget(LevelReader level, BlockPos pos);
}