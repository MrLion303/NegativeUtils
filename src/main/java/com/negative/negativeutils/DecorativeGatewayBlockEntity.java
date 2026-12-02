package com.negative.negativeutils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class DecorativeGatewayBlockEntity extends TheEndPortalBlockEntity {
    public DecorativeGatewayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.DECORATIVE_GATEWAY_BLOCK_ENTITY.get(), pos, state);
    }
}
