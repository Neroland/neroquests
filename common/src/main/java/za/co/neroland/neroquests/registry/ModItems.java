package za.co.neroland.neroquests.registry;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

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

    private ModItems() {
    }

    /** Forces this class to initialise (and therefore its items to register on Fabric). */
    public static void init() {
    }

    /**
     * Every NeroQuests item, in display order, for {@link ModCreativeTab}. Unresolved, because on Forge an
     * item can be missing when the tab is built (see {@link ModCreativeTab}).
     */
    public static List<Supplier<? extends ItemLike>> creativeContents() {
        return List.of(QUEST_BOOK::get);
    }
}
