package io.github.gabooz.picklecraft.ground;

import com.mojang.serialization.MapCodec;
import io.github.gabooz.picklecraft.PickleCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.*;
import java.util.Set;

public final class GroundContent {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, PickleCraft.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, PickleCraft.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, PickleCraft.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, PickleCraft.MOD_ID);
    private static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(Registries.FEATURE_TYPE, PickleCraft.MOD_ID);

    public static final RegistryObject<GroundStackBlock> STACK = BLOCKS.register("ground_stack", () ->
        new GroundStackBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("ground_stack"))
            .noCollision().noOcclusion().instabreak().pushReaction(PushReaction.POPPED)));
    public static final RegistryObject<PlumariaBlock> PLUMARIA = BLOCKS.register("plumaria", () ->
        new PlumariaBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("plumaria"))
            .noCollision().noOcclusion().instabreak().noLootTable().sound(SoundType.GRASS).pushReaction(PushReaction.POPPED)));
    public static final RegistryObject<WorkbenchBlock> WORKBENCH = BLOCKS.register("workbench", () ->
        new WorkbenchBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("workbench"))
            .strength(2F).noOcclusion().sound(SoundType.WOOD).pushReaction(PushReaction.IMMOVEABLE)));
    public static final RegistryObject<BlockItem> WORKBENCH_ITEM = ITEMS.register("workbench", () ->
        new BlockItem(WORKBENCH.get(), new Item.Properties().setId(ITEMS.key("workbench")).useBlockDescriptionPrefix()));

    public static final RegistryObject<Item> FIRE_STARTER = ITEMS.register("fire_starter", () ->
        new FlintAndSteelItem(new Item.Properties().setId(ITEMS.key("fire_starter")).durability(30)));

    public static boolean isIgniter(ItemStack item) {
        return item.is(Items.FLINT_AND_STEEL) || item.is(FIRE_STARTER.get());
    }

    public static final RegistryObject<WorkshopTorch> TIMED_TORCH = BLOCKS.register("workshop_torch", () ->
        new WorkshopTorch(BlockBehaviour.Properties.of().setId(BLOCKS.key("workshop_torch")).noCollision().noOcclusion()
            .instabreak().sound(SoundType.WOOD).lightLevel(state -> state.getValue(WorkshopTorch.LIT) ? 14 : 0)));
    public static final RegistryObject<BlockEntityType<TorchClock>> TORCH_CLOCK = ENTITIES.register("torch_clock",
        () -> new BlockEntityType<>(TorchClock::new, Set.of(TIMED_TORCH.get())));
    public static final RegistryObject<BlockItem> UNLIT_TORCH = ITEMS.register("unlit_torch", () ->
        new BlockItem(TIMED_TORCH.get(), new Item.Properties().setId(ITEMS.key("unlit_torch"))) {
            @Override public void registerBlocks(java.util.Map<Block, Item> blocks, Item item) {}
        });
    public static final RegistryObject<BlockItem> TIMED_TORCH_ITEM = ITEMS.register("workshop_torch", () ->
        new BlockItem(TIMED_TORCH.get(), new Item.Properties().setId(ITEMS.key("workshop_torch"))));

    public static final RegistryObject<CarpenterTable> CARPENTER = BLOCKS.register("carpenter_table", () ->
        new CarpenterTable(BlockBehaviour.Properties.of().setId(BLOCKS.key("carpenter_table"))
            .strength(2F).noOcclusion().sound(SoundType.WOOD)));
    public static final RegistryObject<Item> CARPENTER_KIT = ITEMS.register("carpenter_table", () ->
        new Item(new Item.Properties().setId(ITEMS.key("carpenter_table"))) {
            @Override public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
                return CarpenterTable.placeKit(context);
            }
        });
    public static final RegistryObject<Item> SAW = ITEMS.register("iron_saw", () ->
        new Item(new Item.Properties().setId(ITEMS.key("iron_saw")).durability(250)));
    public static final RegistryObject<Item> SAW_HANDLE = workshopItem("saw_handle");
    public static final RegistryObject<Item> SAW_BLADE = workshopItem("saw_blade");
    public static final RegistryObject<Item> OAR = workshopItem("oar");
    public static final RegistryObject<Item> GLUE = workshopItem("glue");
    public static final RegistryObject<BoatItem> SAILBOAT = ITEMS.register("sailboat", () ->
        new BoatItem(Sailboat.TYPE.get(), new Item.Properties().setId(ITEMS.key("sailboat")).stacksTo(1)));
    public static final RegistryObject<RailwayBlock> RAIL = BLOCKS.register("railway_rail", () ->
        new RailwayBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("railway_rail"))
            .strength(0.6F).noCollision().noOcclusion().sound(SoundType.METAL), false));
    public static final RegistryObject<RailwayBlock> SLEEPER = BLOCKS.register("railway_sleeper", () ->
        new RailwayBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("railway_sleeper"))
            .strength(0.4F).noCollision().noOcclusion().sound(SoundType.WOOD), true));
    public static final RegistryObject<BlockItem> RAIL_ITEM = ITEMS.register("railway_rail", () ->
        new BlockItem(RAIL.get(), new Item.Properties().setId(ITEMS.key("railway_rail")).useBlockDescriptionPrefix()));
    public static final RegistryObject<BlockItem> SLEEPER_ITEM = ITEMS.register("railway_sleeper", () ->
        new BlockItem(SLEEPER.get(), new Item.Properties().setId(ITEMS.key("railway_sleeper")).useBlockDescriptionPrefix()));
    public static final RegistryObject<Item> TRAIN_ITEM = ITEMS.register("steam_train", () ->
        new SteamTrainItem(new Item.Properties().setId(ITEMS.key("steam_train")).stacksTo(1)));

    private static RegistryObject<Item> workshopItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().setId(ITEMS.key(name))));
    }

    public static final RegistryObject<AnvilBlock> ANVIL = BLOCKS.register("anvil", () ->
        new AnvilBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("anvil"))
            .strength(5F).noOcclusion().sound(SoundType.ANVIL).pushReaction(PushReaction.IMMOVEABLE)));
    public static final RegistryObject<BlockItem> ANVIL_ITEM = ITEMS.register("anvil", () ->
        new BlockItem(ANVIL.get(), new Item.Properties().setId(ITEMS.key("anvil")).useBlockDescriptionPrefix()));

    public static final RegistryObject<Item> WOODEN_HAMMER = ITEMS.register("wooden_hammer", () ->
        new Item(new Item.Properties().setId(ITEMS.key("wooden_hammer")).durability(59)));
    public static final RegistryObject<Item> STONE_HAMMER = ITEMS.register("stone_hammer", () ->
        new Item(new Item.Properties().setId(ITEMS.key("stone_hammer")).durability(131)));
    public static final RegistryObject<Item> IRON_HAMMER = ITEMS.register("iron_hammer", () ->
        new Item(new Item.Properties().setId(ITEMS.key("iron_hammer")).durability(250)));

    public static final RegistryObject<Item> STONE = ITEMS.register("loose_stone", () -> new Item(new Item.Properties().setId(ITEMS.key("loose_stone"))));
    public static final RegistryObject<Item> BLOSSOMS = ITEMS.register("plumaria_blossoms", () -> new Item(new Item.Properties().setId(ITEMS.key("plumaria_blossoms"))));
    public static final RegistryObject<BlockEntityType<GroundStack>> STACK_ENTITY = ENTITIES.register("ground_stack",
        () -> new BlockEntityType<>(GroundStack::new, Set.of(STACK.get(), WORKBENCH.get(), ANVIL.get(), CARPENTER.get())));
    public static final RegistryObject<BlockEntityType<PlumariaGrowth>> PLUMARIA_ENTITY = ENTITIES.register("plumaria",
        () -> new BlockEntityType<>(PlumariaGrowth::new, Set.of(PLUMARIA.get())));

    public static final RegistryObject<BlockItem> PLUMARIA_ITEM = ITEMS.register("plumaria", () ->
        new BlockItem(PLUMARIA.get(), new Item.Properties().setId(ITEMS.key("plumaria")).useBlockDescriptionPrefix()));
    public static final RegistryObject<IronFurnaceBlock> IRON_FURNACE = BLOCKS.register("iron_furnace", () ->
        new IronFurnaceBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("iron_furnace"))
            .strength(3F).noOcclusion().sound(SoundType.STONE).pushReaction(PushReaction.IMMOVEABLE)
            .lightLevel(state -> state.getValue(IronFurnaceBlock.LIT) ? 13 : 0)));
    public static final RegistryObject<BlockEntityType<IronFurnace>> FURNACE_ENTITY = ENTITIES.register("iron_furnace",
        () -> new BlockEntityType<>(IronFurnace::new, Set.of(IRON_FURNACE.get())));

    public static final RegistryObject<BlockItem> IRON_FURNACE_ITEM = ITEMS.register("iron_furnace", () ->
        new IronFurnaceItem(IRON_FURNACE.get(), new Item.Properties().setId(ITEMS.key("iron_furnace"))
            .useBlockDescriptionPrefix()));

    public static final RegistryObject<GoldFurnaceBlock> GOLD_FURNACE = BLOCKS.register("gold_furnace", () ->
        new GoldFurnaceBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("gold_furnace"))
            .strength(3.5F).noOcclusion().sound(SoundType.METAL).pushReaction(PushReaction.IMMOVEABLE)
            .lightLevel(state -> state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 15 : 0)));
    public static final RegistryObject<GoldFurnaceShellBlock> GOLD_FURNACE_SHELL = BLOCKS.register("gold_furnace_shell", () ->
        new GoldFurnaceShellBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("gold_furnace_shell"))
            .strength(2F).noOcclusion().sound(SoundType.STONE).pushReaction(PushReaction.IMMOVEABLE)));
    public static final RegistryObject<BlockEntityType<GoldFurnace>> GOLD_FURNACE_ENTITY = ENTITIES.register("gold_furnace",
        () -> new BlockEntityType<>(GoldFurnace::new, Set.of(GOLD_FURNACE.get())));

    public static final RegistryObject<StockpileBlock> STOCKPILE = BLOCKS.register("stockpile", () ->
        new StockpileBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("stockpile"))
            .strength(2F).sound(SoundType.STONE).pushReaction(PushReaction.IMMOVEABLE)));
    public static final RegistryObject<StockpileTrimBlock> STOCKPILE_TRIM = BLOCKS.register("stockpile_trim", () ->
        new StockpileTrimBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("stockpile_trim"))
            .strength(2F).noOcclusion().sound(SoundType.STONE).pushReaction(PushReaction.IMMOVEABLE)));
    static final RegistryObject<BlockEntityType<StockpilePost>> STOCKPILE_POST_ENTITY = ENTITIES.register("stockpile_post",
        () -> new BlockEntityType<>(StockpilePost::new, Set.of(STOCKPILE_TRIM.get())));
    public static final RegistryObject<BlockEntityType<Stockpile>> STOCKPILE_ENTITY = ENTITIES.register("stockpile",
        () -> new BlockEntityType<>(Stockpile::new, Set.of(STOCKPILE.get())));

    public static final RegistryObject<OpenBarrelBlock> OPEN_BARREL = BLOCKS.register("open_barrel", () ->
        new OpenBarrelBlock(BlockBehaviour.Properties.of().setId(BLOCKS.key("open_barrel"))
            .strength(2.5F).noOcclusion().sound(SoundType.WOOD).pushReaction(PushReaction.IMMOVEABLE)));
    public static final RegistryObject<BlockItem> OPEN_BARREL_ITEM = ITEMS.register("open_barrel", () ->
        new BlockItem(OPEN_BARREL.get(), new Item.Properties().setId(ITEMS.key("open_barrel")).useBlockDescriptionPrefix()));
    public static final RegistryObject<BlockEntityType<OpenBarrel>> BARREL_ENTITY = ENTITIES.register("open_barrel",
        () -> new BlockEntityType<>(OpenBarrel::new, Set.of(OPEN_BARREL.get())));

    public static final RegistryObject<Item> CALENDAR = ITEMS.register("calendar", () ->
        new Item(new Item.Properties().setId(ITEMS.key("calendar")).stacksTo(1)));

    public static final RegistryObject<Item> ZONE_MAP = ITEMS.register("zone_map", () ->
        new io.github.gabooz.picklecraft.map.ZoneMapItem(new Item.Properties().setId(ITEMS.key("zone_map")).stacksTo(1)));

    public static final RegistryObject<Item> IRON_TONGS = ITEMS.register("iron_tongs", () ->
        new IronTongs(new Item.Properties().setId(ITEMS.key("iron_tongs")).durability(250)));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("picklecraft", () ->
        CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.picklecraft"))
            .icon(() -> BLOSSOMS.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(Items.CAMPFIRE);
                output.accept(Items.SOUL_CAMPFIRE);
                output.accept(Items.TORCH);
                output.accept(TIMED_TORCH_ITEM.get());
                output.accept(UNLIT_TORCH.get());
                output.accept(CARPENTER_KIT.get());
                output.accept(SAW.get());
                output.accept(SAW_HANDLE.get());
                output.accept(SAW_BLADE.get());
                output.accept(OAR.get());
                output.accept(GLUE.get());
                output.accept(Items.SLIME_BALL);
                output.accept(Items.OAK_SLAB);
                output.accept(Items.OAK_BOAT);
                output.accept(SAILBOAT.get());
                output.accept(RAIL_ITEM.get());
                output.accept(SLEEPER_ITEM.get());
                output.accept(TRAIN_ITEM.get());
                output.accept(Items.WHEAT_SEEDS);
                output.accept(Items.WHEAT);
                output.accept(Items.FARMLAND);
                output.accept(Items.WOODEN_HOE);
                output.accept(Items.STONE_HOE);
                output.accept(Items.IRON_HOE);
                output.accept(Items.WOODEN_PICKAXE);
                output.accept(Items.WOODEN_AXE);
                output.accept(Items.WOODEN_SHOVEL);
                output.accept(Items.WOODEN_SWORD);
                output.accept(Items.OAK_PLANKS);
                output.accept(WOODEN_HAMMER.get());
                output.accept(WORKBENCH_ITEM.get());
                output.accept(ZONE_MAP.get());
                output.accept(CALENDAR.get());
                output.accept(Items.PUMPKIN_SEEDS);
                output.accept(Items.MELON_SEEDS);
                output.accept(io.github.gabooz.picklecraft.cattle.CattleContent.COW_EGG.get());
                output.accept(io.github.gabooz.picklecraft.cattle.CattleContent.BULL_EGG.get());
                output.accept(OPEN_BARREL_ITEM.get());
                output.accept(ANVIL_ITEM.get());
                output.accept(Items.IRON_PICKAXE);
                output.accept(Items.IRON_SWORD);
                output.accept(Items.IRON_SHOVEL);
                output.accept(Items.IRON_AXE);
                output.accept(IRON_FURNACE_ITEM.get());
                output.accept(Items.RED_SANDSTONE);
                output.accept(Items.IRON_BARS);
                output.accept(Items.FLINT_AND_STEEL);
                output.accept(FIRE_STARTER.get());
                output.accept(Items.FLINT);
                output.accept(Items.OAK_LOG);
                output.accept(Items.RAW_GOLD);
                output.accept(Items.GOLD_ORE);
                output.accept(Items.DEEPSLATE_GOLD_ORE);
                output.accept(Items.GOLD_INGOT);
                output.accept(IRON_TONGS.get());
                output.accept(Items.COBBLESTONE);
                output.accept(Items.COAL);
                output.accept(Items.CHARCOAL);
                output.accept(Items.RAW_IRON);
                output.accept(Items.IRON_ORE);
                output.accept(Items.DEEPSLATE_IRON_ORE);
                output.accept(Items.IRON_INGOT);
                output.accept(STONE.get());
                output.accept(PLUMARIA_ITEM.get());
                output.accept(BLOSSOMS.get());
                output.accept(Items.STICK);
                output.accept(Items.STRING);
                output.accept(Items.BONE);
                output.accept(Items.STONE_PICKAXE);
                output.accept(Items.STONE_SWORD);
                output.accept(Items.STONE_SHOVEL);
                output.accept(Items.STONE_AXE);
                output.accept(STONE_HAMMER.get());
                output.accept(IRON_HAMMER.get());
            }).build());

    private GroundContent() {}

    public static void register(BusGroup bus) {
        FEATURES.register("biome_challenge", () -> io.github.gabooz.picklecraft.world.BiomeChallengeFeature.CODEC);
        FEATURES.register("mine_ore", () -> io.github.gabooz.picklecraft.world.MineOreFeature.CODEC);
        FEATURES.register("forage", () -> ForageFeature.CODEC);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        ENTITIES.register(bus);
        FEATURES.register(bus);
    }

    public static boolean isHammer(ItemStack stack) {
        return stack.is(WOODEN_HAMMER.get()) || stack.is(STONE_HAMMER.get()) || stack.is(IRON_HAMMER.get());
    }

    public static boolean isCraftingBlock(ItemStack stack) {
        // String places tripwire in vanilla but remains a flat crafting material here.
        return stack.getItem() instanceof BlockItem && !stack.is(Items.STRING);
    }

    public static boolean isMaterial(ItemStack stack) {
        return stack.is(net.minecraft.tags.ItemTags.LOGS) || stack.is(net.minecraft.tags.ItemTags.PLANKS) || stack.is(Items.BONE) || stack.is(Items.STICK) || stack.is(Items.STRING) || stack.is(STONE.get());
    }
}
