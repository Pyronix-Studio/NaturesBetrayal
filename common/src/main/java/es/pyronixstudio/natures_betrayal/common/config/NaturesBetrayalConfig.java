package es.pyronixstudio.natures_betrayal.common.config;

import es.pyronixstudio.natures_betrayal.common.entity.ai.hostility.EnumAttackMode;

import java.nio.file.Path;
import java.util.List;

public final class NaturesBetrayalConfig {

    private static final int MAX_FOLLOW_RANGE = 2048;
    private static final double MAX_DISTANCE = Integer.MAX_VALUE;

    public static ConfigSpec.Entry<Boolean> CAN_SLEEP;
    public static ConfigSpec.Entry<Boolean> POISON_CAN_KILL;

    public static ConfigSpec.EnumEntry<EnumAttackMode> ATTACK_MODE;
    public static ConfigSpec.Entry<Double> ATTACK_DAMAGE;
    public static ConfigSpec.Entry<Integer> TARGET_RADIUS;
    public static ConfigSpec.Entry<Boolean> XRAY_TARGET;
    public static ConfigSpec.Entry<Double> GROUND_MOVEMENT_SPEED_MODIFIER;
    public static ConfigSpec.Entry<Double> WATER_MOVEMENT_SPEED_MODIFIER;
    public static ConfigSpec.Entry<List<String>> BLOCKS_TO_BREAK;

    public static ConfigSpec.Entry<Integer> LEVEL_DISTANCE_INTERVAL;
    public static ConfigSpec.Entry<Integer> MAX_LEVEL;
    public static ConfigSpec.Entry<Integer> TIME_INTERVAL;
    public static ConfigSpec.Entry<String> MAX_HEALTH_FORMULA;
    public static ConfigSpec.Entry<String> ATTACK_DAMAGE_FORMULA;
    public static ConfigSpec.Entry<String> ARMOR_FORMULA;
    public static ConfigSpec.Entry<String> KNOCKBACK_RESISTANCE_FORMULA;
    public static ConfigSpec.Entry<String> MOVEMENT_SPEED_FORMULA;
    public static ConfigSpec.Entry<String> MOVEMENT_EFFICIENCY_FORMULA;
    public static ConfigSpec.Entry<String> SAFE_FALL_DISTANCE_FORMULA;

    public static ConfigSpec.Entry<Boolean> SPIDER_ATTACK_ON_LIGHT;

    public static ConfigSpec.Entry<Boolean> CREEPER_NOT_LINE_SIGHT;

    public static ConfigSpec.Entry<Double> SKELETON_MELEE_WEAPON;
    public static ConfigSpec.Entry<Boolean> SKELETON_SLIDING_FIX;
    public static ConfigSpec.Entry<String> SKELETON_PICKAXE_EQUIP_FORMULA;
    public static ConfigSpec.Entry<String> SKELETON_EXPLOSIVE_ARROW_EQUIP_FORMULA;


    public static ConfigSpec.Entry<String> ZOMBIE_PICKAXE_EQUIP_FORMULA;
    public static ConfigSpec.Entry<String> ZOMBIE_TNT_EQUIP_FORMULA;


    public static ConfigSpec.Entry<Boolean> GHAST_NOT_LINE_SIGHT;
    public static ConfigSpec.Entry<Double> GHAST_SHOOT_RANGE;
    public static ConfigSpec.Entry<Double> GHAST_VERTICAL_RANGE;

