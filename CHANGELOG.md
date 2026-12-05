# Changelog

Pre-1.0: the backport is feature complete but still being polished, so minor versions may still
change behaviour, feel or assets.

## [0.5.4] - 2026-12-05

### Fixed

- Reset the client click state (`lastAttackTick`, `swingStartTick`, `SpearJabState`) when the
  player entity is rebuilt, so a respawn or a new connection cannot inherit a stale approval
  or swing clock. The handler runs only on entity join, never per tick.

## [0.5.3] - 2026-12-05

### Changed

- Trimmed the comments added in 0.5.0 and 0.5.2 to the project's usual strength. No code change.

## [0.5.2] - 2026-12-05

### Changed

- The jab retract now lasts for the attack cooldown, as in 1.21.11, instead of vanilla's fixed
  six-tick swing: 13 / 15 / 19 / 19 / 21 ticks for wood / stone / iron / gold / diamond. Curves and
  thresholds are untouched; only the progress timescale changed. Remote players keep the old
  six-tick swing because their cooldown counter is not synced.

## [0.5.1] - 2026-12-03

### Fixed

- Removed three `SpearMaterial` fields (`tiredAt`, `disengagedAt`, `expiresAt`) left dead by the
  0.5.0 refactor; `SpearProfile.expiresAt` is now the only definition. No behaviour change.

## [0.5.0] - 2026-11-21

### Added

- `ISpearWeapon` / `SpearProfile` API: any `Item` can opt into the jab, charge, lunge and animation
  without extending `SpearItem`; `SpearModelWrapper.wrap` is the entry point for third-party
  `ModelBakeEvent` handlers.

### Changed

- The combat and animation code reads a per-item `SpearProfile` instead of the tier enum. The five
  shipped spears behave exactly as in 0.4.6.

## [0.4.6] - 2026-11-21

### Changed

- The project is now licensed under MIT; the copyright line reads `Copyright (c) 2026 Noob23333`.
- The mod author is now `Noob23333` only, in `gradle.properties` and therefore in the generated
  `mcmod.info` metadata.
- `README.md` rewritten as a concise English overview of the features, installation, usage and
  known limitations.

## [0.4.5] - 2026-11-09

### Changed

- No code change: a final comment sweep removed restatements and duplicated invariants, taking comment lines from 428 to 239 (12.0% of all source lines).

## [0.4.4] - 2026-11-09

### Changed

- No gameplay change. The charge tick no longer evaluates a stage bound that the preceding
  expiry check already guarantees (`used <= totalTicks` was always true), and the unused local
  it read was dropped.
- Comments were cut back across the mod: long explanatory blocks now keep only the reason
  (engine behaviour, line references, equivalence arguments) and drop restatements of what the
  code already says. Comment lines fell from 625 to 428 (31.5% of them gone); every invariant
  (`MOTIONS` threading, the per-call reuse of the model pair, the AT, the cooldown anchor and
  the hand-over window) still has a one-line note.

## [0.4.3] - 2026-11-01

### Changed

- Code hygiene only, with no gameplay change: the registered-spear list and the two-argument target
  query are now private to their own classes, an unused import was removed, and the comments about
  allocation, render-context writes and interpolation clamping now match the code.
- Documentation resynchronised with the implementation: an animated frame reuses its pose matrix,
  charge parameters and model pair and therefore allocates nothing (the README previously said the
  opposite), the build output is named as `spearbackport-<mod_version>.jar`, and a missing preview
  image link plus a stale `make_textures.py` reference were removed.

## [0.4.2] - 2026-11-01

### Fixed

- The first-person spear no longer dips when a charge starts. 1.12.2 zeroes the hand's
  equip progress on every successful right click (`Minecraft#rightClickMouse`), and vanilla
  then lifts the held item back over about three ticks; that dip was layered on top of the
  opening raise and read as a hitch. While a spear is actually in use the first-person hand
  is now drawn at the constant 1.21.11 height (`equip = 0`, i.e. the `-0.52` offset of the
  1.21.11 SPEAR branch), so the charge starts smoothly. The charge curve itself is untouched.

## [0.4.1] - 2026-11-01

### Fixed

- Restored the left click. The 0.4.0 client gate read `ticksSinceLastSwing` directly, but
  `Minecraft#clickMouse` clears it at line 1641 *before* it fires `LeftClickEmpty` at line 1642, so
  every jab at air or a non-solid block saw a zeroed meter and was refused forever. The gate now
  reads the spear's own anchored clock, which is re-anchored to the vanilla meter at the top of
  every client tick (`TickEvent.Phase.START`, before the mouse and keyboard sections), so a click
  sees exactly the meter vanilla would show and the refused click's wipe is undone.
- No early jab after an item swap: the anchor now runs before the tick's click, so the meter that
  `EntityPlayer#onUpdate` clears on a held-item change is noticed before it can be read stale.

### Changed

- The attack gate is the full cooldown on both sides: no `adjustTicks` compensation, no near-full
  threshold, and the server's five-tick tolerance is gone.
- The one-frame hand twitch when the meter filled is fixed: the first-person takeover now covers
  every tick with a non-zero vanilla hand offset.
- Hit sounds for the non-wooden tiers reworked, with the wooden tier keeping its own separate
  voice set (`item.spear_wood.*`), i.e. two sound families.

## [0.4.0] - 2026-10-27

### Added

- Wooden, stone, iron, golden and diamond spears with 1.21.11 jab damage, attack speed, charge
  multipliers, durability and enchantability.
