package es.pyronixstudio.natures_betrayal.common.entity.goals;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class AvoidEntityGoal<T extends Entity> extends Goal {
    protected final PathfinderMob mob;
    private final double walkSpeedModifier;
    private final double sprintSpeedModifier;
    @Nullable
    protected T toAvoid;
    protected final float maxDist;
    @Nullable
    protected Path path;
    protected final PathNavigation pathNav;
    protected final Class<T> avoidClass;
    protected final Predicate<T> avoidPredicate;
    protected final Predicate<T> predicateOnAvoidEntity;

    public AvoidEntityGoal(PathfinderMob pathfinderMob, Class<T> class_, float f, double d, double e) {
        this(pathfinderMob, class_, (entity) -> true, f, d, e, buildDefaultEntitySelector());
    }

    public AvoidEntityGoal(PathfinderMob pathfinderMob, Class<T> class_, Predicate<T> predicate, float f, double d, double e, Predicate<T> predicate2) {
        this.mob = pathfinderMob;
        this.avoidClass = class_;
        this.avoidPredicate = predicate;
        this.maxDist = f;
        this.walkSpeedModifier = d;
        this.sprintSpeedModifier = e;
        this.predicateOnAvoidEntity = predicate2;
        this.pathNav = pathfinderMob.getNavigation();
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public AvoidEntityGoal(PathfinderMob pathfinderMob, Class<T> class_, float f, double d, double e, Predicate<T> predicate) {
        this(pathfinderMob, class_, (entity) -> true, f, d, e, predicate);
    }

    private static <T extends Entity> Predicate<T> buildDefaultEntitySelector() {
        return (entity) -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
    }

    public boolean canUse() {
        List<T> candidates = this.mob.level().getEntitiesOfClass(
                this.avoidClass,
                this.mob.getBoundingBox().inflate((double) this.maxDist, 3.0D, (double) this.maxDist),
                (entity) -> entity != this.mob
                        && this.predicateOnAvoidEntity.test(entity)
                        && this.avoidPredicate.test(entity)
        );

        T nearest = null;
        double nearestDistSqr = (double) (this.maxDist * this.maxDist);
        for (T candidate : candidates) {
            double distSqr = candidate.distanceToSqr(this.mob);
            if (distSqr < nearestDistSqr) {
                nearest = candidate;
                nearestDistSqr = distSqr;
            }
        }

        this.toAvoid = nearest;

        if (this.toAvoid == null) {
            return false;
        } else {
            Vec3 vec3 = DefaultRandomPos.getPosAway(this.mob, 16, 7, this.toAvoid.position());
            if (vec3 == null) {
                return false;
            } else if (this.toAvoid.distanceToSqr(vec3.x, vec3.y, vec3.z) < this.toAvoid.distanceToSqr(this.mob)) {
                return false;
            } else {
                this.path = this.pathNav.createPath(vec3.x, vec3.y, vec3.z, 0);
                return this.path != null;
            }
        }
    }

    public boolean canContinueToUse() {
        return !this.pathNav.isDone();
    }

    public void start() {
        this.pathNav.moveTo(this.path, this.walkSpeedModifier);
    }

    public void stop() {
        this.toAvoid = null;
    }

    public void tick() {
        if (this.mob.distanceToSqr(this.toAvoid) < 49.0D) {
            this.mob.getNavigation().setSpeedModifier(this.sprintSpeedModifier);
        } else {
            this.mob.getNavigation().setSpeedModifier(this.walkSpeedModifier);
        }
    }
}