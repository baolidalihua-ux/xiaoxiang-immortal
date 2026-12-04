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
 * v8.0.0 High-throughput tick-paced asynchronous block placement queue with cached chunk preloading
 * so 17x17-chunk (~272x272) monumental sects build completely without chunk-edge clipping or TPS spikes.
 */
public class AsyncStructureQueue {
    public record BlockOp(BlockPos pos, BlockState state) {}

    public static class BuildTask {
        final ServerLevel level;
        final Deque<BlockOp> ops;
        final Runnable onComplete;
        int lastChunkX = Integer.MIN_VALUE;
        int lastChunkZ = Integer.MIN_VALUE;

        public BuildTask(ServerLevel level, List<BlockOp> operations, Runnable onComplete) {
            this.level = level;
            this.ops = new ArrayDeque<>(operations);
            this.onComplete = onComplete;
        }
    }

    private static final Deque<BuildTask> TASKS = new ArrayDeque<>();
    private static final int BLOCKS_PER_TICK = 3200;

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
                int cx = op.pos().getX() >> 4;
                int cz = op.pos().getZ() >> 4;
                if (cx != task.lastChunkX || cz != task.lastChunkZ) {
                    task.level.getChunk(cx, cz);
                    task.lastChunkX = cx;
                    task.lastChunkZ = cz;
                }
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
