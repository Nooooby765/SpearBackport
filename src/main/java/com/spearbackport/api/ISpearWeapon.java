package com.spearbackport.api;

/**
 * Implement on any {@code Item} that should use the spear jab, charge, lunge and
 * animation. The item must also delegate {@code onItemRightClick}, {@code onUsingTick},
 * {@code getMaxItemUseDuration}, {@code getItemUseAction} and {@code onEntitySwing}
 * to {@code SpearCombat} and {@code SpearJabState} as {@code SpearItem} does.
 */
public interface ISpearWeapon {

    SpearProfile spearProfile();
}
