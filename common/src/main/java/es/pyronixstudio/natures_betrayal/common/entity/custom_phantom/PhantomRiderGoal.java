package es.pyronixstudio.natures_betrayal.common.entity.custom_phantom;

import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

public class PhantomRiderGoal extends Goal {

    private static final Map<Mob, Long> COOLDOWNS = new WeakHashMap<>();
    private static final double TRIGGER_Y_DIFF = 20.0;
    private static final int COOLDOWN_TICKS = 120;
    private static final int DELIVERY_TIMEOUT_TICKS = 45 * 20;
    private static final int RETURN_TIMEOUT_TICKS = 40 * 20;
    private static final int RETRY_DROP_TICKS = 10 * 20;

    private static final double ARRIVAL_HORIZONTAL_SQ = 9.0;
    private static final double ARRIVAL_VERTICAL = 2.0;

    private final Mob rider;
    private CustomPhantom phantom;
    private LivingEntity target;
    private boolean delivered;
    private boolean returning;
    private long deliveryDeadline;
    private long nextUseTick;

    @Nullable
    private BlockPos committedDrop;
    @Nullable
    private BlockPos origin;
    private float originYRot;
    private float originXRot;

    public PhantomRiderGoal(Mob rider) {
        this.rider = rider;
    }

    public boolean adopt(CustomPhantom carrier) {
        if (carrier == null || !carrier.isAlive() || !this.rider.isAlive()) {
            return false;
        }
        if (carrier.getFirstPassenger() != this.rider) {
            return false;
        }
        if (!(this.rider.level() instanceof ServerLevel)) {
            return false;
        }
        this.phantom = carrier;
        this.delivered = false;
        this.committedDrop = null;
        this.target = carrier.getTransportTarget();
        if (this.target == null || !this.target.isAlive()) {
            this.target = this.rider.getTarget();
        }
        this.origin = carrier.getPickupPos();
        if (this.origin == null) {
            this.origin = this.rider.getOnPos().above();
        }
        this.originYRot = this.rider.getYRot();
        this.originXRot = this.rider.getXRot();
        this.returning = carrier.getReturnPos() != null
                && (this.target == null || !this.target.isAlive());
        long now = this.rider.level().getGameTime();
        this.deliveryDeadline = now + (this.returning ? RETURN_TIMEOUT_TICKS : DELIVERY_TIMEOUT_TICKS);
        this.nextUseTick = now + DELIVERY_TIMEOUT_TICKS + RETURN_TIMEOUT_TICKS;
        COOLDOWNS.put(this.rider, this.nextUseTick);
        carrier.setRiderGoal(this);
        carrier.setPickupPos(this.origin);
        if (this.returning) {
            carrier.setTransportTarget(null);
            carrier.setReturnPos(this.origin);
        } else {
            carrier.setReturnPos(null);
            carrier.setTransportTarget(this.target);
        }
        PhantomDebug.log(carrier, "ADOPT", "rider=%s target=%s return=%s origin=%s",
                this.rider.getType().toString(),
                this.target == null ? "-" : PhantomDebug.pos(this.target.blockPosition()),
                this.returning, PhantomDebug.pos(this.origin));
        return true;
    }

    @Override
    public boolean canUse() {
        if (this.rider.isPassenger()) {
            return false;
        }
        if (!(this.rider.level() instanceof ServerLevel)) {
            return false;
        }
        long now = this.rider.level().getGameTime();
        Long sharedCooldown = COOLDOWNS.get(this.rider);
        if (sharedCooldown != null) {
            if (now < sharedCooldown) {
                return false;
            }
            COOLDOWNS.remove(this.rider);
        }
        if (now < this.nextUseTick) {
            return false;
        }
        if (!this.rider.getNavigation().isDone()) {
            return false;
        }
        this.target = this.rider.getTarget();
        if (this.target == null || !this.target.isAlive()) {
            return false;
        }
        return Math.abs(this.target.getY() - this.rider.getY()) > TRIGGER_Y_DIFF;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.delivered && this.phantom != null && this.phantom.isAlive();
    }

