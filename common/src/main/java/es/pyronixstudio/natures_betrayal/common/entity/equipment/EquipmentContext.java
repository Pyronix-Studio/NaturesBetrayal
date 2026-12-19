package es.pyronixstudio.natures_betrayal.common.entity.equipment;

import es.pyronixstudio.natures_betrayal.common.difficulty.DifficultyContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import redempt.crunch.CompiledExpression;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;

public class EquipmentContext {

    public static final class EquipmentEntryBuilder {
        private CompiledExpression probExpression;
        private EquipmentSlot equipmentSlot;
        private Item item;
        private int count = 1;
        private BiConsumer<LivingEntity, ItemStack> biconsumer = (entity, stack) -> {};
        private boolean disabledSet = false;
        private EquipmentEntryBuilder() {}

        public static EquipmentEntryBuilder builder() {
            return new EquipmentEntryBuilder();
        }

        public EquipmentEntryBuilder probExpression(CompiledExpression probExpression) {
            this.probExpression = probExpression;
            return this;
        }

        public EquipmentEntryBuilder disableSet(){
            this.disabledSet = true;
            return this;
        }

        public EquipmentEntryBuilder equipmentSlot(EquipmentSlot equipmentSlot) {
            this.equipmentSlot = equipmentSlot;
            return this;
        }

        public EquipmentEntryBuilder item(Item item) {
            this.item = item;
            return this;
        }

        public EquipmentEntryBuilder count(int count) {
            this.count = count;
            return this;
        }

        public EquipmentEntryBuilder onEquip(BiConsumer<LivingEntity, ItemStack> biconsumer) {
            this.biconsumer = biconsumer;
            return this;
        }

    }


    private final Set<EquipmentEntryBuilder> stacks = new HashSet<>();

    public static EquipmentContext builder(){
        return new EquipmentContext();
    }

    private EquipmentContext(){}

    public EquipmentContext add(EquipmentEntryBuilder equipmentEntryBuilder){
        stacks.add(equipmentEntryBuilder);
        return this;
    }

    public void tryPopulate(LivingEntity livingEntity, RandomSource random, EquipmentFormulas equipmentFormulas, DifficultyContext difficultyContext){
        for(EquipmentEntryBuilder equipmentEntry : stacks){
            int prob = (int)equipmentFormulas.calculate(difficultyContext, 1, equipmentEntry.probExpression);
            if(random.nextInt(100) + 1 <= prob){
                ItemStack stack = new ItemStack(equipmentEntry.item, equipmentEntry.count);
                if(!equipmentEntry.disabledSet)
                    livingEntity.setItemSlot(equipmentEntry.equipmentSlot, stack);
                BiConsumer<LivingEntity, ItemStack> itemStackConsumer = equipmentEntry.biconsumer;
                if(itemStackConsumer != null)
                    itemStackConsumer.accept(livingEntity, stack);
            }
        }
    }


}
