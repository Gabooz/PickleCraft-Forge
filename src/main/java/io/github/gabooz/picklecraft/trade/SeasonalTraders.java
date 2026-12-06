package io.github.gabooz.picklecraft.trade;

import io.github.gabooz.picklecraft.ground.GroundContent;
import io.github.gabooz.picklecraft.seasons.Seasons;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;

/** A seasonal visit and its discoveries belong to one player, even on a shared server. */
public final class SeasonalTraders {
    private static final String PLAYER_DATA = "picklecraft_trader_progress";
    private static final String VISIT_OWNER = "picklecraft_visit_owner";
    private static final String VISIT_TYPE = "picklecraft_visit_type";
    private static final String VISIT_END = "picklecraft_visit_end";
    private static final int FARM_POINTS = 64;
    private static final int MINING_POINTS = 7;
    private static final int CALENDAR_PRICE = 16;

    private enum Trade {
        GENERAL("General Trader"), FARMING("Farming Trader"), MINING("Mining Trader");

        final String title;
        Trade(String title) { this.title = title; }
        String key() { return name().toLowerCase(java.util.Locale.ROOT); }
        boolean unlocked(CompoundTag state) { return this == GENERAL || state.getBooleanOr("unlocked_" + key(), false); }
        static Trade read(String key) {
            for (Trade trade : values()) if (trade.key().equals(key)) return trade;
            return GENERAL;
        }
    }

    private SeasonalTraders() {}

    public static void register() {
        TradeReputation.register();
        TickEvent.LevelTickEvent.Post.BUS.addListener(event -> {
            if (event.level() instanceof ServerLevel level && level == level.getServer().overworld()
                    && level.getGameTime() % 20 == 0) {
                for (var player : level.players()) update(player, level);
            }
        });
        BlockEvent.BreakEvent.BUS.addListener(net.minecraftforge.eventbus.api.listener.Priority.LOWEST, event -> {
            if (event.getPlayer() instanceof ServerPlayer player && !player.isCreative() && !player.isSpectator()) {
                if (event.getState().is(Blocks.PUMPKIN)) {
                    var state = state(player);
                    state.putInt("farm_points", Math.min(FARM_POINTS, state.getIntOr("farm_points", 0) + 1));
                    state.putLong("harvest_time", player.level().getGameTime());
                }
                TradeReputation.dug(player, event.getState());
                TradeReputation.harvestFollowup(player, event.getState());
            }
            return false;
        });
        LivingEvent.LivingTickEvent.BUS.addListener(event -> {
            if (event.getEntity() instanceof WanderingTrader trader && trader.level() instanceof ServerLevel level
                    && isVisiting(trader) && level.getDefaultClockTime() >= trader.getPersistentData().getLongOr(VISIT_END, 0)) {
                trader.discard();
            }
            return false;
        });
        PlayerEvent.Clone.BUS.addListener(event -> event.getOriginal().getPersistentData().getCompound(PLAYER_DATA)
            .ifPresent(saved -> event.getEntity().getPersistentData().put(PLAYER_DATA, saved.copy())));
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(SeasonalTraders::trade);
        RegisterCommandsEvent.BUS.addListener(event -> {
            var root = Commands.literal("picklecraft-trader").executes(context -> {
                showChoices(context.getSource().getPlayerOrException());
                return 1;
            });
            for (Trade trade : Trade.values()) {
                root.then(Commands.literal(trade.key()).executes(context -> choose(context.getSource().getPlayerOrException(), trade)));
            }
            event.getDispatcher().register(root);
            event.getDispatcher().register(Commands.literal("picklecraft-news").executes(context -> {
                TradeBulletinNetwork.sendNews(context.getSource().getPlayerOrException());
                return 1;
            }));
        });
    }

    public static boolean isVisiting(Mob mob) {
        return mob instanceof WanderingTrader && !mob.getPersistentData().getStringOr(VISIT_OWNER, "").isEmpty();
    }

    static CompoundTag state(ServerPlayer player) {
        var data = player.getPersistentData();
        return data.getCompound(PLAYER_DATA).orElseGet(() -> {
            var fresh = new CompoundTag();
            data.put(PLAYER_DATA, fresh);
            return fresh;
        });
    }

    private static void update(ServerPlayer player, ServerLevel level) {
        if (player.isSpectator() || !player.isAlive()) return;
        var state = state(player);
        long clock = level.getDefaultClockTime();
        long season = Math.floorDiv(Math.floorDiv(clock, Seasons.DAY) + Seasons.get(level).offset(),
            Seasons.DAYS_PER_SEASON);
        boolean seasonalVisitDue = season != state.getLongOr("last_season", Long.MIN_VALUE);
        if (!player.isCreative() && !Trade.FARMING.unlocked(state)
                && state.getIntOr("farm_points", 0) >= FARM_POINTS
                && level.getGameTime() - state.getLongOr("harvest_time", 0) <= 600
                && player.getMainHandItem().is(Items.PUMPKIN) && player.getMainHandItem().getCount() >= FARM_POINTS
                && arrive(level, player, Trade.FARMING, true)) {
            if (seasonalVisitDue) state.putLong("last_season", season);
            return;
        }
        if (!player.isCreative() && !Trade.MINING.unlocked(state) && enoughPickaxes(player)
                && arrive(level, player, Trade.MINING, true)) {
            if (seasonalVisitDue) state.putLong("last_season", season);
            return;
        }
        if (seasonalVisitDue && !player.isCreative()) {
            Trade chosen = Trade.read(state.getStringOr("choice", ""));
            if (chosen.unlocked(state) && arrive(level, player, chosen, false)) state.putLong("last_season", season);
        }
    }

