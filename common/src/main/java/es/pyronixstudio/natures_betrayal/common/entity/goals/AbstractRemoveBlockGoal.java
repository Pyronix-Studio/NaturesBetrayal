package es.pyronixstudio.natures_betrayal.common.entity.goals;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.pathfinder.Path;

import java.util.HashMap;
import java.util.Map;

public abstract class AbstractRemoveBlockGoal extends MoveToBlockGoal {
    protected final PathfinderMob removerMob;
    protected int ticksSinceReachedGoal;
    private final Map<Long, Long> unreachable = new HashMap<>();
    private static final int WAIT_AFTER_BLOCK_FOUND = 20;
    private static final int UNREACHABLE_COOLDOWN = 600;
    private static final int STOP_COOLDOWN = 100;

    public AbstractRemoveBlockGoal(PathfinderMob removerMob, double speedModifier, int horizontalRange, int verticalRange) {
        super(removerMob, speedModifier, horizontalRange, verticalRange);
        this.removerMob = removerMob;
    }

    protected abstract boolean isValidBlock(LevelReader level, BlockPos pos);

    protected abstract void tickDestroy(Level level, BlockPos pos, int ticksSinceReachedGoal);

    protected double getReachDistance() {
        return 1.14D;
    }

    protected boolean canGrief() {
        return this.removerMob.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    private boolean isBlacklisted(BlockPos pos) {
        Long expiry = this.unreachable.get(pos.asLong());
        if (expiry == null) {
            return false;
        }
        if (this.removerMob.level().getGameTime() >= expiry) {
            this.unreachable.remove(pos.asLong());
            return false;
        }
        return true;
    }

    private boolean canReachBlock() {
        Path path = this.removerMob.getNavigation().createPath(this.blockPos, 1);
        return path != null && path.canReach();
    }

    @Override
    public boolean canUse() {
        if (!this.canGrief()) {
            return false;
        } else if (this.nextStartTick > 0) {
            this.nextStartTick--;
            return false;
        } else if (this.findNearestBlock()) {
            this.nextStartTick = reducedTickDelay(WAIT_AFTER_BLOCK_FOUND);
            if (!this.canReachBlock()) {
                this.unreachable.put(this.blockPos.asLong(), this.removerMob.level().getGameTime() + UNREACHABLE_COOLDOWN);
                return false;
            }
            return true;
        } else {
            this.nextStartTick = this.nextStartTick(this.mob);
            return false;
        }
    }

    @Override
    public void start() {
        super.start();
        this.ticksSinceReachedGoal = 0;
    }

    @Override
    public void stop() {
        super.stop();
        this.ticksSinceReachedGoal = 0;
        this.nextStartTick = reducedTickDelay(STOP_COOLDOWN);
    }

    @Override
    protected BlockPos getMoveToTarget() {
        return this.blockPos;
    }

    @Override
    public double acceptedDistance() {
        return this.getReachDistance();
    }

    @Override
    public void tick() {
        super.tick();
        Level level = this.removerMob.level();
        if (level.isClientSide || !this.isReachedTarget()) {
            return;
        }

        if (!this.isValidBlock(level, this.blockPos)) {
            return;
        }

        this.tickDestroy(level, this.blockPos, this.ticksSinceReachedGoal);
        this.ticksSinceReachedGoal++;
    }

    @Override
    protected boolean isValidTarget(LevelReader level, BlockPos pos) {
        if (this.isBlacklisted(pos)) {
            return false;
        }
        ChunkAccess chunkAccess = level.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), ChunkStatus.FULL, false);
        return chunkAccess == null ? false : this.isValidBlock(level, pos);
    }
}