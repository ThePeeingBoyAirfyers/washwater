package com.ewoudje.washwater;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.regex.Pattern;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue THREAD_COUNT = BUILDER
            .comment("The number of threads that should be used to simulate fluids, 0 means let WW decide")
            .gameRestart()
            .defineInRange("threadCount", 0, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue WATER_SOURCE_GAIN = BUILDER
            .comment("The volume of water generated in a source block each randomtick")
            .defineInRange("waterSourceGain", 1, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue SEND_UPDATE_PACKETS_EVERY = BUILDER
            .comment("How often update packets should be sent to all clients, in ticks")
            .defineInRange("sendUpdatePacketEvery", 2, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue PRECISION_BUCKET_CAPACITY = BUILDER
            .comment("How many units of volume the precision bucket should hold")
            .gameRestart() //TODO this shouldnt be the case
            .defineInRange("precisionBucketCapacity", 1000, 1, Short.MAX_VALUE);

    public static final ModConfigSpec.IntValue VOLUME_PER_BLOCK = BUILDER
            .comment("How many units of volume should be in a block")
            .gameRestart()
            .defineInRange("volumePerBlock", 1000, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue MAX_DISPLACEMENT_DISTANCE = BUILDER
            .comment("How far water should be able to be pushed by block placement or pistons")
            .defineInRange("maxDisplacementDistance", 8, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue DROPLET_SIZE = BUILDER
            .comment("The volume of water moved in each dripstone water dripping event")
            .defineInRange("dropletSize", 10, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue FARM_CONSUMPTION_PER_TICK = BUILDER
            .comment("The volume of water a farm block should consume on each randomtick")
            .defineInRange("farmConsumptionPerTick", 10, 0, Integer.MAX_VALUE);

    //TODO eventually upgrade this to autodetect + tag?
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FILLABLE_BLOCKS = BUILDER
            .comment("A list of regexes for fillable blocks")
            .gameRestart()
            .defineListAllowEmpty("nonFillableBlocks", List.of(
                    ".*fence.*",
                    ".*tulip.*",
                    ".*coral.*",
                    ".*torch.*",
                    ".*pressure_plate.*",
                    ".*button.*",
                    ".*sign.*",
                    ".*head.*",
                    ".*skull.*",
                    ".*banner.*",
                    ".*rod.*",
                    ".*rail.*",
                    ".*carpet.*",
                    ".*candle.*",
                    ".*leaves.*",
                    ".*leaf.*",
                    ".*sapling.*",
                    ".*ladder.*",
                    "minecraft:repeater",
                    "minecraft:comparator",
                    "minecraft:redstone_wire",
                    "minecraft:string",
                    "minecraft:chain",
                    "minecraft:string",
                    "minecraft:seagrass",
                    "minecraft:sea_pickle",
                    "minecraft:pointed_dripstone",
                    "minecraft:short_grass",
                    "minecraft:tall_grass",
                    "minecraft:kelp",
                    "minecraft:bell",
                    "minecraft:cobweb",
                    "minecraft:sugarcane",
                    "minecraft:deadbush",
                    "minecraft:fern",
                    "minecraft:sugar_cane",
                    "minecraft:sculk_vein",
                    "minecraft:mangrove_roots",
                    "minecraft:.*_mushroom"
            ), () -> ".*:vine", Config::isValidRegex);

    private static boolean isValidRegex(Object o) {
        if (!(o instanceof String s)) return false;
        try {
            Pattern.compile(s);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
        throw new IllegalStateException();
    }
}
