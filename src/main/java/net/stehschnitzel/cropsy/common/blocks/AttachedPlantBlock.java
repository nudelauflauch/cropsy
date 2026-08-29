package net.stehschnitzel.cropsy.common.blocks;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class AttachedPlantBlock extends BushBlock {
//    public static final MapCodec<AttachedStemBlock> CODEC = RecordCodecBuilder.mapCodec(
//            p_310408_ -> p_310408_.group(
//                            ResourceKey.codec(Registries.BLOCK).fieldOf("fruit").forGetter(p_309932_ -> p_309932_.fruit),
//                            ResourceKey.codec(Registries.BLOCK).fieldOf("stem").forGetter(p_312475_ -> p_312475_.stem),
//                            ResourceKey.codec(Registries.ITEM).fieldOf("seed").forGetter(p_312517_ -> p_312517_.seed),
//                            propertiesCodec()
//                    )
//                    .apply(p_310408_, AttachedStemBlock::new)
//    );

    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

    protected AttachedPlantBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return null;
    }
}
