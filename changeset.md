**Features:**

- Insert Here

**Fixes:**

- Fix `/warp`, `/warp <name>`, `/warp tp <name>` and warp tab completion throwing
  `IdentifierException` when a warp's permission node is not a valid `Identifier`
  (for example names with uppercase letters such as `Pyramid`, which older versions
  accepted). Invalid nodes now fall back to the lower-cased node, then to the
  `essentialcommands.warp.tp_named` parent node, instead of failing the command.
