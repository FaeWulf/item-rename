package faewulf.itemrename.util;

import java.util.function.Predicate;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.PermissionLevel;

import static faewulf.itemrename.Itemrename.MODID;

public class permission {
    public static final String RENAME = MODID + ".rename";
    public static final String REMOVENAME = MODID + ".rename";
    public static final String SETLORELINE = MODID + ".lore";
    public static final String INSERTLORELINE = MODID + ".lore";
    public static final String REMOVELORELINE = MODID + ".lore";
    public static final String REMOVELORE = MODID + ".lore";
    public static final String ADDLORELINE = MODID + ".lore";
    //for lock item modify name, lore
    public static final String LOCK = MODID + ".lock";
    public static final String UNLOCK = MODID + ".lock";
    //for force modify item name, lore
    public static final String ADMIN = MODID + ".admin";
    //enchant glint
    public static final String GLOW = MODID + ".glow";
    public static final String REMOVEGLOW = MODID + ".glow";
    //hide enchant
    public static final String HIDEENCHANT = MODID + ".hideenchant";
    public static final String UNHIDEENCHANT = MODID + ".hideenchant";

    /**
     * Requirement for a command node guarded by {@code node}.
     *
     * <p>Since Minecraft 26.4 a command node requirement must be vanilla's PermissionProviderCheck or
     * one of Fabric's PermissionPredicates; any other predicate is rejected when the command is registered.
     * This wraps the original check in a Fabric predicate: on a dedicated server the node is checked through
     * fabric-permissions-api (falling back to permission level 1), and in singleplayer it is always allowed.
     */
    public static <T extends PermissionContextOwner> Predicate<T> require(String node) {
        return PermissionPredicates.custom(context -> {
            CommandSourceStack source = context.get(PermissionContext.COMMAND_SOURCE_STACK);

            if (source == null)
                return false;

            // multiplayer case
            if (source.getServer() != null && source.getServer().isDedicatedServer())
                return Permissions.check(source, node, PermissionLevel.MODERATORS);

            // fallback true for single player world
            return true;
        }, false);
    }
}
