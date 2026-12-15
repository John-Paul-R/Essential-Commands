package com.fibermc.essentialcommands.types;

import java.util.Locale;
import java.util.Optional;

import com.fibermc.essentialcommands.ECPerms;
import com.fibermc.essentialcommands.codec.Codecs;

import com.mojang.serialization.Codec;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class WarpLocation extends NamedMinecraftLocation {
    public static final Codec<WarpLocation> CODEC = Codecs.WARP_LOCATION;
    private String permissionString;

    private WarpLocation() {}

    /**
     * @param permissionString The string permission node for the warp. Null for no required permisison.
     */
    public WarpLocation(NamedMinecraftLocation location, String permissionString) {
        super(location, location.getName());
        this.permissionString = permissionString;
    }

    public WarpLocation(MinecraftLocation location, String permissionString, String name) {
        super(location, name);
        this.permissionString = permissionString;
    }

    public WarpLocation(
        ResourceKey<Level> dim,
        double x,
        double y,
        double z,
        float headYaw,
        float pitch,
        Optional<String> name,
        Optional<String> permissionString
    ) {
        super(dim, x, y, z, headYaw, pitch, name);
        this.permissionString = permissionString.orElse(null);
    }

    public static WarpLocation fromNbt(CompoundTag tag) {
        var result = CODEC.parse(NbtOps.INSTANCE, tag);

        if (result.isSuccess()) {
            return result.getOrThrow();
        }

        throw new RuntimeException("Failed to parse WarpLocation from NBT: " + result.error());
    }

    public static WarpLocation setName(WarpLocation value, String key) {
        value.name = key;
        return value;
    }

    @Override
    public CompoundTag asNbt() {
        return this.writeNbt(new CompoundTag());
    }

    @Override
    public CompoundTag writeNbt(CompoundTag tag) {
        return CODEC.encodeStart(NbtOps.INSTANCE, this)
            .getOrThrow()
            .asCompound()
            .orElseThrow();
    }

    public String getPermissionString() {
        return permissionString;
    }

    /** Whether players need permission to use this warp. */
    public boolean isRestricted() {
        return permissionString != null;
    }

    /**
     * The node that grants access to this warp: {@code warp.tp_named.<permissionString>}, always lowercase.
     *
     * @return empty if the warp is unrestricted, or if its permission string contains characters that are not
     *     allowed in a permission node (e.g. {@code +}). Use {@link #isRestricted()} to tell these apart.
     */
    public Optional<Identifier> getPermissionNode() {
        if (permissionString == null) {
            return Optional.empty();
        }
        String path = ECPerms.Registry.warp_tp_named.getPath() + "." + permissionString.toLowerCase(Locale.ROOT);
        return Identifier.isValidPath(path) ? Optional.of(ECPerms.of(path)) : Optional.empty();
    }

    /**
     * Whether the player may teleport to this warp. Unrestricted warps are open to everyone. Otherwise, the player
     * needs the node from {@link #getPermissionNode()}, or op level 4 when the permissions API is disabled or the
     * warp has no valid node.
     */
    public boolean hasPermission(ServerPlayer player) {
        if (!isRestricted()) {
            return true;
        }
        var source = player.createCommandSourceStack();
        return getPermissionNode()
            .map(node -> ECPerms.check(source, node))
            .orElseGet(() -> ECPerms.isSuperAdmin(source));
    }
}
