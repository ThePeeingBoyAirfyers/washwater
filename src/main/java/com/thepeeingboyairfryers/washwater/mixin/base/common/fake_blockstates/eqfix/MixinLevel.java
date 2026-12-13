package com.thepeeingboyairfryers.washwater.mixin.base.common.fake_blockstates.eqfix;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.thepeeingboyairfryers.washwater.util.WWBlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * This is why faking blockstates is problematic...
 */
@Mixin(Level.class)
public class MixinLevel {

    @Definition(id = "blockstate1", local = @Local(type = BlockState.class, ordinal = 1))
    @Definition(id = "blockstate2", local = @Local(type = BlockState.class, ordinal = 2))
    @Expression("blockstate2 == blockstate1")
    @ModifyExpressionValue(
            method = "markAndNotifyBlock",
            at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private boolean markAndNotifyBlockCheck(boolean original,
                                            @Local(type = BlockState.class, ordinal = 1, argsOnly = true) BlockState blockstate1,
                                            @Local(type = BlockState.class, ordinal = 2) BlockState blockstate2
    ) {
        return WWBlockState.equals(blockstate1, blockstate2);
    }

    @Definition(id = "blockstate1", local = @Local(type = BlockState.class, ordinal = 0))
    @Definition(id = "blockstate2", local = @Local(type = BlockState.class, ordinal = 2))
    @Expression("blockstate1 != blockstate2")
    @ModifyExpressionValue(
            method = "markAndNotifyBlock",
            at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private boolean markAndNotifyBlockCheck2(boolean original,
                                            @Local(type = BlockState.class, ordinal = 0, argsOnly = true) BlockState blockstate1,
                                            @Local(type = BlockState.class, ordinal = 2) BlockState blockstate2
    ) {
        return !WWBlockState.equals(blockstate1, blockstate2);
    }
}
