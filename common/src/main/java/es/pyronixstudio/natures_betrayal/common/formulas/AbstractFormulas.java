package es.pyronixstudio.natures_betrayal.common.formulas;

import es.pyronixstudio.natures_betrayal.common.config.ConfigSpec;
import redempt.crunch.CompiledExpression;
import redempt.crunch.Crunch;
import redempt.crunch.functional.EvaluationEnvironment;

public class AbstractFormulas {

    protected final EvaluationEnvironment evaluationEnvironment;

    public AbstractFormulas(String[] varName){
        this.evaluationEnvironment = new EvaluationEnvironment();

        evaluationEnvironment.addFunction("fmax", 2, d -> Math.max(d[0], d[1]));
        evaluationEnvironment.addFunction("fmin", 2, d -> Math.min(d[0], d[1]));
        evaluationEnvironment.setVariableNames(varName);
    }


    protected CompiledExpression fromConfig(ConfigSpec.Entry<String> conf){
        return Crunch.compileExpression(conf.get(), evaluationEnvironment);
    }


}
