Features:

- Add `/tptoggle [on/off/off-silent]` (permission `essentialcommands.tptoggle`)
  to control whether other players can send you teleport requests. Backed by
  the new `allowTeleportRequests` player profile option.
    - `off` auto-denies requests and tells you someone tried.
    - `off-silent` auto-denies requests without notifying you.

Fixes:

- Fix OPs being unable to set styled nicknames for other players when
  `use_permissions_api` is `false` (#300). Nickname style permissions are now
  checked against the player running the command.
    - New config option, `nickname_style_perms_check_target` (default `false`),
      restores the old behavior of checking the target player.

- Fix `/warp`, `/warp list` and warp tab completion failing when any restricted
  warp had uppercase letters or other characters not allowed in permission nodes
  in its name (e.g. `Pyramid`).
    - Per-warp permission nodes are now always lowercase, with characters not
      allowed in permission nodes replaced by `_`: warp `Pyramid` uses
      `essentialcommands.warp.tp_named.pyramid`, and `vip+` uses
      `essentialcommands.warp.tp_named.vip_`. LuckPerms ignores case, so
      existing LuckPerms grants keep working. **If your permissions mod is
      case-sensitive (e.g. `permission_keys` in Player Roles), change these nodes
      to lowercase, especially any that deny access.**
    - Nodes that contain a replaced character (e.g. `...tp_named.vip+`) must be
      changed to the new form in any permissions mod, including LuckPerms.
- `/warp set` now rejects names that would use the same permission node as an
  existing warp (e.g. `Vault` and `vault`, or `vip+` and `vip_`), whether or not
  the warps require permission.
