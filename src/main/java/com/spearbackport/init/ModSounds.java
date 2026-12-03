package com.spearbackport.init;

import com.spearbackport.SpearBackportMod;
import com.spearbackport.item.SpearMaterial;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Names must match {@code assets/spearbackport/sounds.json} ({@code item.spear.*} plus
 * three {@code item.spear_wood.*} twins); 1.12.2 reproduces the three 1.21.11 Lunge
 * sounds as one multi-variant {@code item.spear.lunge}. Samples come from
 * {@code tools/make_spear_sounds.py}.
 */
@Mod.EventBusSubscriber(modid = SpearBackportMod.MOD_ID)
public final class ModSounds {

    // Created eagerly so SpearProfile can capture them during item registration;
    // registerSounds puts the same instances into the registry later.
    public static final SoundEvent SPEAR_ATTACK = create("item.spear.attack");
    public static final SoundEvent SPEAR_ATTACK_WOOD = create("item.spear_wood.attack");
    public static final SoundEvent SPEAR_HIT = create("item.spear.hit");
    public static final SoundEvent SPEAR_HIT_WOOD = create("item.spear_wood.hit");
    public static final SoundEvent SPEAR_USE = create("item.spear.use");
    public static final SoundEvent SPEAR_USE_WOOD = create("item.spear_wood.use");
    public static final SoundEvent SPEAR_LUNGE = create("item.spear.lunge");

    private ModSounds() {}

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().registerAll(SPEAR_ATTACK, SPEAR_ATTACK_WOOD, SPEAR_HIT, SPEAR_HIT_WOOD,
                SPEAR_USE, SPEAR_USE_WOOD, SPEAR_LUNGE);
    }

    public static SoundEvent attack(SpearMaterial tier) {
        return tier == SpearMaterial.WOODEN ? SPEAR_ATTACK_WOOD : SPEAR_ATTACK;
    }

    public static SoundEvent hit(SpearMaterial tier) {
        return tier == SpearMaterial.WOODEN ? SPEAR_HIT_WOOD : SPEAR_HIT;
    }

    public static SoundEvent use(SpearMaterial tier) {
        return tier == SpearMaterial.WOODEN ? SPEAR_USE_WOOD : SPEAR_USE;
    }

    public static SoundEvent lunge() {
        return SPEAR_LUNGE;
    }

    private static SoundEvent create(String name) {
        ResourceLocation location = new ResourceLocation(SpearBackportMod.MOD_ID, name);
        SoundEvent sound = new SoundEvent(location);
        sound.setRegistryName(location);
        return sound;
    }
}
