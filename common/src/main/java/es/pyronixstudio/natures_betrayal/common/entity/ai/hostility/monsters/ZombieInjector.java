package es.pyronixstudio.natures_betrayal.common.entity.ai.hostility.monsters;

import es.pyronixstudio.natures_betrayal.common.entity.ai.IClassTypeInjector;
import es.pyronixstudio.natures_betrayal.common.entity.custom_phantom.PhantomRiderGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.BreakBlocksGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.BridgeGoal;
import es.pyronixstudio.natures_betrayal.common.entity.goals.MobBreakGoal;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class ZombieInjector implements IClassTypeInjector {

    private static final Class<?>[] TARGETS = new Class<?>[]{Zombie.class};

    @Override
    public Class<?>[] targets() {
        return TARGETS;
    }

    @Override
    public void inject(Mob mob, GoalSelector goalSelector, GoalSelector targetSelector, EntityType<?> entityType, Level level) {
        if(!(mob instanceof PathfinderMob pf))return;
        desplazarGoals(2, goalSelector);

        WrappedGoal zombieAttack = cutWrappedGoal(goalSelector, MeleeAttackGoal.class);
        if (zombieAttack != null) {
            int priority =  zombieAttack.getPriority();

            goalSelector.addGoal(priority, new MobBreakGoal(pf));
            goalSelector.addGoal(priority + 1, new BridgeGoal(pf));
            goalSelector.addGoal(priority + 2, zombieAttack.getGoal());

            goalSelector.addGoal(priority + 3, new PhantomRiderGoal(pf));
            BreakBlocksGoal breakBlocksGoal = new BreakBlocksGoal(pf,1.0F, 9, 3,
                    Blocks.CHEST, Blocks.BARREL, Blocks.WALL_TORCH, Blocks.TORCH,  Blocks.SOUL_TORCH, Blocks.SOUL_WALL_TORCH,
                    Blocks.REDSTONE_TORCH, Blocks.REDSTONE_WALL_TORCH, Blocks.REDSTONE_LAMP,
                    Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE, Blocks.LANTERN, Blocks.SOUL_LANTERN, Blocks.BEACON,
                    Blocks.CAULDRON, Blocks.ENCHANTING_TABLE, Blocks.HOPPER, Blocks.PISTON, Blocks.STICKY_PISTON,
                    Blocks.DROPPER, Blocks.DISPENSER, Blocks.CRAFTER, Blocks.TRAPPED_CHEST, Blocks.OBSERVER,
                    Blocks.BREWING_STAND, Blocks.CRAFTING_TABLE, Blocks.STONECUTTER, Blocks.CARTOGRAPHY_TABLE,
                    Blocks.FLETCHING_TABLE, Blocks.SMITHING_TABLE, Blocks.GRINDSTONE, Blocks.LOOM, Blocks.FURNACE,
                    Blocks.SMOKER, Blocks.BLAST_FURNACE, Blocks.COMPOSTER, Blocks.NOTE_BLOCK, Blocks.JUKEBOX,
                    Blocks.CONDUIT, Blocks.LODESTONE, Blocks.BOOKSHELF, Blocks.CHISELED_BOOKSHELF, Blocks.LECTERN,
                    Blocks.RESPAWN_ANCHOR, Blocks.END_ROD,
                    Blocks.COPPER_BULB,  Blocks.EXPOSED_COPPER_BULB,  Blocks.OXIDIZED_COPPER_BULB,
                    Blocks.WAXED_COPPER_BULB,  Blocks.WAXED_EXPOSED_COPPER_BULB,  Blocks.WAXED_OXIDIZED_COPPER_BULB,
                    Blocks.WEATHERED_COPPER_BULB,  Blocks.WAXED_WEATHERED_COPPER_BULB,
                    Blocks.PISTON_HEAD

            );
            breakBlocksGoal.addAllBlocksInTag(List.of(
                    BlockTags.BEDS, BlockTags.CANDLES, BlockTags.SHULKER_BOXES, BlockTags.ANVIL, BlockTags.RAILS

            ));
            goalSelector.addGoal(priority + 4, breakBlocksGoal);

        }
    }
}
