package za.co.neroland.neroquests.block;

import java.util.Arrays;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import za.co.neroland.neroquests.quest.QuestDefinitions;
import za.co.neroland.neroquests.registry.ModBlocks;
import za.co.neroland.neroquests.signal.SignalShow;
import za.co.neroland.neroquests.signal.SignalState;
import za.co.neroland.neroquests.signal.Voices;

/**
 * What a Signal Relay shows: a light for each voice that can be heard in this world ({@link Voices#lights}), looked up
 * every {@link #INTERVAL} ticks while a player is near. Only an exhibit is saved with its lights, and then keeps them
 * and its stage. No player is in it.
 */
public final class SignalRelayBlockEntity extends BlockEntity {

    private static final String KEY = "lights";
    private static final int INTERVAL = 40;
    private static final double NEAR = 40;
    /** The reply: three pulses, then a breath. */
    private static final int PULSE = 12;
    private static final int PHRASE = 100;

    private int[] lights = new int[0];
    private boolean exhibit;

    public SignalRelayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.SIGNAL_RELAY_ENTITY.get(), pos, state);
    }

    /** One {@code 0xAARRGGBB} per voice, solid once heard and without alpha before. Do not change it. */
    public int[] lights() {
        return lights;
    }

    /** Whether this relay stands in the demo world and is only for show. */
    public boolean isExhibit() {
        return exhibit;
    }

    void serverTick(ServerLevel level) {
        if (exhibit) {
            return;
        }
        int age = SignalShow.age(level.getServer());
        if (age >= 0) {
            show(level, age);
        }
        if ((level.getGameTime() + worldPosition.asLong()) % INTERVAL == 0
                && level.hasNearbyAlivePlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                        worldPosition.getZ() + 0.5, NEAR)) {
            refresh(level);
        }
    }

    /** Takes over the world's voices and stage now. */
    void refresh(ServerLevel level) {
        MinecraftServer server = level.getServer();
        SignalState signal = SignalState.get(server);
        light(Voices.lights(Voices.offered(QuestDefinitions.questsForServer(server).values()), signal.voices()));
        BlockState state = getBlockState();
        if (state.getValue(SignalRelayBlock.STAGE).intValue() != signal.stage()) {
            level.setBlock(worldPosition,
                    state.setValue(SignalRelayBlock.STAGE, Integer.valueOf(signal.stage())), Block.UPDATE_ALL);
        }
    }

    /** One tick of the light show: three pulses climb into the sky, each a note higher. */
    private void show(ServerLevel level, int age) {
        int beat = age % PHRASE;
        int pulse = beat / PULSE;
        if (pulse > 2) {
            return;
        }
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + 2;
        double z = worldPosition.getZ() + 0.5;
        int step = beat % PULSE;
        if (step == 0) {
            level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 4F,
                    0.8F + 0.25F * pulse);
            level.sendParticles(ParticleTypes.FIREWORK, x, y, z, 24, 0.1, 0.1, 0.1, 0.12);
        }
        for (int i = 0; i < 3; i++) {
            level.sendParticles(ParticleTypes.END_ROD, x, y + step * 2.4 + i * 0.8, z, 2, 0.06, 0.2, 0.06, 0.005);
        }
    }

    /** Shows fixed lights from now on (the demo world). */
    public void exhibit(int[] picture) {
        exhibit = true;
        light(picture.clone());
        setChanged();
    }

    private void light(int[] picture) {
        if (Arrays.equals(picture, lights)) {
            return;
        }
        lights = picture;
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private void loaded(int[] picture) {
        lights = picture.length <= Voices.MAX_SHOWN ? picture : new int[0];
        // Only an exhibit is saved with its lights, so on the server a loaded one is an exhibit.
        exhibit = lights.length > 0;
    }

    //? if >=1.21.6 {
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        loaded(input.getIntArray(KEY).orElse(new int[0]));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (exhibit) {
            output.putIntArray(KEY, lights);
        }
    }
    //?} else if >=1.20.5 {
    /*@Override
    protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loaded(read(tag));
    }

    @Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (exhibit) {
            tag.putIntArray(KEY, lights);
        }
    }
    *///?} else {
    /*@Override
    public void load(CompoundTag tag) {
        super.load(tag);
        loaded(read(tag));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (exhibit) {
            tag.putIntArray(KEY, lights);
        }
    }
    *///?}

    // 1.21.5 turned CompoundTag's getters into Optionals.
    //? if <1.21.5 {
    /*private static int[] read(CompoundTag tag) {
        return tag.getIntArray(KEY);
    }
    *///?} else if <1.21.6 {
    /*private static int[] read(CompoundTag tag) {
        return tag.getIntArray(KEY).orElse(new int[0]);
    }
    *///?}

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    //? if >=26.4 {
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
    //?} else if >=1.20.5 {
    /*public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
    *///?} else {
    /*public CompoundTag getUpdateTag() {
    *///?}
        CompoundTag tag = new CompoundTag();
        if (lights.length > 0) {
            tag.putIntArray(KEY, lights);
        }
        return tag;
    }
}
