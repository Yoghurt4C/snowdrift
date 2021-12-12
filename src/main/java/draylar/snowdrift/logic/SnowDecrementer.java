package draylar.snowdrift.logic;

import draylar.snowdrift.config.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

public class SnowDecrementer {

    public void tickClear(ServerLevel world, List<LevelChunk> loadedChunks) {
        loadedChunks.forEach(chunk -> {
            ChunkPos chunkPos = chunk.getPos();

            BlockPos snowPos = new BlockPos(chunkPos.getMinBlockX() + world.random.nextInt(16), 0, chunkPos.getMinBlockZ() + world.random.nextInt(16));
            tryDecrementSnowAt(world, snowPos);
        });
    }

    public static boolean canDecrementSnow(ServerLevel world) {
        return Config.CONFIG.layersToKeep < 8 && world.random.nextInt(Config.CONFIG.decreaseChancePerChunk / Config.CONFIG.increaseChancePerChunk) == 0;
    }

    private void tryDecrementSnowAt(ServerLevel world, BlockPos basePos) {
        BlockPos topPos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, basePos);
        BlockState topState = world.getBlockState(topPos);

        // attempt to decrement existing snow pile
        if (topState.getBlock().equals(Blocks.SNOW)) {

            int currentLayers = topState.getValue(SnowLayerBlock.LAYERS);
            if (currentLayers > Config.CONFIG.layersToKeep) {
                if (currentLayers - 1 == 0) {
                    world.setBlock(topPos, Blocks.AIR.defaultBlockState(), 3);
                } else {
                    world.setBlock(topPos, topState.setValue(SnowLayerBlock.LAYERS, currentLayers - 1), 3);
                }
            }
        }
    }
}
