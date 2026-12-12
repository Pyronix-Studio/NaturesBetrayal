package es.pyronixstudio.natures_betrayal.common.entity;

import es.pyronixstudio.natures_betrayal.common.registries.Registries;
import net.minecraft.core.Position;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ExplosiveArrowEntity extends AbstractArrow {


    public static ExplosiveArrowEntity create(EntityType<? extends AbstractArrow> entityType, Level level){
        return new ExplosiveArrowEntity(entityType, level);
    }

    public ExplosiveArrowEntity(EntityType<? extends AbstractArrow> entityType, Level level) {
        super(entityType, level);
    }

    public ExplosiveArrowEntity(Level level, double x, double y, double z, ItemStack arrows, @Nullable ItemStack weapon) {
        super(Registries.ENTITY_TYPES.EXPLOSIVE_ARROW.get(), x, y, z, level, arrows, weapon);

    }
    public ExplosiveArrowEntity(Level level, Position position, ItemStack arrows) {
        this(level, position.x(), position.y(), position.z(), arrows, null);
    }


    public ExplosiveArrowEntity(Level level, LivingEntity livingEntity, ItemStack itemStack, @Nullable ItemStack itemStack2) {
        super(Registries.ENTITY_TYPES.EXPLOSIVE_ARROW.get(), livingEntity, level, itemStack, itemStack2);
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        explode();
    }

    @Override
    protected @NotNull ItemStack getDefaultPickupItem() {
        return new ItemStack(Registries.ITEMS.EXPLOSIVE_ARROW.get(), 1);
    }


    @Override
    protected void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        explode();
    }

    private void explode(){
        Level level = level();
        if(level.isClientSide())return;
        level.explode(this,
                Explosion.getDefaultDamageSource(level, this),
                null,
                getX(), getY(), getZ(),
                6.0f, true,
                Level.ExplosionInteraction.MOB);
        this.discard();

    }
}
