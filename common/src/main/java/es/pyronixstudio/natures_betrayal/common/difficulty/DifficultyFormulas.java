package es.pyronixstudio.natures_betrayal.common.difficulty;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.formulas.AbstractFormulas;
import redempt.crunch.CompiledExpression;

public class DifficultyFormulas extends AbstractFormulas{

    public final CompiledExpression maxHealthFormula;
    public final CompiledExpression attackDamageFormula;
    public final CompiledExpression armorFormula;
    public final CompiledExpression knockbackFormula;
    public final CompiledExpression movementSpeedFormula;
    public final CompiledExpression movementEfficiencyFormula;
    public final CompiledExpression safeFallDistanceFormula;


    public DifficultyFormulas(){
        super(new String[] {"base", "level", "maxLevel", "timeMultiplier"});

        this.maxHealthFormula = fromConfig(NaturesBetrayalConfig.MAX_HEALTH_FORMULA);
        this.attackDamageFormula = fromConfig(NaturesBetrayalConfig.ATTACK_DAMAGE_FORMULA);
        this.armorFormula = fromConfig(NaturesBetrayalConfig.ARMOR_FORMULA);
        this.knockbackFormula = fromConfig(NaturesBetrayalConfig.KNOCKBACK_RESISTANCE_FORMULA);
        this.movementSpeedFormula = fromConfig(NaturesBetrayalConfig.MOVEMENT_SPEED_FORMULA);
        this.movementEfficiencyFormula = fromConfig(NaturesBetrayalConfig.MOVEMENT_EFFICIENCY_FORMULA);
        this.safeFallDistanceFormula = fromConfig(NaturesBetrayalConfig.SAFE_FALL_DISTANCE_FORMULA);
    }

    public double calculate(DifficultyContext ctx, double base, CompiledExpression compiledExpression){
        return compiledExpression.evaluate(base, ctx.level, ctx.maxLevel, ctx.timeMultiplier);
    }

}
