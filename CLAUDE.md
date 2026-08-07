# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build the mod jar
./gradlew build

# Run the Minecraft client with the mod loaded (Forge dev environment)
./gradlew runClient

# Run the dedicated server
./gradlew runServer

# Generate data/resources
./gradlew runData
```

The mod targets **Java 17** and **Minecraft 1.20.1** with **Forge 47.4.0**. Gradle properties (including versions and mod metadata) are in `gradle.properties`.

## Architecture Overview

**Mod ID:** `tlm_atrribute_display` (note: intentionally misspelled throughout)

This is a client-side companion mod for **Touhou Little Maid** (`1.5.0+`). It adds a dedicated attribute panel to the maid's container GUI that displays all attributes the maid possesses, with formula breakdowns showing base value, addition, multiply-base, and multiply-total components.

### Startup Flow

1. `TlmAtrributeDisplay` (the `@Mod` entry point) registers the menu type, config, and network channel on the mod event bus.
2. `ClientInit` (client-only, `Dist.CLIENT`) registers `MaidAttributeScreen` against `ModMenus.MAID_ATTRIBUTE_MENU` via `MenuScreens.register`.
3. `MaidGuiEventHandler` (Forge event bus, client-only) listens for `MaidContainerGuiEvent.Init` from the Touhou Little Maid API — this is the hook point that injects a tab button into the existing maid container GUI.

### Screen Opening Flow (Network)

1. User clicks the attribute tab button in the maid GUI → `MaidAttributeTabButton` sends `OpenMaidAttributeScreenMessage` to the **server** via `ModNetwork.CHANNEL`.
2. Server-side handler validates the player **owns** the maid, the maid is alive/not sleeping, and the player can **reach** it (3-block range). If valid, it uses `NetworkHooks.openScreen` to open `MaidAttributeContainer` on both sides.
3. The client receives the open-screen packet and renders `MaidAttributeScreen`.

### GUI Structure (`MaidAttributeScreen`)

Extends `AbstractMaidContainerGui<MaidAttributeContainer>` — the Touhou Little Maid base GUI class. Key rendering hooks:
- `initAdditionWidgets()` — builds tab button, page navigation, and dynamic group/action buttons
- `renderAddition(GuiGraphics, mouseX, mouseY, partialTicks)` — core render: fetches attributes, groups by mod namespace, paginates, draws rows with hover detection
- `renderAdditionTransTooltip(GuiGraphics, x, y)` — renders the detailed attribute formula tooltip on hover

**Left sidebar:** Favorites button (nether star icon) + scrollable mod-group buttons (sourced from creative tab icons). **Right panel:** Paginated attribute rows with +/- favorites action buttons and shift-to-expand detail tooltips.

### Attribute Data Pipeline

`MaidAttributeDisplayConfig.get(EntityMaid)` enumerates **all** registered attributes (`ForgeRegistries.ATTRIBUTES`), filters to those the maid has an `AttributeInstance` for, optionally hides unchanged defaults (config-gated), then sorts by namespace+path. Each attribute is wrapped in a `MaidAttributeEntry` record (supplier, usePercent, order, intrinsic).

The result is filtered in `MaidAttributeScreen.getDisplayEntries()` to only show attributes with a valid translation key (`I18n.exists`), implicitly hiding attributes without language entries.

A hardcoded `METADATA` map in `MaidAttributeDisplayConfig` defines display hints (percent display, intrinsic offset) for ~9 known attributes from Minecraft and Touhou Little Maid.

### Config (`ModConfig`)

- **Client** (`tlm_atrribute_display-client.toml`): `attributeLinePerPage` (1–7), `favoriteAttributes` (list of registry IDs)
- **Common** (`tlm_atrribute_display-common.toml`): `generateAllAttributes` (show all instead of curated list), `generateAllAttributesHideUnchanged` (hide attributes at default with no modifiers)

### Dependencies

- **Touhou Little Maid** (`curse.maven:touhou-little-maid-355044`) — the parent mod; this mod extends `AbstractMaidContainerGui` and `AbstractMaidContainer`, and uses its `MaidContainerGuiEvent` API and `ITooltipButton` interface
- Repositories: CurseMaven, Modrinth, tterrag (Registrate), Sponge, GeckoLib

### Key Conventions

- All custom widgets implement `ITooltipButton` from the Touhou Little Maid API for tooltip rendering
- The screen uses absolute pixel positioning (no layout manager); layout constants are private static final ints at the top of `MaidAttributeScreen`
- The mod has **no mixins** — it integrates purely through the Touhou Little Maid API event system and standard Forge registration
