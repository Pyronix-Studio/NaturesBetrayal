package es.pyronixstudio.natures_betrayal.common.difficulty;

import es.pyronixstudio.natures_betrayal.common.config.ConfigSpec;
import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import redempt.crunch.CompiledExpression;
import redempt.crunch.Crunch;
import redempt.crunch.functional.EvaluationEnvironment;

public class DifficultyFormulas {

    private static final String[] VAR_NAMES = {"base", "level", "timeMultiplier"};
    private final CompiledExpression maxHealthFormula;
    private final CompiledExpression attackDamageFormula;
    private final CompiledExpression armorFormula;
    private final CompiledExpression knockbackFormula;
    private final CompiledExpression movementSpeedFormula;
    private final CompiledExpression movementEfficiencyFormula;
    private final CompiledExpression safeFallDistanceFormula;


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

    public double maxHealth(double base, int level, long timeMultiplier){
        return maxHealthFormula.evaluate(base, level, timeMultiplier);
    }

    public double attackDamage(double base, int level, long timeMultiplier){
        return attackDamageFormula.evaluate(base, level, timeMultiplier);
    }

    public double armor(double base, int level, long timeMultiplier){
        return armorFormula.evaluate(base, level, timeMultiplier);
    }

    public double knockback(double base, int level, long timeMultiplier){
        return knockbackFormula.evaluate(base, level, timeMultiplier);
    }

    public double movementSpeed(double base, int level, long timeMultiplier){
        return movementSpeedFormula.evaluate(base, level, timeMultiplier);
    }

    public double movementEfficiency(double base, int level, long timeMultiplier){
        return movementEfficiencyFormula.evaluate(base, level, timeMultiplier);
    }

    public double safeFallDistance(double base, int level, long timeMultiplier){
        return safeFallDistanceFormula.evaluate(base, level, timeMultiplier);
    }

    private CompiledExpression fromConfig(ConfigSpec.Entry<String> conf, EvaluationEnvironment evaluationEnvironment){
        return Crunch.compileExpression(conf.get(), evaluationEnvironment);
    }

}
