package com.asteria.items;

import net.minecraft.inventory.EquipmentSlotType;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class AstralArmorMaterialTest {
    @Test
    public void protectionMatchesFeetLegsChestHeadSlotOrder() {
        assertEquals(3, AstralArmorProtection.forSlotIndex(EquipmentSlotType.FEET.getIndex()));
        assertEquals(6, AstralArmorProtection.forSlotIndex(EquipmentSlotType.LEGS.getIndex()));
        assertEquals(8, AstralArmorProtection.forSlotIndex(EquipmentSlotType.CHEST.getIndex()));
        assertEquals(3, AstralArmorProtection.forSlotIndex(EquipmentSlotType.HEAD.getIndex()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidSlotIndexIsRejected() {
        AstralArmorProtection.forSlotIndex(4);
    }
}