    @Override
    public void start() {
        this.delivered = false;
        this.returning = false;
        this.committedDrop = null;
        this.target = this.rider.getTarget();
        this.deliveryDeadline = this.rider.level().getGameTime() + DELIVERY_TIMEOUT_TICKS;
        if (this.target == null || !(this.rider.level() instanceof ServerLevel serverLevel)) {
            this.delivered = true;
            return;
        }

        this.origin = this.rider.getOnPos().above();
        this.originYRot = this.rider.getYRot();
        this.originXRot = this.rider.getXRot();

        this.phantom = Registries.ENTITY_TYPES.CUSTOM_PHANTOM.get().create(serverLevel);
        if (this.phantom == null) {
            this.delivered = true;
            return;
        }

        this.phantom.setPickupPos(this.origin);
        this.phantom.setTransportTarget(this.target);
        Vec3 spawn = new Vec3(this.rider.getX(), this.rider.getY() + 0.5D, this.rider.getZ());
        Double lift = PhantomLanding.findClearLift(serverLevel, this.phantom, this.rider, spawn);
        if (lift != null && lift > 0.0D) {
            spawn = spawn.add(0.0D, lift, 0.0D);
        }
        this.phantom.moveTo(spawn.x, spawn.y, spawn.z, this.rider.getYRot(), 0.0F);
        serverLevel.addFreshEntity(this.phantom);

        this.rider.getNavigation().stop();
        if (!this.rider.startRiding(this.phantom, true)) {
            this.phantom.discard();
            this.phantom = null;
            this.delivered = true;
            return;
        }
        this.phantom.setRiderGoal(this);
        PhantomDebug.log(this.phantom, "MOUNT", "target=%s origin=%s rider=%s lift=%s",
                PhantomDebug.pos(this.target.blockPosition()), PhantomDebug.pos(this.origin),
                this.rider.getType().toString(), lift == null ? "none" : String.format("%.2f", lift));
    }

    @Override
    public void tick() {
        if (this.delivered || this.phantom == null) {
            return;
        }
        LivingEntity sensed = this.rider.getTarget();
        if (sensed != null && sensed.isAlive()) {
            if (this.returning) {
                cancelReturn(this.phantom);
            }
            if (this.target != sensed) {
                this.committedDrop = null;
            }
            this.target = sensed;
            this.phantom.setTransportTarget(sensed);
        } else if (!this.returning) {
            beginReturn(this.phantom);
            return;
        }
        checkDelivery(this.phantom);
    }

    public void checkDelivery(CustomPhantom carrier) {
        if (this.delivered || carrier == null || !carrier.isAlive()) {
            return;
        }
        if (this.phantom != null && this.phantom != carrier) {
            return;
        }
        if (!this.rider.isAlive()) {
            carrier.setRiderGoal(null);
            carrier.kill();
            this.phantom = null;
            this.delivered = true;
            return;
        }
        if (carrier.getFirstPassenger() != this.rider) {
            return;
        }

        long now = carrier.level().getGameTime();
        if (now >= this.deliveryDeadline) {
            if (forceDropNear(carrier)) {
                return;
            }
            this.deliveryDeadline = now + RETRY_DROP_TICKS;
        }

        LivingEntity sensed = this.rider.getTarget();
        if (sensed != null && sensed.isAlive()) {
            if (this.returning) {
                cancelReturn(carrier);
            }
            if (this.target != sensed) {
                this.committedDrop = null;
            }
            this.target = sensed;
            carrier.setTransportTarget(sensed);
        } else if (!this.returning) {
            beginReturn(carrier);
            return;
        }

        Mob passenger = carrier.getFirstPassenger() instanceof Mob m ? m : null;
        if (passenger == null) {
            return;
        }

        BlockPos stand = null;
        if (this.committedDrop != null && isSafeStand(carrier, passenger, this.committedDrop)
                && isNearCommitted(this.committedDrop, carrier)) {
            stand = this.committedDrop;
        } else {
            this.committedDrop = null;
            BlockPos destination;
            if (this.returning && this.origin != null && isSafeStand(carrier, passenger, this.origin)) {
                destination = this.origin;
            } else if (!this.returning && this.target != null && this.target.isAlive()) {
                destination = this.target.getOnPos().above();
            } else {
                destination = carrier.blockPosition();
            }

            double dx = carrier.getX() - (destination.getX() + 0.5D);
            double dz = carrier.getZ() - (destination.getZ() + 0.5D);
            double dy = carrier.getY() - (destination.getY() + 0.5D);
            boolean inArrivalZone = dx * dx + dz * dz <= ARRIVAL_HORIZONTAL_SQ
                    && Math.abs(dy) <= ARRIVAL_VERTICAL;
            if (!inArrivalZone) {
                if (this.rider.tickCount % 20 == 0) {
                    PhantomDebug.log(carrier, "FAR", "dest=%s dx=%.2f dy=%.2f dz=%.2f",
                            PhantomDebug.pos(destination), dx, dy, dz);
                }
                return;
            }

            stand = findSafeStand(carrier, passenger);
            if (stand != null || this.rider.tickCount % 20 == 0) {
                PhantomDebug.log(carrier, "STAND", "dest=%s stand=%s",
                        PhantomDebug.pos(destination), PhantomDebug.pos(stand));
            }
            if (stand == null) {
                if (this.rider.tickCount % 20 == 0) {
                    PhantomDebug.log(carrier, "STAND_NONE", "from=%s dest=%s",
                            PhantomDebug.vec(passenger.position()), PhantomDebug.pos(destination));
                }
                if (!carrier.isCeilingBlocked()) {
                    carrier.clearLanding();
                }
                return;
            }
            this.committedDrop = stand;
        }

        if (!PhantomLanding.clearStandPath(carrier.level(), passenger, passenger.position(), stand)) {
            if (this.rider.tickCount % 20 == 0) {
                PhantomDebug.log(carrier, "DROP_BLOCKED", "stand=%s from=%s",
                        PhantomDebug.pos(stand), PhantomDebug.vec(passenger.position()));
            }
            this.committedDrop = null;
            if (!carrier.isCeilingBlocked()) {
                carrier.clearLanding();
            }
            return;
        }

        deliverAt(carrier, stand);
    }

