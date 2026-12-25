package com.fibermc.essentialcommands.gametest;

import com.fibermc.essentialcommands.ECAbilitySources;
import io.github.ladysnake.pal.Pal;
import io.github.ladysnake.pal.VanillaAbilities;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

public class EndExitGameTests {
    // Leaving the End through the credits respawns a living player. Bundled mods hook into that respawn, and it is
    // not reached by a death respawn or by a player who has already seen the credits.
    @GameTest
    public void abilitiesSurviveCreditsRespawn(GameTestHelper helper) {
        var oldPlayer = helper.makeMockServerPlayerInLevel();
        var connection = oldPlayer.connection;
        Pal.grantAbility(oldPlayer, VanillaAbilities.INVULNERABLE, ECAbilitySources.INVULN_COMMAND);

        oldPlayer.showEndCredits();
        connection.handleClientCommand(
            new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN)
        );

        var newPlayer = connection.player;
        helper.assertTrue(newPlayer != oldPlayer, Component.literal("Player was not respawned"));
        helper.assertTrue(
            VanillaAbilities.INVULNERABLE.getTracker(newPlayer).isGrantedBy(ECAbilitySources.INVULN_COMMAND),
            Component.literal("/invuln was lost in the respawn")
        );

        helper.getLevel().getServer().getPlayerList().remove(newPlayer);
        helper.succeed();
    }
}
