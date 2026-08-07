package com.github.yimeng261.tlmattributedisplay.client.gui;

import net.minecraft.world.entity.ai.attributes.Attribute;

import java.util.function.Supplier;

public record MaidAttributeEntry(Supplier<Attribute> supplier, boolean usePercent, int order, double intrinsic) {
    public Attribute resolve() {
        return supplier.get();
    }
}
