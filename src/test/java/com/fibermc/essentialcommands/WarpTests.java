package com.fibermc.essentialcommands;

import java.util.Optional;

import com.fibermc.essentialcommands.types.WarpLocation;
import com.fibermc.essentialcommands.types.WarpStorage;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.Level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Warps")
public class WarpTests {
    static {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static WarpLocation warp(String name, boolean restricted) {
        return new WarpLocation(
            Level.OVERWORLD, 0, 0, 0, 0, 0,
            Optional.of(name),
            restricted ? Optional.of(name) : Optional.empty());
    }

    @Test
    @DisplayName("permission node is lowercase")
    void permissionNode_IsLowercase() {
        assertEquals(
            Optional.of(ECPerms.of("warp.tp_named.pyramid")),
            warp("Pyramid", true).getPermissionNode());
    }

    @Test
    @DisplayName("restricted warp with an unsupported name has no node, but stays restricted")
    void permissionNode_UnsupportedCharacters_IsEmpty() {
        var warp = warp("VIP+", true);
        assertTrue(warp.isRestricted());
        assertTrue(warp.getPermissionNode().isEmpty());
    }

    @Test
    @DisplayName("unrestricted warp has no node")
    void permissionNode_Unrestricted_IsEmpty() {
        var warp = warp("Pyramid", false);
        assertFalse(warp.isRestricted());
        assertTrue(warp.getPermissionNode().isEmpty());
    }

    @Test
    @DisplayName("putCommand rejects names that differ only by case")
    void putCommand_SameNameIgnoringCase_Throws() throws CommandSyntaxException {
        var storage = new WarpStorage();
        storage.putCommand("Vault", warp("Vault", false));

        assertThrows(CommandSyntaxException.class, () -> storage.putCommand("vault", warp("vault", false)));
        assertEquals(1, storage.size());

        storage.putCommand("vault2", warp("vault2", false));
        assertEquals(2, storage.size());
    }
}
