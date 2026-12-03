package com.xiaoxiang.immortal.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Tick-paced asynchronous block placement queue for majestic mountain sect complexes.
 * Places up to 1200 blocks per tick without freezing the server thread.
 */
public class AsyncStructureQueue {
    public record BlockOp(BlockPos pos, BlockState state) {}

    public static class BuildTask {
        final ServerLevel level;
        final Deque<BlockOp> ops;
        final Runnable onComplete;

        public BuildTask(ServerLevel level, List<BlockOp> operations, Runnable onComplete) {
            this.level = level;
            this.ops = new ArrayDeque<>(operations);
            this.onComplete = onComplete;
        }
    }

    private static final Deque<BuildTask> TASKS = new ArrayDeque<>();
    private static final int BLOCKS_PER_TICK = 1200;

    public static void enqueue(ServerLevel level, List<BlockOp> ops, Runnable onComplete) {
        TASKS.addLast(new BuildTask(level, ops, onComplete));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TASKS.isEmpty()) return;

        int budget = BLOCKS_PER_TICK;
        while (budget > 0 && !TASKS.isEmpty()) {
            BuildTask task = TASKS.peekFirst();
            while (budget > 0 && !task.ops.isEmpty()) {
                BlockOp op = task.ops.pollFirst();
                task.level.setBlock(op.pos(), op.state(), 2);
                budget--;
            }
            if (task.ops.isEmpty()) {
                TASKS.pollFirst();
                if (task.onComplete != null) {
                    try { task.onComplete.run(); } catch (Throwable ignored) {}
                }
            }
        }
    }
}
