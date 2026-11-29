package es.pyronixstudio.natures_betrayal.common.entity.custom_phantom;

import es.pyronixstudio.natures_betrayal.common.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

public class CustomPhantom extends FlyingMob {

    @Nullable
    private LivingEntity transportTarget;
    @Nullable
    private UUID transportTargetUUID;
    @Nullable
    private BlockPos landingPos;
    @Nullable
    private BlockPos returnPos;
    @Nullable
    private BlockPos pickupPos;
    private float bank;

    @Nullable
    private PhantomRiderGoal riderGoal;
    @Nullable
    private DeliverPassengerGoal deliverGoal;

    public CustomPhantom(EntityType<? extends FlyingMob> type, Level level) {
        super(type, level);
        this.moveControl = new PhantomFlyMoveControl(this);
        this.setNoGravity(true);
        this.setPersistenceRequired();
    }

    public void setTransportTarget(@Nullable LivingEntity target) {
        if (this.transportTarget != target) {
            this.transportTarget = target;
            this.transportTargetUUID = target == null ? null : target.getUUID();
            this.landingPos = null;
            if (this.deliverGoal != null) {
                this.deliverGoal.forceRepath = true;
            }
        }
    }

    @Nullable
    public LivingEntity getTransportTarget() {
        LivingEntity current = this.transportTarget;
        if (current != null && current.isAlive()) {
            return current;
        }
        if (this.transportTargetUUID != null && this.level() instanceof ServerLevel serverLevel) {
            Entity found = serverLevel.getEntity(this.transportTargetUUID);
            if (found instanceof LivingEntity living && living.isAlive()) {
                this.transportTarget = living;
                return living;
            }
        }
        return null;
    }

    @Nullable
    public BlockPos getLandingPos() {
        return this.landingPos;
    }

    public float getBank() {
        return this.bank;
    }

    public void setBank(float bank) {
        this.bank = bank;
    }

    public void setRiderGoal(@Nullable PhantomRiderGoal goal) {
        this.riderGoal = goal;
    }

    public void setReturnPos(@Nullable BlockPos pos) {
        this.returnPos = pos;
        this.landingPos = null;
        if (this.deliverGoal != null) {
            this.deliverGoal.forceRepath = true;
        }
    }

    @Nullable
    public BlockPos getReturnPos() {
        return this.returnPos;
    }

    public void clearLanding() {
        this.landingPos = null;
        if (this.deliverGoal != null) {
            this.deliverGoal.forceRepath = true;
        }
    }

    public void setPickupPos(@Nullable BlockPos pos) {
        this.pickupPos = pos;
    }

    @Nullable
    public BlockPos getPickupPos() {
        return this.pickupPos;
    }

