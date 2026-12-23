package com.quintonc.vs_sails;

import com.quintonc.vs_sails.client.ClientWindManager;
import com.quintonc.vs_sails.wind.WindManager;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.SoundType;

public class ModSounds {
    private static int windSoundTick = 0;

    public static DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ValkyrienSails.MOD_ID, Registry.SOUND_EVENT_REGISTRY);
    public static RegistrySupplier<SoundEvent> WIND_AMBIENCE = registerSoundEvent("wind_ambience");

    // Minecraft only has SoundEvents.EMPTY and SoundType.EMPTY from 1.19.4 on
    public static RegistrySupplier<SoundEvent> EMPTY = registerSoundEvent("empty");
    public static final SoundType EMPTY_SOUND_TYPE = new ForgeSoundType(1.0F, 1.0F, EMPTY, EMPTY, EMPTY, EMPTY, EMPTY);

    private static RegistrySupplier<SoundEvent> registerSoundEvent(String name) {
        ResourceLocation id = new ResourceLocation(ValkyrienSails.MOD_ID, name);
        return SOUNDS.register(id, () -> new SoundEvent(id));
    }

    public static void registerSounds() {
        ValkyrienSails.LOGGER.info("Registering sounds for " + ValkyrienSails.MOD_ID);
        SOUNDS.register();
    }

    @OnlyIn(Dist.CLIENT)
    public static void windSoundHandler (Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) return;

        ClientLevel level = player.clientLevel;

        if (!WindManager.isWindEnabled(level)) return;

        if (windSoundTick == 30) {

            if (!client.isPaused()) {
                float windStrengthAbs = Math.abs(ClientWindManager.getWindStrength(level, player.blockPosition()));
                if (
                        !player.isUnderWater()
                        && level.getBrightness(LightLayer.SKY, player.blockPosition()) > 3
                        && windStrengthAbs > 0.35
                ) {
                    float windVolume = (level.getBrightness(LightLayer.SKY, player.blockPosition()) * windStrengthAbs / 15 - 0.35f);
                    level.playLocalSound(player.getX(), player.getY(), player.getZ(), WIND_AMBIENCE.get(), SoundSource.AMBIENT, windVolume, 1.0F, false);
                }


                windSoundTick = 0;
            }
        } else windSoundTick++;
    }
}

