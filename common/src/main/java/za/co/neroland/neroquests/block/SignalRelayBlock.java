package za.co.neroland.neroquests.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import za.co.neroland.nerolandcore.registry.BlockCodecs;

import za.co.neroland.neroquests.registry.ModBlocks;
import za.co.neroland.neroquests.signal.RelayUse;
import za.co.neroland.neroquests.signal.SignalState;

/**
 * The Signal Relay: listens for the Long Signal, takes what the story asks for and sends the answer. Every relay in a
 * world shows the same progress, so losing one loses nothing. Nobody owns a relay.
 */
public final class SignalRelayBlock extends BaseEntityBlock {

    /** The stage of {@link SignalState} the relay stands at. */
    public static final IntegerProperty STAGE =
            IntegerProperty.create("stage", SignalState.LISTENING, SignalState.ANSWERED);

    private static final MapCodec<SignalRelayBlock> CODEC = BlockCodecs.simple(SignalRelayBlock::new);
    private static final VoxelShape CONSOLE = Shapes.or(Block.box(1, 0, 1, 15, 3, 15), Block.box(3, 3, 3, 13, 11, 13));
    private static final VoxelShape WITH_MAST = Shapes.or(CONSOLE, Block.box(6, 11, 6, 10, 16, 10));

    public SignalRelayBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, Integer.valueOf(SignalState.LISTENING)));
    }

    protected MapCodec<SignalRelayBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(STAGE).intValue() >= SignalState.MAST ? WITH_MAST : CONSOLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SignalRelayBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlocks.SIGNAL_RELAY_ENTITY.get(),
                (world, pos, block, relay) -> relay.serverTick((ServerLevel) world));
    }

    //? if >=1.20.5 {
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
    //?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        if (hand != net.minecraft.world.InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
    *///?}
        if (level instanceof ServerLevel server && player instanceof ServerPlayer user
                && level.getBlockEntity(pos) instanceof SignalRelayBlockEntity relay) {
            if (relay.isExhibit()) {
                RelayUse.exhibit(user);
            } else {
                RelayUse.use(server, pos, user);
                relay.refresh(server);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
