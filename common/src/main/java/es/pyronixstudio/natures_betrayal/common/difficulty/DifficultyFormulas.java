package es.pyronixstudio.natures_betrayal.common.difficulty;

import es.pyronixstudio.natures_betrayal.common.config.ConfigSpec;
import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import redempt.crunch.CompiledExpression;
import redempt.crunch.Crunch;
import redempt.crunch.functional.EvaluationEnvironment;

public class DifficultyFormulas {

    private static final String[] VAR_NAMES = {"base", "level", "maxLevel", "timeMultiplier"};
    public final CompiledExpression maxHealthFormula;
    public final CompiledExpression attackDamageFormula;
    public final CompiledExpression armorFormula;
    public final CompiledExpression knockbackFormula;
    public final CompiledExpression movementSpeedFormula;
    public final CompiledExpression movementEfficiencyFormula;
    public final CompiledExpression safeFallDistanceFormula;


    public DifficultyFormulas(){
        EvaluationEnvironment evaluationEnvironment = new EvaluationEnvironment();
        evaluationEnvironment.setVariableNames(VAR_NAMES);
        this.maxHealthFormula = fromConfig(NaturesBetrayalConfig.MAX_HEALTH_FORMULA, evaluationEnvironment);
        this.attackDamageFormula = fromConfig(NaturesBetrayalConfig.ATTACK_DAMAGE_FORMULA, evaluationEnvironment);
        this.armorFormula = fromConfig(NaturesBetrayalConfig.ARMOR_FORMULA, evaluationEnvironment);
        this.knockbackFormula = fromConfig(NaturesBetrayalConfig.KNOCKBACK_RESISTANCE_FORMULA, evaluationEnvironment);
        this.movementSpeedFormula = fromConfig(NaturesBetrayalConfig.MOVEMENT_SPEED_FORMULA, evaluationEnvironment);
        this.movementEfficiencyFormula = fromConfig(NaturesBetrayalConfig.MOVEMENT_EFFICIENCY_FORMULA, evaluationEnvironment);
        this.safeFallDistanceFormula = fromConfig(NaturesBetrayalConfig.SAFE_FALL_DISTANCE_FORMULA, evaluationEnvironment);
    }

    public double calculate(DifficultyContext ctx, double base, CompiledExpression compiledExpression){
        return compiledExpression.evaluate(base, ctx.level, ctx.maxLevel, ctx.timeMultiplier);
    }


    private CompiledExpression fromConfig(ConfigSpec.Entry<String> conf, EvaluationEnvironment evaluationEnvironment){
        return Crunch.compileExpression(conf.get(), evaluationEnvironment);
    }

}
