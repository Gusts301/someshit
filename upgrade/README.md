# Orbital Strike Controller 2.1.0

Fabric mod for Minecraft Java 26.3, Java 25.

## Install

1. Install Fabric Loader 0.20.1 and Fabric API 0.166.2+26.3 on the server and each client.
2. Put `orbitalstrike-2.1.0.jar` in the `mods` folder on both server and clients.
3. Start the server once to create `config/orbitalstrike.json`.
4. Keep `online-mode=true`. The built-in owner authorization uses the authenticated Minecraft profile name `Egl53110`; offline-mode name spoofing is not secure.

## Owner panel

- Press **O** to open or close the admin panel. The key can be rebound under Options → Controls.
- Only the authenticated player named `Egl53110` can open and use the panel.
- The server checks owner authorization again for every privileged command. Hiding the screen client-side is not the security boundary.
- Toggle flight, adjust NUKE radius/damage, STAB radius/damage, and targeting range.
- The command field executes server commands with the server's owner-level permission set. Examples: `op Player`, `deop Player`, `ban Player`, `pardon Player`, `kick Player`, `give Player minecraft:diamond 64`.
- The owner does not need to be listed as a normal operator. The panel grants permission only to commands submitted by the authenticated owner; it does not add the owner to ops.json.

## Controller

- Right-click a block with the controller to launch the selected strike.
- Sneak + right-click to switch between NUKE and STAB.
- NUKE shows an expanding ring of TNT-block particles after impact; these are visual particles, not live primed TNT entities. The configured server-side damage and block removal remain authoritative.
- STAB is a focused vertical strike.
- Strike cooldowns, block removal, damage and permissions are processed on the server.

## Commands

- `/orbitalstrike help`
- `/orbitalstrike flight`
- `/orbitalstrike set range <8..512>`
- `/orbitalstrike set nuke-radius <1..48>`
- `/orbitalstrike set stab-radius <0..4>`
- `/orbitalstrike set nuke-damage <0..10000>`
- `/orbitalstrike set stab-damage <0..10000>`
- `/orbitalstrike exec <server command>` — owner-only, runs with owner-level permission.
- Other configuration and allowlist commands remain available to server operators.

## Configuration and safety

The server writes settings to `config/orbitalstrike.json`. Back up your world before testing destructive effects. Removed blocks do not drop items. Protection/claim mods are not automatically integrated.

A successful CI build confirms compilation and JAR packaging. It does not replace an in-game test on a dedicated server.