    public boolean isCeilingBlocked() {
        return this.deliverGoal != null && this.deliverGoal.ceilingUntil > this.level().getGameTime();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.riderGoal == null && this.tickCount > 1
                && this.getFirstPassenger() instanceof Mob mob && mob.isAlive()) {
            PhantomRiderGoal adopted = new PhantomRiderGoal(mob);
            if (adopted.adopt(this)) {
                this.riderGoal = adopted;
            }
        }
        if (this.riderGoal != null && this.getFirstPassenger() == null && this.tickCount > 5) {
            this.riderGoal = null;
            this.kill();
            return;
        }
        if (this.riderGoal != null) {
            this.riderGoal.checkDelivery(this);
            return;
        }
        if (this.tickCount > 5) {
            this.recoverUnloadedPassenger();
            if (!this.isAlive()) {
                return;
            }
            if (this.getFirstPassenger() == null) {
                this.discard();
            }
        }
    }

    private void recoverUnloadedPassenger() {
        if (this.returnPos != null) {
            return;
        }
        if (this.getTransportTarget() != null) {
            return;
        }
        Entity passenger = this.getFirstPassenger();
        if (!(passenger instanceof Mob mob)) {
            return;
        }
        if (mob.getTarget() != null && mob.getTarget().isAlive()) {
            return;
        }
        this.dropNearOrBelow(mob, this.pickupPos);
    }

    public boolean dropPassengerAtNearestSafeBlock() {
        Entity passenger = this.getFirstPassenger();
        if (!(passenger instanceof Mob mob)) {
            return false;
        }
        this.setReturnPos(null);
        this.setPickupPos(null);
        return this.dropNearOrBelow(mob, null);
    }

    private boolean dropNearOrBelow(Mob mob, @Nullable BlockPos saved) {
        if (saved != null) {
            BlockPos stand = PhantomLanding.findStand(this.level(), mob, saved, 1, 2);
            if (stand != null && this.tryDrop(mob, stand)) {
                return true;
            }
        }
        BlockPos stand = PhantomLanding.findStand(this.level(), mob, this.blockPosition(), 1, 2);
        if (stand != null && this.tryDrop(mob, stand)) {
            return true;
        }
        BlockPos from = this.blockPosition();
        for (int y = from.getY(); y >= Math.max(from.getY() - 3, this.level().dimensionType().minY()); y--) {
            BlockPos solid = from.atY(y);
            if (!BlockUtils.isSolid(this.level(), solid)) {
                continue;
            }
            BlockPos candidate = solid.above();
            if (PhantomLanding.fits(this.level(), mob, candidate) && this.tryDrop(mob, candidate)) {
                return true;
            }
        }
        return false;
    }

    private boolean tryDrop(Mob mob, BlockPos stand) {
        if (!PhantomLanding.clearStandPath(this.level(), mob, mob.position(), stand)) {
            PhantomDebug.log(this, "DROP_BLOCKED", "stand=%s from=%s",
                    PhantomDebug.pos(stand), PhantomDebug.vec(mob.position()));
            return false;
        }
        this.dropAt(mob, stand);
        return true;
    }

    private void dropAt(Mob mob, BlockPos stand) {
        mob.stopRiding();
        mob.moveTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D,
                mob.getYRot(), mob.getXRot());
        mob.getNavigation().stop();
        mob.fallDistance = 0.0F;
        this.pickupPos = null;
        this.transportTarget = null;
        this.transportTargetUUID = null;
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.transportTargetUUID != null) {
            compound.put("NBTransportTarget", NbtUtils.createUUID(this.transportTargetUUID));
        }
        if (this.pickupPos != null) {
            compound.put("NBPickupPos", NbtUtils.writeBlockPos(this.pickupPos));
        }
        if (this.returnPos != null) {
            compound.put("NBReturnPos", NbtUtils.writeBlockPos(this.returnPos));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.transportTargetUUID = null;
        if (compound.contains("NBTransportTarget", Tag.TAG_INT_ARRAY)) {
            try {
                this.transportTargetUUID = NbtUtils.loadUUID(compound.get("NBTransportTarget"));
            } catch (IllegalArgumentException ignored) {
                this.transportTargetUUID = null;
            }
        }
        NbtUtils.readBlockPos(compound, "NBPickupPos").ifPresent(pos -> this.pickupPos = pos);
        NbtUtils.readBlockPos(compound, "NBReturnPos").ifPresent(pos -> this.returnPos = pos);
        this.landingPos = null;
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new PhantomFlightNavigation(this, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return FlyingMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.FLYING_SPEED, 0.6)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void registerGoals() {
        this.deliverGoal = new DeliverPassengerGoal();
        this.goalSelector.addGoal(1, this.deliverGoal);
    }

    class DeliverPassengerGoal extends Goal {

        private static final int REPATH_COOLDOWN = 20;
        private static final int CEILING_WAIT_TICKS = 120;

        @Nullable
        private BlockPos requestedGoal;
        @Nullable
        private BlockPos activeGoal;
        @Nullable
        private BlockPos ceilingPos;
        @Nullable
        private BlockPos obstacle;
        private int repathTimer;
        private int stallRetries;
        private int avoidCycles;
        private boolean forceRepath;
        private boolean intermediate;
        private boolean ignoreCeiling;
        private long ceilingUntil;

        public void clearObstacle() {
            this.obstacle = null;
        }

        @Override
        public boolean canUse() {
            return returnPos != null || resolveTarget() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return landingPos == null;
        }

        @Override
        public void start() {
            this.requestedGoal = null;
            this.activeGoal = null;
            this.ceilingPos = null;
            this.obstacle = null;
            this.repathTimer = 0;
            this.stallRetries = 0;
            this.avoidCycles = 0;
            this.forceRepath = false;
            this.intermediate = false;
            this.ignoreCeiling = false;
            this.ceilingUntil = 0L;
        }

        @Override
        public void tick() {
            PathNavigation nav = getNavigation();
            BlockPos requested = currentRequest();
            if (requested == null) {
                stopFlying();
                return;
            }
            boolean requestChanged = !requested.equals(this.requestedGoal);
            if (requestChanged) {
                this.ignoreCeiling = false;
                this.ceilingUntil = 0L;
                this.ceilingPos = null;
                this.obstacle = null;
                this.stallRetries = 0;
                this.avoidCycles = 0;
            }
            if (CustomPhantom.this.tickCount % 20 == 0) {
                Path active = nav.getPath();
                PhantomDebug.log(CustomPhantom.this, "TICK", "req=%s active=%s force=%s inter=%s ceil=%d ignore=%s stall=%d/%d path=%s",
                        PhantomDebug.pos(requested), PhantomDebug.pos(this.activeGoal),
                        this.forceRepath, this.intermediate, this.ceilingUntil,
                        this.ignoreCeiling, this.stallRetries, this.avoidCycles,
                        active == null ? "none" : active.getNodeCount());
            }

            if (nav instanceof PhantomFlightNavigation flight && flight.retreatToClear()) {
                landingPos = null;
                this.clearObstacle();
                this.forceRepath = true;
                return;
            }

            if (this.ceilingUntil != 0L) {
                if (this.ceilingPos != null && !BlockUtils.isSolid(level(), this.ceilingPos)) {
                    this.ceilingUntil = 0L;
                    this.ceilingPos = null;
                    this.forceRepath = true;
                } else if (level().getGameTime() < this.ceilingUntil) {
                    stopFlying();
                    return;
                } else {
                    this.ceilingUntil = 0L;
                    this.ceilingPos = null;
                    this.ignoreCeiling = true;
                    this.forceRepath = true;
                }
            }

            if (this.forceRepath || requestChanged || this.repathTimer <= 0) {
                this.forceRepath = false;
                this.requestedGoal = requested;
                this.activeGoal = plan(nav, requested);
                this.repathTimer = REPATH_COOLDOWN;
            } else {
                --this.repathTimer;
            }

            Path path = nav.getPath();
            if (this.activeGoal != null && path != null && path.isDone()) {
                if (this.intermediate) {
                    PhantomDebug.log(CustomPhantom.this, "EDGE_REPATH", "at=%s active=%s",
                            PhantomDebug.pos(blockPosition()), PhantomDebug.pos(this.activeGoal));
                    this.intermediate = false;
                    this.forceRepath = true;
                    this.repathTimer = REPATH_COOLDOWN;
                    return;
                }
                if (nav instanceof PhantomFlightNavigation flight
                        && flight.isNearSafeSurface(this.activeGoal, blockPosition())) {
                    PhantomDebug.log(CustomPhantom.this, "ARRIVED", "at=%s", PhantomDebug.pos(blockPosition()));
                    landingPos = blockPosition();
                    return;
                }
                if (--this.repathTimer <= 0) {
                    this.repathTimer = REPATH_COOLDOWN;
                    this.forceRepath = true;
                }
            } else if (path == null && this.activeGoal != null) {
                this.forceRepath = true;
            }
        }

        @Nullable
        private BlockPos currentRequest() {
            if (returnPos != null) {
                return returnPos;
            }
            LivingEntity current = resolveTarget();
            return current == null ? null : current.getOnPos().above();
        }

        @Nullable
        private BlockPos plan(PathNavigation nav, BlockPos requested) {
            if (!(nav instanceof PhantomFlightNavigation flight)) {
                Path direct = nav.createPath(requested, 0);
                if (endsAtOrAbove(direct, requested.getY())) {
                    nav.moveTo(direct, 1.0);
                    resetStalls();
                    return requested;
                }
                stopFlying();
                return null;
            }

            this.ceilingUntil = 0L;
            this.ceilingPos = null;
            this.intermediate = false;
            BlockPos blocker = flight.consumeFlightBlocker();
            if (blocker != null && !this.ignoreCeiling) {
                this.obstacle = blocker;
                ++this.avoidCycles;
                PhantomDebug.log(CustomPhantom.this, "OBSTACLE", "pos=%s cycles=%d",
                        PhantomDebug.pos(blocker), this.avoidCycles);
            }
            if (this.avoidCycles >= 2 && !this.ignoreCeiling) {
                PhantomDebug.log(CustomPhantom.this, "IGNORE_CEILING",
                        "cycles=%d obstacle=%s",
                        this.avoidCycles, PhantomDebug.pos(this.obstacle));
                this.obstacle = null;
                this.ignoreCeiling = true;
                this.stallRetries = 0;
                this.avoidCycles = 0;
            }

            BlockPos obstacle = this.obstacle;
            int ceiling = obstacle != null ? obstacle.getY()
                    : flight.firstCeilingBelow(blockPosition(), requested.getY());

            if (this.ignoreCeiling) {
                BlockPos escape = flight.findEscapeLift(ceiling, requested);
                if (escape != null) {
                    Path lift = flight.directPath(escape);
                    if (usePath(flight, nav, lift, escape)) {
                        this.intermediate = true;
                        return endOf(lift);
                    }
                }
                if (obstacle == null) {
                    BlockPos reached = tryNormalPathsAndReset(flight, nav, requested);
                    if (reached != null) {
                        this.ignoreCeiling = false;
                        return reached;
                    }
                }
                PhantomDebug.log(CustomPhantom.this, "NO_PATH",
                        "req=%s ceiling=%d obstacle=%s ignore=true stall=%d/%d",
                        PhantomDebug.pos(requested), ceiling,
                        PhantomDebug.pos(obstacle), this.stallRetries, this.avoidCycles);
                stopFlying();
                return null;
            }

            boolean avoidObstacle = obstacle != null;
            if (!avoidObstacle) {
                BlockPos reached = tryNormalPathsAndReset(flight, nav, requested);
                if (reached != null) {
                    return reached;
                }
            } else {
                PhantomDebug.log(CustomPhantom.this, "AVOID",
                        "obstacle=%s skipping normal path",
                        PhantomDebug.pos(obstacle));
            }

            if (ceiling != -1) {
                BlockPos bypass = flight.findBypass(ceiling, obstacle, requested);
                if (bypass != null) {
                    BlockPos keepObstacle = obstacle;
                    Path over = flight.directPath(bypass);
                    if (usePath(flight, nav, over, bypass)) {
                        this.intermediate = true;
                        this.obstacle = keepObstacle;
                        PhantomDebug.log(CustomPhantom.this, "BYPASS_KEEP",
                                "obstacle=%s waypoint=%s",
                                PhantomDebug.pos(keepObstacle), PhantomDebug.pos(bypass));
                        return endOf(over);
                    }
                    if (obstacle != null) {
                        PhantomDebug.log(CustomPhantom.this, "RETRY_NORMAL",
                                "after bypass rejection obstacle=%s",
                                PhantomDebug.pos(obstacle));
                        this.obstacle = null;
                        BlockPos reached = tryNormalPathsAndReset(flight, nav, requested);
                        if (reached != null) {
                            return reached;
                        }
                    }
                } else {
                    ++this.stallRetries;
                }
            }

            BlockPos escape = flight.findEscapeLift(ceiling, requested);
            if (escape != null) {
                Path lift = flight.directPath(escape);
                if (usePath(flight, nav, lift, escape)) {
                    this.intermediate = true;
                    this.obstacle = null;
                    return endOf(lift);
                }
            }
            if (obstacle != null) {
                PhantomDebug.log(CustomPhantom.this, "RETRY_NORMAL",
                        "after escape obstacle=%s",
                        PhantomDebug.pos(obstacle));
                this.obstacle = null;
                BlockPos reached = tryNormalPathsAndReset(flight, nav, requested);
                if (reached != null) {
                    return reached;
                }
            }
            if (ceiling != -1) {
                BlockPos under = flight.standUnderCeiling(blockPosition(), ceiling);
                if (under != null) {
                    Path stopPath = flight.pathTo(Set.of(under));
                    if (usePath(flight, nav, stopPath, under)) {
                        this.ceilingUntil = level().getGameTime() + CEILING_WAIT_TICKS;
                        this.ceilingPos = blockPosition().atY(ceiling);
                        return endOf(stopPath);
                    }
                }
            }
            PhantomDebug.log(CustomPhantom.this, "NO_PATH",
                    "req=%s ceiling=%d obstacle=%s ignore=false stall=%d/%d",
                    PhantomDebug.pos(requested), ceiling,
                    PhantomDebug.pos(obstacle), this.stallRetries, this.avoidCycles);
            stopFlying();
            return null;
        }

        private void resetStalls() {
            this.stallRetries = 0;
            this.avoidCycles = 0;
        }

        @Nullable
        private BlockPos tryNormalPathsAndReset(PhantomFlightNavigation flight,
                                                PathNavigation nav, BlockPos requested) {
            BlockPos reached = tryNormalPaths(flight, nav, requested);
            if (reached != null && !this.intermediate) {
                resetStalls();
            }
            return reached;
        }

        @Nullable
        private BlockPos tryNormalPaths(PhantomFlightNavigation flight, PathNavigation nav,
                                        BlockPos requested) {
            BlockPos goal = flight.findLandingTarget(requested);
            Path path = goal == null ? null : flight.pathTo(Set.of(goal));
            if (usePath(flight, nav, path, requested)) {
                return endOf(path);
            }
            BlockPos high = flight.findHighestSafeSurface(requested);
            if (high != null) {
                Path fallback = flight.pathTo(Set.of(high));
                if (usePath(flight, nav, fallback, requested)) {
                    return endOf(fallback);
                }
            }
            return null;
        }

        private boolean usePath(PhantomFlightNavigation flight, PathNavigation nav,
                                @Nullable Path path, BlockPos destination) {
            if (path == null || !flight.trimToRiderLimit(path)) {
                PhantomDebug.log(CustomPhantom.this, "USE_PATH", "dest=%s rejected: null or no safe node",
                        PhantomDebug.pos(destination));
                return false;
            }
            Node end = path.getEndNode();
            if (end == null || !progresses(end, destination)) {
                PhantomDebug.log(CustomPhantom.this, "USE_PATH", "dest=%s rejected: end=%s no progress",
                        PhantomDebug.pos(destination),
                        end == null ? "-" : PhantomDebug.pos(end.asBlockPos()));
                return false;
            }
            BlockPos target = path.getTarget();
            this.intermediate = target == null || !(end.x == target.getX()
                    && end.y == target.getY() && end.z == target.getZ());
            if (!this.intermediate) {
                this.obstacle = null;
            }
            PhantomDebug.log(CustomPhantom.this, "USE_PATH", "dest=%s nodes=%d end=%s target=%s intermediate=%s",
                    PhantomDebug.pos(destination), path.getNodeCount(),
                    PhantomDebug.pos(end.asBlockPos()), PhantomDebug.pos(target), this.intermediate);
            nav.moveTo(path, 1.0);
            return true;
        }

        private boolean progresses(Node end, BlockPos destination) {
            BlockPos here = blockPosition();
            double dx = here.getX() - destination.getX();
            double dy = here.getY() - destination.getY();
            double dz = here.getZ() - destination.getZ();
            double before = dx * dx + dy * dy + dz * dz;
            dx = end.x - destination.getX();
            dy = end.y - destination.getY();
            dz = end.z - destination.getZ();
            return dx * dx + dy * dy + dz * dz + 1.0D < before;
        }

        private BlockPos endOf(Path path) {
            Node end = path.getEndNode();
            return new BlockPos(end.x, end.y, end.z);
        }

        private boolean endsAtOrAbove(@Nullable Path path, int minY) {
            if (path == null || !path.canReach()) {
                return false;
            }
            Node end = path.getEndNode();
            return end != null && end.y >= minY;
        }

        private void stopFlying() {
            getNavigation().stop();
            if (moveControl instanceof PhantomFlyMoveControl flight) {
                flight.stop();
            }
            setDeltaMovement(getDeltaMovement().scale(0.5D));
        }

        @Nullable
        private LivingEntity resolveTarget() {
            Entity passenger = getFirstPassenger();
            if (passenger instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isAlive()) {
                return mob.getTarget();
            }
            return CustomPhantom.this.getTransportTarget();
        }
    }
}
