package za.co.neroland.neroquests.quest;

import za.co.neroland.neroquests.NeroQuestsCommon;
import za.co.neroland.neroquests.quest.objective.CollectItemObjective;
import za.co.neroland.neroquests.quest.objective.CraftItemObjective;
import za.co.neroland.neroquests.quest.objective.CustomEventObjective;
import za.co.neroland.neroquests.quest.objective.EconomyObjective;
import za.co.neroland.neroquests.quest.objective.GateOpenObjective;
import za.co.neroland.neroquests.quest.objective.KillEntityObjective;
import za.co.neroland.neroquests.quest.objective.ManualObjective;
import za.co.neroland.neroquests.quest.objective.QuestCompleteObjective;
import za.co.neroland.neroquests.quest.objective.ReachDimensionObjective;
import za.co.neroland.neroquests.quest.objective.SupplyRelayObjective;
import za.co.neroland.neroquests.quest.objective.UseRelayObjective;
import za.co.neroland.neroquests.quest.objective.VisitStructureObjective;
import za.co.neroland.neroquests.quest.objective.VoicesObjective;
import za.co.neroland.neroquests.quest.reward.CurrencyReward;
import za.co.neroland.neroquests.quest.reward.GateReward;
import za.co.neroland.neroquests.quest.reward.ItemReward;
import za.co.neroland.neroquests.quest.reward.LootTableReward;
import za.co.neroland.neroquests.quest.reward.ModHookReward;
import za.co.neroland.neroquests.quest.reward.RelayStageReward;
import za.co.neroland.neroquests.quest.reward.ReputationReward;
import za.co.neroland.neroquests.quest.reward.VoiceReward;
import za.co.neroland.neroquests.quest.reward.XpReward;

/**
 * Registers NeroQuests' built-in objective and reward types. Called once from
 * {@link NeroQuestsCommon#init()} — it must run before {@link QuestDefinitions} reads any
 * datapack file, or every objective/reward would decode as "unknown type" and drop its quest.
 *
 * <p>The objective set is complete for the engine: gather ({@code collect_item}), make
 * ({@code craft_item}), fight ({@code kill_entity}), travel ({@code reach_dimension}), personal
 * ecosystem progression ({@code gate_open}), world-state ecosystem events ({@code custom_event})
 * and quest chaining ({@code quest_complete}). The reward set is complete too: loot
 * ({@code item}), experience ({@code xp}), ecosystem progression ({@code gate}) and the two economy
 * payouts ({@code currency}, {@code reputation}) that degrade to a no-op until a sibling mod
 * implements Core's contract.
 */
public final class QuestTypes {

    /** Objective {@code neroquests:quest_complete}. */
    public static final ObjectiveType<QuestCompleteObjective> QUEST_COMPLETE =
            ObjectiveTypes.register(QuestCompleteObjective.TYPE_ID, QuestCompleteObjective.CODEC);

    /** Objective {@code neroquests:collect_item}. */
    public static final ObjectiveType<CollectItemObjective> COLLECT_ITEM =
            ObjectiveTypes.register(CollectItemObjective.TYPE_ID, CollectItemObjective.CODEC);

    /** Objective {@code neroquests:craft_item}. */
    public static final ObjectiveType<CraftItemObjective> CRAFT_ITEM =
            ObjectiveTypes.register(CraftItemObjective.TYPE_ID, CraftItemObjective.CODEC);

    /** Objective {@code neroquests:kill_entity}. */
    public static final ObjectiveType<KillEntityObjective> KILL_ENTITY =
            ObjectiveTypes.register(KillEntityObjective.TYPE_ID, KillEntityObjective.CODEC);

    /** Objective {@code neroquests:reach_dimension}. */
    public static final ObjectiveType<ReachDimensionObjective> REACH_DIMENSION =
            ObjectiveTypes.register(ReachDimensionObjective.TYPE_ID, ReachDimensionObjective.CODEC);

    /** Objective {@code neroquests:gate_open}. */
    public static final ObjectiveType<GateOpenObjective> GATE_OPEN =
            ObjectiveTypes.register(GateOpenObjective.TYPE_ID, GateOpenObjective.CODEC);

