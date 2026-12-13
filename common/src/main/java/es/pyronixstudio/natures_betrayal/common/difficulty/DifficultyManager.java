package es.pyronixstudio.natures_betrayal.common.difficulty;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.mixins.mobs.accessor.RangedAttributeAccessor;
import es.pyronixstudio.natures_betrayal.common.util.AttributeUtil;
import es.pyronixstudio.natures_betrayal.common.util.MathUtil;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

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


    public void modifyAttributes(Mob mob){
        Level serverLevel = mob.level();
        ChunkPos mobChunkPos = mob.chunkPosition();

        Map<String, Object> variables = getVariables(serverLevel, mobChunkPos);


        AttributeUtil.setIfContains(mob, Attributes.MAX_HEALTH, instance -> {
            RangedAttributeAccessor attributeAccessor = (RangedAttributeAccessor) instance.getAttribute().value();
            attributeAccessor.maxValue(Double.MAX_VALUE);
            return difficultyFormulas.maxHealth(instance.getBaseValue(), variables);
        });
        mob.setHealth(mob.getMaxHealth());
        AttributeUtil.setIfContains(mob, Attributes.MOVEMENT_SPEED, instance -> difficultyFormulas.movementEfficiency(instance.getBaseValue(), variables));
        AttributeUtil.setIfContains(mob, Attributes.ATTACK_DAMAGE, instance -> difficultyFormulas.attackDamage(instance.getBaseValue(), variables));
        AttributeUtil.setIfContains(mob, Attributes.ARMOR, instance -> difficultyFormulas.armor(instance.getBaseValue(), variables));
        AttributeUtil.setIfContains(mob, Attributes.KNOCKBACK_RESISTANCE, instance -> difficultyFormulas.knockback(instance.getBaseValue(), variables));
        AttributeUtil.setIfContains(mob, Attributes.MOVEMENT_EFFICIENCY, instance -> difficultyFormulas.movementEfficiency(instance.getBaseValue(), variables));
        AttributeUtil.setIfContains(mob, Attributes.SAFE_FALL_DISTANCE, instance -> difficultyFormulas.safeFallDistance(instance.getBaseValue(), variables));


    }

    private @NotNull Map<String, Object> getVariables(Level serverLevel, ChunkPos mobChunkPos) {
        ChunkPos spawnChunkPos = new ChunkPos(serverLevel.getSharedSpawnPos());
        long dx = (long) mobChunkPos.x - spawnChunkPos.x;
        long dz = (long) mobChunkPos.z - spawnChunkPos.z;
        long distanceSquared = dx * dx + dz * dz;

        int level = (int) (MathUtil.sqrt(distanceSquared) / distanceInterval);
        long timeMultiplier = serverLevel.getGameTime() / timeInterval;


        Map<String, Object> variables = new HashMap<>();
        variables.put("level", Math.min(maxLevel, level));
        variables.put("timeMultiplier", timeMultiplier);
        return variables;
    }


}
