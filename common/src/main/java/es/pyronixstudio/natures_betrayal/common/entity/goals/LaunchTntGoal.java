package es.pyronixstudio.natures_betrayal.common.entity.goals;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LaunchTntGoal extends Goal {

    private final PathfinderMob mob;
    private Level level;
    private LivingEntity target;

    private int cooldown;

    public LaunchTntGoal(PathfinderMob mob){
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        if(target == null || !target.isAlive())
            return false;
        if(!mob.getMainHandItem().is(Items.TNT))
            return false;
        if(!mob.hasLineOfSight(target))
            return false;

        if(mob.distanceToSqr(target) < 10 * 10)
            return false;

        return true;
    }

    @Override
    public void start() {
        this.target = mob.getTarget();
        this.level = mob.level();
        this.cooldown = reducedTickDelay(20 * 5);
    }

    @Override
    public void stop() {
        this.target = null;
        this.level = null;
    }

    @Override
    public void tick() {
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        PrimedTnt primedTnt = new PrimedTnt(level, mob.getX(), mob.getY() + 0.5, mob.getZ(), mob);

        Vec3 origin = primedTnt.position();
        Vec3 destino = target.position();

        double d0 = destino.x - origin.x;
        double d1 = destino.y - origin.y;
        double d2 = destino.z - origin.z;
        double horizontalDist = Math.sqrt(d0 * d0 + d2 * d2);

        double arcY = d1 + horizontalDist * 0.2;

        double minVelocity = 0.3;
        double maxVelocity = 1.8;
        double velocityScale = 0.08;
        float velocity = (float) Mth.clamp(horizontalDist * velocityScale, minVelocity, maxVelocity);

        double shotMagnitude = Math.sqrt(d0 * d0 + arcY * arcY + d2 * d2);


        double estimatedFlightTicks = shotMagnitude / velocity;
        double dragCompensation = 1.15;

        int fuse = (int) (estimatedFlightTicks * dragCompensation) + 2;

        primedTnt.setFuse(fuse);
        shoot(primedTnt, d0, arcY, d2, velocity);

        level.addFreshEntity(primedTnt);
        cooldown = reducedTickDelay(20 * 5);
    }

    public static void shoot(Entity entity, double x, double y, double z, float velocity) {

        Vec3 vec3 = new Vec3(x, y, z)
                .normalize()

                .scale(velocity);

        entity.setDeltaMovement(vec3);

        double horizontalDist = vec3.horizontalDistance();
        entity.setYRot((float) (Mth.atan2(vec3.x, vec3.z) * (double) (180F / (float) Math.PI)));
        entity.setXRot((float) (Mth.atan2(vec3.y, horizontalDist) * (double) (180F / (float) Math.PI)));
        entity.yRotO = entity.getYRot();
        entity.xRotO = entity.getXRot();

        entity.hurtMarked = true;
    }
}