    /** Objective {@code neroquests:custom_event}. */
    public static final ObjectiveType<CustomEventObjective> CUSTOM_EVENT =
            ObjectiveTypes.register(CustomEventObjective.TYPE_ID, CustomEventObjective.CODEC);

    /** Objective {@code neroquests:economy} (advances only with an economy mod installed). */
    public static final ObjectiveType<EconomyObjective> ECONOMY =
            ObjectiveTypes.register(EconomyObjective.TYPE_ID, EconomyObjective.CODEC);

    /** Objective {@code neroquests:manual} (ticked only by an authorised command, C5). */
    public static final ObjectiveType<ManualObjective> MANUAL =
            ObjectiveTypes.register(ManualObjective.TYPE_ID, ManualObjective.CODEC);

    /** Objective {@code neroquests:visit_structure} (C5). */
    public static final ObjectiveType<VisitStructureObjective> VISIT_STRUCTURE =
            ObjectiveTypes.register(VisitStructureObjective.TYPE_ID, VisitStructureObjective.CODEC);

    /** Objective {@code neroquests:voices} (voices heard in the world). */
    public static final ObjectiveType<VoicesObjective> VOICES =
            ObjectiveTypes.register(VoicesObjective.TYPE_ID, VoicesObjective.CODEC);

    /** Objective {@code neroquests:supply_relay} (items put into a Signal Relay). */
    public static final ObjectiveType<SupplyRelayObjective> SUPPLY_RELAY =
            ObjectiveTypes.register(SupplyRelayObjective.TYPE_ID, SupplyRelayObjective.CODEC);

    /** Objective {@code neroquests:use_relay} (listen or send at a Signal Relay). */
    public static final ObjectiveType<UseRelayObjective> USE_RELAY =
            ObjectiveTypes.register(UseRelayObjective.TYPE_ID, UseRelayObjective.CODEC);

    /** Reward {@code neroquests:xp}. */
    public static final RewardType<XpReward> XP =
            RewardTypes.register(XpReward.TYPE_ID, XpReward.CODEC);

    /** Reward {@code neroquests:item}. */
    public static final RewardType<ItemReward> ITEM =
            RewardTypes.register(ItemReward.TYPE_ID, ItemReward.CODEC);

    /** Reward {@code neroquests:gate}. */
    public static final RewardType<GateReward> GATE =
            RewardTypes.register(GateReward.TYPE_ID, GateReward.CODEC);

    /** Reward {@code neroquests:currency}. */
    public static final RewardType<CurrencyReward> CURRENCY =
            RewardTypes.register(CurrencyReward.TYPE_ID, CurrencyReward.CODEC);

    /** Reward {@code neroquests:reputation}. */
    public static final RewardType<ReputationReward> REPUTATION =
            RewardTypes.register(ReputationReward.TYPE_ID, ReputationReward.CODEC);

    /** Reward {@code neroquests:mod_hook} (opens a sibling's player-scope record gate, C3). */
    public static final RewardType<ModHookReward> MOD_HOOK =
            RewardTypes.register(ModHookReward.TYPE_ID, ModHookReward.CODEC);

    /** Reward {@code neroquests:loot_table} (rolled per completion, D2). */
    public static final RewardType<LootTableReward> LOOT_TABLE =
            RewardTypes.register(LootTableReward.TYPE_ID, LootTableReward.CODEC);

    /** Reward {@code neroquests:voice} (a voice for the world's Signal Relays). */
    public static final RewardType<VoiceReward> VOICE =
            RewardTypes.register(VoiceReward.TYPE_ID, VoiceReward.CODEC);

    /** Reward {@code neroquests:relay_stage} (the relays grow; the built-in story only). */
    public static final RewardType<RelayStageReward> RELAY_STAGE =
            RewardTypes.register(RelayStageReward.TYPE_ID, RelayStageReward.CODEC);

    private QuestTypes() {
    }

    /**
     * Forces this class to initialise (and therefore its types to register). Idempotent —
     * repeat calls do nothing, because the registrations happen in the static initialiser.
     */
    public static void init() {
        NeroQuestsCommon.LOGGER.debug("[NeroQuests] Registered {} objective type(s) and {} reward type(s).",
                ObjectiveTypes.ids().size(), RewardTypes.ids().size());
    }
}
