package com.fibermc.essentialcommands.commands.suggestions;

import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.services.response.NameAndId;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec2;

public class OfflinePlayerRepo {

    private final HashMap<String, NameAndId> gameProfileCache = new HashMap<>();
    private final MinecraftServer server;

    public OfflinePlayerRepo(MinecraftServer server) {
        this.server = server;
    }

    public CompletableFuture<ServerPlayer> getOfflinePlayerByNameAsync(String playerName) {
        return getGameProfile(playerName)
            .handle(((gameProfile, throwable) -> gameProfile.map(this::getOfflinePlayer).orElse(null)));
    }

    public ServerPlayer getOfflinePlayer(NameAndId playerProfile) {
        // Saved data can be minutes old while the player is online
        var onlinePlayer = server.getPlayerList().getPlayer(playerProfile.id());
        if (onlinePlayer != null) {
            return onlinePlayer;
        }

        var savedPosition = server.getPlayerList()
            .loadPlayerData(new net.minecraft.server.players.NameAndId(playerProfile.id(), playerProfile.name()))
            .flatMap(playerNbt -> playerNbt.read(ServerPlayer.SavedPosition.MAP_CODEC))
            .orElse(ServerPlayer.SavedPosition.EMPTY);

        var player = new ServerPlayer(
            server,
            savedPosition.dimension().map(server::getLevel).orElseGet(server::overworld),
            new GameProfile(playerProfile.id(), playerProfile.name()),
            ClientInformation.createDefault());

        savedPosition.position().ifPresent(pos -> {
            var rotation = savedPosition.rotation().orElse(Vec2.ZERO);
            player.snapTo(pos, rotation.x, rotation.y);
        });

        return player;
    }

    public CompletableFuture<Optional<NameAndId>> getGameProfile(String playerName) {
        var profile = gameProfileCache.get(playerName);
        if (profile != null) {
            CompletableFuture.completedFuture(profile);
        }
        return requestGameProfile(playerName)
            .whenComplete((gameProfile, err) -> {
                gameProfile.ifPresent(nameAndId -> gameProfileCache.put(nameAndId.name(), nameAndId));
            });
    }

    private final ExecutorService gameProfileExecutor = Executors.newVirtualThreadPerTaskExecutor();

    private CompletableFuture<Optional<NameAndId>> requestGameProfile(String playerName) {
        CompletableFuture<Optional<NameAndId>> completable = new CompletableFuture<>();

        gameProfileExecutor.execute(() -> {
            try {
                completable.complete(server.services().profileRepository().findProfileByName(playerName));
            } catch (Exception ex) {
                completable.completeExceptionally(ex);
            }
        });

        return completable;
    }
}
