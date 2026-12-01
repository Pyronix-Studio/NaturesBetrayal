package es.pyronixstudio.natures_betrayal.common.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class RegistryUtil {

    public static <T extends Collection<Block>> void blocks(List<String> resourceKeys, T collection) {

        for (String resourceKey : resourceKeys) {
            TagKey<Block> blockTag = blockTag(resourceKey);

            if (blockTag != null) {
                blocks(blockTag, collection);
                continue;
            }

            Holder<Block> block = block(resourceKey);

            if (block == null) continue;

            collection.add(block.value());
        }
    }

    public static <T extends Collection<Block>> T blocks(List<String> resourceKeys, Supplier<T> supplier) {
        T collection = supplier.get();
        blocks(resourceKeys, collection);
        return collection;
    }

    public static TagKey<Block> blockTag(String resourceKey) {
        if (!resourceKey.startsWith("#")) return null;

        ResourceLocation location = ResourceLocation.parse(resourceKey.substring(1));
        return TagKey.create(Registries.BLOCK, location);
    }

    public static Holder<Block> block(String resourceKey) {
        ResourceLocation location = ResourceLocation.parse(resourceKey);

        Optional<Holder.Reference<Block>> holder = BuiltInRegistries.BLOCK.getHolder(location);

        return holder.orElse(null);
    }

    public static Iterable<Holder<Block>> blocks(TagKey<Block> blockTag) {
        return BuiltInRegistries.BLOCK.getTagOrEmpty(blockTag);
    }

    public static <T extends Collection<Block>> T blocks(TagKey<Block> blockTag, Supplier<T> supplier) {
        T collection = supplier.get();
        blocks(blockTag, collection);
        return collection;
    }

    public static <T extends Collection<Block>> void blocks(TagKey<Block> blockTag, T collection) {
        if (blockTag == null || collection == null) return;

        for (Holder<Block> holder : blocks(blockTag))
            collection.add(holder.value());
    }

    public static void foreachBlocks(TagKey<Block> blockTag, Consumer<Block> consumer) {
        for (Holder<Block> holder : blocks(blockTag))
            consumer.accept(holder.value());
    }
}
