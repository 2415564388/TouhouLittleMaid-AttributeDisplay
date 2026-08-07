package com.github.yimeng261.tlmattributedisplay.data;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.yimeng261.tlmattributedisplay.client.gui.MaidAttributeEntry;
import com.github.yimeng261.tlmattributedisplay.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class MaidAttributeDisplayConfig {
    private static final Map<String, EntryMeta> METADATA = Map.ofEntries(
            Map.entry("minecraft:generic.knockback_resistance", new EntryMeta(true, 0)),
            Map.entry("touhou_little_maid:maid_use_item_speed", new EntryMeta(false, 0)),
            Map.entry("touhou_little_maid:maid_crossbow_attack_speed", new EntryMeta(false, 0)),
            Map.entry("touhou_little_maid:maid_gun_attack_speed", new EntryMeta(false, 0)),
            Map.entry("touhou_little_maid:maid_shoot_cooldown", new EntryMeta(false, 0)),
            Map.entry("touhou_little_maid:maid_trident_cooldown", new EntryMeta(false, 0)),
            Map.entry("touhou_little_maid:maid_pickup_range", new EntryMeta(false, 0)),
            Map.entry("touhou_little_maid:maid_passive_use_shield_tick", new EntryMeta(false, 0)),
            Map.entry("touhou_little_maid:maid_hunger", new EntryMeta(false, 0))
    );

    private MaidAttributeDisplayConfig() {
    }

    public static List<MaidAttributeEntry> get(EntityMaid maid) {
        List<MaidAttributeEntry> entries = new ArrayList<>();
        for (var entry : BuiltInRegistries.ATTRIBUTE.entrySet()) {
            Attribute attribute = entry.getValue();
            ResourceLocation key = entry.getKey().location();
            Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
            AttributeInstance instance = maid.getAttribute(holder);
            if (instance == null) {
                continue;
            }
            if (ModConfig.COMMON.generateAllAttributesHideUnchanged.get() && isUnchanged(instance, attribute)) {
                continue;
            }
            EntryMeta meta = METADATA.getOrDefault(key.toString(), EntryMeta.DEFAULT);
            entries.add(new MaidAttributeEntry(() -> attribute, meta.usePercent(), 0, meta.intrinsic()));
        }
        entries.sort(Comparator
                .comparing((MaidAttributeEntry entry) -> {
                    var attrKey = BuiltInRegistries.ATTRIBUTE.getKey(entry.resolve());
                    return attrKey == null ? "" : attrKey.getNamespace();
                })
                .thenComparing(entry -> {
                    var attrKey = BuiltInRegistries.ATTRIBUTE.getKey(entry.resolve());
                    return attrKey == null ? "" : attrKey.getPath();
                }));
        return entries;
    }

    private static boolean isUnchanged(AttributeInstance instance, Attribute attribute) {
        return instance.getModifiers().isEmpty()
                && Mth.equal((float) instance.getBaseValue(), (float) attribute.getDefaultValue());
    }

    private record EntryMeta(boolean usePercent, double intrinsic) {
        private static final EntryMeta DEFAULT = new EntryMeta(false, 0);
    }
}
