package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import es.pyronixstudio.natures_betrayal.common.entity.equipment.MobEquipment;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity implements MobEquipment {

    @Unique
    private ItemStack naturesBetrayal$rangedWeapon = ItemStack.EMPTY;
    @Unique
    private ItemStack naturesBetrayal$meleeWeapon = ItemStack.EMPTY;
    @Unique
    private ItemStack naturesBetrayal$tool = ItemStack.EMPTY;

    protected MobMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public ItemStack naturesBetrayal$getRangedWeapon() {
        return this.naturesBetrayal$rangedWeapon;
    }

    @Override
    public ItemStack naturesBetrayal$getMeleeWeapon() {
        return this.naturesBetrayal$meleeWeapon;
    }

    @Override
    public ItemStack naturesBetrayal$getTool() {
        return this.naturesBetrayal$tool;
    }

    @Override
    public void naturesBetrayal$setRangedWeapon(ItemStack stack) {
        this.naturesBetrayal$rangedWeapon = stack;
    }

    @Override
    public void naturesBetrayal$setMeleeWeapon(ItemStack stack) {
        this.naturesBetrayal$meleeWeapon = stack;
    }

    @Override
    public void naturesBetrayal$setTool(ItemStack stack) {
        this.naturesBetrayal$tool = stack;
    }

}
