package com.axedgaming.leadage.common;

import com.axedgaming.leadage.CreateLeadAge;
import com.axedgaming.leadage.common.attachment.SaturnismData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CreateLeadAge.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> MASKED =
            ATTACHMENTS.register("masked", () -> AttachmentType.builder(() -> false).build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SaturnismData>> SATURNISM =
            ATTACHMENTS.register("saturnism", () -> AttachmentType.builder(SaturnismData::new)
                    .serialize(SaturnismData.CODEC)
                    .copyOnDeath()
                    .build());

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }
}
