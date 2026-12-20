package com.asteria.items;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class AstralArmorMaterialTest {
    @Test
    public void protectionMatchesFeetLegsChestHeadSlotOrder() {
        assertEquals(3, AstralArmorProtection.forSlotIndex(0));
        assertEquals(6, AstralArmorProtection.forSlotIndex(1));
        assertEquals(8, AstralArmorProtection.forSlotIndex(2));
        assertEquals(3, AstralArmorProtection.forSlotIndex(3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidSlotIndexIsRejected() {
        AstralArmorProtection.forSlotIndex(4);
    }
}
