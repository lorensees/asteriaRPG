package com.asteria.items;

import net.minecraft.inventory.EquipmentSlotType;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class AstralArmorMaterialTest {
    @Test
    public void protectionMatchesFeetLegsChestHeadSlotOrder() {
        assertEquals(3, AstralArmorMaterial.ASTRAL.getDamageReductionAmount(EquipmentSlotType.FEET));
        assertEquals(6, AstralArmorMaterial.ASTRAL.getDamageReductionAmount(EquipmentSlotType.LEGS));
        assertEquals(8, AstralArmorMaterial.ASTRAL.getDamageReductionAmount(EquipmentSlotType.CHEST));
        assertEquals(3, AstralArmorMaterial.ASTRAL.getDamageReductionAmount(EquipmentSlotType.HEAD));
    }
}
