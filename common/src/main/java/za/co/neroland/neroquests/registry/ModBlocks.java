package za.co.neroland.neroquests.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
//? if >=26.4 {
import net.minecraft.world.level.block.sounds.BlockSoundSets;
//?} else {
/*import net.minecraft.world.level.block.SoundType;
*///?}
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import za.co.neroland.nerolandcore.registry.BlockEntityTypeCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.block.AnsweringLightBlock;
import za.co.neroland.neroquests.block.SignalRelayBlock;
import za.co.neroland.neroquests.block.SignalRelayBlockEntity;

/** NeroQuests' blocks, registered like {@link ModItems} and before it, because the block items need them. */
public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, NeroQuestsCommon.MOD_ID);

    /** {@code neroquests:signal_relay}: the block the Long Signal is heard and answered with. */
    public static final RegistryEntry<Block> SIGNAL_RELAY = BLOCKS.register("signal_relay",
            key -> new SignalRelayBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_CYAN)
                    .noOcclusion().lightLevel(state -> 5 + 3 * state.getValue(SignalRelayBlock.STAGE).intValue())
                    //? if >=26.4 {
                    .strength(2.5F, 6.0F).sound(BlockSoundSets.METAL)));
                    //?} else {
                    /*.strength(2.5F, 6.0F).sound(SoundType.METAL)));
                    *///?}

    /** {@code neroquests:answering_light}: the keepsake for finishing the story. */
    public static final RegistryEntry<Block> ANSWERING_LIGHT = BLOCKS.register("answering_light",
            key -> new AnsweringLightBlock(BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_CYAN)
                    .noOcclusion().lightLevel(state -> 15)
                    //? if >=26.4 {
                    .strength(0.6F, 6.0F).sound(BlockSoundSets.METAL)));
                    //?} else {
                    /*.strength(0.6F, 6.0F).sound(SoundType.METAL)));
                    *///?}

    private static final RegistrationProvider<BlockEntityType<?>> BLOCK_ENTITIES =
            RegistrationProvider.get(Registries.BLOCK_ENTITY_TYPE, NeroQuestsCommon.MOD_ID);

    public static final RegistryEntry<BlockEntityType<SignalRelayBlockEntity>> SIGNAL_RELAY_ENTITY =
            BLOCK_ENTITIES.register("signal_relay",
                    key -> BlockEntityTypeCompat.create(SignalRelayBlockEntity::new, SIGNAL_RELAY.get()));

    private ModBlocks() {
    }

    /** Forces this class to initialise (and therefore its blocks to register on Fabric). */
    public static void init() {
    }
}
