package com.jodexindustries.jguiwrapper.paper.nms;

import com.jodexindustries.jguiwrapper.paper.api.nms.NMSWrapper;
import net.kyori.adventure.text.Component;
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

public class Wrapper1_16_R3 implements NMSWrapper {

    private static final ReflectionProxyFactory PROXY_FACTORY = ReflectionProxyFactory.create(
            ReflectionRemapper.noop(),
            Wrapper1_16_R3.class.getClassLoader()
    );

    private static final PaperAdventureProxy PAPER_ADVENTURE = PROXY_FACTORY.reflectionProxy(PaperAdventureProxy.class);
    private static final CraftPlayerProxy CRAFT_PLAYER = PROXY_FACTORY.reflectionProxy(CraftPlayerProxy.class);
    private static final CraftEventFactoryProxy CRAFT_EVENT_FACTORY = PROXY_FACTORY.reflectionProxy(CraftEventFactoryProxy.class);
    private static final CraftContainerProxy CRAFT_CONTAINER = PROXY_FACTORY.reflectionProxy(CraftContainerProxy.class);
    private static final EntityHumanProxy ENTITY_HUMAN = PROXY_FACTORY.reflectionProxy(EntityHumanProxy.class);
    private static final EntityPlayerProxy ENTITY_PLAYER = PROXY_FACTORY.reflectionProxy(EntityPlayerProxy.class);
    private static final PlayerConnectionProxy PLAYER_CONNECTION = PROXY_FACTORY.reflectionProxy(PlayerConnectionProxy.class);
    private static final OpenWindowPacketProxy OPEN_WINDOW_PACKET = PROXY_FACTORY.reflectionProxy(OpenWindowPacketProxy.class);
    private static final ContainerProxy CONTAINER = PROXY_FACTORY.reflectionProxy(ContainerProxy.class);
    private static final ContainersProxy CONTAINERS = PROXY_FACTORY.reflectionProxy(ContainersProxy.class);

    @Override
    public boolean updateMenu(@NotNull HumanEntity player, @Nullable InventoryType type, int size, @Nullable Component title, boolean refreshData) {
        Object sp = CRAFT_PLAYER.getHandle(player);
        Object containerMenu = ENTITY_HUMAN.activeContainer(sp);

        Object menuType = type != null ? getNotchInventoryType(type, size) : CONTAINER.getType(containerMenu);
        Object vanillaTitle = title == null ? CONTAINER.getTitle(containerMenu) : PAPER_ADVENTURE.asVanilla(title);

        Object packet = OPEN_WINDOW_PACKET.create(CONTAINER.windowId(containerMenu), menuType, vanillaTitle);

        PLAYER_CONNECTION.sendPacket(ENTITY_PLAYER.playerConnection(sp), packet);
        if (refreshData) ENTITY_PLAYER.updateInventory(sp, containerMenu);
        return true;
    }

    @Override
    public InventoryView openInventory(@NotNull HumanEntity player, @NotNull Inventory inventory, @NotNull InventoryType type, int size, @NotNull Component title) {
        Object sp = CRAFT_PLAYER.getHandle(player);
        Object menuType = getNotchInventoryType(type, size);
        return openCustomInventory(inventory, sp, menuType, title);
    }

    private InventoryView openCustomInventory(Inventory inventory, Object player, Object menuType, Component title) {
        Object container = CRAFT_CONTAINER.create(inventory, player, ENTITY_PLAYER.nextContainerCounter(player));
        Object containerMenu = CRAFT_EVENT_FACTORY.callInventoryOpenEvent(player, container);
        if (containerMenu != null) {
            if (!ENTITY_PLAYER.isFrozen(player)) {
                Object packet = OPEN_WINDOW_PACKET.create(
                        CONTAINER.windowId(containerMenu),
                        menuType,
                        PAPER_ADVENTURE.asVanilla(title)
                );
                PLAYER_CONNECTION.sendPacket(ENTITY_PLAYER.playerConnection(player), packet);
            }

            ENTITY_HUMAN.activeContainer(player, containerMenu);
            ENTITY_PLAYER.syncInventory(player);

            return CONTAINER.getBukkitView(containerMenu);
        }

        return null;
    }