    private boolean forceDropNear(CustomPhantom carrier) {
        if (!(carrier.getFirstPassenger() instanceof Mob)) {
            return false;
        }
        if (!carrier.dropPassengerAtNearestSafeBlock()) {
            return false;
        }

        PhantomDebug.log(carrier, "FORCE_DROP", "at=%s", PhantomDebug.pos(carrier.blockPosition()));
        carrier.setRiderGoal(null);
        this.phantom = null;
        this.delivered = true;
        this.returning = false;
        this.deliveryDeadline = 0L;
        this.target = null;
        this.committedDrop = null;
        this.origin = null;
        this.nextUseTick = this.rider.level().getGameTime() + COOLDOWN_TICKS;
        applyCooldown(this.rider, this.nextUseTick);
        return true;
    }

    private static void applyCooldown(Mob rider, long until) {
        COOLDOWNS.put(rider, until);
    }

    private boolean isNearCommitted(BlockPos stand, CustomPhantom carrier) {
        double dx = carrier.getX() - (stand.getX() + 0.5D);
        double dz = carrier.getZ() - (stand.getZ() + 0.5D);
        double dy = carrier.getY() - (stand.getY() + 0.5D);
        return dx * dx + dz * dz <= 2.25D && dy >= -0.5D && dy <= 2.0D;
    }

    private BlockPos findSafeStand(CustomPhantom carrier, Mob passenger) {
        Vec3 from = passenger.position();
        int maxRadius = 3;
        int maxDown = 3;
        for (int down = 0; down <= maxDown; down++) {
            for (int r = 0; r <= maxRadius; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        BlockPos stand = carrier.blockPosition().offset(dx, -down, dz);
                        if (PhantomLanding.fits(carrier.level(), passenger, stand)
                                && PhantomLanding.clearStandPath(carrier.level(), passenger, from, stand)) {
                            return stand;
                        }
                    }
                }
            }
        }
        return null;
    }

    private boolean isSafeStand(CustomPhantom carrier, Mob passenger, BlockPos stand) {
        return PhantomLanding.fits(carrier.level(), passenger, stand);
    }

    private void beginReturn(CustomPhantom carrier) {
        if (this.returning) {
            return;
        }
        this.returning = true;
        this.deliveryDeadline = carrier.level().getGameTime() + RETURN_TIMEOUT_TICKS;
        this.target = null;
        this.committedDrop = null;
        carrier.setTransportTarget(null);
        carrier.setReturnPos(this.origin != null ? this.origin : this.rider.getOnPos().above());
    }

    private void cancelReturn(CustomPhantom carrier) {
        this.returning = false;
        this.deliveryDeadline = carrier.level().getGameTime() + DELIVERY_TIMEOUT_TICKS;
        this.committedDrop = null;
        carrier.setReturnPos(null);
    }

    private void deliverAt(CustomPhantom carrier, BlockPos stand) {
        float yRot = this.returning && this.origin != null ? this.originYRot : this.rider.getYRot();
        float xRot = this.returning && this.origin != null ? this.originXRot : this.rider.getXRot();
        this.rider.stopRiding();

        this.rider.moveTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, yRot, xRot);
        this.rider.getNavigation().stop();
        this.rider.fallDistance = 0.0F;

        PhantomDebug.log(carrier, "DELIVER", "stand=%s rider=%s",
                PhantomDebug.pos(stand), this.rider.getType().toString());
        carrier.setRiderGoal(null);
        carrier.discard();
        this.phantom = null;
        this.delivered = true;
        this.returning = false;
        this.deliveryDeadline = 0L;
        this.target = null;
        this.committedDrop = null;
        this.origin = null;
        carrier.setPickupPos(null);
        this.nextUseTick = this.rider.level().getGameTime() + COOLDOWN_TICKS;
        applyCooldown(this.rider, this.nextUseTick);
    }

    @Override
    public void stop() {
        if (!this.delivered && this.phantom != null) {
            if (this.rider.getVehicle() == this.phantom) {
                this.rider.stopRiding();
            }
            this.phantom.setRiderGoal(null);
            this.phantom.setPickupPos(null);
            this.phantom.discard();
            this.phantom = null;
        }
        this.target = null;
        this.origin = null;
        this.committedDrop = null;
        this.returning = false;
        this.deliveryDeadline = 0L;
        this.nextUseTick = this.rider.level().getGameTime() + COOLDOWN_TICKS;
        applyCooldown(this.rider, this.nextUseTick);
    }
}
