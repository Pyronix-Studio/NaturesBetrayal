package es.pyronixstudio.natures_betrayal.common.entity.equipment;

import net.minecraft.world.item.ItemStack;

public interface MobEquipment {

    ItemStack naturesBetrayal$getRangedWeapon();
    ItemStack naturesBetrayal$getMeleeWeapon();
    ItemStack naturesBetrayal$getTool();

    void naturesBetrayal$setRangedWeapon(ItemStack stack);
    void naturesBetrayal$setMeleeWeapon(ItemStack stack);
    void naturesBetrayal$setTool(ItemStack stack);
}
