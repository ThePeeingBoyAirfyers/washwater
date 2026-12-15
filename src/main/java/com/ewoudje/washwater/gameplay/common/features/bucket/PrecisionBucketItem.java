package com.ewoudje.washwater.gameplay.common.features.bucket;

import com.ewoudje.washwater.Config;
import com.ewoudje.washwater.base.common.WaterInfo;
import com.ewoudje.washwater.base.common.flow.FluidMovement;
import com.ewoudje.washwater.base.common.fluids.FluidManager;
import com.ewoudje.washwater.base.common.fluids.FluidUtil;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.collections.WWDataComponentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.SoundActions;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.List;

public class PrecisionBucketItem extends Item {

    public PrecisionBucketItem(Item.Properties properties) {
        super(properties);
    }

    public static boolean precisionBucketPlace(Level level, BlockPos targetPos, ItemStack itemStack, Player player) {
        MultiFluidValue fluid = itemStack.get(WWDataComponentTypes.FLUID_VALUE);
        if (fluid == null || fluid.isEmpty())
            return false;

        if (FluidUtil.isSolid(level, targetPos)) return false;
        var plan = FluidMovement.planAddFluid(level, targetPos, fluid);
        if (plan.doesNothing()) return false;

        short moved = plan.apply(level);
        int newValue = fluid.forFluid(plan.type()) - moved;
        assert newValue >= 0;

        itemStack.set(WWDataComponentTypes.FLUID_VALUE, fluid.setFluid(plan.type(), (short) newValue));
        return true;
    }

    public @NotNull InteractionResult useOn(UseOnContext useOnContext) {
        Level level = useOnContext.getLevel();
        Player player = useOnContext.getPlayer();

        if (player == null)
            return InteractionResult.FAIL;

        ItemStack itemStack = useOnContext.getItemInHand();
        BlockHitResult blockHitResult = getPlayerPOVHitResult(level, player, net.minecraft.world.level.ClipContext.Fluid.NONE);
        BlockPos targetPos = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
        if (!player.isCrouching()) {
            if (precisionBucketPlace(level, targetPos, itemStack, player)) {
                playEmptySound(player, level, targetPos);
                return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide()).getResult();
            }

        } else {
            return pickup(level, targetPos, itemStack);
        }

        return InteractionResult.PASS;
    }

    private @NotNull InteractionResult pickup(Level level, BlockPos pos, ItemStack itemStack) {
        MultiFluidValue fluidValue = FluidUtil.getFluids(level, pos);
        var iter = fluidValue.iterator();
        if (!iter.hasNext()) return InteractionResult.PASS;
        var entry = iter.next();
        if (iter.hasNext()) throw new UnsupportedOperationException();

        MultiFluidValue fluid = itemStack.get(WWDataComponentTypes.FLUID_VALUE);
        if (fluid == null) fluid = MultiFluidValue.EMPTY;
        short amountOfFluid = fluid.forFluid(entry.fluidType());
        // DO NOT add another fluid
        if (!fluid.isEmpty() && amountOfFluid == 0)
            return InteractionResult.PASS;

        short amountLookedFor = (short) (Config.PRECISION_BUCKET_CAPACITY.getAsInt() - amountOfFluid);
        if (amountLookedFor == 0) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            short amountFound = BucketBfs.findFluid(level, pos, entry.fluidType(), amountLookedFor);
            itemStack.set(
                    WWDataComponentTypes.FLUID_VALUE,
                    fluid.setFluid(entry.fluidType(), (short) (amountOfFluid + amountFound))
            );
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext tooltipContext, List<Component> list, TooltipFlag tooltipFlag) {
        MultiFluidValue bucketFillLevel = itemStack.get(WWDataComponentTypes.FLUID_VALUE);

        if (bucketFillLevel != null && !bucketFillLevel.isEmpty()) {
            String toolTipText = "Bucket contains: " + bucketFillLevel.getTotalVolume() + " amount of of fluid";
            list.add(Component.literal(toolTipText));
        } else {
            String toolTipText = "Bucket is empty";
            list.add(Component.literal(toolTipText));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack itemStack) {
        return true;
    }

    @Override
    public int getBarColor(ItemStack itemStack) {
        MultiFluidValue fluid = itemStack.get(WWDataComponentTypes.FLUID_VALUE);
        if (fluid == null || fluid.isEmpty()) return 0;
        var e = fluid.iterator().next();

        return FluidManager.getFluidForType(e.fluidType()).defaultFluidState().createLegacyBlock().getBlock().defaultMapColor().col;
    }

    @Override
    public int getBarWidth(ItemStack itemStack) {
        MultiFluidValue fluid = itemStack.get(WWDataComponentTypes.FLUID_VALUE);
        if (fluid == null || fluid.isEmpty())
            return 0;

        int fillLevel = fluid.getTotalVolume();
        float fraction = (float) fillLevel / (float) WaterInfo.PRECISION_BUCKET_CAPACITY;
        return (int) (13f * fraction);
    }

    protected void playEmptySound(@Nullable Player player, LevelAccessor level, BlockPos pos) {
        SoundEvent soundevent = WaterInfo.WATER_TYPE.getSound(player, level, pos, SoundActions.BUCKET_EMPTY);
        if (soundevent == null) {
            soundevent = SoundEvents.BUCKET_EMPTY;
        }

        level.playSound(player, pos, soundevent, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
    }
}
