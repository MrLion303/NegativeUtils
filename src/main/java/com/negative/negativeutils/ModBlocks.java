package com.negative.negativeutils;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, NegativeUtilsMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, NegativeUtilsMod.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, NegativeUtilsMod.MOD_ID);

    public static final RegistryObject<Block> TIME_DELAY_BLOCK = BLOCKS.register("time_delay",
            () -> new TimeDelayBlock(BlockBehaviour.Properties.of().strength(2.0F)
                    .sound(SoundType.METAL)
                    .isRedstoneConductor((state, level, pos) -> false)));

    public static final RegistryObject<Block> COMMAND_SEQUENCE_BLOCK = BLOCKS.register("command_sequence",
            () -> new CommandSequenceBlock(BlockBehaviour.Properties.of().strength(3.5F)
                    .sound(SoundType.METAL)
                    .isRedstoneConductor((state, level, pos) -> false)));

    public static final RegistryObject<Block> COMMUNICATOR_BLOCK = BLOCKS.register("comunicador",
            () -> new CommunicatorBlock(BlockBehaviour.Properties.of().strength(0.5F)
                    .sound(SoundType.STONE).noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false)));

    // Gateway decorativo: bloque independiente y sin colisión. Su renderer dibuja solo el efecto estelar.
    public static final RegistryObject<Block> DECORATIVE_GATEWAY_BLOCK = BLOCKS.register(
            "end_gateway_decorativo",
            () -> new DecorativeGatewayBlock(BlockBehaviour.Properties.of()
                    .strength(-1.0F, 3600000.0F).noCollission().noOcclusion()
                    .lightLevel(state -> 15)
                    .isRedstoneConductor((state, level, pos) -> false)));

    // Portales inertes: nunca heredan de NetherPortalBlock ni ejecutan teletransportes vanilla.
    public static final RegistryObject<Block> PORTAL_TIEMPO_BLOCK =
            BLOCKS.register("portal_tiempo", () -> new InertPortalBlock(inertPortalProperties()));
    public static final RegistryObject<Block> PORTAL_ALMA_BLOCK =
            BLOCKS.register("portal_alma", () -> new InertPortalBlock(inertPortalProperties()));
    public static final RegistryObject<Block> PORTAL_ESPACIO_BLOCK =
            BLOCKS.register("portal_espacio", () -> new InertPortalBlock(inertPortalProperties()));

    private static BlockBehaviour.Properties inertPortalProperties() {
        return BlockBehaviour.Properties.of().strength(-1.0F, 3600000.0F)
                .noCollission().noOcclusion().lightLevel(state -> 11)
                .isRedstoneConductor((state, level, pos) -> false);
    }

    public static final RegistryObject<Item> TIME_DELAY_BLOCK_ITEM = ITEMS.register("time_delay",
            () -> new BlockItem(TIME_DELAY_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> COMMAND_SEQUENCE_BLOCK_ITEM = ITEMS.register("command_sequence",
            () -> new BlockItem(COMMAND_SEQUENCE_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> COMMUNICATOR_BLOCK_ITEM = ITEMS.register("comunicador",
            () -> new BlockItem(COMMUNICATOR_BLOCK.get(), new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> DECORATIVE_GATEWAY_BLOCK_ITEM = ITEMS.register("end_gateway_decorativo",
            () -> new BlockItem(DECORATIVE_GATEWAY_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> PORTAL_TIEMPO_BLOCK_ITEM = ITEMS.register("portal_tiempo",
            () -> new BlockItem(PORTAL_TIEMPO_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> PORTAL_ALMA_BLOCK_ITEM = ITEMS.register("portal_alma",
            () -> new BlockItem(PORTAL_ALMA_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> PORTAL_ESPACIO_BLOCK_ITEM = ITEMS.register("portal_espacio",
            () -> new BlockItem(PORTAL_ESPACIO_BLOCK.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<TimeDelayBlockEntity>> TIME_DELAY_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("time_delay", () -> BlockEntityType.Builder.of(
                    TimeDelayBlockEntity::new, TIME_DELAY_BLOCK.get()).build(null));
    public static final RegistryObject<BlockEntityType<CommandSequenceBlockEntity>> COMMAND_SEQUENCE_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("command_sequence", () -> BlockEntityType.Builder.of(
                    CommandSequenceBlockEntity::new, COMMAND_SEQUENCE_BLOCK.get()).build(null));
    public static final RegistryObject<BlockEntityType<CommunicatorBlockEntity>> COMMUNICATOR_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("comunicador", () -> BlockEntityType.Builder.of(
                    CommunicatorBlockEntity::new, COMMUNICATOR_BLOCK.get()).build(null));
    public static final RegistryObject<BlockEntityType<DecorativeGatewayBlockEntity>> DECORATIVE_GATEWAY_BLOCK_ENTITY =
            BLOCK_ENTITY_TYPES.register("end_gateway_decorativo", () -> BlockEntityType.Builder.of(
                    DecorativeGatewayBlockEntity::new, DECORATIVE_GATEWAY_BLOCK.get()).build(null));

    private ModBlocks() {}
}
