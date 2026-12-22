package com.axedgaming.leadage.common.handlers.radio.diffusion;

import java.util.function.Function;

public record DiffusionVariable(String key, Function<DiffusionContext, String> resolver) {

    public String getToken() {
        return "<" + key + ">";
    }

    public String resolve(DiffusionContext context) {
        if (context == null || context.level() == null) {
            return "?";
        }
        String value = resolver.apply(context);
        return value != null ? value : "?";
    }
}
