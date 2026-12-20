package com.asteria.progression;

import com.asteria.items.RelicItems;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.util.UUID;

/**
 * Applies progression and off-hand relic bonuses with stable transient modifiers.
 * Replacing a modifier by UUID prevents stacking across ticks or equipment changes.
 */
public final class ProgressionAttributes {
    // Vanilla starts at 20 HP (10 hearts); ASTERIA starts at 4 HP (2 hearts).
    private static final UUID STARTING_HEALTH_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4105");
    // Deliberately slower baseline; Dexterity and the swift relic offset this.
    private static final UUID STARTING_SPEED_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4106");
    private static final UUID VITALITY_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4101");
    private static final UUID DEXTERITY_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4102");
    private static final UUID VITAL_RELIC_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4103");
    private static final UUID SWIFT_RELIC_MODIFIER_ID =
            UUID.fromString("6d3e2e8a-5e1a-4f3e-9f31-1a2c9a7b4104");

    private ProgressionAttributes() {}

    public static void apply(PlayerEntity player, PlayerProgression progression) {
        if (player == null || progression == null || player.world.isRemote) return;

        applyModifier(player.getAttribute(Attributes.MAX_HEALTH), STARTING_HEALTH_MODIFIER_ID,
                "ASTERIA Starting Health", -16.0D, AttributeModifier.Operation.ADDITION);
        applyModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), STARTING_SPEED_MODIFIER_ID,
                "ASTERIA Starting Slowness", -0.35D, AttributeModifier.Operation.MULTIPLY_BASE);

        applyModifier(player.getAttribute(Attributes.MAX_HEALTH), VITALITY_MODIFIER_ID,
                "ASTERIA Vitality", progression.getVitality() * 0.5D,
                AttributeModifier.Operation.ADDITION);
        applyModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), DEXTERITY_MODIFIER_ID,
                "ASTERIA Dexterity", progression.getDexterity() * 0.0025D,
                AttributeModifier.Operation.MULTIPLY_BASE);

        ItemStack offHand = player.getHeldItemOffhand();
        boolean vital = !offHand.isEmpty() && offHand.getItem() == RelicItems.VITAL_RELIC;
        boolean swift = !offHand.isEmpty() && offHand.getItem() == RelicItems.SWIFT_RELIC;
        applyModifier(player.getAttribute(Attributes.MAX_HEALTH), VITAL_RELIC_MODIFIER_ID,
                "ASTERIA Vital Relic", vital ? 4.0D : 0.0D,
                AttributeModifier.Operation.ADDITION);
        applyModifier(player.getAttribute(Attributes.MOVEMENT_SPEED), SWIFT_RELIC_MODIFIER_ID,
                "ASTERIA Swift Relic", swift ? 0.10D : 0.0D,
                AttributeModifier.Operation.MULTIPLY_BASE);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void applyModifier(ModifiableAttributeInstance instance, UUID id,
                                      String name, double amount,
                                      AttributeModifier.Operation operation) {
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(id);
        if (amount == 0.0D) {
            if (current != null) instance.removeModifier(id);
            return;
        }
        if (current != null && Double.compare(current.getAmount(), amount) == 0
                && current.getOperation() == operation) return;
        if (current != null) instance.removeModifier(id);
        instance.applyNonPersistentModifier(new AttributeModifier(id, name, amount, operation));
    }
}