    private static boolean enoughPickaxes(ServerPlayer player) {
        var inventory = player.getInventory();
        int count = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(ItemTags.PICKAXES) && (count += stack.getCount()) >= MINING_POINTS) return true;
        }
        return false;
    }

    private static boolean arrive(ServerLevel level, ServerPlayer player, Trade trade, boolean unlock) {
        var trader = EntityTypes.WANDERING_TRADER.create(level, EntitySpawnReason.EVENT);
        if (trader == null || !findFooting(level, player, trader)) return false;
        var data = trader.getPersistentData();
        data.putString(VISIT_OWNER, player.getUUID().toString());
        data.putString(VISIT_TYPE, trade.key());
        data.putLong(VISIT_END, level.getDefaultClockTime() + Seasons.DAY);
        trader.setCustomName(Component.translatable("entity.picklecraft.visiting_trader." + trade.key()));
        trader.setCustomNameVisible(true);
        if (!level.addFreshEntity(trader)) return false;
        player.sendSystemMessage(Component.literal("The " + trade.title + " has arrived").withStyle(ChatFormatting.GREEN));
        if (unlock) {
            state(player).putBoolean("unlocked_" + trade.key(), true);
            TradeReputation.discovered(player,
                trade == Trade.MINING ? TradeReputation.Specialty.MINING : TradeReputation.Specialty.FARMING);
            if (trade == Trade.FARMING) {
                player.sendSystemMessage(Component.literal("Sixty-four pumpkins! Now that's what I call a sensible amount of squash."));
            } else {
                player.sendSystemMessage(Component.literal("my my my that's quite the quantity of pickaxes you've got there. you wouldn't be interested in a bit of MINING would you?"));
            }
        }
        showChoices(player);
        return true;
    }

    private static boolean findFooting(ServerLevel level, ServerPlayer player, WanderingTrader trader) {
        // Favor nearby walkable ground without bringing in any new chunks.
        var origin = player.blockPosition();
        for (int distance = 2; distance <= 6; distance++) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                var column = origin.relative(direction, distance);
                for (int dy = 2; dy >= -3; dy--) {
                    BlockPos feet = column.offset(0, dy, 0);
                    if (!level.hasChunkAt(feet) || !level.getBlockState(feet).isAir()
                            || !level.getBlockState(feet.above()).isAir()
                            || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) continue;
                    trader.snapTo(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
                    if (level.noCollision(trader)) return true;
                }
            }
        }
        return false;
    }

    private static int choose(ServerPlayer player, Trade trade) {
        var state = state(player);
        if (!trade.unlocked(state)) {
            player.sendSystemMessage(Component.literal("That trader hasn't discovered you yet."));
            return 0;
        }
        state.putString("choice", trade.key());
        player.sendSystemMessage(Component.literal("Next seasonal visit: " + trade.title).withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static void showChoices(ServerPlayer player) {
        var choices = Component.literal("Choose your next seasonal visit:");
        for (Trade trade : Trade.values()) {
            if (trade.unlocked(state(player))) {
                choices.append(Component.literal(" [" + trade.title + "]")
                    .withStyle(style -> style.withColor(ChatFormatting.GOLD)
                        .withClickEvent(new ClickEvent.RunCommand("/picklecraft-trader " + trade.key()))));
            }
        }
        player.sendSystemMessage(choices);
    }

    private static boolean trade(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!(event.getTarget() instanceof WanderingTrader trader) || !isVisiting(trader)) return false;
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHand() != InteractionHand.MAIN_HAND) return true;
        var data = trader.getPersistentData();
        if (!data.getStringOr(VISIT_OWNER, "").equals(player.getUUID().toString())) {
            player.sendSystemMessage(Component.literal("I'm already visiting someone today."));
            return true;
        }
        var held = player.getMainHandItem();
        switch (Trade.read(data.getStringOr(VISIT_TYPE, ""))) {
            case FARMING -> {
                if (held.is(Items.WHEAT) && held.getCount() >= CALENDAR_PRICE) {
                    held.consume(CALENDAR_PRICE, player);
                    give(player, new ItemStack(GroundContent.CALENDAR.get()));
                } else if (held.is(Items.PUMPKIN)) {
                    held.consume(1, player);
                    give(player, new ItemStack(Items.MELON_SEEDS, 4));
                } else player.sendSystemMessage(Component.literal("I'll trade 16 wheat for a Season Calendar, or a pumpkin for four melon seeds."));
            }
            case GENERAL -> {
                if (held.is(Items.WHEAT) && !held.isEmpty()) {
                    held.consume(1, player);
                    give(player, new ItemStack(Items.PUMPKIN_SEEDS, 4));
                } else player.sendSystemMessage(Component.literal("One wheat buys four pumpkin seeds. Hold it out if you're interested."));
            }
            case MINING -> player.sendSystemMessage(Component.literal("Seven pickaxes. Finally, someone who packs lightly."));
        }
        return true;
    }

    private static void give(ServerPlayer player, ItemStack reward) {
        if (!player.addItem(reward)) net.minecraft.world.level.block.Block.popResource(player.level(), player.blockPosition(), reward);
    }
}
