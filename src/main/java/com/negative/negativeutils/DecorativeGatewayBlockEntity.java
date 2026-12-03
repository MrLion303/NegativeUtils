package com.negative.negativeutils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.TheEndPortalBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class DecorativeGatewayBlockEntity extends TheEndPortalBlockEntity {
    public DecorativeGatewayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.DECORATIVE_GATEWAY_BLOCK_ENTITY.get(), pos, state);
    }

    // El End Gateway real renderiza las caras libres de las seis direcciones.
    // TheEndPortalBlockEntity, en cambio, se comporta como una superficie plana.
    @Override
    public boolean shouldRenderFace(Direction direction) {
        if (level == null) return true;
        return Block.shouldRenderFace(
                getBlockState(),
                level,
                getBlockPos(),
                direction,
                getBlockPos().relative(direction)
        );
    }
}
