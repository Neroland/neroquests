package za.co.neroland.neroquests.demo;

//? if >=26.3 {
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerolandcore.demo.DemoBuildContext;
import za.co.neroland.nerolandcore.demo.DemoFootprint;
import za.co.neroland.nerolandcore.demo.DemoModule;
import za.co.neroland.nerolandcore.demo.DemoRegistry;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.block.SignalRelayBlock;
import za.co.neroland.neroquests.block.SignalRelayBlockEntity;
import za.co.neroland.neroquests.quest.Chapter;
import za.co.neroland.neroquests.quest.Quest;
import za.co.neroland.neroquests.quest.QuestDefinitions;
import za.co.neroland.neroquests.quest.QuestText;
import za.co.neroland.neroquests.registry.ModBlocks;
import za.co.neroland.neroquests.registry.ModItems;
import za.co.neroland.neroquests.signal.SignalState;
import za.co.neroland.neroquests.signal.Voices;

// NeroQuests' exhibit in a Neroland Core Nero Mods Demo world: a small quest hall, and the Long Signal's relays at its
// far end. North: a study with quest books to take, and the first chapter as a wall chart read from the
// loaded chapter and quests. South: three benches with the materials for the chapter's first three quests. The visitor
// does those quests. The four relays are for show and touch no world's story: nothing here completes one, pays a reward or writes progress.
public final class NeroQuestsDemoModule implements DemoModule {

