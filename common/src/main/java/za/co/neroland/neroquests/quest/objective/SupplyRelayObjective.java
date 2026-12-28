package za.co.neroland.neroquests.quest.objective;

import java.util.Optional;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.quest.ObjectiveSpec;
import za.co.neroland.neroquests.quest.engine.ObjectiveContext;

/**
 * Objective {@code neroquests:supply_relay}: put this many matching items into any Signal Relay.
 *
 * <pre>{@code { "type": "neroquests:supply_relay", "item": "minecraft:redstone", "count": 256 }}</pre>
 *
 * <p>Only what is still missing is taken, a stack at a time. On a {@code server} scope quest everybody fills the same
 * count, and nothing records who brought what.
 */
public record SupplyRelayObjective(ItemTarget selector, int count) implements ObjectiveSpec {

    public static final Identifier TYPE_ID = Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "supply_relay");

    public static final MapCodec<SupplyRelayObjective> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            ItemTarget.MAP_CODEC.forGetter(SupplyRelayObjective::selector),
            Codec.intRange(1, 100_000).optionalFieldOf("count", Integer.valueOf(1))
                    .forGetter(SupplyRelayObjective::count)
    ).apply(inst, (selector, count) -> new SupplyRelayObjective(selector, count.intValue())));

    @Override
    public Identifier typeId() {
        return TYPE_ID;
    }

    @Override
    public int target() {
        return count;
    }

    @Override
    public boolean contentPresent(ObjectiveContext context) {
        return selector.present();
    }

    @Override
    public Optional<String> unknownTarget(MinecraftServer server, Set<Identifier> definedQuests) {
        return selector.typo();
    }

    @Override
    public String contentLabel() {
        return selector.label();
    }
}
