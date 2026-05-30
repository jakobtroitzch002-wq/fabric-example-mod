package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HappyGhastEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Random;

public class ExampleMod implements ModInitializer {
    public static final String MOD_ID = "modid";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Happy Ghast Mod wird geladen...");

        // 1. ZUFÄLLIGE GESCHWINDIGKEIT BEIM SPAWNEN
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof HappyGhastEntity ghast) {
                if (ghast.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED) != null) {
                    double baseSpeed = ghast.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).getBaseValue();
                    // Wenn der Ghast die Standard-Geschwindigkeit hat, variieren wir sie
                    if (baseSpeed == 0.17D) { 
                        Random random = new Random();
                        double randomSpeed = 0.15D + random.nextDouble() * 0.25D;
                        ghast.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(randomSpeed);
                    }
                }
            }
        });

        // 2. SCHNEEBALL-FÜTTERUNG (RECHTSKLICK)
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (entity instanceof HappyGhastEntity ghast) {
                ItemStack itemStack = player.getStackInHand(hand);

                // Prüfen, ob Schneeball gehalten wird und der Ghast kein Baby ist
                if (itemStack.isOf(Items.SNOWBALL) && !ghast.isBaby()) {
                    if (!world.isClient()) {
                        // 60 Sekunden Speed-Boost (1200 Ticks)
                        ghast.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 1));
                        ghast.playSound(SoundEvents.ENTITY_GENERIC_EAT, 1.0F, 1.0F);
                        
                        if (!player.getAbilities().creativeMode) {
                            itemStack.decrement(1);
                        }
                    }
                    return ActionResult.SUCCESS;
                }
            }
            return ActionResult.PASS;
        });
    }
}