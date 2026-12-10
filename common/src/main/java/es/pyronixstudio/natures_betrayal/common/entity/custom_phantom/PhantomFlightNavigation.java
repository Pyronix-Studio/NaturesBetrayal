package es.pyronixstudio.natures_betrayal.common.entity.custom_phantom;

import es.pyronixstudio.natures_betrayal.common.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class PhantomFlightNavigation extends PathNavigation {

    private static final int MAX_VISITED = 4096;
    private static final float SEARCH_RANGE = 160.0F;
    private static final int MAX_LANDING_RISE = 6;
    private static final int MAX_LANDING_RADIUS = 3;
    private static final int MAX_BYPASS_RADIUS = 24;
    private static final int MAX_ESCAPE_RADIUS = 10;
    private static final int MAX_ESCAPE_RISE = 8;
    private static final int MAX_RETREAT_STEPS = 4;

    @Nullable
    private BlockPos lastBlocked;
    @Nullable
    private BlockPos flightBlocker;

    public PhantomFlightNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        PhantomNodeEvaluator evaluator = new PhantomNodeEvaluator();
        this.nodeEvaluator = evaluator;
        evaluator.setCanPassDoors(true);
        evaluator.setCanFloat(true);
        return new PathFinder(evaluator, Math.max(maxVisitedNodes, MAX_VISITED));
    }

    public Path pathTo(Set<BlockPos> targets) {
        if (this.getTargetPos() == null) {
            this.path = null;
        }
        return this.createPath(new HashSet<>(targets), 8, false, 0, SEARCH_RANGE);
    }

    public Path directPath(BlockPos waypoint) {
        return new Path(List.of(new Node(waypoint.getX(), waypoint.getY(), waypoint.getZ())),
                waypoint, true);
    }

    @Nullable
    public BlockPos consumeFlightBlocker() {
        BlockPos pos = this.flightBlocker;
        this.flightBlocker = null;
        return pos;
    }

    @Override
    protected Vec3 getTempMobPos() {
        return this.mob.position();
    }

    @Override
    protected boolean canUpdatePath() {
        return true;
    }

    @Override
    protected boolean canMoveDirectly(Vec3 from, Vec3 to) {
        if (!isClearForMovementBetween(this.mob, from, to, true)) {
            return false;
        }
        double lift = PhantomLanding.headroomBlocks(this.mob) - 0.5D;
        Vec3 start = from.add(0.0D, lift, 0.0D);
        Vec3 end = to.add(0.0D, lift, 0.0D);
        return this.level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, this.mob)).getType() == HitResult.Type.MISS;
    }

    @Override
    protected void doStuckDetection(Vec3 pos) {
    }

    @Override
    public boolean isStableDestination(BlockPos pos) {
        return this.clearForRider(pos);
    }

    @Override
    public void tick() {
        ++this.tick;
        if (this.hasDelayedRecomputation) {
            this.recomputePath();
        }
        if (this.isDone()) {
            return;
        }
        this.followThePath();
        DebugPackets.sendPathFindingPacket(this.level, this.mob, this.path, this.maxDistanceToWaypoint);
        if (this.isDone()) {
            return;
        }
        Vec3 next = this.path.getNextEntityPos(this.mob);
        if (!this.canFollow(this.mob.position(), next)) {
            this.flightBlocker = this.lastBlocked == null
                    ? BlockPos.containing(next).immutable() : this.lastBlocked;
            PhantomDebug.log(this.mob, "STOP_SEGMENT", "next=%s idx=%d pathNodes=%d blocker=%s",
                    PhantomDebug.vec(next), this.path.getNextNodeIndex(), this.path.getNodeCount(),
                    PhantomDebug.pos(this.flightBlocker));
            this.stop();
            if (this.mob.getMoveControl() instanceof PhantomFlyMoveControl control) {
                control.stop();
            }
            return;
        }
        this.mob.getMoveControl().setWantedPosition(next.x, next.y, next.z, this.speedModifier);
    }

    public boolean canFollow(Vec3 from, Vec3 to) {
        return this.canFollow(from, to, true);
    }

    private boolean canFollow(Vec3 from, Vec3 to, boolean log) {
        int steps = Math.max(1, Mth.ceil(from.distanceTo(to) / 0.25D));
        for (int i = 0; i <= steps; i++) {
            Vec3 sample = from.lerp(to, i / (double) steps);
            if (!PhantomLanding.fitsAt(this.level, this.mob, sample)) {
                if (log) {
                    AABB box = PhantomLanding.riderBoxAt(this.mob, sample);
                    this.lastBlocked = PhantomDebug.firstSolid(this.level, box);
                    PhantomDebug.log(this.mob, "BLOCKED",
                            "sample=%s box=[%s] solid=%s headroom=%d pax=%s",
                            PhantomDebug.vec(sample), box,
                            PhantomDebug.pos(this.lastBlocked),
                            PhantomLanding.headroomBlocks(this.mob),
                            this.mob.getFirstPassenger() == null ? "none"
                                    : this.mob.getFirstPassenger().getType().toString());
                }
                return false;
            }
        }
        return true;
    }

    public boolean trimToRiderLimit(Path path) {
        if (path == null || path.getNodeCount() == 0) {
            return false;
        }
        Vec3 current = this.mob.position();
        int safeCount = 0;
        for (int i = 0; i < path.getNodeCount(); i++) {
            Vec3 next = path.getEntityPosAtNode(this.mob, i);
            if (!this.canFollow(current, next)) {
                break;
            }
            current = next;
            safeCount = i + 1;
        }
        if (PhantomDebug.ENABLED) {
            Node firstUnsafe = safeCount < path.getNodeCount() ? path.getNode(safeCount) : null;
            PhantomDebug.log(this.mob, "TRIM", "nodes=%d safe=%d firstUnsafe=%s",
                    path.getNodeCount(), safeCount,
                    firstUnsafe == null ? "-" : PhantomDebug.pos(firstUnsafe.asBlockPos()));
        }
        if (safeCount == 0) {
            return false;
        }
        if (safeCount < path.getNodeCount()) {
            path.truncateNodes(safeCount);
        }
        return true;
    }

    @Nullable
    public BlockPos findLandingTarget(BlockPos from) {
        int top = Math.min(from.getY() + MAX_LANDING_RISE, this.level.getMaxBuildHeight() - 2);
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int y = from.getY(); y <= top; y++) {
            for (int r = 0; r <= MAX_LANDING_RADIUS; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        double score = dx * dx + dz * dz + (y - from.getY()) * (y - from.getY()) * 3.0D;
                        if (score >= bestScore) {
                            continue;
                        }
                        BlockPos pos = new BlockPos(from.getX() + dx, y, from.getZ() + dz);
                        if (this.isSafeSurface(pos)) {
                            best = pos;
                            bestScore = score;
                        }
                    }
                }
            }
        }
        return best;
    }

    public int firstCeilingBelow(BlockPos from, int toY) {
        int limit = Math.min(Math.max(toY, from.getY() + PhantomLanding.headroomBlocks(this.mob) - 1),
                this.level.getMaxBuildHeight() - 1);
        for (int y = from.getY() + 1; y <= limit; y++) {
            if (BlockUtils.isSolid(this.level, from.atY(y))) {
                return y;
            }
        }
        return -1;
    }

    public boolean retreatToClear() {
        Vec3 here = this.mob.position();
        if (PhantomLanding.fitsAt(this.level, this.mob, here)) {
            return false;
        }
        this.mob.getNavigation().stop();
        Set<BlockPos> original = riderSolids(PhantomLanding.riderBoxAt(this.mob, here));
        for (int r = 0; r <= 3; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    for (int step = 1; step <= MAX_RETREAT_STEPS; step++) {
                        double dy = step * 0.25D;
                        Vec3 target = here.add(dx, dy, dz);
                        if (!PhantomLanding.fitsAt(this.level, this.mob, target)
                                || !canEscape(here, target, original)) {
                            continue;
                        }
                        PhantomDebug.log(this.mob, "RETREAT",
                                "target=%s lift=%.2f dx=%d dz=%d speed=2.0",
                                PhantomDebug.vec(target), dy, dx, dz);
                        if (this.mob.getMoveControl() instanceof PhantomFlyMoveControl control) {
                            control.stop();
                        }
                        this.mob.teleportTo(target.x, target.y, target.z);
                        this.mob.setDeltaMovement(Vec3.ZERO);
                        this.consumeFlightBlocker();
                        PhantomDebug.log(this.mob, "UNSTUCK", "from=%s to=%s lift=%.2f",
                                PhantomDebug.vec(here), PhantomDebug.vec(target), dy);
                        return true;
                    }
                }
            }
        }
        PhantomDebug.log(this.mob, "RETREAT_FAIL", "no upward escape within %.2f blocks and radius 3",
                MAX_RETREAT_STEPS * 0.25D);
        return false;
    }

    private Set<BlockPos> riderSolids(AABB box) {
        return BlockPos.betweenClosedStream(box.deflate(0.01D))
                .filter(pos -> BlockUtils.isSolid(this.level, pos))
                .map(BlockPos::immutable)
                .collect(Collectors.toSet());
    }

    private boolean canEscape(Vec3 from, Vec3 to, Set<BlockPos> original) {
        AABB startBox = PhantomLanding.riderBoxAt(this.mob, from);
        int steps = Math.max(1, Mth.ceil(from.distanceTo(to) / 0.25D));
        for (int i = 1; i <= steps; i++) {
            Vec3 sample = from.lerp(to, i / (double) steps);
            if (PhantomLanding.fitsAt(this.level, this.mob, sample)) {
                continue;
            }
            AABB box = PhantomLanding.riderBoxAt(this.mob, sample);
            if (!original.containsAll(riderSolids(box)) || box.minY <= startBox.minY + 1.0E-4D) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    public BlockPos findBypass(int ceilingY, BlockPos requested) {
        return this.findBypass(ceilingY, null, requested);
    }

    @Nullable
    public BlockPos findBypass(int ceilingY, @Nullable BlockPos obstacle, BlockPos requested) {
        BlockPos from = obstacle == null ? this.mob.blockPosition() : obstacle;
        Vec3 here = this.mob.position();
        BlockPos origin = this.mob.blockPosition();
        int headroom = PhantomLanding.headroomBlocks(this.mob);
        int baseY = Math.max(ceilingY + headroom, origin.getY() + 1);
        int maxY = this.level.getMaxBuildHeight() - 2;
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        int bestRadius = -1;
        for (int r = 0; r <= MAX_BYPASS_RADIUS; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    BlockPos column = from.offset(dx, 0, dz);
                    int waypointY = baseY;
                    while (waypointY < maxY
                            && (BlockUtils.isSolid(this.level, column.atY(waypointY))
                            || BlockUtils.isSolid(this.level, column.atY(waypointY - 1)))) {
                        waypointY++;
                    }
                    BlockPos waypoint = column.atY(waypointY);
                    if (distanceSq(origin, waypoint) <= 1.0D
                            || !hasProgress(origin, waypoint, requested)) {
                        continue;
                    }
                    Vec3 target = new Vec3(column.getX() + 0.5D, waypointY,
                            column.getZ() + 0.5D);
                    if (!PhantomLanding.fitsAt(this.level, this.mob, target)
                            || !this.canFollow(here, target, false)) {
                        continue;
                    }
                    double score = distanceSq(waypoint, requested) + r * 0.01D;
                    if (score >= bestScore) {
                        continue;
                    }
                    best = waypoint;
                    bestScore = score;
                    bestRadius = r;
                }
            }
        }
        if (best == null) {
            PhantomDebug.log(this.mob, "BYPASS_NONE",
                    "ceiling=%d obstacle=%s dest=%s headroom=%d radius=%d",
                    ceilingY, PhantomDebug.pos(obstacle), PhantomDebug.pos(requested),
                    headroom, MAX_BYPASS_RADIUS);
            return null;
        }
        PhantomDebug.log(this.mob, "BYPASS",
                "ceiling=%d obstacle=%s dest=%s headroom=%d waypoint=%s radius=%d score=%.2f",
                ceilingY, PhantomDebug.pos(obstacle), PhantomDebug.pos(requested), headroom,
                PhantomDebug.pos(best), bestRadius, bestScore);
        return best;
    }

    @Nullable
    public BlockPos findEscapeLift(int ceilingY, BlockPos requested) {
        Vec3 here = this.mob.position();
        BlockPos origin = this.mob.blockPosition();
        int headroom = PhantomLanding.headroomBlocks(this.mob);
        int referenceY = ceilingY == -1 ? origin.getY() : ceilingY;
        int minY = Math.max(origin.getY() + 1, referenceY + headroom);
        int maxY = Math.min(origin.getY() + MAX_ESCAPE_RISE,
                this.level.getMaxBuildHeight() - 2);
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        int bestRadius = -1;
        for (int r = 0; r <= MAX_ESCAPE_RADIUS; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    BlockPos column = origin.offset(dx, 0, dz);
                    for (int y = minY; y <= maxY; y++) {
                        BlockPos candidate = column.atY(y);
                        if (distanceSq(origin, candidate) <= 1.0D
                                || !hasProgress(origin, candidate, requested)) {
                            continue;
                        }
                        Vec3 target = new Vec3(column.getX() + 0.5D, candidate.getY(),
                                column.getZ() + 0.5D);
                        AABB riderBox = PhantomLanding.riderBoxAt(this.mob, target);
                        if (ceilingY != -1 && riderBox.minY < ceilingY + 1.0D) {
                            continue;
                        }
                        if (!PhantomLanding.fitsAt(this.level, this.mob, target)
                                || !this.canFollow(here, target, false)) {
                            continue;
                        }
                        int rise = y - origin.getY();
                        double score = distanceSq(candidate, requested) + rise * 0.2D + r * 0.01D;
                        if (score >= bestScore) {
                            continue;
                        }
                        best = candidate;
                        bestScore = score;
                        bestRadius = r;
                    }
                }
            }
        }
        if (best == null) {
            PhantomDebug.log(this.mob, "ESCAPE_NONE",
                    "from=%s dest=%s ceiling=%d minY=%d radius=%d",
                    PhantomDebug.vec(here), PhantomDebug.pos(requested),
                    ceilingY, minY, MAX_ESCAPE_RADIUS);
            return null;
        }
        PhantomDebug.log(this.mob, "ESCAPE",
                "from=%s dest=%s ceiling=%d minY=%d waypoint=%s radius=%d score=%.2f",
                PhantomDebug.vec(here), PhantomDebug.pos(requested),
                ceilingY, minY, PhantomDebug.pos(best), bestRadius, bestScore);
        return best;
    }

    private static double distanceSq(BlockPos from, BlockPos to) {
        double dx = from.getX() - to.getX();
        double dy = from.getY() - to.getY();
        double dz = from.getZ() - to.getZ();
        return dx * dx + dy * dy + dz * dz;
    }

    private static boolean hasProgress(BlockPos from, BlockPos candidate, BlockPos requested) {
        return distanceSq(candidate, requested) + 1.0D < distanceSq(from, requested);
    }

    @Nullable
    public BlockPos standUnderCeiling(BlockPos column, int ceilingY) {
        int first = ceilingY - PhantomLanding.headroomBlocks(this.mob);
        for (int y = first; y >= column.getY() - 6; y--) {
            BlockPos pos = column.atY(y);
            if (this.clearForRider(pos)) {
                return pos;
            }
        }
        return null;
    }

    @Nullable
    public BlockPos findHighestSafeSurface(BlockPos from) {
        int top = Math.min(from.getY() + MAX_LANDING_RISE, this.level.getMaxBuildHeight() - 2);
        for (int y = top; y >= from.getY(); y--) {
            for (int r = 0; r <= MAX_LANDING_RADIUS; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        BlockPos pos = new BlockPos(from.getX() + dx, y, from.getZ() + dz);
                        if (this.isSafeSurface(pos)) {
                            return pos;
                        }
                    }
                }
            }
        }
        return null;
    }

    public boolean isNearSafeSurface(BlockPos target, BlockPos here) {
        if (!this.isSafeSurface(here)) {
            return false;
        }
        double dx = here.getX() - target.getX();
        double dz = here.getZ() - target.getZ();
        double dy = here.getY() - target.getY();
        return dx * dx + dz * dz <= 16.0D && Math.abs(dy) <= 2;
    }

    public boolean isSafeSurface(BlockPos pos) {
        return PhantomLanding.fitsPhantom(this.level, this.mob, pos);
    }

    private boolean clearForRider(BlockPos pos) {
        return PhantomLanding.fitsAt(this.level, this.mob, Vec3.atLowerCornerOf(pos));
    }
}
