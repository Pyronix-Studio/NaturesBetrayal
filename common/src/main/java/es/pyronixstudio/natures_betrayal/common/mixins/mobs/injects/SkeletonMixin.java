package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.entity.ai.EnumToolActivated;
import es.pyronixstudio.natures_betrayal.common.entity.equipment.MobEquipment;
import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import es.pyronixstudio.natures_betrayal.common.util.EnchantUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSkeleton.class)
public abstract class SkeletonMixin extends Monster implements MobEquipment {

    @Unique
    private EnumToolActivated naturesBetrayal$toolUsing = EnumToolActivated.RANGED;

    protected SkeletonMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void naturesBetrayal$populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
        this.naturesBetrayal$setRangedWeapon(getWeaponItem());
        this.naturesBetrayal$setMeleeWeapon(getItem(this.naturesBetrayal$getMeleeWeapon(), Items.IRON_SWORD, true));
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void naturesBetrayal$aiStep(CallbackInfo ci) {
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;


        if(hasLineOfSight(target)){
            if (!naturesBetrayal$isInMele(target) ) {
                naturesBetrayal$SetRangedWeapon();
                return;
            }
            naturesBetrayal$SetMeleeWeapon();
            return;
        }

        naturesBetrayal$SetTool();


    }

    @Unique
    private boolean naturesBetrayal$isInMele(LivingEntity target) {
        double configDistance = NaturesBetrayalConfig.SKELETON_MELEE_WEAPON.get();
        return distanceToSqr(target) < configDistance * configDistance;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void naturesBetrayal$readAdditionalSaveData(CompoundTag compoundTag, CallbackInfo ci) {
        this.naturesBetrayal$setRangedWeapon(getItem(ItemStack.parseOptional(registryAccess(), compoundTag.getCompound(Registries.KEYS.RANGED_WEAPON)), Items.BOW, false));
        this.naturesBetrayal$setMeleeWeapon(getItem(ItemStack.parseOptional(registryAccess(), compoundTag.getCompound(Registries.KEYS.MELEE_WEAPON)), Items.IRON_SWORD, true));
        this.naturesBetrayal$setTool(ItemStack.parseOptional(registryAccess(), compoundTag.getCompound(Registries.KEYS.MOB_TOOL)));
        naturesBetrayal$toolUsing = EnumToolActivated.VALUES[compoundTag.getInt(Registries.KEYS.TOOL_ACTIVATED)];
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.put(Registries.KEYS.RANGED_WEAPON, naturesBetrayal$getRangedWeapon().save(registryAccess()));
        compound.put(Registries.KEYS.MELEE_WEAPON, naturesBetrayal$getMeleeWeapon().save(registryAccess()));
        if(!naturesBetrayal$getTool().isEmpty())
            compound.put(Registries.KEYS.MOB_TOOL, naturesBetrayal$getTool().save(registryAccess()));

        compound.putInt(Registries.KEYS.TOOL_ACTIVATED, naturesBetrayal$toolUsing.ordinal());

    }

    @Unique
    private ItemStack getItem(ItemStack original, Item defaultItem, boolean enchant) {

        if (original != null && !original.isEmpty()) {
            return original;
        }
        ItemStack defaultStack = new ItemStack(defaultItem, 1);
        if (enchant)
            EnchantUtil.enchantItem(defaultStack, level(), random, blockPosition());
        return defaultStack;
    }


    @Unique
    private void naturesBetrayal$SetMeleeWeapon() {
        if(naturesBetrayal$toolUsing == EnumToolActivated.MELEE)return;
        naturesBetrayal$toolUsing = EnumToolActivated.MELEE;
        setItemSlot(EquipmentSlot.MAINHAND, naturesBetrayal$getMeleeWeapon());
    }

    @Unique
    private void naturesBetrayal$SetRangedWeapon() {
        if(naturesBetrayal$toolUsing == EnumToolActivated.RANGED)return;
        naturesBetrayal$toolUsing = EnumToolActivated.RANGED;
        setItemSlot(EquipmentSlot.MAINHAND, naturesBetrayal$getRangedWeapon());
    }

    @Unique
    private void naturesBetrayal$SetTool() {
        if(naturesBetrayal$getTool().isEmpty())return;
        if(naturesBetrayal$toolUsing == EnumToolActivated.TOOL)return;
        naturesBetrayal$toolUsing = EnumToolActivated.TOOL;
        setItemSlot(EquipmentSlot.MAINHAND, naturesBetrayal$getTool());
    }
}
