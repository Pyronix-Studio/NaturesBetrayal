package es.pyronixstudio.natures_betrayal.common.difficulty;

import com.ezylang.evalex.BaseException;
import com.ezylang.evalex.Expression;
import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.config.ConfigSpec;
import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;

import java.util.Map;

public class DifficultyFormulas {

    private final Expression maxHealthFormula;
    private final Expression attackDamageFormula;
    private final Expression armorFormula;
    private final Expression knockbackFormula;
    private final Expression movementEfficiencyFormula;
    private final Expression safeFallDistanceFormula;


    public DifficultyFormulas(){
        this.maxHealthFormula = fromConfig(NaturesBetrayalConfig.MAX_HEALTH_FORMULA);
        this.attackDamageFormula = fromConfig(NaturesBetrayalConfig.ATTACK_DAMAGE_FORMULA);
        this.armorFormula = fromConfig(NaturesBetrayalConfig.ARMOR_FORMULA);
        this.knockbackFormula = fromConfig(NaturesBetrayalConfig.KNOCKBACK_RESISTANCE_FORMULA);
        this.movementEfficiencyFormula = fromConfig(NaturesBetrayalConfig.MOVEMENT_EFFICIENCY_FORMULA);
        this.safeFallDistanceFormula = fromConfig(NaturesBetrayalConfig.SAFE_FALL_DISTANCE_FORMULA);
    }

    public double maxHealth(double base, Map<String, ?> variables){
        return calc(maxHealthFormula, base, variables);
    }

    public double attackDamage(double base, Map<String, ?> variables){
        return calc(attackDamageFormula,  base, variables);
    }

    public double armor(double base, Map<String, ?> variables){
        return calc(armorFormula,  base, variables);
    }

    public double knockback(double base, Map<String, ?> variables){
        return calc(knockbackFormula,  base, variables);
    }

    public double movementEfficiency(double base, Map<String, ?> variables){
        return calc(movementEfficiencyFormula,  base, variables);
    }

    public double safeFallDistance(double base, Map<String, ?> variables){
        return calc(safeFallDistanceFormula,  base, variables);
    }

    private double calc(Expression expression, double base, Map<String, ?> variables){
        try{
            double result = expression.withValues(variables).with("base", base).evaluate().getNumberValue().doubleValue();
            return Double.isFinite(result) ? result : Double.MAX_VALUE;
        }catch (BaseException ex){
            NaturesBetrayal.LOGGER.error("Error al parsear la operacion matematica", ex);
        }
        return 0.0D;
    }

    private Expression fromConfig(ConfigSpec.Entry<String> conf){
        return new Expression(conf.get());
    }

}
