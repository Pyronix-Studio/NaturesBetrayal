package es.pyronixstudio.natures_betrayal.common.registries;

import es.pyronixstudio.natures_betrayal.common.items.ExplosiveArrowItem;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.function.Supplier;

public final class ItemRegistry {

    public final DeferredRegistry<Item> REGISTRY = new DeferredRegistry<>();


    public final DeferredRegistry.RegistryObject<Item> EXPLOSIVE_ARROW = register("explosive_arrow", () -> new ExplosiveArrowItem(new Item.Properties().stacksTo(16)));


    private DeferredRegistry.RegistryObject<Item> register(String name, Supplier<Item> itemSupplier) {
        return  REGISTRY.register(name, () -> {
            Item item = itemSupplier.get();
            if(item instanceof ArrowItem arrowItem)
                DispenserBlock.registerProjectileBehavior(arrowItem);
            return item;
        });
    }


}
