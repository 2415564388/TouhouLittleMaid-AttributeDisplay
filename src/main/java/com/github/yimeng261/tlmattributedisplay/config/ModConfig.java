package com.github.yimeng261.tlmattributedisplay.config;

import com.github.yimeng261.tlmattributedisplay.TlmAtrributeDisplay;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

public final class ModConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;
    public static final ModConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        Pair<Client, ModConfigSpec> clientPair = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT = clientPair.getLeft();
        CLIENT_SPEC = clientPair.getRight();

        Pair<Common, ModConfigSpec> commonPair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON = commonPair.getLeft();
        COMMON_SPEC = commonPair.getRight();
    }

    private ModConfig() {
    }

    public static void init() {
        ModContainer container = ModLoadingContext.get().getActiveContainer();
        container.registerConfig(Type.CLIENT, CLIENT_SPEC);
        container.registerConfig(Type.COMMON, COMMON_SPEC);
    }

    public static final class Client {
        public final ModConfigSpec.IntValue attributeLinePerPage;
        public final ModConfigSpec.ConfigValue<List<? extends String>> favoriteAttributes;

        private Client(ModConfigSpec.Builder builder) {
            attributeLinePerPage = builder
                    .comment("Number of maid attribute lines shown on one page.")
                    .defineInRange("attributeLinePerPage", 7, 1, 7);
            favoriteAttributes = builder
                    .comment("Favorited maid attributes stored as registry ids.")
                    .defineListAllowEmpty(List.of("favoriteAttributes"), List::of,
                            value -> value instanceof String id && ResourceLocation.tryParse(id) != null);
        }
    }

    public static final class Common {
        public final ModConfigSpec.BooleanValue generateAllAttributes;
        public final ModConfigSpec.BooleanValue generateAllAttributesHideUnchanged;

        private Common(ModConfigSpec.Builder builder) {
            generateAllAttributes = builder
                    .comment("Show all registered attributes owned by the maid, not only the default curated list.")
                    .define("generateAllAttributes", false);
            generateAllAttributesHideUnchanged = builder
                    .comment("When generateAllAttributes is enabled, hide attributes that still match their default values and have no modifiers.")
                    .define("generateAllAttributesHideUnchanged", false);
        }
    }
}
