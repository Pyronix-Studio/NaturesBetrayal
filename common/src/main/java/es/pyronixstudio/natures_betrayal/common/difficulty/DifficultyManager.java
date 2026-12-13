package es.pyronixstudio.natures_betrayal.common.difficulty;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.mixins.mobs.accessor.RangedAttributeAccessor;
import es.pyronixstudio.natures_betrayal.common.util.AttributeUtil;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

public class DifficultyManager {

    private final DifficultyFormulas difficultyFormulas = new DifficultyFormulas();
    private final int distanceInterval;
    private final int timeInterval;
    private final int maxLevel;

    public DifficultyManager(){
        this.distanceInterval = NaturesBetrayalConfig.LEVEL_DISTANCE_INTERVAL.get();
        this.timeInterval = NaturesBetrayalConfig.TIME_INTERVAL.get();
        this.maxLevel = NaturesBetrayalConfig.MAX_LEVEL_INTERVAL.get();
    }


    public void modifyAttributes(Mob mob) {
        Level serverLevel = mob.level();
        ChunkPos mobChunkPos = mob.chunkPosition();

        ChunkPos spawnChunkPos = new ChunkPos(serverLevel.getSharedSpawnPos());
        long dx = (long) mobChunkPos.x - spawnChunkPos.x;
        long dz = (long) mobChunkPos.z - spawnChunkPos.z;
        long distanceSquared = dx * dx + dz * dz;

        int level = Math.min(maxLevel, (int) Math.sqrt(distanceSquared) / distanceInterval);
        long timeMultiplier = serverLevel.getGameTime() / timeInterval;


        AttributeUtil.setIfContains(mob, Attributes.MAX_HEALTH, instance -> {
            RangedAttributeAccessor attributeAccessor = (RangedAttributeAccessor) instance.getAttribute().value();
            attributeAccessor.maxValue(Double.MAX_VALUE);
            return difficultyFormulas.maxHealth(instance.getBaseValue(), level, timeMultiplier);
        });
        mob.setHealth(mob.getMaxHealth());
        AttributeUtil.setIfContains(mob, Attributes.MOVEMENT_SPEED, instance -> difficultyFormulas.movementSpeed(instance.getBaseValue(), level, timeMultiplier));
        AttributeUtil.setIfContains(mob, Attributes.MOVEMENT_EFFICIENCY, instance -> difficultyFormulas.movementEfficiency(instance.getBaseValue(), level, timeMultiplier));
        AttributeUtil.setIfContains(mob, Attributes.ATTACK_DAMAGE, instance -> difficultyFormulas.attackDamage(instance.getBaseValue(), level, timeMultiplier));
        AttributeUtil.setIfContains(mob, Attributes.ARMOR, instance -> difficultyFormulas.armor(instance.getBaseValue(), level, timeMultiplier));
        AttributeUtil.setIfContains(mob, Attributes.KNOCKBACK_RESISTANCE, instance -> difficultyFormulas.knockback(instance.getBaseValue(), level, timeMultiplier));
        AttributeUtil.setIfContains(mob, Attributes.SAFE_FALL_DISTANCE, instance -> difficultyFormulas.safeFallDistance(instance.getBaseValue(), level, timeMultiplier));


    }

}
