package za.co.neroland.neroquests.registry;

import java.util.List;
import java.util.function.Supplier;

//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
//? if >=1.20.5 {
import net.minecraft.world.item.component.ItemLore;
//?}
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import za.co.neroland.nerolandcore.registry.PropertiesCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.item.QuestBookItem;

/**
 * NeroQuests' item registrations.
 *
 * <p>Registration rides on <b>Neroland Core's</b> {@code RegistrationProvider} seam rather than a
 * NeroQuests-specific one: the seam takes the mod id as a parameter, is published API on Core (which
 * every Nero mod already hard-depends on and which loads first), and ships one ServiceLoader impl
 * per loader inside Core's own jars — so there is nothing to duplicate here.
 *
 * <p>On Fabric that impl registers <em>eagerly</em>, at the moment this class is initialised, which
 * is why {@link #init()} exists. On NeoForge and Forge it creates a {@code DeferredRegister} that is
 * attached to the mod event bus by the {@code RegistrationProvider.attach(...)} call in each of
 * those loaders' entry points.
 */
public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, NeroQuestsCommon.MOD_ID);

    /** {@code neroquests:quest_book} — opens the quest book screen when used. */
    public static final RegistryEntry<Item> QUEST_BOOK = ITEMS.register("quest_book",
            key -> new QuestBookItem(PropertiesCompat.item(key).stacksTo(1)));

    /** {@code neroquests:signal_relay}. */
    public static final RegistryEntry<Item> SIGNAL_RELAY = ITEMS.register("signal_relay",
            key -> blockItem(key, ModBlocks.SIGNAL_RELAY.get(), "tooltip.neroquests.signal_relay"));

    /** {@code neroquests:answering_light}. */
    public static final RegistryEntry<Item> ANSWERING_LIGHT = ITEMS.register("answering_light",
            key -> blockItem(key, ModBlocks.ANSWERING_LIGHT.get(), "tooltip.neroquests.answering_light"));

    private ModItems() {
    }

    /** A block's item with one line that says what it is for. */
    private static Item blockItem(ResourceKey<Item> key, Block block, String tooltip) {
        //? if >=1.20.5 {
        return new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()
                .component(DataComponents.LORE, new ItemLore(List.of(Component.translatable(tooltip)))));
        //?} else {
        /*return new BlockItem(block, new Item.Properties()) {
            @Override
            public void appendHoverText(net.minecraft.world.item.ItemStack stack,
                    net.minecraft.world.level.Level level, List<Component> lines,
                    net.minecraft.world.item.TooltipFlag flag) {
                lines.add(Component.translatable(tooltip));
            }
        };
        *///?}
    }

    /** Forces this class to initialise (and therefore its items to register on Fabric). */
    public static void init() {
    }

    /**
     * Every NeroQuests item, in display order, for {@link ModCreativeTab}. Unresolved, because on Forge an
     * item can be missing when the tab is built (see {@link ModCreativeTab}).
     */
    public static List<Supplier<? extends ItemLike>> creativeContents() {
        return List.of(QUEST_BOOK::get, SIGNAL_RELAY::get, ANSWERING_LIGHT::get);
    }
}
