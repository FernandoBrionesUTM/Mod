package com.sebusca;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(SeBusca.ID)
public class SeBusca {
    public static final String ID = "sebusca";

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<Block> TABLON = BLOCKS.register("tablon",
            () -> new TablonBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> TIENDA = BLOCKS.register("tienda",
            () -> new TiendaBlock(BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD)));

    public static final RegistryObject<EntityType<ForajidoEntity>> FORAJIDO = ENTITIES.register("forajido",
            () -> EntityType.Builder.of(ForajidoEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build("forajido"));

    public static final RegistryObject<Item> MONEDA = ITEMS.register("moneda", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BILLETE = ITEMS.register("billete", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TABLON_ITEM = ITEMS.register("tablon",
            () -> new BlockItem(TABLON.get(), new Item.Properties()));
    public static final RegistryObject<Item> TIENDA_ITEM = ITEMS.register("tienda",
            () -> new BlockItem(TIENDA.get(), new Item.Properties()));
    public static final RegistryObject<Item> HUEVO = ITEMS.register("forajido_spawn_egg",
            () -> new ForgeSpawnEggItem(FORAJIDO, 0x5a3a22, 0xb02020, new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> PESTANA = TABS.register("sebusca", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.sebusca"))
            .icon(() -> new ItemStack(TABLON_ITEM.get()))
            .displayItems((params, out) -> {
                out.accept(TABLON_ITEM.get());
                out.accept(TIENDA_ITEM.get());
                out.accept(MONEDA.get());
                out.accept(BILLETE.get());
                out.accept(HUEVO.get());
            }).build());

    public SeBusca() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
        bus.addListener(this::atributos);
        bus.addListener(this::apariciones);
    }

    private void atributos(EntityAttributeCreationEvent event) {
        event.put(FORAJIDO.get(), ForajidoEntity.atributos().build());
    }

    private void apariciones(SpawnPlacementRegisterEvent event) {
        event.register(FORAJIDO.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, random) -> Mob.checkMobSpawnRules(type, level, reason, pos, random)
                        && level.canSeeSky(pos) && random.nextInt(3) == 0,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
