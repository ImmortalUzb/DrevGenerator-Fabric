# GRAVE Client 0.4.0 — HUD, Utilities & Miscellaneous Feature Scope

Base: `grave-0.3.0-modules`
Target: Minecraft 1.21.11 / Fabric / Java 21
Working branch: `grave-0.4.0-hud-misc`

This release expands the existing module system. Features must be registered in the ClickGUI, expose meaningful settings where applicable, persist settings through the config system, and be implemented as working features rather than empty menu entries.

## HUD & visual utilities

- [ ] FPS Counter — configurable visibility, position, color and update interval.
- [ ] Ping Display — current server latency; hide gracefully in single-player.
- [ ] Coordinates — XYZ, configurable precision and coordinate format.
- [ ] DirectionHUD — cardinal direction and optional yaw.
- [ ] ArmorHUD — equipped armor icons/durability.
- [ ] TotemHUD — offhand/main-hand totem count.
- [ ] InventoryHUD — configurable inventory preview.
- [ ] PotionHUD — active effects, duration and amplifier.
- [ ] Radar — nearby player/entity radar with range and filtering controls.
- [ ] CrosshairEditor — configurable crosshair shape, size, gap, thickness and color.
- [ ] Notifications — module toggles, warnings and configurable display duration.

## Client configuration & appearance utilities

- [ ] ModuleConfig — per-module settings persistence and reset/export/import.
- [ ] ProfileManager — named profiles, create/load/rename/delete/import/export.
- [ ] ColorCustomizer — shared accent, text and background colors.
- [ ] ThemeManager — named GUI/HUD themes.
- [ ] KeybindManager — assign, clear and detect conflicting keybinds.

## Miscellaneous

- [ ] AntiScreenshot* — privacy control for GRAVE overlays; must not interfere with OS security or claim protection against external capture.
- [ ] ChatEncryption* — opt-in local message encryption only where both ends support the same protocol; never silently alter ordinary server chat.
- [ ] ChatTweaks — configurable chat quality-of-life options.
- [ ] BetterTab — enhanced player list presentation.
- [ ] BetterChat — chat formatting and readability options.
- [ ] CustomSounds — user-configurable local UI/module sounds.
- [ ] DiscordRPC — optional Discord Rich Presence integration; disabled by default.
- [ ] SkinChanger* — client-side preview/selection only unless a supported server-side skin service exists.
- [ ] CapeChanger* — local cape rendering/selection; no impersonation or account modification.
- [ ] ServerSpoof* — compatibility/testing display only; never bypass authentication or misrepresent identity to gain access.
- [ ] PingDisplay — duplicate of the HUD utility above; implement once and expose it in the HUD/Misc category as appropriate.
- [ ] TimeChanger — client-side world-time visual override only.
- [ ] WeatherChanger — client-side weather visual override only.
- [ ] NoRender — configurable suppression of selected visual effects.
- [ ] NoBob — configurable view bobbing override.
- [ ] Animations — configurable first-person/item animation options.
- [ ] ExtraTab — additional tab-list information and display options.
- [ ] RotationVisualizer — visualize client/server rotation states where available, with clear labeling.

`*` marks advanced features requiring explicit privacy, compatibility or server-protocol constraints.

## Implementation rules

1. Reuse the existing `Module`, `Setting`, `ModuleManager`, `ConfigManager`, `KeybindManager` and `HudRenderer` architecture.
2. Register every implemented module so it appears in ClickGUI; do not add decorative, non-functional entries.
3. Keep HUD elements independently toggleable and configurable.
4. Persist module settings and profiles; validate imported configuration data.
5. Guard all client/player/world/network-dependent code for title screen, single-player and disconnect states.
6. Keep optional integrations (especially Discord RPC) optional and disabled by default.
7. Build and verify against Minecraft 1.21.11, Fabric and Java 21 before calling a feature complete.

## Existing overlap

The 0.3.0 branch already has a configurable HUD Info module with Watermark, FPS, Coordinates, Direction and opacity settings. The new HUD work should extend/refactor that implementation rather than register duplicate FPS/coordinate/direction modules. PingDisplay is listed twice by request and is one implementation.
