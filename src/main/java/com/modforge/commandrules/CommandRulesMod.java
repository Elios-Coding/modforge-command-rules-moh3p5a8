package com.modforge.commandrules;

public class CommandRulesMod implements net.fabricmc.api.ModInitializer {
    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("command-rules-moh3p5a8");

    public static volatile boolean BLOCK_DROP_ENABLED = true;
    public static volatile int BLOCK_DROP_MULTIPLIER = 1;
    public static volatile boolean MOB_DROP_ENABLED = true;
    public static volatile int MOB_DROP_MULTIPLIER = 1;

    @Override
    public void onInitialize() {
        try {
            registerCommandsSafely();
            LOGGER.info("DropMultiplier initialized");
        } catch (Throwable t) {
            LOGGER.error("ModForge: onInitialize failed", t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerCommandsSafely() {
        try {
            Class<?> callbackClass = Class.forName("net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback");
            Object event = callbackClass.getField("EVENT").get(null);
            Object listener = java.lang.reflect.Proxy.newProxyInstance(
                callbackClass.getClassLoader(),
                new Class<?>[] { callbackClass },
                (proxy, method, args) -> {
                    if ("register".equals(method.getName()) && args != null && args.length > 0) {
                        try {
                            com.mojang.brigadier.CommandDispatcher<net.minecraft.server.command.ServerCommandSource> dispatcher =
                                (com.mojang.brigadier.CommandDispatcher<net.minecraft.server.command.ServerCommandSource>) args[0];
                            registerCommandTree(dispatcher);
                        } catch (Throwable t) {
                            LOGGER.error("ModForge: command registration callback failed", t);
                        }
                    }
                    return null;
                }
            );
            Class<?> eventClass = Class.forName("net.fabricmc.fabric.api.event.Event");
            eventClass.getMethod("register", Object.class).invoke(event, listener);
        } catch (Throwable t) {
            LOGGER.error("ModForge: Fabric command API unavailable; commands were not registered", t);
        }
    }

    private static void registerCommandTree(com.mojang.brigadier.CommandDispatcher<net.minecraft.server.command.ServerCommandSource> dispatcher) {
        try {
                    try {
                        dispatcher.register(net.minecraft.server.command.CommandManager.literal("multiplier")
                            .then(net.minecraft.server.command.CommandManager.literal("on").executes(ctx -> {
                                BLOCK_DROP_ENABLED = true;
                                ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Block drop multiplier ON (x" + BLOCK_DROP_MULTIPLIER + ")"), true);
                                return 1;
                            }))
                            .then(net.minecraft.server.command.CommandManager.literal("off").executes(ctx -> {
                                BLOCK_DROP_ENABLED = false;
                                ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Block drop multiplier OFF"), true);
                                return 1;
                            }))
                            .then(net.minecraft.server.command.CommandManager.argument("value", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 1000)).executes(ctx -> {
                                final int value = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "value");
                                BLOCK_DROP_MULTIPLIER = value;
                                BLOCK_DROP_ENABLED = true;
                                ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Block drop multiplier set to x" + BLOCK_DROP_MULTIPLIER), true);
                                return 1;
                            }))
                        );
                    } catch (Throwable t) {
                        LOGGER.error("ModForge: failed to register /multiplier", t);
                    }
                    try {
                        dispatcher.register(net.minecraft.server.command.CommandManager.literal("mobmulti")
                            .then(net.minecraft.server.command.CommandManager.literal("on").executes(ctx -> {
                                MOB_DROP_ENABLED = true;
                                ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Mob drop multiplier ON (x" + MOB_DROP_MULTIPLIER + ")"), true);
                                return 1;
                            }))
                            .then(net.minecraft.server.command.CommandManager.literal("off").executes(ctx -> {
                                MOB_DROP_ENABLED = false;
                                ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Mob drop multiplier OFF"), true);
                                return 1;
                            }))
                            .then(net.minecraft.server.command.CommandManager.argument("value", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 1000)).executes(ctx -> {
                                final int value = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "value");
                                MOB_DROP_MULTIPLIER = value;
                                MOB_DROP_ENABLED = true;
                                ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Mob drop multiplier set to x" + MOB_DROP_MULTIPLIER), true);
                                return 1;
                            }))
                        );
                    } catch (Throwable t) {
                        LOGGER.error("ModForge: failed to register /mobmulti", t);
                    }
        } catch (Throwable t) {
            LOGGER.error("ModForge: command tree registration failed", t);
        }
    }
}
