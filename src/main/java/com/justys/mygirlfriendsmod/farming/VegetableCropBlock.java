package com.justys.mygirlfriendsmod.farming;
import java.util.function.Supplier;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * A vegetable growing on farmland. It works exactly like vanilla wheat or carrots:
 * 8 growth stages (age 0 to 7), grows faster with light and water, and bone meal speeds it up.
 *
 * The only thing vanilla's CropBlock doesn't know is which item plants it
 * (used for middle-click "pick block" in creative), so we pass that in.
 * It's a Supplier because the seed item is registered after the block.
 */
public class VegetableCropBlock extends CropBlock {
    private final Supplier<? extends ItemLike> seed;

    public VegetableCropBlock(Supplier<? extends ItemLike> seed, BlockBehaviour.Properties properties) {
        super(properties);
        this.seed = seed;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return this.seed.get();
    }
}
