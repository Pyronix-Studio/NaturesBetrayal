package es.pyronixstudio.natures_betrayal.common.mixins.mobs.injects;

import es.pyronixstudio.natures_betrayal.common.config.NaturesBetrayalConfig;
import es.pyronixstudio.natures_betrayal.common.entity.ai.EnumToolActivated;
import es.pyronixstudio.natures_betrayal.common.entity.skeleton.SkeletonExtension;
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
public abstract class SkeletonMixin extends Monster implements SkeletonExtension {

    @Unique
    private ItemStack naturesBetrayal$rangedWeapon = ItemStack.EMPTY;
    @Unique
    private ItemStack naturesBetrayal$meleeWeapon = ItemStack.EMPTY;
    @Unique
    private ItemStack naturesBetrayal$tool = ItemStack.EMPTY;


    @Unique
    private EnumToolActivated naturesBetrayal$toolUsing = EnumToolActivated.RANGED;

    protected SkeletonMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void naturesBetrayal$populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty, CallbackInfo ci) {
        naturesBetrayal$rangedWeapon = getWeaponItem();
        naturesBetrayal$meleeWeapon = getItem(naturesBetrayal$meleeWeapon, Items.IRON_SWORD, true);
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
        naturesBetrayal$rangedWeapon = getItem(ItemStack.parseOptional(registryAccess(), compoundTag.getCompound(Registries.KEYS.RANGED_WEAPON)), Items.BOW, false);
        naturesBetrayal$meleeWeapon = getItem(ItemStack.parseOptional(registryAccess(), compoundTag.getCompound(Registries.KEYS.MELEE_WEAPON)), Items.IRON_SWORD, true);
        naturesBetrayal$tool = ItemStack.parseOptional(registryAccess(), compoundTag.getCompound(Registries.KEYS.MOB_TOOL));
        naturesBetrayal$toolUsing = EnumToolActivated.VALUES[compoundTag.getInt(Registries.KEYS.TOOL_ACTIVATED)];
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.put(Registries.KEYS.RANGED_WEAPON, naturesBetrayal$rangedWeapon.save(registryAccess()));
        compound.put(Registries.KEYS.MELEE_WEAPON, naturesBetrayal$meleeWeapon.save(registryAccess()));
        if(!naturesBetrayal$tool.isEmpty())
            compound.put(Registries.KEYS.MOB_TOOL, naturesBetrayal$tool.save(registryAccess()));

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
        setItemSlot(EquipmentSlot.MAINHAND, naturesBetrayal$meleeWeapon);
    }

    @Unique
    private void naturesBetrayal$SetRangedWeapon() {
        if(naturesBetrayal$toolUsing == EnumToolActivated.RANGED)return;
        naturesBetrayal$toolUsing = EnumToolActivated.RANGED;
        setItemSlot(EquipmentSlot.MAINHAND, naturesBetrayal$rangedWeapon);
    }

    @Override
    public void naturesBetrayal$SetTool(ItemStack stack) {
        this.naturesBetrayal$tool = stack;
    }

    @Unique
    private void naturesBetrayal$SetTool() {
        if(naturesBetrayal$tool.isEmpty())return;
        if(naturesBetrayal$toolUsing == EnumToolActivated.TOOL)return;
        naturesBetrayal$toolUsing = EnumToolActivated.TOOL;
        setItemSlot(EquipmentSlot.MAINHAND, naturesBetrayal$tool);
    }
}