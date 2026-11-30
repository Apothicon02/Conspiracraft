package org.conspiracraft.world;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.conspiracraft.Main;
import org.conspiracraft.blocks.Material;
import org.conspiracraft.blocks.Materials;
import org.conspiracraft.blocks.drops.BlockDrops;
import org.conspiracraft.blocks.entities.BlockEntity;
import org.conspiracraft.blocks.types.BlockType;
import org.conspiracraft.blocks.types.BlockTypes;
import org.conspiracraft.blocks.types.LightBlockType;
import org.conspiracraft.effects.Effect;
import org.conspiracraft.effects.Particle;
import org.conspiracraft.entities.ComplexEntityType;
import org.conspiracraft.entities.Entity;
import org.conspiracraft.graphics.textures.Textures;
import org.conspiracraft.items.Item;
import org.conspiracraft.items.types.ItemTypes;
import org.conspiracraft.utils.Utils;
import org.conspiracraft.world.types.Earth;
import org.conspiracraft.world.types.WorldType;
import org.conspiracraft.world.types.WorldTypes;
import org.joml.*;
import org.lwjgl.system.MemoryStack;

import java.io.*;
import java.lang.Math;
import java.nio.ByteOrder;
import java.nio.IntBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.concurrent.*;

import static org.conspiracraft.world.LightHelper.maxSunlightLevel;

public class World {
    public static final int seed = 67;
    public static final int seaLevel = 63;
    public static final int size = 2048;
    public static final long sizeL = size;
    public static final int halfSize = size/2;
    public static final int quarterSize = size/4;
    public static final int eigthSize = size/8;
    public static final int height = 1024;
    public static final int halfHeight = height/2;
    public static final long heightL = height;
    public static final byte chunkSize = 16;
    public static final int chunkBits = Integer.numberOfTrailingZeros(chunkSize);
    public static final int sizeChunks = size>>chunkBits;
    public static final int halfSizeChunks = sizeChunks/2;
    public static final int heightChunks = height>>chunkBits;
    public static final int halfHeightChunks = heightChunks/2;
    public static final int regionSizeChunks = 8;
    public static final long regionSizeChunksL = regionSizeChunks;
    public static final int regionSize = regionSizeChunks*chunkSize;
    public static final int regionBits = Integer.numberOfTrailingZeros(regionSize);
    public static final int regionBitsChunks = Integer.numberOfTrailingZeros(regionSizeChunks);
    public static final int sizeRegions = sizeChunks>> regionBitsChunks;
    public static final int halfSizeRegions = sizeRegions/2;
    public static final int heightRegions = heightChunks>> regionBitsChunks;
    public static final int halfHeightRegions = heightRegions/2;
    public static final int quarterHeightRegions = heightRegions/2;
//    public static final int sizeLods = size >>lodBits;
//    public static final int heightLods = height >>lodBits;
    public static boolean generating = false;
    public static WorldType worldType = WorldTypes.EARTH;
    public static final ObjectOpenHashSet<Item> items = new ObjectOpenHashSet<>();
    public static final Int2ObjectOpenHashMap<BlockEntity> blockEntities = new Int2ObjectOpenHashMap<>();

    public static void tickItems() {
        for (Item item : World.items) {
            if ((Main.timeMsLong-item.timeSpawned) >= 600000) { //600000ms = 10m
                World.items.remove(item);
            } else {
                item.tick();
            }
        }
    }
    public static void dropItem(Item item) {
        Item newItem = item.clone().timeSpawned((int)Main.timeMsLong).moveTo(new Vector3f(Main.player.pos).add(0, Main.player.eyeHeight, 0));
        World.items.add(newItem);
        newItem.playSound(new Vector3f(newItem.pos));
    }

