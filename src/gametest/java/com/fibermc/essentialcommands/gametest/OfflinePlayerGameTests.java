package com.fibermc.essentialcommands.gametest;

import java.util.Set;

import com.fibermc.essentialcommands.ManagerLocator;

import com.mojang.authlib.services.response.NameAndId;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public class OfflinePlayerGameTests {
    @GameTest
    public void offlinePlayerHasSavedPosition(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var player = helper.makeMockServerPlayerInLevel();
        var pos = new Vec3(12.5, 70, -30.5);
        player.teleportTo(server.getLevel(Level.NETHER), pos.x, pos.y, pos.z, Set.of(), 90, 45, false);
        server.getPlayerList().remove(player);

        var offlinePlayer = lookUp(player);

        helper.assertValueEqual(offlinePlayer.position(), pos, "position");
        helper.assertValueEqual(offlinePlayer.level().dimension(), Level.NETHER, "dimension");
        helper.assertValueEqual(offlinePlayer.getYRot(), 90f, "yaw");
        helper.assertValueEqual(offlinePlayer.getXRot(), 45f, "pitch");
        helper.succeed();
    }

    @GameTest
    public void onlinePlayerIsNotReadFromSavedData(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();

        var found = lookUp(player);

        helper.getLevel().getServer().getPlayerList().remove(player);
        helper.assertTrue(found == player, "Expected the player that is online");
        helper.succeed();
    }

    private static ServerPlayer lookUp(ServerPlayer player) {
        var profile = player.getGameProfile();
        return ManagerLocator.getInstance()
            .getOfflinePlayerRepo()
            .getOfflinePlayer(new NameAndId(profile.id(), profile.name()));
    }
}
