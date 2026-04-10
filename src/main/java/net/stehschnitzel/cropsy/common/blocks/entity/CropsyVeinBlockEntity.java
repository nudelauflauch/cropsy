package net.stehschnitzel.cropsy.common.blocks.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.stehschnitzel.cropsy.init.CroBlockEntityInit;

import javax.annotation.Nullable;

public class CropsyVeinBlockEntity extends BlockEntity {

    public CropsyVeinBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(CroBlockEntityInit.CROPSY_VEIN_BE.get(), pPos, pBlockState);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }



}
