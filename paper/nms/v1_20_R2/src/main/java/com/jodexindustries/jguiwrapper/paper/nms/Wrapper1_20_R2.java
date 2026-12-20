package com.jodexindustries.jguiwrapper.paper.nms;

import com.jodexindustries.jguiwrapper.paper.api.nms.NMSWrapper;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xyz.jpenilla.reflectionremapper.ReflectionRemapper;
import xyz.jpenilla.reflectionremapper.proxy.ReflectionProxyFactory;
import xyz.jpenilla.reflectionremapper.proxy.annotation.ConstructorInvoker;
import xyz.jpenilla.reflectionremapper.proxy.annotation.FieldGetter;
import xyz.jpenilla.reflectionremapper.proxy.annotation.FieldSetter;
import xyz.jpenilla.reflectionremapper.proxy.annotation.Proxies;
import xyz.jpenilla.reflectionremapper.proxy.annotation.Static;
import xyz.jpenilla.reflectionremapper.proxy.annotation.Type;

public class Wrapper1_20_R2 implements NMSWrapper {

    private static final String CB_PACKAGE = Bukkit.getServer().getClass().getPackage().getName();
    private static final ReflectionProxyFactory PROXY_FACTORY = ReflectionProxyFactory.create(
            ReflectionRemapper.forReobfMappingsInPaperJar().withClassNamePreprocessor(name ->
                    name.startsWith("org.bukkit.craftbukkit.")
                            ? CB_PACKAGE + name.substring("org.bukkit.craftbukkit".length())
                            : name
            ),
            Wrapper1_20_R2.class.getClassLoader()
    );

    private static final PaperAdventureProxy PAPER_ADVENTURE = PROXY_FACTORY.reflectionProxy(PaperAdventureProxy.class);
    private static final CraftPlayerProxy CRAFT_PLAYER = PROXY_FACTORY.reflectionProxy(CraftPlayerProxy.class);
    private static final CraftEventFactoryProxy CRAFT_EVENT_FACTORY = PROXY_FACTORY.reflectionProxy(CraftEventFactoryProxy.class);
    private static final CraftContainerProxy CRAFT_CONTAINER = PROXY_FACTORY.reflectionProxy(CraftContainerProxy.class);
    private static final PairProxy PAIR = PROXY_FACTORY.reflectionProxy(PairProxy.class);
    private static final PlayerProxy PLAYER = PROXY_FACTORY.reflectionProxy(PlayerProxy.class);
    private static final ServerPlayerProxy SERVER_PLAYER = PROXY_FACTORY.reflectionProxy(ServerPlayerProxy.class);
    private static final PacketListenerProxy PACKET_LISTENER = PROXY_FACTORY.reflectionProxy(PacketListenerProxy.class);
    private static final OpenScreenPacketProxy OPEN_SCREEN_PACKET = PROXY_FACTORY.reflectionProxy(OpenScreenPacketProxy.class);
    private static final AbstractContainerMenuProxy CONTAINER_MENU = PROXY_FACTORY.reflectionProxy(AbstractContainerMenuProxy.class);
    private static final MenuTypeProxy MENU_TYPE = PROXY_FACTORY.reflectionProxy(MenuTypeProxy.class);

    @Override
    public boolean updateMenu(@NotNull HumanEntity player, @Nullable InventoryType type, int size, @Nullable Component title, boolean refreshData) {
        Object sp = CRAFT_PLAYER.getHandle(player);
        Object containerMenu = PLAYER.containerMenu(sp);

        Object menuType = type != null ? getNotchInventoryType(type, size) : CONTAINER_MENU.getType(containerMenu);
        Object menuTitle = title != null ? PAPER_ADVENTURE.asVanilla(title) : CONTAINER_MENU.getTitle(containerMenu);

        Object packet = OPEN_SCREEN_PACKET.create(CONTAINER_MENU.containerId(containerMenu), menuType, menuTitle);
        PACKET_LISTENER.send(SERVER_PLAYER.connection(sp), packet);
        if (refreshData) CONTAINER_MENU.sendAllDataToRemote(containerMenu);
        return true;
    }

