package com.basefinder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import java.util.*;

public class BaseFinderClient implements ClientModInitializer {
    public static final List<ChunkPos> suspiciousChunks = new ArrayList<>();
    public static final Map<ChunkPos, Integer> scoreMap = new HashMap<>();
    public static boolean scanning = false;
    public static int scanRadius = 8;
    private int scanTick = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null || !scanning) return;
            if (++scanTick < 20) return;
            scanTick = 0;
            scanAround(client);
        });
        HudRenderCallback.EVENT.register((DrawContext ctx, float tickDelta) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || !scanning) return;
            int y = 10;
            ctx.drawText(mc.textRenderer, "BaseFinder: " + suspiciousChunks.size() + " chunk", 5, y, 0x00FF00, false);
            y += 12;
            for (ChunkPos pos : suspiciousChunks) {
                int dist = (int) Math.sqrt(Math.pow((pos.getStartX()) - mc.player.getX(), 2) + Math.pow((pos.getStartZ()) - mc.player.getZ(), 2));
                ctx.drawText(mc.textRenderer, "[" + pos.x + "," + pos.z + "] d=" + dist + " s=" + scoreMap.get(pos), 5, y, 0xFFFF00, false);
                y += 10;
                if (y > 200) break;
            }
        });
    }

    private void scanAround(MinecraftClient mc) {
        ChunkPos center = mc.player.getChunkPos();
        scoreMap.clear();
        suspiciousChunks.clear();
        for (int dx = -scanRadius; dx <= scanRadius; dx++) {
            for (int dz = -scanRadius; dz <= scanRadius; dz++) {
                ChunkPos pos = new ChunkPos(center.x + dx, center.z + dz);
                Chunk chunk = mc.world.getChunk(pos.x, pos.z);
                if (chunk == null) continue;
                int score = scoreChunk(chunk);
                if (score >= 5) {
                    scoreMap.put(pos, score);
                    suspiciousChunks.add(pos);
                }
            }
        }
    }

    private int scoreChunk(Chunk chunk) {
        int score = 0;
        ChunkSection[] sections = chunk.getSectionArray();
        for (ChunkSection section : sections) {
            if (section == null || section.isEmpty()) continue;
            for (int x = 0; x < 16; x++)
                for (int y = 0; y < 16; y++)
                    for (int z = 0; z < 16; z++)
                        score += blockScore(section.getBlockState(x, y, z));
        }
        return score;
    }

    private int blockScore(BlockState state) {
        if (state.isOf(Blocks.CHEST) || state.isOf(Blocks.BARREL) || state.isOf(Blocks.SHULKER_BOX)) return 8;
        if (state.isOf(Blocks.FURNACE) || state.isOf(Blocks.BLAST_FURNACE) || state.isOf(Blocks.SMOKER)) return 6;
        if (state.isOf(Blocks.CRAFTING_TABLE) || state.isOf(Blocks.ANVIL) || state.isOf(Blocks.ENCHANTING_TABLE)) return 6;
        if (state.isOf(Blocks.TORCH) || state.isOf(Blocks.LANTERN) || state.isOf(Blocks.GLOWSTONE) || state.isOf(Blocks.SEA_LANTERN)) return 3;
        if (state.isOf(Blocks.OAK_PLANKS) || state.isOf(Blocks.STONE_BRICKS) || state.isOf(Blocks.COBBLESTONE) || state.isOf(Blocks.GLASS)) return 1;
        if (state.isOf(Blocks.DIRT) || state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.SAND)) return -1;
        return 0;
    }
}
