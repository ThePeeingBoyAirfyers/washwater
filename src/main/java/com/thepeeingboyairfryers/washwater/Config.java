package com.thepeeingboyairfryers.washwater;

import net.neoforged.neoforge.common.ModConfigSpec;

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
            .defineInRange("precisionBucketCapacity", 1000, 1, Integer.MAX_VALUE);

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

    public static final ModConfigSpec.BooleanValue EXPERIMENTAL_PARTIAL_BLOCKS = BUILDER
            .define("experimentalPartialBlocks", false);

    static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {
        throw new IllegalStateException();
    }
}
