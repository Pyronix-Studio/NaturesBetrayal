package es.pyronixstudio.natures_betrayal.common.entity.equipment;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.difficulty.DifficultyFormulas;
import redempt.crunch.CompiledExpression;

public class EquipmentFormulas extends DifficultyFormulas {

    public final CompiledExpression skeletonPickaxeProb;
    public final CompiledExpression skeletonExplosiveArrowProb;
    public final CompiledExpression zombiePickageProb;
    public final CompiledExpression zombieTntProb;



    public EquipmentFormulas(){
        this.skeletonPickaxeProb = fromConfig(NaturesBetrayalConfig.SKELETON_PICKAXE_EQUIP_FORMULA);
        this.skeletonExplosiveArrowProb = fromConfig(NaturesBetrayalConfig.SKELETON_EXPLOSIVE_ARROW_EQUIP_FORMULA);
        this.zombiePickageProb = fromConfig(NaturesBetrayalConfig.ZOMBIE_PICKAXE_EQUIP_FORMULA);
        this.zombieTntProb = fromConfig(NaturesBetrayalConfig.ZOMBIE_TNT_EQUIP_FORMULA);

    }

}