    public static void save(String path) throws IOException {
        long start = System.currentTimeMillis();
        new File(path).mkdirs();

        long[] globalData = new long[]{Main.timeNs};
        FileChannel out = FileChannel.open(Path.of(path + "global.data"), StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        MappedByteBuffer data = out.map(FileChannel.MapMode.READ_WRITE, 0, globalData.length * 8L);
        data.order(ByteOrder.BIG_ENDIAN);
        data.asLongBuffer().put(globalData);
        Utils.unmap(data);
        out.close();

        for (Region region : regions.values()) {
            region.save(path);
        }

//        out = FileChannel.open(Path.of(path + "heightmap.data"), StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//        data = out.map(FileChannel.MapMode.READ_WRITE, 0, oldHeightmap.length * 2L);
//        data.order(ByteOrder.BIG_ENDIAN);
//        data.asShortBuffer().put(oldHeightmap);
//        Utils.unmap(data);
//        out.close();

//        out = FileChannel.open(Path.of(path + "lods.data"), StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//        data = out.map(FileChannel.MapMode.READ_WRITE, 0, lods.length * 8L);
//        data.order(ByteOrder.BIG_ENDIAN);
//        data.asLongBuffer().put(lods);
//        Utils.unmap(data);
//        out.close();

//        out = FileChannel.open(Path.of(path + "regions.data"), StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//        data = out.map(FileChannel.MapMode.READ_WRITE, 0, oldRegions.length * 8L);
//        data.order(ByteOrder.BIG_ENDIAN);
//        data.asLongBuffer().put(oldRegions);
//        Utils.unmap(data);
//        out.close();

//        int size = 0;
//        for (Chunk chunk : World.oldchunks) {
//            int[] blockData = chunk.getBlockData();
//            int[] lightData = chunk.getLightData();
//            size += 4+chunk.blockPalette.size()+(blockData == null ? 0 : blockData.length)+chunk.lightPalette.size()+(lightData == null ? 0 : lightData.length);
//        }
//        out = FileChannel.open(Path.of(path + "chunks.data"), StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//        data = out.map(FileChannel.MapMode.READ_WRITE, 0, size*4L);
//        data.order(ByteOrder.BIG_ENDIAN);
//        IntBuffer chunkData = data.asIntBuffer();
//
//        int[] emptyData = new int[0];
//        for (Chunk chunk : World.oldchunks) {
//            int[] subdata  = chunk.getBlockData();
//            subdata = subdata == null ? emptyData : subdata;
//            int[] palette = chunk.getBlockPalette();
//            chunkData.put(palette.length);
//            chunkData.put(palette);
//            chunkData.put(subdata.length);
//            chunkData.put(subdata);
//            subdata = chunk.getLightData();
//            subdata = subdata == null ? emptyData : subdata;
//            palette = chunk.getLightPalette();
//            chunkData.put(palette.length);
//            chunkData.put(palette);
//            chunkData.put(subdata.length);
//            chunkData.put(subdata);
//        }
//        Utils.unmap(data);
//        out.close();

        IntArrayList itemsData = new IntArrayList();
        int i = 0;
        for (Item item : items) {
            int[] itemData = item.getData();
            itemsData.addElements(i, itemData);
            i += itemData[0]+1;
        }
        out = FileChannel.open(Path.of(path + "items.data"), StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        data = out.map(FileChannel.MapMode.READ_WRITE, 0, itemsData.size() * 4L);
        data.order(ByteOrder.BIG_ENDIAN);
        data.asIntBuffer().put(itemsData.toIntArray());
        Utils.unmap(data);
        out.close();

        IntArrayList entitiesData = new IntArrayList();
        i = 0;
        for (Entity entity : entities) {
            int[] entityData = entity.getData();
            entitiesData.addElements(i, entityData);
            i += entityData[0]+1;
        }
        out = FileChannel.open(Path.of(path + "entities.data"), StandardOpenOption.READ, StandardOpenOption.WRITE, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        data = out.map(FileChannel.MapMode.READ_WRITE, 0, entitiesData.size() * 4L);
        data.order(ByteOrder.BIG_ENDIAN);
        data.asIntBuffer().put(entitiesData.toIntArray());
        Utils.unmap(data);
        out.close();
        System.out.println("Took " + (System.currentTimeMillis()-start) + "ms to save world. ");
    }
    public static boolean previouslyGenerated = false;
    public static void load(String path) throws IOException, InterruptedException {
        ExecutorService meshPool = Executors.newFixedThreadPool(1);
        meshPool.submit(() -> {
            while (!Main.isClosing) {
                try (MemoryStack stack = MemoryStack.stackPush()){
                    if (!fluidUpdateQueue.isEmpty() && !World.generating) {
                        long cRP = fluidUpdateQueue.pollFirst();
                        Region region = getRegion(cRP);
                        if (region != null) {
                            region.updateMesh(stack);
                        }
                        fluidUpdateSet.remove(cRP);
                    }
                } catch (Throwable e) {
                    e.printStackTrace();
                    //throw new RuntimeException(e);
                }
            }
            meshPool.shutdownNow();
        });
        long start = System.currentTimeMillis();
        if (previouslyGenerated) {
            //Arrays.fill(lods, 0L);
            Arrays.fill(oldRegions, 0L);
            Arrays.fill(oldchunks, null);
        }
        previouslyGenerated = true;
        boolean didExist = Files.exists(Path.of(path));
        if (didExist) {
            long[] globalData = Utils.flipLongArray(Utils.byteArrayToLongArray(new FileInputStream(path + "global.data").readAllBytes()));
            Main.timeNs = globalData[0];

            FileChannel in;// = FileChannel.open(Path.of(path + "heightmap.data"), StandardOpenOption.READ);
            MappedByteBuffer data;// = in.map(FileChannel.MapMode.READ_ONLY, 0, in.size());
//            data.order(ByteOrder.BIG_ENDIAN);
//            data.asShortBuffer().get(oldHeightmap);
//            Utils.unmap(data);
//            in.close();

//            in = FileChannel.open(Path.of(path + "lods.data"), StandardOpenOption.READ);
//            data = in.map(FileChannel.MapMode.READ_ONLY, 0, in.size());
//            data.order(ByteOrder.BIG_ENDIAN);
//            data.asLongBuffer().get(lods);
//            Utils.unmap(data);
//            in.close();

//            in = FileChannel.open(Path.of(path + "regions.data"), StandardOpenOption.READ);
//            data = in.map(FileChannel.MapMode.READ_ONLY, 0, in.size());
//            data.order(ByteOrder.BIG_ENDIAN);
//            data.asLongBuffer().get(oldRegions);
//            Utils.unmap(data);
//            in.close();

//            in = FileChannel.open(Path.of(path + "chunks.data"), StandardOpenOption.READ);
//            data = in.map(FileChannel.MapMode.READ_ONLY, 0, in.size());
//            data.order(ByteOrder.BIG_ENDIAN);
//            IntBuffer chunkData = data.asIntBuffer();
//            for (int chunkPos = 0; chunkPos < oldchunks.length; chunkPos++) {
//                Chunk chunk = new Chunk(chunkPos);
//
//                int dataSize = chunkData.get();
//                int[] subdata = new int[dataSize];
//                chunkData.get(subdata);
//                chunk.setBlockPalette(subdata);
//
//                dataSize = chunkData.get();
//                subdata = new int[dataSize];
//                chunkData.get(subdata);
//                chunk.setBlockData(subdata);
//
//                dataSize = chunkData.get();
//                subdata = new int[dataSize];
//                chunkData.get(subdata);
//                chunk.setLightPalette(subdata);
//
//                dataSize = chunkData.get();
//                subdata = new int[dataSize];
//                chunkData.get(subdata);
//                chunk.setLightData(subdata);
//
//                oldchunks[chunkPos] = chunk;
//            }
//            Utils.unmap(data);
//            in.close();

            if (Files.exists(Path.of(path + "items.data"))) {
                in = FileChannel.open(Path.of(path + "items.data"), StandardOpenOption.READ);
                data = in.map(FileChannel.MapMode.READ_ONLY, 0, in.size());
                data.order(ByteOrder.BIG_ENDIAN);
                IntBuffer itemsData = data.asIntBuffer();
                while (itemsData.position() < itemsData.capacity()) {
                    int itemDataLength = itemsData.get();
                    if (itemDataLength > 0) {
                        items.add(ItemTypes.loadItem(itemsData));
                    }
                }
                Utils.unmap(data);
                in.close();
            }

            if (Files.exists(Path.of(path + "entities.data"))) {
                in = FileChannel.open(Path.of(path + "entities.data"), StandardOpenOption.READ);
                data = in.map(FileChannel.MapMode.READ_ONLY, 0, in.size());
                data.order(ByteOrder.BIG_ENDIAN);
                IntBuffer entitiesData = data.asIntBuffer();
                while (entitiesData.position() < entitiesData.capacity()) {
                    int itemDataLength = entitiesData.get();
                    if (itemDataLength > 0) {
                        entitiesAddQueue.add(Entity.load(entitiesData));
                    }
                }
                Utils.unmap(data);
                in.close();
            }
        }
        System.out.println("Took "+(System.currentTimeMillis()-start)+"ms to load world.");
    }
    public static final short[] oldHeightmap = new short[1];
    public static int packPos(int x, int z) {return 0;}
    public static int packPosClamped(int x, int z) {return packPos(Math.clamp(x, 0, size-1), Math.clamp(z, 0, size-1));}
    public static long packPos(int x, int y, int z) {return 0;}
    private static final ConcurrentHashMap<Long, Region> regions = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, Region2D> regions2D = new ConcurrentHashMap<>();
    public static int regionsGenerated = 0;
    //    public static void unloadChunks(long prevX, long newX, long prevY, long newY, long prevZ, long newZ) {
//        synchronized (lock) {
//            long oldMinX = prevX - halfSizeChunks, oldMaxX = prevX + halfSizeChunks, oldMinY = prevY - halfHeightChunks, oldMaxY = prevY + halfHeightChunks, oldMinZ = prevZ - halfSizeChunks, oldMaxZ = prevZ + halfSizeChunks;
//            long newMinX = newX - halfSizeChunks, newMaxX = newX + halfSizeChunks, newMinY = newY - halfHeightChunks, newMaxY = newY + halfHeightChunks, newMinZ = newZ - halfSizeChunks, newMaxZ = newZ + halfSizeChunks;
//            for (long x = oldMinX; x < oldMaxX; x++) {
//                for (long y = oldMinY; y < oldMaxY; y++) {
//                    for (long z = oldMinZ; z < oldMaxZ; z++) {
//                        if (!(x >= newMinX && x < newMaxX && y >= newMinY && y < newMaxY && z >= newMinZ && z < newMaxZ)) {
//                            unloadChunk(packChunkPos(x, y, z));
//                        }
//                    }
//                }
//            }
//        }
//    }
//    public static void unloadChunk(long cp) {
//        Chunk chunk = chunks.get(cp);
//        if (chunk != null) {
//            vmaVirtualFree(Renderer.blocks.get(0), Renderer.chunkBlockAllocs.get(cp));
//            vmaVirtualFree(Renderer.lights.get(0), Renderer.chunkLightBlockAllocs.get(cp));
//            long wPackedChunkPos = ((((chunk.cX % sizeChunks) * sizeChunks) + (chunk.cZ % sizeChunks)) * heightChunks) + (chunk.cY % heightChunks);
//            long chunkPtr = chunkSSBO.stagingBuffer.pointer.get(0);
//            long chunkBufOffset = wPackedChunkPos * Renderer.chunkByteSize;
//            MemoryUtil.memIntBuffer(chunkPtr + chunkBufOffset, 7);
//            VkBufferCopy.Buffer chunkBufferCopy = VkBufferCopy.calloc(1).srcOffset(chunkBufOffset).dstOffset(chunkBufOffset).size(Renderer.chunkByteSize);
//            vkCmdCopyBuffer(currentCmdBuffer, chunkSSBO.stagingBuffer.buffer[0], chunkSSBO.buffer.buffer[0], chunkBufferCopy);
//
//            chunkPtr = lightChunkSSBO.stagingBuffer.pointer.get(0);
//            MemoryUtil.memIntBuffer(chunkPtr + chunkBufOffset, 7);
//            vkCmdCopyBuffer(currentCmdBuffer, lightChunkSSBO.stagingBuffer.buffer[0], lightChunkSSBO.buffer.buffer[0], chunkBufferCopy);
//            chunks.remove(cp);
//        }
//    }
    public static long wrapChunkPos(long cX, long cY, long cZ) {
        return ((((cX%sizeChunks)*sizeChunks)+(cZ%sizeChunks))*heightChunks)+(cY%heightChunks);
    }
    public static final Chunk[] oldchunks = new Chunk[1];
    public static final long[] oldRegions = new long[1];
    public static long wrapRegionPos(long rX, long rY, long rZ) {
        return ((((rX%sizeRegions)*sizeRegions)+(rZ%sizeRegions))*heightRegions)+(rY%heightRegions);
    }
    public static long packRegionPos(int x, int y, int z) {return ((long)x << 42) | ((long)z << 20) | (long)y;}
    public static long packRegionPos(Vector3i pos) {return ((long)pos.x() << 42) | ((long)pos.z() << 20) | (long)pos.y();}
//    public static final long[] lods = new long[sizeLods*sizeLods*heightLods];
//    public static int packLodPos(int x, int y, int z) {return x+y*sizeLods+z*sizeLods*heightLods;}
//    public static int packLodPos(Vector3i pos) {return pos.x()+pos.y()*sizeLods+pos.z()*sizeLods*heightLods;}
    public static int oldpackChunkPos(Vector3i pos) {
        return (((pos.x*World.sizeChunks)+pos.z)*World.heightChunks)+pos.y;
    }
    public static int oldpackChunkPos(int x, int y, int z) {
        return (((x*World.sizeChunks)+z)*World.heightChunks)+y;
    }
    public static long packChunkPos(long x, long y, long z) {
        return (x << 42) | (z << 20) | y;
    }
    public static int oldpackChunkPos(int x, int z) {
        return (x*World.sizeChunks)+z;
    }
    public static Light getLight(Vector3i pos) {
        return getLight(pos.x(), pos.y(), pos.z());
    }
    public static Light getLight(int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = getChunkGlobalPos(packChunkPos(cX, cY, cZ));
        if (chunk == null) {return new Light(0, 0, 0, maxSunlightLevel);}
        int pos = Chunk.packLocalPos(x&15, y&15, z&15);
        synchronized (chunk) {
            return chunk.getLight(pos);
        }
    }
    public static void setLight(int x, int y, int z, Light light) {
        long cP = packChunkPos(x>>chunkBits, y>>chunkBits, z>>chunkBits);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        if (!generating && updateSet.add(cP)) {
            updateQueue.addLast(cP);
        }
        synchronized (chunk) {
            chunk.setLight(lX, lY, lZ, light);
        }
    }
    public static int getFluid(double x, double y, double z) {
        return getFluid((int)x, (int)y, (int)z);
    }
    public static int getFluid(float x, float y, float z) {
        return getFluid((int)x, (int)y, (int)z);
    }
    public static int getFluid(int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = getChunkGlobalPos(packChunkPos(cX, cY, cZ));
        if (chunk == null) {return 0;}
        int pos = Chunk.packLocalPos(x&15, y&15, z&15);
        synchronized (chunk) {
            return chunk.getFluid(pos);
        }
    }
    public static boolean isAir(long pos) {
        return isAir(LongPos.x(pos), LongPos.y(pos), LongPos.z(pos));
    }
    public static boolean isAir(int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = getChunkGlobalPos(packChunkPos(cX, cY, cZ));
        if (chunk == null) {return true;}
        return chunk.isAir(x&15, y&15, z&15);
    }
    public static boolean isAirUnchecked(Region region, long pos) {
        return isAirUnchecked(region, LongPos.x(pos), LongPos.y(pos), LongPos.z(pos));
    }
    public static boolean isAirUnchecked(Region region, int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = region.getChunk(Region.packLocalPos(cX%regionSizeChunks, cY%regionSizeChunks, cZ%regionSizeChunks));
        return chunk.isAir(x&15, y&15, z&15);
    }
    public static boolean isAirUnchecked(int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = getChunkGlobalPos(packChunkPos(cX, cY, cZ));
        //if (chunk == null) {return true;}
        return chunk.isAir(x&15, y&15, z&15);
    }
    public static int getBlockTypeUnchecked(int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = getChunkGlobalPos(packChunkPos(cX, cY, cZ));
        int pos = Chunk.packLocalPos(x&15, y&15, z&15);
        return chunk.getBlockType(pos);
    }
    public static int getBlock(Vector3i pos) {return getBlock(pos.x(), pos.y(), pos.z());}
    public static int getBlock(double x, double y, double z) {
        return getBlock((int)x, (int)y, (int)z);
    }
    public static int getBlock(float x, float y, float z) {
        return getBlock((int)x, (int)y, (int)z);
    }
    public static int getBlock(int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = getChunkGlobalPos(packChunkPos(cX, cY, cZ));
        if (chunk == null) {return 0;}
        int pos = Chunk.packLocalPos(x&15, y&15, z&15);
        synchronized (chunk) {
            return chunk.getBlock(pos);
        }
    }
    public static final ConcurrentLinkedDeque<Long> fluidUploadQueue = new ConcurrentLinkedDeque<>();
    public static final Set<Long> fluidUploadSet = ConcurrentHashMap.newKeySet();
    public static final ConcurrentLinkedDeque<Long> fluidUpdateQueue = new ConcurrentLinkedDeque<>();
    public static final Set<Long> fluidUpdateSet = ConcurrentHashMap.newKeySet();
    public static final ConcurrentLinkedDeque<Long> uploadQueue = new ConcurrentLinkedDeque<>();
    public static final Set<Long> uploadSet = ConcurrentHashMap.newKeySet();
    public static final ConcurrentLinkedDeque<Long> updateQueue = new ConcurrentLinkedDeque<>();
    public static final Set<Long> updateSet = ConcurrentHashMap.newKeySet();
    public static void breakBlock(int x, int y, int z) {breakBlock(x, y, z, true);}
    public static void breakBlock(int x, int y, int z, boolean updateNeighbors) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        long cP = packChunkPos(cX, cY, cZ);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        int pos = Chunk.packLocalPos(lX, lY, lZ);
        BlockDrops.dropDrops(chunk.getBlock(pos), x, y, z);
        chunk.setBlock(lX, lY, lZ, 0, 0);
        updateLod(x, y, z, true);
        updateRegion(cX, cY, cZ, !(chunk.blockPalette.size() > 1 || chunk.blockPalette.getFirst() != 0));
        updateHeightmap(x, y, z);
        LightHelper.queueLightUpdate(new Vector3i(x, y, z));
        if (updateSet.add(cP)) {
            updateQueue.addLast(cP);
        }
        if (updateNeighbors) {
            updateNeighbors(x, y, z);
        }
    }
    public static final int wgThreads = 7;
    public static ExecutorService wgPool = null;
    public static boolean wgResetPending = false;
    public static final Future<?>[] wgFutures = new Future[wgThreads];
    public static Collection<Region> getAllRegions() {return regions.values();}
    public static Region getRegion(long cRP) {
        return regions.get(cRP);
    }
    public static void putRegion(long cRP, Region region) {
        regions.put(cRP, region);
    }
    public static void removeRegion(long cRP) {
        Region region = regions.get(cRP);
        region.updateNeighborsGeneratedAndTheirNeighbors();
        regions.remove(cRP);
    }
    public static Region2D getRegion2D(long cRP) {
        return regions2D.get(cRP);
    }
    public static void putRegion2D(long cRP, Region2D region) {
        regions2D.put(cRP, region);
    }
    public static void removeRegion2D(long cRP) {
        regions2D.remove(cRP);
    }
//    public static final Object prevChunkLock = new Object();
//    public static long prevChunkPos = -1;
//    public static Chunk prevChunk = null;
    public static Chunk getChunkGlobalPos(long globalCP) {
//        synchronized (prevChunkLock) {
//            if (prevChunkPos == globalCP && prevChunk != null) {
//                return prevChunk;
//            }
//            prevChunkPos = globalCP;
//        }
        int cX = (int)((globalCP >> 42) & 0x3FFFFF), cZ = (int)((globalCP >> 20) & 0x3FFFFF), cY = (int)(globalCP & 0xFFFFF);
        int rX = cX>> regionBitsChunks, rY = cY>> regionBitsChunks, rZ = cZ>> regionBitsChunks;
        long cRP = packRegionPos(rX, rY, rZ);
        Region region = getRegion(cRP);
        if (region == null) {return null;}
        return region.getChunk(Region.packLocalPos(cX%regionSizeChunks, cY%regionSizeChunks, cZ%regionSizeChunks));
//        Chunk chunk = region.getChunk(Region.packLocalPos(cX%regionSizeChunks, cY%regionSizeChunks, cZ%regionSizeChunks));
//        prevChunk = chunk;
//        return chunk;
    }
    public static Chunk getChunkGlobalPosOrTemp(long globalCP) {
        Chunk chunk = getChunkGlobalPos(globalCP);
        if (chunk == null) {
            chunk = new Chunk(globalCP);
            chunk.blockPalette.set(0, Chunk.packInts(BlockTypes.STONE.id, 0));
        }
        return chunk;
    }
    public static int getBlockWorldgenUnchecked(Region region, Vector3i pos) {return getBlockWorldgenUnchecked(region, pos.x(), pos.y(), pos.z());}
    public static int getBlockWorldgenUnchecked(Region region, long pos) {return getBlockWorldgenUnchecked(region, LongPos.x(pos), LongPos.y(pos), LongPos.z(pos));}
    public static int getBlockWorldgenUnchecked(Region region, int x, int y, int z) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = region.getChunk(Region.packLocalPos(cX%regionSizeChunks, cY%regionSizeChunks, cZ%regionSizeChunks));
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        return chunk.getBlock(Chunk.packLocalPos(lX, lY, lZ));
    }
    public static int getBlockWorldgen(Vector3i pos) {return getBlockWorldgen(pos.x(), pos.y(), pos.z());}
    public static int getBlockWorldgen(long pos) {return getBlockWorldgen(LongPos.x(pos), LongPos.y(pos), LongPos.z(pos));}
    public static int getBlockWorldgen(int x, int y, int z) {
        long cP = packChunkPos(x>>chunkBits, y>>chunkBits, z>>chunkBits);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return 0;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        return chunk.getBlock(Chunk.packLocalPos(lX, lY, lZ));
    }
    public static int getFluidWorldgen(int x, int y, int z) {
        long cP = packChunkPos(x>>chunkBits, y>>chunkBits, z>>chunkBits);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return 0;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        return chunk.getFluid(Chunk.packLocalPos(lX, lY, lZ));
    }
    public static void setBlockWorldgenPotentiallyGlowing(int x, int y, int z, int type, int subType) {
        setBlockWorldgen(x, y, z, type, subType);
        if (BlockTypes.blockTypes[type] instanceof LightBlockType) {
            Region region = getRegion(packRegionPos(x>>regionBits, y>>regionBits, z>>regionBits));
            region.lightQueueSkipWG.addLast(new Vector3i(x, y, z));
        }
    }
    public static void setBlockOrFluidWorldgen(int x, int y, int z, int type, int subType) {
        long cP = packChunkPos(x>>chunkBits, y>>chunkBits, z>>chunkBits);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        if (BlockTypes.blockTypes[type].blockProperties.isFluid) {
            chunk.setFluid(lX, lY, lZ, type, subType);
            chunk.setBlock(lX, lY, lZ, 0, subType);
        } else {
            chunk.setBlock(lX, lY, lZ, type, subType);
        }
    }
    public static void setBlockWorldgenUnchecked(Region region, long pos, int type, int subType) {
        setBlockWorldgenUnchecked(region, LongPos.x(pos), LongPos.y(pos), LongPos.z(pos), type, subType);
    }
    public static void setBlockWorldgenUnchecked(Region region, int x, int y, int z, int type, int subType) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        Chunk chunk = region.getChunk(Region.packLocalPos(cX%regionSizeChunks, cY%regionSizeChunks, cZ%regionSizeChunks));
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        chunk.setBlock(lX, lY, lZ, type, subType);
    }
    public static void setBlockWorldgen(long pos, int type, int subType) {
        setBlockWorldgen(LongPos.x(pos), LongPos.y(pos), LongPos.z(pos), type, subType);
    }
    public static void setBlockWorldgen(int x, int y, int z, int type, int subType) {
        long cP = packChunkPos(x>>chunkBits, y>>chunkBits, z>>chunkBits);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        chunk.setBlock(lX, lY, lZ, type, subType);
    }
    public static void setBlockWorldgen(Bounds bounds, int x, int y, int z, int type, int subType) {
        if (bounds.out(x, y, z)) {return;}
        long cP = packChunkPos(x>>chunkBits, y>>chunkBits, z>>chunkBits);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        chunk.setBlock(lX, lY, lZ, type, subType);
    }
    public static void setBlock(int x, int y, int z, int type, int subType, boolean idk, boolean idk2, int idk3, boolean idk4) {setBlock(x, y, z, type, subType, true, true, false);}
    public static void setBlock(int x, int y, int z, int type, int subType) {setBlock(x, y, z, type, subType, true, true, false);}
    public static void setBlock(int x, int y, int z, int type, int subType, boolean updateLighting) {setBlock(x, y, z, type, subType, updateLighting, true, false);}
    public static void setBlock(int x, int y, int z, int type, int subType, boolean updateLighting, boolean updateNeighbors, boolean silent) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        long cP = packChunkPos(cX, cY, cZ);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        if (!generating) {
            BlockType blockType = BlockTypes.blockTypes[type];
            int newBlock = blockType.onPlace(x, y, z, type, subType, silent);
            type = newBlock >> 16;
            subType = (newBlock & 0xFFFF);
        }
        BlockType blockType = BlockTypes.blockTypes[type];
        synchronized (chunk) {
            if (blockType.blockProperties.isFluid) {
                chunk.setFluid(lX, lY, lZ, type, subType);
                long rCP = packRegionPos(x>>regionBits, y>>regionBits, z>>regionBits);
                if (fluidUpdateSet.add(rCP)) {
                    fluidUpdateQueue.addLast(rCP);
                }
            } else {
                chunk.setBlock(lX, lY, lZ, type, subType);
                updateLod(x, y, z, type == 0);
                updateRegion(cX, cY, cZ, !(chunk.blockPalette.size() > 1 || chunk.blockPalette.getFirst() != 0));
            }
        }
        if (updateLighting) {
            boolean isSlab = blockType.blockProperties.hasSlab && (subType == 1 || subType == 2);
            boolean blocksLight = blockType.blocksLight(type, subType);
            if (!blocksLight || isSlab) {
                updateHeightmap(x, y, z);
                LightHelper.queueLightUpdate(new Vector3i(x, y, z));
            }
            if (blocksLight || isSlab) {
                int pos = Chunk.packLocalPos(lX, lY, lZ);
                Light oldLight = chunk.getLight(pos);
                chunk.setLight(lX, lY, lZ, new Light(0, 0, 0, 0));
                updateHeightmap(x, y, z);
                LightHelper.recalculateLight(new Vector3i(x, y, z), oldLight);
            }
        }
        if (updateSet.add(cP)) {
            updateQueue.addLast(cP);
        }
        if (updateNeighbors) {
            updateNeighbors(x, y, z);
        }
    }
    public static void replaceBlock(int x, int y, int z, int type, int subType) {
        replaceBlock(x, y, z, type, subType, true, true);
    }
    public static void replaceBlock(int x, int y, int z, int type, int subType, boolean updateLighting, boolean updateNeighbors) {
        int cX = x>>chunkBits, cY = y>>chunkBits, cZ = z>>chunkBits;
        long cP = packChunkPos(cX, cY, cZ);
        Chunk chunk = getChunkGlobalPos(cP);
        if (chunk == null) {return;}
        int lX = x&15;
        int lY = y&15;
        int lZ = z&15;
        int pos = Chunk.packLocalPos(lX, lY, lZ);
        synchronized (chunk) {
            if (BlockTypes.blockTypes[chunk.getBlock(pos) >> 16].blockProperties.isFluidReplaceable) {
                chunk.setBlock(lX, lY, lZ, type, subType);
                updateLod(x, y, z, type == 0);
                updateRegion(cX, cY, cZ, !(chunk.blockPalette.size() > 1 || chunk.blockPalette.getFirst() != 0));
            }
        }
        if (!generating) {
            if (updateLighting) {
                Light oldLight = chunk.getLight(pos);
                chunk.setLight(lX, lY, lZ, new Light(0, 0, 0, 0));
                updateHeightmap(x, y, z);
                LightHelper.recalculateLight(new Vector3i(x, y, z), oldLight);
            }
            if (updateSet.add(cP)) { //may not need to do this since the light recalculation will prob do it
                updateQueue.addLast(cP);
            }
            if (updateNeighbors) {
                updateNeighbors(x, y, z);
            }
        }
    }
    public static void spawnParticle(Vector3d particlePos, int block) {
        Particle particle = new Particle(new Vector3d(particlePos), new Matrix4f().scale(0.075f + (float) (0.1f * Math.random())));
        particle.vel.set((float) (Math.random() - 0.5f) / 4, (float) (Math.random()) / 15, (float) (Math.random() - 0.5f) / 4);
        particle.tex = Textures.materials;
        Material[] mats = BlockTypes.blockTypes[block >> 16].materialsArr;
        int id = mats[(int) (Math.random()*mats.length)].id()*3;
        particle.texOffset.set((id* Materials.materialWidth)%Textures.materials.width, Materials.materialHeight*(id/(Textures.materials.width/Materials.materialWidth)));
        effects.addLast(particle);
    }
    public static void updateNeighbors(int x, int y, int z) {
        updateNeighbor(x, y, z+1);
        updateNeighbor(x+1, y, z);
        updateNeighbor(x, y, z-1);
        updateNeighbor(x-1, y, z);
        updateNeighbor(x, y+1, z);
        updateNeighbor(x, y-1, z);
        updateNeighbor(x, y, z);
    }
    public static void updateNeighbor(int x, int y, int z) {
        int block = getBlock(x, y, z);
        BlockTypes.blockTypes[block >> 16].neighborUpdated(x, y, z, block);
    }
    public static void updateHeightmap(int x, int newY, int z) {
        Region2D region2D = getRegion2D(packRegionPos(x>>regionBits, 0, z>>regionBits));
        int rlX = x%regionSize, rlZ = z%regionSize;
        int packed = (rlX * regionSize) + rlZ;
        for (int y = Earth.SKY_LEVEL-1; y >= Earth.GROUND_LEVEL; y--) {
            int block = getBlock(x, y, z);
            if (BlockTypes.blockTypes[block >> 16].obstructingHeightmap(block)) {;
                region2D.heights[packed] = (short) (y - Earth.GROUND_LEVEL);
                break;
            } else {
                setLight(x, y, z, new Light((byte) 0, (byte) 0, (byte) 0, (byte) LightHelper.maxSunlightLevel));
            }
        }
    }
    public static int getSurfaceHeight(double x, double z) {
        return getSurfaceHeight((int)x, (int)z);
    }
    public static int getSurfaceHeight(int x, int z) {
        Region2D region2D = getRegion2D(packRegionPos(x>>regionBits, 0, z>>regionBits));
        int rlX = x%regionSize, rlZ = z%regionSize;
        int packed = (rlX * regionSize) + rlZ;
        return region2D.heights[packed]+Earth.GROUND_LEVEL;
    }
    public static void updateLod(int x, int y, int z, boolean empty) {
//        int lodIdx = packLodPos(x >>lodBits, y >>lodBits, z >>lodBits);
//        int bitIdx = (x % lodSize) + (y % lodSize) * lodSize + (z % lodSize) * lodSize * lodSize;
//        long mask = 1L << bitIdx;
//        if (empty) {lods[lodIdx] &= ~mask;} else {lods[lodIdx] |= mask;}
    }
    public static void updateRegion(int cX, int cY, int cZ, boolean empty) {
//        int regionIdx = packRegionPos(cX >>regionBits, cY >>regionBits, cZ >>regionBits);
//        int bitIdx = (cX % regionSizeChunks) + (cY % regionSizeChunks) * regionSizeChunks + (cZ % regionSizeChunks) * regionSizeChunks * regionSizeChunks;
//        long mask = 1L << bitIdx;
//        if (empty) {regions[regionIdx] &= ~mask;} else {regions[regionIdx] |= mask;}
    }

    public static final ArrayDeque<Entity> entitiesAddQueue = new ArrayDeque<>();
    public static final List<Effect> effects = new ArrayList<>();
    public static final List<Entity> entities = new ArrayList<>(); //never add to this, add to the queue instead.
    public static final List<Entity> entitiesComplex = new ArrayList<>(); //never add to this, add to the queue instead.
    public static void tick() {
        for (int i = 0; i < entities.size(); i++) {
            if(entities.get(i).tick()) {entities.remove(i--);}
        }
        for (int i = 0; i < entitiesComplex.size(); i++) {
            if(entitiesComplex.get(i).tick()) {entitiesComplex.remove(i--);}
        }
        while (!entitiesAddQueue.isEmpty()) {
            Entity entity = entitiesAddQueue.poll();
            if (entity.type instanceof ComplexEntityType) {
                entitiesComplex.add(entity);
            } else {
                entities.add(entity);
            }
        }
        for (int i = 0; i < effects.size(); i++) {
            if (effects.get(i).tick()) {effects.remove(i--);}
        }
    }

    public static List<Entity> getEntities(Vector3d pos, float range, boolean requireVulnerable) {
        List<Entity> nearbyEntities = new ArrayList<>();
        for (int i = 0; i < entities.size(); i++) {
            Entity entity = entities.get(i);
            if ((entity.type.vulnerable || !requireVulnerable) && entity.pos.distance(pos) <= range) {
                nearbyEntities.add(entity);
            }
        }
        for (int i = 0; i < entitiesComplex.size(); i++) {
            Entity entity = entitiesComplex.get(i);
            if ((entity.type.vulnerable || !requireVulnerable) && entity.pos.distance(pos) <= range) {
                nearbyEntities.add(entity);
            }
        }
        nearbyEntities.sort(Comparator.comparingDouble(entity -> pos.distanceSquared(entity.pos)));
        return nearbyEntities;
    }
}
