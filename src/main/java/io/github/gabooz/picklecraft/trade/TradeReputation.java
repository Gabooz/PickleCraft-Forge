package io.github.gabooz.picklecraft.trade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;

/** The latest discovery sets the joke. Travel choices and later visits leave it alone. */
public final class TradeReputation {
    public enum Specialty { NONE, FARMING, MINING }

    private static final String SPECIALTY = "latest_specialty";
    private static final int ORE_GOAL = 32;
    private static final Identifier GOLD_RUSH = Identifier.fromNamespaceAndPath("picklecraft", "gold_rush");

    private TradeReputation() {}

    public static void register() {
        TradeBulletinNetwork.register();
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                TradeBulletinNetwork.sendSpecialty(player, specialty(player));
            }
        });
    }

    public static Specialty specialty(ServerPlayer player) {
        var progress = SeasonalTraders.state(player);
        return switch (progress.getStringOr(SPECIALTY, "")) {
            case "mining" -> Specialty.MINING;
            case "farming" -> Specialty.FARMING;
            default -> {
                // Older saves with one unlock still identify a specialty exactly.
                boolean mining = progress.getBooleanOr("unlocked_mining", false);
                boolean farming = progress.getBooleanOr("unlocked_farming", false);
                yield mining == farming ? Specialty.NONE : mining ? Specialty.MINING : Specialty.FARMING;
            }
        };
    }

    public static Component joinMessage(ServerPlayer player, Component vanilla) {
        return switch (specialty(player)) {
            case MINING -> Component.literal("Hide your gold everyone! ").append(player.getDisplayName())
                .append(" is on the server!").withStyle(ChatFormatting.GOLD);
            case FARMING -> Component.literal("Hide your spare fields! ").append(player.getDisplayName())
                .append(" has arrived with more seeds.").withStyle(ChatFormatting.GREEN);
            case NONE -> vanilla;
        };
    }

    static void discovered(ServerPlayer player, Specialty specialty) {
        SeasonalTraders.state(player).putString(SPECIALTY, specialty == Specialty.MINING ? "mining" : "farming");
        TradeBulletinNetwork.sendSpecialty(player, specialty);
        var paper = WorkshopNews.get(player);
        String name = player.getGameProfile().name();
        if (specialty == Specialty.MINING) {
            paper.publish("SEVEN PICKAXES AND COUNTING", name + " was spotted preparing for a very short walk underground. The Mining Trader called it restraint.");
            player.sendSystemMessage(Component.literal("Gold Rush: mine " + ORE_GOAL + " iron, gold, or coal ore blocks.")
                .withStyle(ChatFormatting.GOLD));
        } else {
            paper.publish("PUMPKINS OUTNUMBER FARMER", name + " arrived with sixty-four pumpkins and drew an emergency visit from the Farming Trader.");
            player.sendSystemMessage(Component.literal("The village has put you on standby for all future squash emergencies.")
                .withStyle(ChatFormatting.GREEN));
        }
    }

    static void dug(ServerPlayer player, BlockState block) {
        if (!block.is(BlockTags.IRON_ORES) && !block.is(BlockTags.GOLD_ORES) && !block.is(Blocks.COAL_ORE)
                && !block.is(Blocks.DEEPSLATE_COAL_ORE)) return;
        if (specialty(player) != Specialty.MINING) return;
        var progress = SeasonalTraders.state(player);
        int count = progress.getIntOr("mining_objective_count", 0);
        if (count >= ORE_GOAL) return;
        count++;
        progress.putInt("mining_objective_count", count);
        if (count < ORE_GOAL) {
            if (count % 8 == 0) player.sendSystemMessage(Component.literal("Gold Rush: " + count + " / " + ORE_GOAL)
                .withStyle(ChatFormatting.GOLD), true);
            return;
        }
        var award = player.level().getServer().getAdvancements().get(GOLD_RUSH);
        if (award != null) player.getAdvancements().award(award, "strike");
        player.sendSystemMessage(Component.literal("YOU WIN AT MINING! The rocks have conceded.")
            .withStyle(ChatFormatting.GOLD));
        WorkshopNews.get(player).publish("ROCKS CONCEDE TO LOCAL MINER",
            player.getGameProfile().name() + " has mined thirty-two ores. The remaining rocks were unavailable for comment.");
    }

    static void harvestFollowup(ServerPlayer player, BlockState block) {
        if (!block.is(Blocks.MELON)) return;
        var progress = SeasonalTraders.state(player);
        if (!progress.getBooleanOr("unlocked_farming", false) || progress.getBooleanOr("melon_story", false)) return;
        progress.putBoolean("melon_story", true);
        WorkshopNews.get(player).publish("FARMING RAMPAGE KNOWS NO END",
            "If pumpkins weren't enough, " + player.getGameProfile().name()
                + " has added watermelon to an ever-expanding harvest. Witnesses report dirt and hay everywhere.");
    }
}
