package io.github.gabooz.picklecraft;

import com.mojang.logging.LogUtils;
import io.github.gabooz.picklecraft.client.InventoryScreens;
import io.github.gabooz.picklecraft.client.GroundStackRenderer;
import io.github.gabooz.picklecraft.ground.GroundContent;
import io.github.gabooz.picklecraft.ground.GroundInteractions;
import io.github.gabooz.picklecraft.world.OverworldFeatures;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/** Forge constructs this entry point when it loads PickleCraft on either side. */
@Mod(PickleCraft.MOD_ID)
public final class PickleCraft {
    public static final String MOD_ID = "picklecraft";

    private static final Logger LOGGER = LogUtils.getLogger();

    public PickleCraft(FMLJavaModLoadingContext context) {
        var modBus = context.getModBusGroup();
        OverworldFeatures.SERIALIZERS.register(modBus);
        GroundContent.register(modBus);
        net.minecraftforge.event.entity.player.PlayerEvent.Clone.BUS.addListener(event -> {
            var original = io.github.gabooz.picklecraft.instrument.Instruments.of(event.getOriginal());
            var replacement = io.github.gabooz.picklecraft.instrument.Instruments.of(event.getEntity());
            for (int i = 0; i < original.getContainerSize(); i++) {
                replacement.setItem(i, original.getItem(i).copy());
            }
        });
        io.github.gabooz.picklecraft.ground.Sailboat.register(modBus);
        io.github.gabooz.picklecraft.ground.SteamTrain.register(modBus);
        io.github.gabooz.picklecraft.farming.FarmingContent.register(modBus);
        io.github.gabooz.picklecraft.seasons.Seasons.register();
        io.github.gabooz.picklecraft.trade.SeasonalTraders.register();
        io.github.gabooz.picklecraft.cattle.CattleContent.register(modBus);
        io.github.gabooz.picklecraft.map.ZoneMapNetwork.register();
        io.github.gabooz.picklecraft.zombies.ZombieContent.register(modBus);
        io.github.gabooz.picklecraft.world.PickleWorldgen.register(modBus);
        io.github.gabooz.picklecraft.ground.TongsContainers.register();
        PlayerInteractEvent.RightClickBlock.BUS.addListener(
            GroundInteractions::use);
        PlayerInteractEvent.LeftClickBlock.BUS.addListener(GroundInteractions::hit);
        ServerStartedEvent.BUS.addListener(event -> {
            var overworld = event.getServer().overworld();
            overworld.dimensionType().defaultClock().ifPresent(clock -> overworld.clockManager().setRate(clock, 0.25F));
        });
        EntityJoinLevelEvent.BUS.addListener(PickleCraft::preventOverworldMobs);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FMLClientSetupEvent.getBus(modBus).addListener(event -> {
                InventoryScreens.register();
                event.enqueueWork(io.github.gabooz.picklecraft.client.CattleRenderers::register);
                event.enqueueWork(io.github.gabooz.picklecraft.client.SailboatRenderer::register);
                event.enqueueWork(io.github.gabooz.picklecraft.client.SteamTrainRenderer::register);
                event.enqueueWork(io.github.gabooz.picklecraft.client.ZombieZoneClient::register);
                event.enqueueWork(GroundStackRenderer::register);
                event.enqueueWork(io.github.gabooz.picklecraft.client.StockpileRenderer::register);
                event.enqueueWork(io.github.gabooz.picklecraft.client.OpenBarrelRenderer::register);
                event.enqueueWork(io.github.gabooz.picklecraft.client.IronFurnaceRenderer::register);
                event.enqueueWork(io.github.gabooz.picklecraft.client.GoldFurnaceRenderer::register);
            });
        }
        LOGGER.info("PickleCraft loaded");
    }

    private static boolean preventOverworldMobs(EntityJoinLevelEvent event) {
        return !event.getLevel().isClientSide()
            && event.getLevel().dimension().equals(Level.OVERWORLD)
            && event.getEntity() instanceof Mob mob
            && !(mob instanceof io.github.gabooz.picklecraft.cattle.HerdCow)
            && !io.github.gabooz.picklecraft.trade.SeasonalTraders.isVisiting(mob)
            && !io.github.gabooz.picklecraft.world.BiomeChallenges.allowsMob(event.getLevel(), mob);
    }
}