    public Object getNotchInventoryType(InventoryType type, int size) {
        return switch (type) {
            case PLAYER, CHEST, ENDER_CHEST, BARREL -> switch (size) {
                case 9 -> CONTAINERS.GENERIC_9X1();
                case 18 -> CONTAINERS.GENERIC_9X2();
                case 27 -> CONTAINERS.GENERIC_9X3();
                case 36, 41 -> CONTAINERS.GENERIC_9X4();
                case 45 -> CONTAINERS.GENERIC_9X5();
                default -> CONTAINERS.GENERIC_9X6();
            };
            case WORKBENCH -> CONTAINERS.CRAFTING();
            case FURNACE -> CONTAINERS.FURNACE();
            case DISPENSER, DROPPER -> CONTAINERS.GENERIC_3X3();
            case ENCHANTING -> CONTAINERS.ENCHANTMENT();
            case BREWING -> CONTAINERS.BREWING_STAND();
            case BEACON -> CONTAINERS.BEACON();
            case ANVIL -> CONTAINERS.ANVIL();
            case HOPPER -> CONTAINERS.HOPPER();
            case SHULKER_BOX -> CONTAINERS.SHULKER_BOX();
            case BLAST_FURNACE -> CONTAINERS.BLAST_FURNACE();
            case LECTERN -> CONTAINERS.LECTERN();
            case SMOKER -> CONTAINERS.SMOKER();
            case LOOM -> CONTAINERS.LOOM();
            case CARTOGRAPHY -> CONTAINERS.CARTOGRAPHY_TABLE();
            case GRINDSTONE -> CONTAINERS.GRINDSTONE();
            case STONECUTTER -> CONTAINERS.STONECUTTER();
            case SMITHING -> CONTAINERS.SMITHING();
            case CREATIVE, CRAFTING, MERCHANT ->
                    throw new IllegalArgumentException("Can't open a " + type + " inventory!");
        };
    }

    @Proxies(className = "io.papermc.paper.adventure.PaperAdventure")
    interface PaperAdventureProxy {
        @Static
        Object asVanilla(Component component);
    }

    @Proxies(className = "org.bukkit.craftbukkit.v1_16_R3.entity.CraftPlayer")
    interface CraftPlayerProxy {
        Object getHandle(HumanEntity player);
    }

    @Proxies(className = "org.bukkit.craftbukkit.v1_16_R3.event.CraftEventFactory")
    interface CraftEventFactoryProxy {
        @Static
        Object callInventoryOpenEvent(
                @Type(className = "net.minecraft.server.v1_16_R3.EntityPlayer") Object player,
                @Type(className = "net.minecraft.server.v1_16_R3.Container") Object container
        );
    }

    @Proxies(className = "org.bukkit.craftbukkit.v1_16_R3.inventory.CraftContainer")
    interface CraftContainerProxy {
        @ConstructorInvoker
        Object create(
                Inventory inventory,
                @Type(className = "net.minecraft.server.v1_16_R3.EntityHuman") Object player,
                int windowId
        );
    }

    @Proxies(className = "net.minecraft.server.v1_16_R3.EntityHuman")
    interface EntityHumanProxy {
        @FieldGetter("activeContainer")
        Object activeContainer(Object entityHuman);

        @FieldSetter("activeContainer")
        void activeContainer(Object entityHuman, @Type(className = "net.minecraft.server.v1_16_R3.Container") Object container);
    }

    @Proxies(className = "net.minecraft.server.v1_16_R3.EntityPlayer")
    interface EntityPlayerProxy {
        @FieldGetter("playerConnection")
        Object playerConnection(Object entityPlayer);

        void updateInventory(Object entityPlayer, @Type(className = "net.minecraft.server.v1_16_R3.Container") Object container);

        int nextContainerCounter(Object entityPlayer);

        boolean isFrozen(Object entityPlayer);

        void syncInventory(Object entityPlayer);
    }

    @Proxies(className = "net.minecraft.server.v1_16_R3.PlayerConnection")
    interface PlayerConnectionProxy {
        void sendPacket(Object playerConnection, @Type(className = "net.minecraft.server.v1_16_R3.Packet") Object packet);
    }

    @Proxies(className = "net.minecraft.server.v1_16_R3.PacketPlayOutOpenWindow")
    interface OpenWindowPacketProxy {
        @ConstructorInvoker
        Object create(
                int windowId,
                @Type(className = "net.minecraft.server.v1_16_R3.Containers") Object type,
                @Type(className = "net.minecraft.server.v1_16_R3.IChatBaseComponent") Object title
        );
    }

    @Proxies(className = "net.minecraft.server.v1_16_R3.Container")
    interface ContainerProxy {
        @FieldGetter("windowId")
        int windowId(Object container);

        Object getType(Object container);

        Object getTitle(Object container);

        InventoryView getBukkitView(Object container);
    }

    @Proxies(className = "net.minecraft.server.v1_16_R3.Containers")
    interface ContainersProxy {
        @Static @FieldGetter("GENERIC_9X1") Object GENERIC_9X1();
        @Static @FieldGetter("GENERIC_9X2") Object GENERIC_9X2();
        @Static @FieldGetter("GENERIC_9X3") Object GENERIC_9X3();
        @Static @FieldGetter("GENERIC_9X4") Object GENERIC_9X4();
        @Static @FieldGetter("GENERIC_9X5") Object GENERIC_9X5();
        @Static @FieldGetter("GENERIC_9X6") Object GENERIC_9X6();
        @Static @FieldGetter("CRAFTING") Object CRAFTING();
        @Static @FieldGetter("FURNACE") Object FURNACE();
        @Static @FieldGetter("GENERIC_3X3") Object GENERIC_3X3();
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
