package draylar.snowdrift.logic;

import draylar.snowdrift.config.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

public class SnowIncrementer {

    private static final float MAX_SNOW_TEMP = 0.15f;

    public void tickSnow(ServerLevel world, List<LevelChunk> loadedChunks) {
        loadedChunks.forEach(chunk -> {
            ChunkPos chunkPos = chunk.getPos();

            BlockPos snowPos = new BlockPos(chunkPos.getMinBlockX() + world.random.nextInt(16), 0, chunkPos.getMinBlockZ() + world.random.nextInt(16));
            tryIncrementSnowAt(world, snowPos);
        });
    }

    public static boolean canIncrementSnow(ServerLevel world) {
        return world.random.nextInt(Config.CONFIG.increaseChancePerChunk) == 0;
    }

    private void tryIncrementSnowAt(ServerLevel world, BlockPos basePos) {
        BlockPos topPos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, basePos);
        BlockState topState = world.getBlockState(topPos);

        if (world.getBiomeManager().getBiome(topPos).getHeightAdjustedTemperature(topPos) > MAX_SNOW_TEMP) {
            return;
        }

        if (getSnowLevelAt(world, topPos) >= Config.CONFIG.maxLayers) {
            return;
        }

        // attempt to increment existing snow pile
        if (topState.getBlock().equals(Blocks.SNOW)) {

            int currentLayers = topState.getValue(SnowLayerBlock.LAYERS);

            int higherPositionsAroundBlock = 0;
            for (int i : getLevelsAround(world, topPos)) {
                if (i >= currentLayers) {
                    higherPositionsAroundBlock++;
                }
            }

            if (higherPositionsAroundBlock >= Config.CONFIG.smoothingRequirement) {
                if (currentLayers < 8) {
                    world.setBlock(topPos, topState.setValue(SnowLayerBlock.LAYERS, currentLayers + 1), 3);
                }
            }
            // There can possibly be a non-air block you can walk through in topPos
        } else if (topState.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(world, topPos)) {
            // place new snow pile
            world.setBlock(topPos, Blocks.SNOW.defaultBlockState(), 3);
        }
    }

    private ArrayList<Integer> getLevelsAround(ServerLevel world, BlockPos pos) {
        ArrayList<Integer> levels = new ArrayList<>();

        for (Direction direction : Direction.values()) {
            if (direction.getAxis() != Direction.Axis.Y) {
                BlockState offsetState = world.getBlockState(pos.relative(direction));

                if (offsetState.getBlock().equals(Blocks.SNOW)) {
                    int offsetLevel = offsetState.getValue(SnowLayerBlock.LAYERS);
                    levels.add(offsetLevel);
                }
            }
        }

        return levels;
    }

    private int getSnowLevelAt(ServerLevel world, BlockPos pos) {
        int level = 0;

        if (world.getBlockState(pos).getBlock().equals(Blocks.SNOW)) {

            // get lowest snow layer position
            while (world.getBlockState(pos.below(1)).getBlock().equals(Blocks.SNOW)) {
                pos = pos.below(1);
            }

            // while there is snow upwards
            while (world.getBlockState(pos).getBlock().equals(Blocks.SNOW)) {
                level += world.getBlockState(pos).getValue(SnowLayerBlock.LAYERS);
                pos = pos.above(1);
            }
        }

        return level;
    }
}
