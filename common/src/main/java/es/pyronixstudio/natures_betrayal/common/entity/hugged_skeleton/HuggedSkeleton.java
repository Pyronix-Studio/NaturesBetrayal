package es.pyronixstudio.natures_betrayal.common.entity.hugged_skeleton;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class HuggedSkeleton extends Monster {


    public HuggedSkeleton(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }


    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 0.23, true));
       this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class ,false));
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity target = getTarget();
        if(target == null)return;
        if(distanceToSqr(target) < 2 * 2){
            this.dead = true;
            level().explode(this, this.getX(), this.getY(), this.getZ(), 2.0f, Level.ExplosionInteraction.MOB);
            this.discard();
        }
    }

    public static  AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes();
    }

    private class ExplodeNotLineSight extends Goal {

        private final Mob mob;
        @Nullable
        private LivingEntity target;

        public ExplodeNotLineSight(Mob mob) {
            this.mob = mob;
            this.setFlags(EnumSet.noneOf(Flag.class));

        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();

            if (target == null || !target.isAlive()) return false;
            return true;
        }

        public void start() {
            this.target = this.mob.getTarget();

        }

        public void stop() {
            this.target = null;
        }
    }
}
