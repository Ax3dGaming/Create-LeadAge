package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;

import static com.simibubi.create.foundation.block.connected.AllCTTypes.HORIZONTAL;
import static com.simibubi.create.foundation.block.connected.AllCTTypes.OMNIDIRECTIONAL;
import static com.simibubi.create.foundation.block.connected.AllCTTypes.VERTICAL;

public class ModSpriteShifts {

    public static final CTSpriteShiftEntry LEAD_CASING = ct(OMNIDIRECTIONAL, "lead_casing");

    public static final CTSpriteShiftEntry LEAD_ENCASED_COGWHEEL_SIDE =
            ct(VERTICAL, "lead_encased_cogwheel_side");

    public static final CTSpriteShiftEntry LEAD_ENCASED_COGWHEEL_OTHERSIDE =
            ct(HORIZONTAL, "lead_encased_cogwheel_side");

    private static CTSpriteShiftEntry ct(AllCTTypes type, String name) {
        return CTSpriteShifter.getCT(
                type,
                CreateLeadAge.asResource("block/" + name),
                CreateLeadAge.asResource("block/" + name + "_connected")
        );
    }

    public static void register() {
        CreateLeadAge.LOGGER.debug("ModSpriteShifts initialized.");
    }
}
