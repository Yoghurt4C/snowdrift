package draylar.snowdrift.logic;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;

import java.util.ArrayList;
import java.util.List;

public class SnowTickEventHandler {

    private static final SnowIncrementer snowIncrementer = new SnowIncrementer();
    private static final SnowDecrementer snowDecrementer = new SnowDecrementer();

    @SubscribeEvent
    public void tick(TickEvent.WorldTickEvent event) {
        if (event.side == LogicalSide.SERVER && event.phase == TickEvent.Phase.END) {
            ServerLevel world = (ServerLevel) event.world;
            if (SnowIncrementer.canIncrementSnow(world)) {
                List<LevelChunk> loadedChunks = getLoadedChunks(world);

                if (world.isRaining()) {
                    snowIncrementer.tickSnow(world, loadedChunks);
                } else if (SnowDecrementer.canDecrementSnow(world)) {
                    snowDecrementer.tickClear(world, loadedChunks);
                }
            }
        }
    }

    /**
     * Retrieves a list of all loaded Chunks in the given world.
     * Accomplished by iterating over all connected players and storing each chunk within the server render distance from them.
     *
     * @param world world to retrieve loaded chunks from
     * @return a list of loaded chunks in the given world
     */
    private static List<LevelChunk> getLoadedChunks(ServerLevel world) {
        ArrayList<LevelChunk> loadedChunks = new ArrayList<>();
        int renderDistance = world.getServer().getPlayerList().getViewDistance();

        world.players().forEach(player -> {
            ChunkPos playerChunkPos = new ChunkPos(player.getOnPos());
            LevelChunk chunk = world.getChunk(playerChunkPos.x, playerChunkPos.z);

            if (!loadedChunks.contains(chunk)) {
                loadedChunks.add(chunk);
            }

            for (int x = -renderDistance; x <= renderDistance; x++) {
                for (int z = -renderDistance; z <= renderDistance; z++) {
                    ChunkPos offsetChunkPos = new ChunkPos(playerChunkPos.x + x, playerChunkPos.z + z);
                    LevelChunk offsetChunk = world.getChunk(offsetChunkPos.x, offsetChunkPos.z);

                    if (!loadedChunks.contains(offsetChunk)) {
                        loadedChunks.add(offsetChunk);
                    }
                }
            }
        });

        return loadedChunks;
    }
}