    public static void load(Path path){
        ConfigSpec.Builder builder = new ConfigSpec.Builder(path);

        ConfigSpec.Builder.Section playerSection = builder.push("Player");
        CAN_SLEEP = playerSection.comment("If false, players cannot sleep in beds").define("can_sleep", false);
        playerSection.pop();

        ConfigSpec.Builder.Section generalSection = builder.push("General");
        ATTACK_MODE = generalSection.comment("Which mobs turn hostile towards players and how they react when attacked").defineEnum("attack_mode", EnumAttackMode.ALL, EnumAttackMode.values());
        ATTACK_DAMAGE = generalSection.comment("Damage per hit dealt by normally non-hostile mobs affected by attack_mode").define("attack_damage", 2.0D, 0.0D, Double.MAX_VALUE);
        TARGET_RADIUS = generalSection.comment("Radius in blocks to detect players and to call nearby mobs to join an attack").define("target_radius", 30, 0, MAX_FOLLOW_RANGE);
        XRAY_TARGET = generalSection.comment("If true, mobs can detect and target players through walls and blocks").define("xray_target", true);
        GROUND_MOVEMENT_SPEED_MODIFIER = generalSection.comment("Speed multiplier for land mobs while chasing a target").define("ground_movement_speed_modifier", 1.2D, 0.0D, 1024.0D);
        WATER_MOVEMENT_SPEED_MODIFIER = generalSection.comment("Swimming speed multiplier, horizontal and vertical").define("water_movement_speed_modifier", 1.0D, 0.0D, 1024.0D);
        POISON_CAN_KILL = generalSection.comment("Poison can kill").define("poison_can_kill", true);
        BLOCKS_TO_BREAK = generalSection.comment("Blocks and BlockTags that mobs search for and attempt to break").defineList("blocks_to_break", List.of(
                "minecraft:chest", "minecraft:barrel", "minecraft:wall_torch", "minecraft:torch", "minecraft:soul_torch", "minecraft:soul_wall_torch",
                "minecraft:redstone_torch", "minecraft:redstone_wall_torch", "minecraft:redstone_lamp",
                "minecraft:campfire", "minecraft:soul_campfire", "minecraft:lantern", "minecraft:soul_lantern", "minecraft:beacon",
                "minecraft:cauldron", "minecraft:enchanting_table", "minecraft:hopper", "minecraft:piston", "minecraft:sticky_piston",
                "minecraft:dropper", "minecraft:dispenser", "minecraft:crafter", "minecraft:trapped_chest", "minecraft:observer",
                "minecraft:brewing_stand", "minecraft:crafting_table", "minecraft:stonecutter", "minecraft:cartography_table",
                "minecraft:fletching_table", "minecraft:smithing_table", "minecraft:grindstone", "minecraft:loom", "minecraft:furnace",
                "minecraft:smoker", "minecraft:blast_furnace", "minecraft:composter", "minecraft:note_block", "minecraft:jukebox",
                "minecraft:conduit", "minecraft:lodestone", "minecraft:bookshelf", "minecraft:chiseled_bookshelf", "minecraft:lectern",
                "minecraft:respawn_anchor", "minecraft:end_rod",
                "minecraft:copper_bulb", "minecraft:exposed_copper_bulb", "minecraft:oxidized_copper_bulb",
                "minecraft:waxed_copper_bulb", "minecraft:waxed_exposed_copper_bulb", "minecraft:waxed_oxidized_copper_bulb",
                "minecraft:weathered_copper_bulb", "minecraft:waxed_weathered_copper_bulb",
                "minecraft:piston_head",
                "#minecraft:beds", "#minecraft:candles", "#minecraft:shulker_boxes", "#minecraft:anvil", "#minecraft:rails"));
        generalSection.pop();

        ConfigSpec.Builder.Section difficultySection = builder.push("Difficulty");
        LEVEL_DISTANCE_INTERVAL = difficultySection.comment("Number of chunks from spawn required to increase the difficulty level by 1").define("level_distance_interval", 2);
        MAX_LEVEL = difficultySection.comment("Maximum difficulty level").define("max_level", 200);
        TIME_INTERVAL = difficultySection.comment("Number of game ticks required to increase the time multiplier by 1").define("time_interval", 200);

        difficultySection.comment("Available variables: base (original attribute value), level (distance-based difficulty level), timeMultiplier (time-based difficulty multiplier), maxLevel (configured maximum difficulty level)");
        MAX_HEALTH_FORMULA = difficultySection.define("max_health_formula", "base * (1.04 ^ level)");
        ATTACK_DAMAGE_FORMULA = difficultySection.define("attack_damage_formula", "base * (1.02685 ^ level)");
        ARMOR_FORMULA = difficultySection.define("armor_formula", "base * (1.01271 ^ level)");
        KNOCKBACK_RESISTANCE_FORMULA = difficultySection.define("knockback_resistance_formula", "0.7 * (1.02^level - 1) / (1.02 ^ maxLevel - 1)");
        MOVEMENT_SPEED_FORMULA  = difficultySection.define("movement_speed_formula", "base * (1.00521 ^ level)");
        MOVEMENT_EFFICIENCY_FORMULA = difficultySection.define("movement_efficiency_formula", "0.8 * level / maxLevel");
        SAFE_FALL_DISTANCE_FORMULA = difficultySection.define("safe_fall_distance_formula", "base * (1.00953 ^ level)");

        difficultySection.pop();

        ConfigSpec.Builder.Section spiderSection = builder.push("Spider");
        SPIDER_ATTACK_ON_LIGHT = spiderSection.comment("If true, spiders stay hostile in well-lit areas (daylight, torches, etc.) instead of turning neutral").define("target_light", true);
        spiderSection.pop();

        ConfigSpec.Builder.Section creeperSection = builder.push("Creeper");
        CREEPER_NOT_LINE_SIGHT = creeperSection.comment("If true, creepers can ignite and explode even with blocks between them and their target").define("not_line_sight", true);
        creeperSection.pop();


        ConfigSpec.Builder.Section skeletonSection = builder.push("Skeleton");
        SKELETON_MELEE_WEAPON = skeletonSection.comment("Distance in blocks at which skeletons put away the bow and fight with a melee weapon").define("melee_weapon", 3.5D, 0.0D, MAX_DISTANCE);
        SKELETON_SLIDING_FIX = skeletonSection.comment("If true, fixes skeletons continuing to slide after losing their target").define("skeleton_sliding_fix", true);
        SKELETON_PICKAXE_EQUIP_FORMULA = skeletonSection.comment("").define("skeleton_pickaxe_equip_formula", "fmin(100, 10 * level)");
        SKELETON_EXPLOSIVE_ARROW_EQUIP_FORMULA = skeletonSection.comment("").define("skeleton_explosive_arrow_equip_formula", "50");
        skeletonSection.pop();


        ConfigSpec.Builder.Section ghastSection = builder.push("Ghast");
        GHAST_NOT_LINE_SIGHT = ghastSection.comment("If true, ghasts can fire at their target even without a clear line of sight").define("not_line_sight", true);
        GHAST_SHOOT_RANGE = ghastSection.comment("Maximum distance in blocks from which a ghast can shoot at its target").define("shoot_range", 64.0D, 0.0D, MAX_DISTANCE);
        GHAST_VERTICAL_RANGE = ghastSection.comment("Maximum vertical distance in blocks at which a ghast can still target an entity").define("vertical_target_distance", 4.0D, 0.0D, MAX_DISTANCE);
        ghastSection.pop();


        ConfigSpec.Builder.Section zombieSection = builder.push("Zombie");
        ZOMBIE_PICKAXE_EQUIP_FORMULA = zombieSection.comment("").define("zombie_pickaxe_equip_formula", "fmin(100, 10 * level)");
        ZOMBIE_TNT_EQUIP_FORMULA = zombieSection.comment("").define("zombie_tnt_equip_formula", "50");
        zombieSection.pop();

        builder.build().load();
    }

}