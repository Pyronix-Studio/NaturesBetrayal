package es.pyronixstudio.natures_betrayal.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.providers.VanillaEnchantmentProviders;
import net.minecraft.world.level.Level;

public class EnchantUtil {

    public static void enchantItem(ItemStack stack, Level level, RandomSource random, BlockPos pos) {
        EnchantmentHelper.enchantItemFromProvider(
                stack,
                level.registryAccess(),
                VanillaEnchantmentProviders.MOB_SPAWN_EQUIPMENT,
                level.getCurrentDifficultyAt(pos),
                random
        );
    }

}
