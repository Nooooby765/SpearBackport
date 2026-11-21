package com.spearbackport.api;

import com.spearbackport.init.ModSounds;
import com.spearbackport.item.SpearMaterial;

import net.minecraft.util.SoundEvent;

/**
 * Immutable parameters of one spear. The engine reads them through
 * {@link ISpearWeapon#spearProfile()} and never mutates them.
 */
public final class SpearProfile {

    public final int activationDelay;
    public final int engagedDuration;
    public final int tiredDuration;
    public final int expiresAt;
    public final double dismountSpeed;
    public final float chargeMultiplier;
    public final SoundEvent attackSound;
    public final SoundEvent hitSound;
    public final SoundEvent useSound;

    public SpearProfile(int activationDelay, int engagedDuration, int tiredDuration, int disengagedDuration,
                        double dismountSpeed, float chargeMultiplier,
                        SoundEvent attackSound, SoundEvent hitSound, SoundEvent useSound) {
        this.activationDelay = activationDelay;
        this.engagedDuration = engagedDuration;
        this.tiredDuration = tiredDuration;
        this.expiresAt = activationDelay + engagedDuration + tiredDuration + disengagedDuration;
        this.dismountSpeed = dismountSpeed;
        this.chargeMultiplier = chargeMultiplier;
        this.attackSound = attackSound;
        this.hitSound = hitSound;
        this.useSound = useSound;
    }

    /** The shipped profile of one of this mod's tiers. */
    public static SpearProfile from(SpearMaterial tier) {
        return new SpearProfile(tier.activationDelay, tier.engagedDuration, tier.tiredDuration,
                tier.disengagedDuration, tier.dismountSpeed, tier.chargeMultiplier,
                ModSounds.attack(tier), ModSounds.hit(tier), ModSounds.use(tier));
    }
}
