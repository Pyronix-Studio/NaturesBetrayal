package es.pyronixstudio.natures_betrayal.common.util;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

import java.util.function.Function;

public final class AttributeUtil {

    public static void setIfContains(Mob mob, Holder<Attribute> attribute, Function<AttributeInstance, Double> function){
        AttributeInstance instance = mob.getAttribute(attribute);
        if(instance == null)
            return;
        double returnValue = function.apply(instance);
        instance.setBaseValue(returnValue);

    }

}
