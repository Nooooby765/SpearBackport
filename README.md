# Spear Backport
by Noob23333

Backports the Minecraft 1.21.11 spear to Minecraft **1.12.2** (Forge): five tiers, a charged thrust and the Lunge enchantment.

## Features

- Wooden, stone, golden, iron and diamond spears.
- **Jab** (left click): a long-reach thrust that pierces every target in a line.
- **Charge** (hold right click): a three-stage thrust whose damage scales with closing speed.
- **Lunge** enchantment (max level III): a jab propels you forward.
- Original, procedurally generated sounds for the wooden and metal spear families.

### Tiers

| Spear   | Jab damage | Attack speed | Charge multiplier | Durability | Enchantability |
|---------|-----------:|-------------:|------------------:|-----------:|---------------:|
| Wooden  | 1          | 1.54         | 0.700             | 59         | 15             |
| Golden  | 1          | 1.05         | 0.700             | 32         | 22             |
| Stone   | 2          | 1.33         | 0.820             | 131        | 5              |
| Iron    | 3          | 1.05         | 0.950             | 250        | 14             |
| Diamond | 4          | 0.95         | 1.075             | 1561       | 10             |

Attack speed is attacks per second. Durability and enchantability are the vanilla tool-material values.

## Mechanics

**Reach.** A thrust reaches 2.0–4.5 blocks from the eyes (2.0–6.5 in creative) and hits every living
entity along the line. Blocks with a collision box stop it, so cobwebs and tall grass can be struck
through. Spears never break blocks, and there are no critical or sweep attacks.

**Jab.** Left click with a full attack meter. Every target hit costs 1 durability and 0.1 exhaustion;
knockback, Fire Aspect, Looting, thorns and Bane of Arthropods apply as usual. An early click does
nothing locally: no swing, no sound, no damage, and the attack meter is not drained.

**Charge.** Hold right click to raise the spear. The charge passes through three stages — engaged
(damage, knockback, dismount), tired (damage, knockback) and disengaged (damage) — with per-tier
timings. Damage is `base attack damage + floor(closing speed × multiplier)` plus Sharpness, Smite or
Bane of Arthropods, where closing speed is measured in blocks per second. A target can be hit once
every 10 ticks, moving forward extends reach, and charging does not slow your movement.

**Lunge.** Every accepted jab, including a miss, adds `0.458 × level` blocks/tick of horizontal
momentum, costs `4 × level` exhaustion and 1 extra durability. It is skipped while riding, flying
with an elytra or in water.

### Crafting

Diagonal pattern (`M` = head material, `S` = stick), using ore dictionary names so modded materials
work:

```
  M
 S
S
```

## Installation

1. Install Minecraft Forge for **1.12.2**.
2. Put `spearbackport-<version>.jar` into the `mods/` folder.
3. The mod works on both client and server; combat is server-authoritative.

## Usage

- **Left click** — jab, once the attack meter is full. The vanilla attack indicator doubles as the
  spear's attack cooldown.
- **Hold right click** — charge the spear; the stage advances with the hold time, and closing on a
  target increases damage.
- Apply Lunge at an enchanting table or from an enchanted book.

## For mod authors

A spear need not extend `SpearItem`. Implement `com.spearbackport.api.ISpearWeapon`, return an
immutable `SpearProfile`, and delegate five `Item` methods as `SpearItem` does:

- `onItemRightClick` → `setActiveHand(hand)`, then play `profile.useSound` on the server
- `onUsingTick` → `SpearCombat.tickCharge(stack, player, getMaxItemUseDuration(stack) - count)`
- `getMaxItemUseDuration` → `72000`; `getItemUseAction` → `EnumAction.NONE`
- `onEntitySwing` → `player.isUser() && !SpearJabState.isApproved(player.ticksExisted)`

For the animation, call `SpearModelWrapper.wrap(inventoryBaked, handBaked, item)` in your own
`ModelBakeEvent` and store the result at the inventory model location.
`SpearProfile.from(SpearMaterial)` reuses a shipped tier; damage, speed and durability stay
attribute-driven.

## Known limitations

- Only the item is animated. The arm and body keep their vanilla poses, so first person holds the arm
  still and third person keeps the vanilla arm swing underneath the stab.
- Mounted AI and mobs wielding spears are out of scope.
- 1.21.11's kinetic hit recoil is not implemented; the animation is time-driven only.
- A refused (not fully charged) click still sends vanilla's arm-swing packet, so other players see a
  swing even though nothing happens locally.
- Lunge triggers on every accepted jab, including one that misses.

All textures, sounds and code in this mod are original; the spear design concept originates from Mojang.

## License

[MIT](LICENSE) — Copyright (c) 2026 Noob23333