    @Override
    public InventoryView openInventory(@NotNull HumanEntity player, @NotNull Inventory inventory, @NotNull InventoryType type, int size, @NotNull Component title) {
        Object sp = CRAFT_PLAYER.getHandle(player);
        Object menuType = getNotchInventoryType(type, size);

        return openCustomInventory(inventory, sp, menuType, title);
    }

    private static InventoryView openCustomInventory(Inventory inventory, Object player, Object windowType, Component title) {
        Object container = CRAFT_CONTAINER.create(inventory, player, SERVER_PLAYER.nextContainerCounter(player));
        Object result = CRAFT_EVENT_FACTORY.callInventoryOpenEventWithTitle(player, container);
        Object containerMenu = PAIR.getSecond(result);
        if (containerMenu != null) {
            if (!PLAYER.isImmobile(player)) {
                Object packet = OPEN_SCREEN_PACKET.create(
                        CONTAINER_MENU.containerId(containerMenu),
                        windowType,
                        PAPER_ADVENTURE.asVanilla(title)
                );
                PACKET_LISTENER.send(SERVER_PLAYER.connection(player), packet);
            }

            PLAYER.containerMenu(player, containerMenu);
            SERVER_PLAYER.initMenu(player, containerMenu);

            return CONTAINER_MENU.getBukkitView(containerMenu);
        }

        return null;
    }

    public static Object getNotchInventoryType(InventoryType type, int size) {
        return switch (type) {
            case PLAYER, CHEST, ENDER_CHEST, BARREL -> switch (size) {
                case 9 -> MENU_TYPE.GENERIC_9x1();
                case 18 -> MENU_TYPE.GENERIC_9x2();
                case 27 -> MENU_TYPE.GENERIC_9x3();
                case 36, 41 -> MENU_TYPE.GENERIC_9x4();
                case 45 -> MENU_TYPE.GENERIC_9x5();
                default -> MENU_TYPE.GENERIC_9x6();
            };
            case WORKBENCH -> MENU_TYPE.CRAFTING();
            case FURNACE -> MENU_TYPE.FURNACE();
            case DISPENSER, DROPPER -> MENU_TYPE.GENERIC_3x3();
            case ENCHANTING -> MENU_TYPE.ENCHANTMENT();
            case BREWING -> MENU_TYPE.BREWING_STAND();
            case BEACON -> MENU_TYPE.BEACON();
            case ANVIL -> MENU_TYPE.ANVIL();
            case HOPPER -> MENU_TYPE.HOPPER();
            case SHULKER_BOX -> MENU_TYPE.SHULKER_BOX();
            case BLAST_FURNACE -> MENU_TYPE.BLAST_FURNACE();
            case LECTERN -> MENU_TYPE.LECTERN();
            case SMOKER -> MENU_TYPE.SMOKER();
            case LOOM -> MENU_TYPE.LOOM();
            case CARTOGRAPHY -> MENU_TYPE.CARTOGRAPHY_TABLE();
            case GRINDSTONE -> MENU_TYPE.GRINDSTONE();
            case STONECUTTER -> MENU_TYPE.STONECUTTER();
            case SMITHING_NEW, SMITHING -> MENU_TYPE.SMITHING();
            case CREATIVE, CRAFTING, MERCHANT ->
                    throw new IllegalArgumentException("Can't open a " + type + " inventory!");
            default -> MENU_TYPE.GENERIC_9x3();
        };
    }

    @Proxies(className = "io.papermc.paper.adventure.PaperAdventure")
    interface PaperAdventureProxy {
        @Static
        Object asVanilla(Component component);
    }

    @Proxies(className = "org.bukkit.craftbukkit.entity.CraftPlayer")
    interface CraftPlayerProxy {
        Object getHandle(HumanEntity player);
    }

    @Proxies(className = "org.bukkit.craftbukkit.event.CraftEventFactory")
    interface CraftEventFactoryProxy {
        @Static
        Object callInventoryOpenEventWithTitle(
                @Type(className = "net.minecraft.server.level.ServerPlayer") Object player,
                @Type(className = "net.minecraft.world.inventory.AbstractContainerMenu") Object container
        );
    }