    private static final DemoFootprint FOOTPRINT = DemoFootprint.of(48, 27);
    private static final Identifier CHAPTER =
            Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "groundwork");

    // The wall chart: the chapter's grid (15 x 3) from this column, top row at this height, on this wall.
    private static final int CHART_X = 16;
    private static final int CHART_TOP = 4;
    private static final int CHART_Z = 5;
    private static final int CHART_WIDTH = 15;
    private static final int CHART_HEIGHT = 3;

    private static final List<Block> BRANCHES = List.of(Blocks.LAPIS_BLOCK, Blocks.EMERALD_BLOCK,
            Blocks.REDSTONE_BLOCK, Blocks.AMETHYST_BLOCK);

    private static final List<String> SHOWN_VOICES = List.of("hearth", "forge", "wild", "road", "deep", "nerospace",
            "neroruins", "nerotech", "nerocolonies", "neroships");

    public static void register() {
        try {
            DemoRegistry.register(new NeroQuestsDemoModule());
        } catch (RuntimeException | LinkageError e) {
            NeroQuestsCommon.LOGGER.warn("[NeroQuests] demo module not registered: {}", e.getClass().getSimpleName());
        }
    }

    @Override
    public String modId() {
        return NeroQuestsCommon.MOD_ID;
    }

    @Override
    public Component displayName() {
        return Component.translatable("demo.neroquests.name");
    }

    @Override
    public Identifier icon() {
        return Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, "textures/item/quest_book.png");
    }

    @Override
    public DemoFootprint footprint() {
        return FOOTPRINT;
    }

    @Override
    public List<Component> guide() {
        return List.of(Component.translatable("demo.neroquests.guide.1"),
                Component.translatable("demo.neroquests.guide.2"),
                Component.translatable("demo.neroquests.guide.3"));
    }

    @Override
    public void build(DemoBuildContext ctx) {
        study(ctx);
        chart(ctx);
        firstQuest(ctx);
        firstTools(ctx);
        light(ctx);
        relays(ctx);
        signalBench(ctx);
    }

    // ------------------------------------------------------------------------------------------- north side

    private static void study(DemoBuildContext ctx) {
        floor(ctx, 2, 4, 11, 10);
        for (int x = 2; x <= 11; x++) {
            for (int y = 1; y <= 4; y++) {
                boolean post = x == 2 || x == 11 || y == 4;
                ctx.set(ctx.at(x, y, 5), (post ? Blocks.POLISHED_DEEPSLATE : Blocks.BOOKSHELF).defaultBlockState());
            }
        }
        for (int x = 4; x <= 9; x++) {
            ctx.set(ctx.at(x, 1, 7), Blocks.DARK_OAK_PLANKS.defaultBlockState());
        }
        ctx.set(ctx.at(4, 2, 7), Blocks.LANTERN.defaultBlockState());
        ctx.set(ctx.at(9, 2, 7), Blocks.LANTERN.defaultBlockState());
        barrel(ctx, 5, 1, 8, books(9));
        showBook(ctx, ctx.at(7, 2, 7));
        sign(ctx, "book", 7, 5, 7);
    }

    // The quest book, shown large above the counter.
    private static void showBook(DemoBuildContext ctx, BlockPos pos) {
        Vec3 at = Vec3.atCenterOf(pos);
        MinecraftServer server = ctx.server();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                String.format(Locale.ROOT, "summon minecraft:item_display %.2f %.2f %.2f {item:{id:\"%s:quest_book\","
                        + "count:1},item_display:\"fixed\",transformation:{translation:[0f,0f,0f],"
                        + "left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[1.6f,1.6f,1.6f]}}",
                        at.x, at.y + 0.35D, at.z, NeroQuestsCommon.MOD_ID));
    }

    private static ItemStack[] books(int count) {
        ItemStack[] books = new ItemStack[count];
        for (int i = 0; i < count; i++) {
            books[i] = new ItemStack(ModItems.QUEST_BOOK.get());
        }
        return books;
    }

    // The first chapter as the book lays it out: each quest's icon in a frame named after the quest, joined by
    // lines to the quests it needs: gold along a row, another colour for each branch. Read from the loaded definitions, so it always matches the book.
    private static void chart(DemoBuildContext ctx) {
        floor(ctx, CHART_X - 1, 4, CHART_X + CHART_WIDTH, 10);
        Map<Identifier, Quest> quests = QuestDefinitions.questsForServer(ctx.server());
        Chapter chapter = QuestDefinitions.chaptersForServer(ctx.server()).get(CHAPTER);
        List<Chapter.Entry> entries = chapter == null ? List.of() : chapter.quests();
        Map<Long, Block> lines = new HashMap<>();
        int branches = 0;
        for (Chapter.Entry entry : entries) {
            Quest quest = quests.get(entry.quest());
            boolean branched = false;
            for (Identifier needed : quest == null ? List.<Identifier>of() : quest.prerequisites()) {
                Chapter.Entry from = chapter.entry(needed).orElse(null);
                if (from != null && from.y() != entry.y()) {
                    join(lines, from, entry, BRANCHES.get(branches % BRANCHES.size()));
                    branched = true;
                }
            }
            branches += branched ? 1 : 0;
        }
        for (Chapter.Entry entry : entries) {
            Quest quest = quests.get(entry.quest());
            for (Identifier needed : quest == null ? List.<Identifier>of() : quest.prerequisites()) {
                Chapter.Entry from = chapter.entry(needed).orElse(null);
                if (from != null && from.y() == entry.y()) {
                    join(lines, from, entry, Blocks.GOLD_BLOCK);
                }
            }
        }
        for (int x = -1; x <= CHART_WIDTH; x++) {
            for (int y = -1; y <= CHART_HEIGHT; y++) {
                boolean edge = x < 0 || x == CHART_WIDTH || y < 0;
                Block block = edge ? Blocks.POLISHED_DEEPSLATE
                        : lines.getOrDefault(cell(x, y), Blocks.POLISHED_BLACKSTONE_BRICKS);
                ctx.set(ctx.at(CHART_X + x, CHART_TOP - y, CHART_Z), block.defaultBlockState());
            }
        }
        for (Chapter.Entry entry : entries) {
            Quest quest = quests.get(entry.quest());
            if (quest == null || !onChart(entry.x(), entry.y())) {
                continue;
            }
            ItemStack icon = new ItemStack(BuiltInRegistries.ITEM.getValue(quest.icon()));
            icon.set(DataComponents.CUSTOM_NAME, QuestText.title(quest));
            frame(ctx, CHART_X + entry.x(), CHART_TOP - entry.y(), CHART_Z + 1, Direction.SOUTH, icon);
        }
        sign(ctx, "chart", CHART_X + CHART_WIDTH / 2, 6, CHART_Z + 1);
    }

    // Along the first quest's row to the column before the second, then up or down to its row.
    private static void join(Map<Long, Block> lines, Chapter.Entry from, Chapter.Entry to, Block block) {
        int bend = to.x() - 1;
        for (int x = from.x(); x <= bend; x++) {
            lines.put(cell(x, from.y()), block);
        }
        for (int y = Math.min(from.y(), to.y()); y <= Math.max(from.y(), to.y()); y++) {
            lines.put(cell(bend, y), block);
        }
        lines.put(cell(to.x(), to.y()), block);
    }

    private static boolean onChart(int x, int y) {
        return x >= 0 && x < CHART_WIDTH && y >= 0 && y < CHART_HEIGHT;
    }

    private static long cell(int x, int y) {
        return BlockPos.asLong(x, y, 0);
    }

    // ------------------------------------------------------------------------------------------- south side

    // "What This Book Is": done by holding a crafting table.
    private static void firstQuest(DemoBuildContext ctx) {
        bench(ctx, 2, Items.CRAFTING_TABLE);
        barrel(ctx, 6, 1, 19, new ItemStack(Items.CRAFTING_TABLE), new ItemStack(Items.CRAFTING_TABLE),
                new ItemStack(Items.CRAFTING_TABLE));
        ctx.set(ctx.at(4, 1, 20), Blocks.CRAFTING_TABLE.defaultBlockState());
        ctx.set(ctx.at(8, 1, 20), Blocks.CRAFTING_TABLE.defaultBlockState());
        ctx.set(ctx.at(4, 2, 20), Blocks.LANTERN.defaultBlockState());
        ctx.set(ctx.at(8, 2, 20), Blocks.LANTERN.defaultBlockState());
        sign(ctx, "first", 6, 5, 20);
    }

    // "First Tools": hold 16 logs, craft a crafting table and a stone pickaxe.
    private static void firstTools(DemoBuildContext ctx) {
        bench(ctx, 12, Items.STONE_PICKAXE);
        ctx.set(ctx.at(15, 1, 19), Blocks.CRAFTING_TABLE.defaultBlockState());
        barrel(ctx, 17, 1, 19, new ItemStack(Items.OAK_LOG, 64), new ItemStack(Items.COBBLESTONE, 64));
        for (int[] at : new int[][] {{13, 1, 20}, {13, 1, 21}, {13, 2, 21}, {14, 1, 21}}) {
            ctx.set(ctx.at(at[0], at[1], at[2]), Blocks.OAK_LOG.defaultBlockState());
        }
        for (int[] at : new int[][] {{19, 1, 20}, {19, 1, 21}, {19, 2, 21}, {18, 1, 21}}) {
            ctx.set(ctx.at(at[0], at[1], at[2]), Blocks.COBBLESTONE.defaultBlockState());
        }
        sign(ctx, "tools", 16, 5, 20);
    }

    // "Light the Dark": hold 8 coal, craft 16 torches. It opens once "First Tools" is done.
    private static void light(DemoBuildContext ctx) {
        bench(ctx, 22, Items.TORCH);
        ctx.set(ctx.at(25, 1, 19), Blocks.CRAFTING_TABLE.defaultBlockState());
        barrel(ctx, 27, 1, 19, new ItemStack(Items.COAL, 64), new ItemStack(Items.STICK, 64));
        for (int[] at : new int[][] {{23, 1, 20}, {23, 1, 21}, {24, 1, 21}, {29, 1, 20}, {29, 1, 21}, {28, 1, 21}}) {
            ctx.set(ctx.at(at[0], at[1], at[2]), Blocks.COAL_BLOCK.defaultBlockState());
        }
        ctx.set(ctx.at(23, 2, 20), Blocks.TORCH.defaultBlockState());
        ctx.set(ctx.at(29, 2, 20), Blocks.TORCH.defaultBlockState());
        sign(ctx, "light", 26, 5, 20);
    }

    // ------------------------------------------------------------------------------------------- the Long Signal

    // A Signal Relay at each of its four stages, with a few more voices lit each time.
    private static void relays(DemoBuildContext ctx) {
        floor(ctx, 33, 4, 46, 10);
        for (int x = 33; x <= 46; x++) {
            for (int y = 1; y <= 5; y++) {
                boolean edge = x == 33 || x == 46 || y == 5;
                ctx.set(ctx.at(x, y, 5), (edge ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_BLACKSTONE_BRICKS)
                        .defaultBlockState());
            }
        }
        List<Identifier> voices = SHOWN_VOICES.stream()
                .map(path -> Identifier.fromNamespaceAndPath(NeroQuestsCommon.MOD_ID, path)).toList();
        for (int stage = SignalState.LISTENING; stage <= SignalState.ANSWERED; stage++) {
            BlockPos pos = ctx.at(35 + 3 * stage, 1, 8);
            ctx.set(pos, ModBlocks.SIGNAL_RELAY.get().defaultBlockState().setValue(SignalRelayBlock.STAGE,
                    Integer.valueOf(stage)));
            if (ctx.level().getBlockEntity(pos) instanceof SignalRelayBlockEntity relay) {
                Set<Identifier> heard = Set.copyOf(voices.subList(0, Math.min(voices.size(), 1 + stage * 3)));
                relay.exhibit(Voices.lights(Set.copyOf(voices), heard));
            }
        }
        sign(ctx, "relay", 40, 6, 6);
    }

    // A relay to take home, and the light the story ends with.
    private static void signalBench(DemoBuildContext ctx) {
        bench(ctx, 35, ModItems.SIGNAL_RELAY.get());
        barrel(ctx, 39, 1, 19, new ItemStack(ModItems.SIGNAL_RELAY.get(), 4), new ItemStack(Items.LODESTONE));
        ctx.set(ctx.at(36, 1, 20), Blocks.LODESTONE.defaultBlockState());
        ctx.set(ctx.at(42, 1, 20), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        ctx.set(ctx.at(42, 2, 20), ModBlocks.ANSWERING_LIGHT.get().defaultBlockState());
        sign(ctx, "signal", 39, 5, 20);
    }

    // One quest's floor and back wall, nine wide from x0, with its icon framed in the middle.
    private static void bench(DemoBuildContext ctx, int x0, Item icon) {
        floor(ctx, x0, 17, x0 + 8, 23);
        for (int x = x0; x <= x0 + 8; x++) {
            for (int y = 1; y <= 4; y++) {
                boolean edge = x == x0 || x == x0 + 8 || y == 4;
                ctx.set(ctx.at(x, y, 22), (edge ? Blocks.POLISHED_DEEPSLATE : Blocks.POLISHED_BLACKSTONE_BRICKS)
                        .defaultBlockState());
            }
        }
        frame(ctx, x0 + 4, 3, 21, Direction.NORTH, new ItemStack(icon));
    }

    // ------------------------------------------------------------------------------------------- shared pieces

    private static void floor(DemoBuildContext ctx, int x0, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                boolean edge = x == x0 || x == x1 || z == z0 || z == z1;
                ctx.set(ctx.at(x, 0, z), (edge ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE)
                        .defaultBlockState());
            }
        }
    }

    private static void barrel(DemoBuildContext ctx, int x, int y, int z, ItemStack... contents) {
        BlockPos pos = ctx.at(x, y, z);
        ctx.set(pos, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        if (ctx.level().getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
            for (int i = 0; i < contents.length; i++) {
                barrel.setItem(i, contents[i]);
            }
            barrel.setChanged();
        }
    }

    private static void frame(DemoBuildContext ctx, int x, int y, int z, Direction facing, ItemStack item) {
        ItemFrame frame = new ItemFrame(ctx.level(), ctx.at(x, y, z), facing);
        frame.setItem(item, false);
        ctx.level().addFreshEntity(frame);
    }

    private static void sign(DemoBuildContext ctx, String stop, int x, int y, int z) {
        ctx.guide(ctx.at(x, y, z), List.of(Component.translatable("demo.neroquests." + stop + ".title"),
                Component.translatable("demo.neroquests." + stop + ".try")));
    }
}
//?}