- 2–4.5 block reach, 0.125 hitbox margin, multi-target piercing, non-solid block piercing and
  creative-mode extended reach.
- Three-stage charge attack (engaged / tired / disengaged) with the 1.21.11 timing table and the
  decompiled `KineticWeapon` rules:
  - **10-tick contact cooldown per target**;
  - damage, knockback and dismount are independent conditions;
  - damage is `base_attack_damage + floor(closing_speed * multiplier)`.
- Lunge enchantment (max III) with the 1.21.11 impulse, exhaustion and durability values. It fires
  on every valid jab, including a whiff, matching `postPiercingAttack`.
- 1.21.11-style jab flow: forced 100% attack charge, early clicks do not reset the meter,
  per-target durability/exhaustion, knockback even without damage, and one lightweight client
  jab packet for air, blocks and 3–4.5 block targets.
- A 32×32 in-hand spear model selected through a cached display-context wrapper, using the
  official `item/spear_in_hand` transforms.
- Procedural in-hand animation for the spear itself, first and third person, ported from the
  1.21.11 `SpearAnimations` code:
  - the charge pose (`raise`, `raiseStart/Middle/End`, `sway`, elastic `lower`, `raiseBack` and the
    two sine sway terms) recomputed from the tier timings and the held time, exactly like
    `UseParams.fromKineticWeapon`;
  - the jab pose (`prepare` / `attack` / `retract`) driven by the swing progress;
  - the official `Ease` curves (`inQuad`, `inOutSine`, `inOutExpo`, `outBack`, `inOutBack`,
    `inOutElastic`, `outCubic`, `outCirc`, `inCirc`) ported one for one.
- Vanilla's first-person WHACK is replaced with the neutral hand pose for spear jabs, so the item
  animation is not stacked on top of an −80° chop.
- The attack-cooldown hand rise is removed for spears, matching
  `swingAndResetAttackStrength(..., resetAttackStrength = false)`: 1.12.2 no longer resets the attack
  meter on a jab, and the attack part of the hand height is subtracted as a safeguard. The item-swap
  dip is preserved.
- A left click that is not fully charged now does nothing at all, like `Minecraft#startAttack`
  returning before the swing when `MINIMUM_ATTACK_CHARGE` rejects the attack
  (`SpearItem.onEntitySwing` + `SpearJabState`).
- 17 generated spear sounds matching the official `sounds.json` set one for one
  (`item.spear.{attack,hit,use,lunge}` plus the `item.spear_wood.*` twins the wooden tier uses,
  three randomised variants for attack/hit/lunge and one for use), replacing the borrowed sword
  sweep and strong-attack sounds and the ender pearl throw on Lunge. Each voice is layered
  (transient, air, body resonance, low thock, creak train) and then mastered onto the eight band
  energy split, the decay, the attack time, the crest factor and the audible loudness measured from
  the official files, so the metal thrust is crisp, the wooden one sits between 40 Hz and 1 kHz and
  Lunge is a short gust. Regenerable with `tools/make_spear_sounds.py`, which prints every measured
  feature it matches.
- Diagonal crafting recipes using ore dictionary ingredients.

### Fixed

- Adopted the user's old-style 16×16 icons and 32×32 in-hand textures for all five tiers
  (`自绘旧版风格长矛材质/`), and rebuilt the docs preview from that set.
- Removed the manual texture-atlas registration and debug model-bake logging from the texture
  pipeline.
- Jab damage now comes from the player's `ATTACK_DAMAGE` attribute, so Strength/Weakness and the
  spear modifier apply as intended.
- Fixed charge knockback/dismount being tied to damage and being skipped in the tired stage.
- Fixed the oversized charge hit frequency by adding the per-target 10-tick contact cooldown.
- Fixed the enchantment language key (`enchantment.lunge`) and added reach/charge tooltips.
- Fixed the crafting recipe orientation (diagonal, matching 1.21.11).
- Replaced the ineffective end-of-tick movement restore with an `InputUpdateEvent` correction.
- Fixed the spear slowly rising while the attack indicator refilled after every jab, which a
  1.21.11 spear never does. The hand height is now a constant while the meter refills instead of a
  difference of two differently interpolated values, which left a visible twitch.
- Fixed uncharged left clicks still swinging the arm and playing the stab animation.
- Fixed a refused click still emptying the attack meter, so the HUD bar restarted as if the spear
  had swung. The value is restored from the authoritative jab tick; this is the one reason the mod
  now ships a single access transformer (`EntityLivingBase.ticksSinceLastSwing`).

### Changed

- Version reset to `0.3.0`: the backport is feature complete but still being polished, so minor
  versions may still change behaviour, feel or assets. The mod metadata now reads the version from
  the generated `Tags` class, so `gradle.properties` is the single source of truth.
- `SpearItem` builds its attribute modifiers once instead of once per tooltip or equipment update.
- The animation skips the identity pose states (start of a charge and the settled tail) and bails
  out of the render path before any hand lookup when the spear is idle.
- The first person hand takeover is skipped entirely when nothing needs correcting, so a held spear
  costs vanilla's own draw in the steady state, and the cooldown probe is skipped with it.
- The attack meter now mirrors the spear's own cooldown, so the vanilla attack indicator doubles as
  the cooldown bar that the deliberately short stab animation cannot provide. A refused click still
  refunds it.
- The charge tick leaves before sampling motion once the charge has expired or before it activates.

### Removed

- Unused perspective-model wrapper, old client event handler and proxies.
- Debug model-bake output.
