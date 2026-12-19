package com.asteria.progression;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;

import java.util.UUID;

/**
 * Applies progression bonuses as named transient modifiers. Stable UUIDs and
 * replace-only-when-changed semantics prevent modifier stacking across ticks/reloads.
 */
public final class ProgressionAttributes {
    private static final UUID VITALITY_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4101");
    private static final UUID DEXTERITY_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4102");

    private ProgressionAttributes() {}

    public static void apply(PlayerEntity player, PlayerProgression progression) {
        if (player == null || progression == null || player.world.isRemote) return;

        // +0.5 maximum health per Vitality point (up to +50 health).
        applyModifier(player.getAttribute(Attributes.MAX_HEALTH), VITALITY_MODIFIER_ID,
                "ASTERIA Vitality", progression.getVitality() * 0.5D);

        // +0.25% base movement speed per Dexterity point (up to +25%).
        applyModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), DEXTERITY_MODIFIER_ID,
                "ASTERIA Dexterity", progression.getDexterity() * 0.0025D);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void applyModifier(ModifiableAttributeInstance instance, UUID id,
                                      String name, double amount) {
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (amount <= 0.0D) {
            if (current != null) instance.removeModifier(id);
            return;
        }
        if (current != null && Double.compare(current.getAmount(), amount) == 0) return;
        if (current != null) instance.removeModifier(id);
        instance.applyNonPersistentModifier(new AttributeModifier(
                id, name, amount, AttributeModifier.Operation.MULTIPLY_BASE));
    }
}
