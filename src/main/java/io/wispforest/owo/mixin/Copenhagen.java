package io.wispforest.owo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.wispforest.owo.util.Maldenhagen;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

// welcome to maldenhagen, it moved
// it originally lived in things, but it was malding too hard there
// see Maldenhagen for how this is used
@Mixin(OreFeature.class)
public class Copenhagen {

    // this map contains the seethe'd orr blocks. its quite important
    @Unique private final ThreadLocal<Map<BlockPos, BlockState>> COPING = ThreadLocal.withInitial(HashMap::new);

    @WrapOperation(method = "doPlace", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState owo$trackGlowingOre(LevelChunkSection section, int x, int y, int z, BlockState state,
                                          boolean lock, Operation<BlockState> original, @Local BlockPos.MutableBlockPos orePos) {
        var previous = original.call(section, x, y, z, state, lock);
        if (Maldenhagen.isOnCopium(state.getBlock())) {
            COPING.get().put(orePos.immutable(), state);
        }
        return previous;
    }

    // Update lighting only after doPlace releases its chunk section locks.
    @Inject(method = "doPlace", at = @At("RETURN"))
    private void owo$updateGlow(WorldGenLevel world, RandomSource random, double startX, double endX,
                                double startZ, double endZ, double startY, double endY,
                                int x, int z, int size, CallbackInfoReturnable<Boolean> cir) {
        var pending = COPING.get();
        try {
            pending.forEach((pos, state) -> world.setBlock(pos, state, Block.UPDATE_ALL));
        } finally {
            pending.clear();
        }
    }
}