    @Proxies(className = "org.bukkit.craftbukkit.inventory.CraftContainer")
    interface CraftContainerProxy {
        @ConstructorInvoker
        Object create(
                Inventory inventory,
                @Type(className = "net.minecraft.world.entity.player.Player") Object player,
                int containerId
        );
    }

    @Proxies(className = "com.mojang.datafixers.util.Pair")
    interface PairProxy {
        Object getSecond(Object pair);
    }

    @Proxies(className = "net.minecraft.world.entity.player.Player")
    interface PlayerProxy {
        @FieldGetter("containerMenu")
        Object containerMenu(Object player);

        @FieldSetter("containerMenu")
        void containerMenu(Object player, @Type(className = "net.minecraft.world.inventory.AbstractContainerMenu") Object container);

        boolean isImmobile(Object player);
    }

    @Proxies(className = "net.minecraft.server.level.ServerPlayer")
    interface ServerPlayerProxy {
        @FieldGetter("connection")
        Object connection(Object serverPlayer);

        int nextContainerCounter(Object serverPlayer);

        void initMenu(Object serverPlayer, @Type(className = "net.minecraft.world.inventory.AbstractContainerMenu") Object menu);
    }

    @Proxies(className = "net.minecraft.server.network.ServerCommonPacketListenerImpl")
    interface PacketListenerProxy {
        void send(Object connection, @Type(className = "net.minecraft.network.protocol.Packet") Object packet);
    }

    @Proxies(className = "net.minecraft.network.protocol.game.ClientboundOpenScreenPacket")
    interface OpenScreenPacketProxy {
        @ConstructorInvoker
        Object create(
                int containerId,
                @Type(className = "net.minecraft.world.inventory.MenuType") Object menuType,
                @Type(className = "net.minecraft.network.chat.Component") Object title
        );
    }

    @Proxies(className = "net.minecraft.world.inventory.AbstractContainerMenu")
    interface AbstractContainerMenuProxy {
        @FieldGetter("containerId")
        int containerId(Object menu);

        Object getType(Object menu);

        Object getTitle(Object menu);

        void sendAllDataToRemote(Object menu);

        InventoryView getBukkitView(Object menu);
    }

    @Proxies(className = "net.minecraft.world.inventory.MenuType")
    interface MenuTypeProxy {
        @Static @FieldGetter("GENERIC_9x1") Object GENERIC_9x1();
        @Static @FieldGetter("GENERIC_9x2") Object GENERIC_9x2();
        @Static @FieldGetter("GENERIC_9x3") Object GENERIC_9x3();
        @Static @FieldGetter("GENERIC_9x4") Object GENERIC_9x4();
        @Static @FieldGetter("GENERIC_9x5") Object GENERIC_9x5();
        @Static @FieldGetter("GENERIC_9x6") Object GENERIC_9x6();
        @Static @FieldGetter("CRAFTING") Object CRAFTING();
        @Static @FieldGetter("FURNACE") Object FURNACE();
        @Static @FieldGetter("GENERIC_3x3") Object GENERIC_3x3();
        @Static @FieldGetter("ENCHANTMENT") Object ENCHANTMENT();
        @Static @FieldGetter("BREWING_STAND") Object BREWING_STAND();
        @Static @FieldGetter("BEACON") Object BEACON();
        @Static @FieldGetter("ANVIL") Object ANVIL();
        @Static @FieldGetter("HOPPER") Object HOPPER();
        @Static @FieldGetter("SHULKER_BOX") Object SHULKER_BOX();
        @Static @FieldGetter("BLAST_FURNACE") Object BLAST_FURNACE();
        @Static @FieldGetter("LECTERN") Object LECTERN();
        @Static @FieldGetter("SMOKER") Object SMOKER();
        @Static @FieldGetter("LOOM") Object LOOM();
        @Static @FieldGetter("CARTOGRAPHY_TABLE") Object CARTOGRAPHY_TABLE();
        @Static @FieldGetter("GRINDSTONE") Object GRINDSTONE();
        @Static @FieldGetter("STONECUTTER") Object STONECUTTER();
        @Static @FieldGetter("SMITHING") Object SMITHING();
    }
}
