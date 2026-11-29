package es.pyronixstudio.natures_betrayal.common.entity.goals;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BreakBlocksGoal extends AbstractRemoveBlockGoal {
    private final Set<Block> blocks = new HashSet<>();
    private float breakSpeed = 0.5F;
    private float breakProgress;
    private int lastStage = -1;

    public BreakBlocksGoal(PathfinderMob removerMob, double speedModifier, int horizontalRange, int verticalRange, Block... blocks) {
        super(removerMob, speedModifier, horizontalRange, verticalRange);
        this.blocks.addAll(Arrays.asList(blocks));
    }

    @Override
    protected boolean isValidBlock(LevelReader level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return blocks.contains(state.getBlock());
    }

    public void addBlocksInTag(TagKey<Block> tagKey){
       for(Holder<Block> blockHolder : BuiltInRegistries.BLOCK.getTagOrEmpty(tagKey)){
           Block block = blockHolder.value();
           this.blocks.add(block);
       }
    }
    public void addAllBlocksInTag(List<TagKey<Block>> tagKeys){
        for(TagKey<Block> tag : tagKeys)
            addBlocksInTag(tag);
    }

    @Override
    public void start() {
        super.start();
        this.resetProgress();
    }

    @Override
    public void stop() {
        this.clearCracks();
        super.stop();
        this.resetProgress();
    }

    @Override
    protected void tickDestroy(Level level, BlockPos pos, int ticksSinceReachedGoal) {
        BlockState state = level.getBlockState(pos);
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0F) {
            return;
        }

        if (ticksSinceReachedGoal == 0) {
            this.resetProgress();
        }

        removerMob.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);

        if (ticksSinceReachedGoal % 10 == 0) {
            removerMob.swing(InteractionHand.MAIN_HAND);
        }

        float delta = hardness == 0.0F ? 1.0F : breakSpeed / hardness / 30.0F;
        this.breakProgress += delta;

        if (this.breakProgress >= 1.0F) {
            level.destroyBlockProgress(removerMob.getId(), pos, -1);
            level.destroyBlock(pos, true, removerMob);
            this.resetProgress();
            return;
        }

        int stage = (int) (this.breakProgress * 10.0F);
        if (stage != this.lastStage) {
            level.destroyBlockProgress(removerMob.getId(), pos, stage);
            this.lastStage = stage;
        }
    }

    private void resetProgress() {
        this.breakProgress = 0.0F;
        this.lastStage = -1;
    }

    private void clearCracks() {
        Level level = removerMob.level();
        if (!level.isClientSide) {
            level.destroyBlockProgress(removerMob.getId(), this.blockPos, -1);
        }
    }

    public Set<Block> getBlocks() {
        return blocks;
    }


    public float getBreakSpeed() {
        return breakSpeed;
    }

    public void setBreakSpeed(float breakSpeed) {
        this.breakSpeed = breakSpeed;
    }
}