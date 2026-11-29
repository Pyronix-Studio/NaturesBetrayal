package es.pyronixstudio.natures_betrayal.common.entity.goals;

import es.pyronixstudio.natures_betrayal.common.util.BlockUtils;
import es.pyronixstudio.util.util.RandomUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TeleportMobGoal extends Goal {

    private final Mob mob;
    private LivingEntity target;

    private int cooldown;

    public TeleportMobGoal(Mob mob) {
        this.mob = mob;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        return canTeleport(target);

    }

    @Override
    public void start() {
        this.target = mob.getTarget();
        this.cooldown = reducedTickDelay(40);

    }

    private boolean canTeleport() {
        return canTeleport(target);
    }

    private boolean canTeleport(LivingEntity target) {
        if (target == null) return false;
        PathNavigation navigation = mob.getNavigation();
        Path path = navigation.getPath();
        if (path == null) return true;
        return !path.canReach();
    }



    @Override
    public void tick() {
        if (cooldown > 0) {
            cooldown--;
            return;
        }

        if (canTeleport()) {
            teleportNear(target);
            cooldown = reducedTickDelay(40);
        }
    }

    @Unique
    private void teleportNear(Entity entity) {
        Level level = mob.level();

        AABB aabb = AABB.ofSize(entity.position(), 4, 1, 3);

        List<BlockPos> posiciones = BlockPos.betweenClosedStream(aabb).filter(pos -> {
            Vec3 destination = Vec3.atBottomCenterOf(pos);
            AABB box = mob.getBoundingBox().move(destination.subtract(mob.position()));

            BlockPos below = pos.below();
            return level.noCollision(mob, box) && BlockUtils.isSolid(level, below);
        }) .map(BlockPos::immutable).collect(Collectors.toCollection(ArrayList::new));

        BlockPos random = RandomUtil.getRandomFromList(posiciones);
        if (random == null) return;

        double x = random.getX() + 0.5;
        double y = random.getY();
        double z = random.getZ() + 0.5;

        mob.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        mob.teleportTo(x, y, z);

        level.playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, mob.getSoundSource(), 1.0F, 1.0F);
    }

    @Override
    public void stop() {
        this.target = null;
    }
}
