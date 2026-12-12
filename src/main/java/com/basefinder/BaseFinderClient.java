package com.basefinder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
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
            if (client.level == null || client.player == null || !scanning) return;
            if (++scanTick < 20) return;
            scanTick = 0;
            scanAround(client);
        });
        HudRenderCallback.EVENT.register((GuiGraphics ctx, float tickDelta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !scanning) return;
            int y = 10;
            ctx.drawString(mc.font, "BaseFinder: " + suspiciousChunks.size() + " chunk", 5, y, 0x00FF00);
            y += 12;
            for (ChunkPos pos : suspiciousChunks) {
                int dist = (int) Math.sqrt(Math.pow((pos.getMinBlockX()) - mc.player.getX(), 2) + Math.pow((pos.getMinBlockZ()) - mc.player.getZ(), 2));
                ctx.drawString(mc.font, "[" + pos.x + "," + pos.z + "] d=" + dist + " s=" + scoreMap.get(pos), 5, y, 0xFFFF00);
                y += 10;
                if (y > 200) break;
            }
        });
    }

    private void scanAround(Minecraft mc) {
        ChunkPos center = mc.player.chunkPosition();
        scoreMap.clear();
        suspiciousChunks.clear();
        for (int dx = -scanRadius; dx <= scanRadius; dx++) {
            for (int dz = -scanRadius; dz <= scanRadius; dz++) {
                ChunkPos pos = new ChunkPos(center.x + dx, center.z + dz);
                LevelChunk chunk = mc.level.getChunkSource().getChunk(pos.x, pos.z, false);
                if (chunk == null) continue;
                int score = scoreChunk(chunk);
                if (score >= 5) {
                    scoreMap.put(pos, score);
                    suspiciousChunks.add(pos);
                }
            }
        }
    }

    private int scoreChunk(LevelChunk chunk) {
        int score = 0;
        LevelChunkSection[] sections = chunk.getSections();
        for (LevelChunkSection section : sections) {
            if (section == null || section.hasOnlyAir()) continue;
            for (int x = 0; x < 16; x++)
                for (int y = 0; y < 16; y++)
                    for (int z = 0; z < 16; z++)
                        score += blockScore(section.getBlockState(x, y, z));
        }
        return score;
    }

    private int blockScore(BlockState state) {
        if (state.is(Blocks.CHEST) || state.is(Blocks.BARREL) || state.is(Blocks.SHULKER_BOX)) return 8;
        if (state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE) || state.is(Blocks.SMOKER)) return 6;
        if (state.is(Blocks.CRAFTING_TABLE) || state.is(Blocks.ANVIL) || state.is(Blocks.ENCHANTING_TABLE)) return 6;
        if (state.is(Blocks.TORCH) || state.is(Blocks.LANTERN) || state.is(Blocks.GLOWSTONE) || state.is(Blocks.SEA_LANTERN)) return 3;
        if (state.is(Blocks.OAK_PLANKS) || state.is(Blocks.STONE_BRICKS) || state.is(Blocks.COBBLESTONE) || state.is(Blocks.GLASS)) return 1;
        if (state.is(Blocks.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.SAND)) return -1;
        return 0;
    }
}
