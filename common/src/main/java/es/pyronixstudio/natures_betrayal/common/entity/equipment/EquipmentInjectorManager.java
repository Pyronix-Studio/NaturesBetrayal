package es.pyronixstudio.natures_betrayal.common.entity.equipment;

import es.pyronixstudio.natures_betrayal.common.difficulty.DifficultyContext;
import es.pyronixstudio.natures_betrayal.common.entity.skeleton.SkeletonExtension;
import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.minecraft.data.Main;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;

public class EquipmentInjectorManager {

    public static EquipmentInjectorManager INSTANCE;

    public static void load(){
        if(INSTANCE == null)
            INSTANCE = new EquipmentInjectorManager();
    }
    private final EquipmentFormulas equipmentFormulas = new EquipmentFormulas();
    private final Map<Class<? extends LivingEntity>, EquipmentContext> equipmentContextMap = new HashMap<>();

    private EquipmentInjectorManager(){
       register(Skeleton.class, EquipmentContext.builder()
               .add(EquipmentContext.EquipmentEntryBuilder.builder()
                       .probExpression(equipmentFormulas.skeletonPickaxeProb)
                       .equipmentSlot(EquipmentSlot.MAINHAND)
                       .item(Items.IRON_PICKAXE)
                       .count(1)
                       .disableSet()
                       .onEquip((entity, stack) -> {
                           SkeletonExtension skeletonExtension = (SkeletonExtension) entity;
                           skeletonExtension.naturesBetrayal$SetTool(stack);
                       }))
               .add(EquipmentContext.EquipmentEntryBuilder.builder()
                       .probExpression(equipmentFormulas.skeletonExplosiveArrowProb)
                       .equipmentSlot(EquipmentSlot.OFFHAND)
                       .item(Registries.ITEMS.EXPLOSIVE_ARROW.get())
                       .count(1)
               ));

        register(Zombie.class, EquipmentContext.builder()
                .add(EquipmentContext.EquipmentEntryBuilder.builder()
                        .probExpression(equipmentFormulas.zombiePickageProb)
                        .equipmentSlot(EquipmentSlot.MAINHAND)
                        .item(Items.IRON_PICKAXE)
                        .count(1))
                .add(EquipmentContext.EquipmentEntryBuilder.builder()
                        .probExpression(equipmentFormulas.zombieTntProb)
                        .equipmentSlot(EquipmentSlot.MAINHAND)
                        .item(Items.TNT)
                        .count(1))

        );

    }


    private void register(Class<? extends LivingEntity> livingEntityClass, EquipmentContext context){
        equipmentContextMap.put(livingEntityClass, context);
    }

    public void populate(Mob mob, DifficultyContext difficultyContext){
        RandomSource randomSource = mob.getRandom();
        for(Map.Entry<Class<? extends LivingEntity>, EquipmentContext> entry : equipmentContextMap.entrySet()){
            Class<? extends LivingEntity> key = entry.getKey();
            if(mob.getClass().isAssignableFrom(key)){
                EquipmentContext equipmentContext = entry.getValue();
                equipmentContext.tryPopulate(mob, randomSource, equipmentFormulas, difficultyContext);
            }
        }
    }


}
