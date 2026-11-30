package org.conspiracraft.world.types;

import de.articdive.jnoise.generators.noise_parameters.simplex_variants.Simplex2DVariant;
import de.articdive.jnoise.generators.noise_parameters.simplex_variants.Simplex3DVariant;
import de.articdive.jnoise.generators.noise_parameters.simplex_variants.Simplex4DVariant;
import de.articdive.jnoise.modules.octavation.fractal_functions.FractalFunction;
import de.articdive.jnoise.pipeline.JNoise;
import org.conspiracraft.Main;
import org.conspiracraft.blocks.types.BlockTypes;
import org.conspiracraft.effects.Effect;
import org.conspiracraft.effects.Lightning;
import org.conspiracraft.space.Planet;
import org.conspiracraft.space.StarSystem;
import org.conspiracraft.utils.Utils;
import org.conspiracraft.world.*;
import org.conspiracraft.world.shapes.Blob;
import org.conspiracraft.world.shapes.CoveredBlob;
import org.conspiracraft.world.shapes.Disc;
import org.conspiracraft.world.shapes.Pond;
import org.conspiracraft.world.trees.*;
import org.joml.*;

import java.io.IOException;
import java.lang.Math;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.*;

import static org.conspiracraft.world.Biomes.getBadlandsBands;
import static org.conspiracraft.world.World.*;
import static org.conspiracraft.world.World.setBlockWorldgen;

public class Earth extends WorldType {
    public static class EarthSpace extends WorldType {
        @Override
        public Path getWorldPath() {return Path.of(Main.mainFolder+"world0/earth_space");}
        public Planet parent = StarSystem.planets[4];
        @Override
        public Planet getPlanet(){return parent;}
    }
    public EarthSpace space = new EarthSpace();
    @Override
    public WorldType space() {
        return space;
    }
    private final float latitude = (float) Math.toRadians(67.f);
    @Override
    public float getLatitude() {return latitude;}
    @Override
    public Planet getPlanet(){return StarSystem.planets[4];}
    @Override
    public float gravity() {return 0.1f;}
    @Override
    public Path getWorldPath() {return Path.of(Main.mainFolder+"world0/earth");}
    @Override
    public Vector4f getSkylight() {
        nearestLightning.set(-100000);
        for (Effect effect : effects) {
            if (effect instanceof Lightning lightning) {
                Vector3d lightningPos = lightning.pos;
                if (Main.player.pos.distance(lightningPos) <= Main.player.pos.distance(nearestLightning)) {
                    nearestLightning.set(lightningPos);
                }
            }
        }
        if (nearestLightning.x() >= 0) {
            skylightMul.set(1.f, 0.95f, 0.0f, 0);
            return new Vector4f((float) nearestLightning.x(), (float) nearestLightning.y(), (float) nearestLightning.z(), 4);
        }
        Vector4f skylight = new Vector4f(StarSystem.relativePos, 1);
        float starDist = getPlanet().pos.distance(StarSystem.pos);
        float sunniness = 1+Math.max(-1, (Math.min(0, StarSystem.relativePos.y())/(0.001f*starDist))/500);
        if (sunniness <= 0) {
            skylightMul.set(0);
            float mostProminent = 0.f;
            Vector3f pos = new Vector3f(skylight.x(), skylight.y(), skylight.z());
//            for (Planet planet : StarSystem.planets) {
//                float dist = planet.rotatedPos.distance(new Vector3f(Main.player.pos));
//                if (dist > 0.f && planet.rotatedPos.y() > 0 && planet != getPlanet()) {
//                    float prominence = (float) ((planet.scale/dist)*Utils.gradient((int) planet.rotatedPos.y(), 0, (int) (dist*0.1f), 5, 0));
////                    if (prominence > mostProminent) {
////                        mostProminent = prominence; pos.set(planet.rotatedPos);
////                        skylightMul.set(planet.sourceColor.x()*prominence, planet.sourceColor.y()*prominence, planet.sourceColor.z()*prominence, planet.sourceColor.w()*prominence);
////                    }
//                    if (prominence > mostProminent) {mostProminent = prominence; pos.set(planet.rotatedPos);}
//                    skylightMul.add(planet.sourceColor.x()*prominence, planet.sourceColor.y()*prominence, planet.sourceColor.z()*prominence, planet.sourceColor.w()*prominence);
//                }
//                for (Planet moon : planet.moons) {
//                    dist = moon.rotatedPos.distance(new Vector3f(Main.player.pos));
//                    if (dist > 0.f && moon.rotatedPos.y() > 0) {
//                        float prominence = (float) ((moon.scale/dist)*(Utils.gradient((int) moon.rotatedPos.y(), 0, (int) (dist*0.1f), 5, 0)));
////                        if (prominence > mostProminent) {
////                            mostProminent = prominence; pos.set(moon.rotatedPos);
////                            skylightMul.set(moon.sourceColor.x()*prominence, moon.sourceColor.y()*prominence, moon.sourceColor.z()*prominence, moon.sourceColor.w()*prominence);
////                        }
//                        if (prominence > mostProminent) {mostProminent = prominence; pos.set(moon.rotatedPos);}
//                        skylightMul.add(moon.sourceColor.x()*prominence, moon.sourceColor.y()*prominence, moon.sourceColor.z()*prominence, moon.sourceColor.w()*prominence);
//                    }
//                }
//            }
//            float rgbDiv = Math.max(skylightMul.x(), Math.max(skylightMul.y(), skylightMul.z()));
////            if (rgbDiv > 1) {
//                skylightMul.set(skylightMul.x() / rgbDiv, skylightMul.y() / rgbDiv, skylightMul.z() / rgbDiv, 0.99f);//skylightMul.w());
////            }
//            //skylightMul.set(Utils.mix(skylightMul.x(), 1, sunniness), Utils.mix(skylightMul.y(), 1, sunniness), Utils.mix(skylightMul.z(), 1, sunniness), sunniness);
//            return new Vector4f(pos.x(), Math.max(Math.max(Math.abs(pos.x()), Math.abs(pos.z()))/4, pos.y()), pos.z(), 0.99f);//Math.min(0.99f, mostProminent > 0.f ? Math.max(0.5f, mostProminent) : 0.f));
            for (Planet planet : StarSystem.planets) {
                float dist = planet.rotatedPos.distance(new Vector3f(Main.player.pos));
                if (dist > 0.f && planet.rotatedPos.y() > 0 && planet != getPlanet()) {
                    float prominence = (float) ((planet.scale/dist)*Utils.gradient((int) planet.rotatedPos.y(), 0, (int) (dist*0.1f), 5, 0));
                    if (prominence > mostProminent) {mostProminent = prominence; pos.set(planet.rotatedPos);}
                }
                for (Planet moon : planet.moons) {
                    dist = moon.rotatedPos.distance(new Vector3f(Main.player.pos));
                    if (dist > 0.f && moon.rotatedPos.y() > 0) {
                        float prominence = (float) ((moon.scale/dist)*(Utils.gradient((int) moon.rotatedPos.y(), 0, (int) (dist*0.1f), 5, 0)));
                        if (prominence > mostProminent) {mostProminent = prominence; pos.set(moon.rotatedPos);}
                    }
                }
            }
            skylightMul.set(0.925f, 0.9f, 1, 0.5f);
            return new Vector4f(pos.x(), Math.max(starDist*0.2f, pos.y()), pos.z(), 0.99f);
        } else {
            skylightMul.set(1);
            return new Vector4f(skylight.x(), Math.max(starDist*0.2f, skylight.y()), skylight.z(), skylight.w());
        }
    }
    @Override
    public float getFogginess() {return 1.f;}
    @Override
    public Vector4f getAtmosphereColor() {return new Vector4f(0.36f, 0.54f, 1.2f, 1.f);}
    @Override
    public Vector4f getNightAtmosphereColor() {return new Vector4f(0.48f, 0.3f, 1.2f, 1.f);}
    @Override
    public Vector4f getSunsetAtmosphereColor() {return new Vector4f(1, 0.65f, 0.25f, 1.f);}
    @Override
    public Vector4f getDeepSunsetAtmosphereColor() {return new Vector4f(1, 0.3f, 0.25f, 1.f);}
    @Override
    public int getSeason() {return 0;};
    @Override
    public void tick() {}
    public static final int[][] generationOffsets = createGenerationOffsets();
    public static int[][] createGenerationOffsets() {
        ArrayList<Vector3i>[] positions = new ArrayList[wgThreads];
        for (int i = 0; i < positions.length; i++) {positions[i] = new ArrayList<>();}
        int intsPerThread = 0;
        int thread = 0;
        for (int rX = -halfSizeRegions+1; rX < halfSizeRegions; rX++) {
            for (int rY = -quarterHeightRegions+1; rY < quarterHeightRegions; rY++) {
                for (int rZ = -halfSizeRegions+1; rZ < halfSizeRegions; rZ++) {
                    if (thread >= wgThreads) {thread = 0;}
                    if (thread == 0) {intsPerThread+=3;}
                    positions[thread++].add(new Vector3i(rX, rY, rZ));
                }
            }
        }
        int[][] offsets = new int[wgThreads][intsPerThread];
        for (int t = 0; t < wgThreads; t++) {
            ArrayList<Vector3i> list = positions[t];
            list.sort(Comparator.comparingInt(v -> v.x * v.x + v.y * v.y + v.z * v.z));
            int i = 0;
            for (Vector3i pos : list) {
                offsets[t][i++] = pos.x();
                offsets[t][i++] = pos.y();
                offsets[t][i++] = pos.z();
            }
        }
        return offsets;
    }
    public static int prevPlayerRX = -1, prevPlayerRY = -1, prevPlayerRZ = -1;
    public static final int[] generationIdxs = new int[wgThreads];
    public static final int GROUND_LEVEL = 500736, SEA_LEVEL = GROUND_LEVEL+95, SKY_LEVEL = GROUND_LEVEL+512;
    public static final int GROUND_LEVEL_C = GROUND_LEVEL>>chunkBits, SEA_LEVEL_C = SEA_LEVEL>>chunkBits, SKY_LEVEL_C = SKY_LEVEL>>chunkBits;
    public static final int GROUND_LEVEL_R = GROUND_LEVEL>>regionBits, SEA_LEVEL_R = SEA_LEVEL>>regionBits, SKY_LEVEL_R = SKY_LEVEL>>regionBits;
    @Override
    public void tickWorldgen() {
        int playerRX = (int)(Main.player.pos.x()/regionSize), playerRY = (int)(Main.player.pos.y()/regionSize), playerRZ = (int)(Main.player.pos.z()/regionSize);
        if (wgPool == null) {wgPool = Executors.newFixedThreadPool(wgThreads); Arrays.fill(wgFutures, CompletableFuture.completedFuture(null));}
        //if (((ThreadPoolExecutor)World.wgPool).getActiveCount() > 0) {return;}
        if (prevPlayerRX != playerRX || prevPlayerRY != playerRY || prevPlayerRZ != playerRZ) {
            prevPlayerRX = playerRX; prevPlayerRY = playerRY; prevPlayerRZ = playerRZ;
            wgResetPending = true;
            //unloadChunks(prevPlayerRX*regionSizeChunksL, playerRX*regionSizeChunksL, prevPlayerRY*regionSizeChunksL, playerRY*regionSizeChunksL, prevPlayerRZ*regionSizeChunksL, playerRZ*regionSizeChunksL);
        }
        if (wgResetPending) {
            for (Future<?> future : wgFutures) {
                if (!future.isDone()) {
                    return;
                }
            }
            Arrays.fill(generationIdxs, 0);
            wgResetPending = false;
        }
        for (int thread = 0; thread < wgThreads; thread++) {
            int t = thread;
            if (wgFutures[t].isDone()) {
                wgFutures[t] = wgPool.submit(() -> {
                    try {
                        generateRegion(t, playerRX, playerRY, playerRZ);
                    } catch (Throwable e) {
                        e.printStackTrace();
                    }
                });
            }
        }
        //pool.shutdown();
    }
    public static final int MID = 500000, HOT = MID-1000, COLD = MID+1000, TEMP_RANGE = 2000;
    private void generateRegion(int t, int playerRX, int playerRY, int playerRZ) throws IOException {
        if (generationIdxs[t] >= generationOffsets[t].length-3) {return;}
        final java.util.Random rand = new java.util.Random(seed + t);
        int rX = generationOffsets[t][generationIdxs[t]++] + playerRX, rYStart = generationOffsets[t][generationIdxs[t]++] + playerRY, rZ = generationOffsets[t][generationIdxs[t]++] + playerRZ;
        int rYEnd = rYStart;
        boolean crust = false;
        Region2D region2D = null;
        if (rYStart >= GROUND_LEVEL_R && rYStart < SKY_LEVEL_R) {
            if (rYStart != GROUND_LEVEL_R) {return;} //ensure column doesnt generate multiple times
            rYEnd = SKY_LEVEL_R - 1;
            crust = true;
            Region2D oldRegion2D = getRegion2D(World.wrapRegionPos(rX, 0, rZ));
            if (oldRegion2D != null) {oldRegion2D.unload();}
            long r2DPos = packRegionPos(rX, 0, rZ);
            region2D = getRegion2D(r2DPos);
            if (region2D == null) {
                region2D = new Region2D(r2DPos);
                putRegion2D(r2DPos, region2D);
            }
        }
        for (int rY = rYStart; rY <= rYEnd; rY++) {
            Region oldRegion = getRegion(World.wrapRegionPos(rX, rY, rZ));
            if (oldRegion != null) {oldRegion.unload();}
            long cRP = World.packRegionPos(rX, rY, rZ);
            Region region = getRegion(cRP);
            if (region == null) {
                region = new Region(cRP);
                if (region.load(World.worldType.getWorldPath() + "/")) {
                    region.generated = true;
                }
                putRegion(cRP, region);
            } else {return;}
        }
        Bounds bounds = new Bounds(rX * regionSize, (rX+1) * regionSize, rYStart * regionSize, (rYEnd+1) * regionSize, rZ * regionSize, (rZ+1) * regionSize);
        for (int rY = rYStart; rY <= rYEnd; rY++) {
            long cRP = World.packRegionPos(rX, rY, rZ);
            Region region = getRegion(cRP);
            if (!region.generated) {
                int cXStart = rX * regionSizeChunks, cYStart = rY * regionSizeChunks, cZStart = rZ * regionSizeChunks;
                int cXEnd = cXStart + regionSizeChunks, cYEnd = cYStart + regionSizeChunks, cZEnd = cZStart + regionSizeChunks;
                //generateUndergroundRegion(rand, region, cXStart, cXEnd, cYStart, cYEnd, cZStart, cZEnd, bounds);
                if (crust) {
                    generateCrustRegion(rand, region, region2D, cXStart, cXEnd, cYStart, cYEnd, cZStart, cZEnd, bounds);
                } else if (cYEnd <= GROUND_LEVEL_C) {
                    generateUndergroundRegion(rand, region, cXStart, cXEnd, cYStart, cYEnd, cZStart, cZEnd, bounds);
                }
            }
        }
        if (crust) {
            Arrays.fill(region2D.heights, (short)-1);
            for (int rY = SKY_LEVEL_R-1; rY >= GROUND_LEVEL_R; rY--) {
                long cRP = packRegionPos(rX, rY, rZ);
                Region region = getRegion(cRP);
                if (!region.generated) {
                    for (int cX = 0; cX < regionSizeChunks; cX++) {
                        for (int cZ = 0; cZ < regionSizeChunks; cZ++) {
                            for (int cY = regionSizeChunks - 1; cY >= 0; cY--) {
                                int cP = Region.packLocalPos(cX, cY, cZ);
                                Chunk chunk = region.getChunk(cP);
                                int firstBlock = chunk.getBlock(0);
                                if (chunk.blockPalette.size() > 1 || BlockTypes.blockTypes[firstBlock >> 16].obstructingHeightmap(firstBlock)) { //skip chunk if theres only one type of block in it and that block cant obstruct heightmaps
                                    for (int x = 0; x < chunkSize; x++) {
                                        for (int z = 0; z < chunkSize; z++) {
                                            int rlX = x + (cX * chunkSize), rlZ = z + (cZ * chunkSize);
                                            int packed = (rlX * regionSize) + rlZ;
                                            if (region2D.heights[packed] == -1) {
                                                for (int y = chunkSize - 1; y >= 0; y--) {
                                                    int block = chunk.getBlock(Chunk.packLocalPos(x, y, z));
                                                    if (BlockTypes.blockTypes[block >> 16].obstructingHeightmap(block)) {
                                                        Vector3i globalPos = new Vector3i(x + (cX * chunkSize) + (rX * regionSize), y + (cY * chunkSize) + (rY * regionSize), z + (cZ * chunkSize) + (rZ * regionSize));
                                                        region2D.heights[packed] = (short) (globalPos.y() - GROUND_LEVEL);
                                                        break;
                                                    } else {
                                                        chunk.setLight(x, y, z, (byte) 0, (byte) 0, (byte) 0, (byte) LightHelper.maxSunlightLevel);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    chunk.lightPalette.set(0, LightHelper.fullSunlight);
                                }
                            }
                        }
                    }
                }
            }
            for (int x = rX*regionSize; x < (rX*regionSize)+regionSize; x++) {
                for (int z = rZ*regionSize; z < (rZ*regionSize)+regionSize; z++) {
                    int height = region2D.heights[Region2D.packLocalPos(x%regionSize, z%regionSize)];
                    if (height > 0) {
                        int gY = height+Earth.GROUND_LEVEL;
                        Vector3i globalPos = new Vector3i(x, gY+1, z);
                        int nBlock1 = getBlock(globalPos.x() + 1, globalPos.y(), globalPos.z()), nBlock2 = getBlock(globalPos.x(), globalPos.y(), globalPos.z() + 1), nBlock3 = getBlock(globalPos.x() - 1, globalPos.y(), globalPos.z()), nBlock4 = getBlock(globalPos.x(), globalPos.y(), globalPos.z() - 1);
                        if ((getLight(globalPos.x() + 1, globalPos.y(), globalPos.z()).s() == 0 && !BlockTypes.blockTypes[nBlock1 >> 16].blocksLight(nBlock1)) ||
                                (getLight(globalPos.x(), globalPos.y(), globalPos.z() + 1).s() == 0 && !BlockTypes.blockTypes[nBlock2 >> 16].blocksLight(nBlock2)) ||
                                (getLight(globalPos.x() - 1, globalPos.y(), globalPos.z()).s() == 0 && !BlockTypes.blockTypes[nBlock3 >> 16].blocksLight(nBlock3)) ||
                                (getLight(globalPos.x(), globalPos.y(), globalPos.z() - 1).s() == 0 && !BlockTypes.blockTypes[nBlock4 >> 16].blocksLight(nBlock4))) {
                            LightHelper.queueLightUpdate(LightHelper.lightQueueWG, globalPos);
                        }
                    }
                }
            }
        }
        int cXStart = rX * regionSizeChunks, cYStart = rYStart * regionSizeChunks, cZStart = rZ * regionSizeChunks;
        int cXEnd = cXStart + regionSizeChunks, cYEnd = (rYEnd*regionSizeChunks) + regionSizeChunks, cZEnd = cZStart + regionSizeChunks;
        for (int cX = cXStart; cX < cXEnd; cX++) {
            for (int cZ = cZStart; cZ < cZEnd; cZ++) {
                for (int cY = cYStart; cY < cYEnd; cY++) {
                    long cP = packChunkPos(cX, cY, cZ);
                    if (updateSet.add(cP)) {
                        updateQueue.addLast(cP);
                    }
                }
            }
        }
        for (int rY = rYStart; rY <= rYEnd; rY++) {
            long cRP = World.packRegionPos(rX, rY, rZ);
            Region region = getRegion(cRP);
            if (region != null) {
                region.setGenerated();
            }
        }
    }
    public static double getTerrace(double noise, double pow) {
        return ((Math.ceil(noise*0.01f))*100)+(Math.pow((noise*0.01f)%1, pow)*100);
    }
    public static double getTerraceSmall(double noise) {
        return ((Math.ceil(noise*0.5f))*2)+(Math.pow((noise*0.5f)%1, 4)*2);
    }
    public void generateCrustRegion(java.util.Random rand, Region region, Region2D region2D, int cXStart, int cXEnd, int cYStart, int cYEnd, int cZStart, int cZEnd, Bounds bounds) {
        RegionNoises regionNoises = new RegionNoises(regionSize);
        byte[] biomes = new byte[regionSize * regionSize];
        generateNoises(cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
        generateHeightAndBiomes(cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
        if (generateSurface(rand, bounds, cXStart, cXEnd, cYStart, cYEnd, cZStart, cZEnd, region, region2D, biomes, regionNoises)) {
            generateFeatures(rand, bounds, cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
            //generateFeaturesOld(rand, bounds, cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
            generateCover(rand, bounds, cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
        }
    }
    public void generateUndergroundRegion(java.util.Random rand, Region region, int cXStart, int cXEnd, int cYStart, int cYEnd, int cZStart, int cZEnd, Bounds bounds) {
        for (int cX = cXStart; cX < cXEnd; cX++) {
            for (int cZ = cZStart; cZ < cZEnd; cZ++) {
                for (int cY = cYStart; cY < cYEnd; cY++) {
                    int cP = Region.packLocalPos(cX%regionSizeChunks, cY%regionSizeChunks, cZ%regionSizeChunks);
                    Chunk chunk = region.getChunk(cP);
                    chunk.blockPalette.set(0, Chunk.packInts(BlockTypes.STONE.id, 0));
                    chunk.lightPalette.set(0, 0);
                    //chunk.lods = Chunk.fullLods.clone();
//                    for (int lX = 0; lX < chunkSize; lX++) {
//                        int x = (cX * chunkSize) + lX;
//                        for (int lZ = 0; lZ < chunkSize; lZ++) {
//                            int z = (cZ * chunkSize) + lZ;
//                            double foliageNoise = noisePipeline.evaluateNoise(x / 275.d, z / 275.d);
//                            for (int lY = 0; lY < chunkSize; lY++) {
//                                int y = (cY * chunkSize) + lY;
//                                //int caveY = (int)(y+(spikeNoise*Utils.gradient(y, GROUND_LEVEL, GROUND_LEVEL-24, 10, 0)));
//                                double caveNoise = CavernNoise.sample(x*4, y, z*4);//Math.abs(SimplexNoise.noise(x / 500.f, caveY / 500.f, z / 500.f));
//                                if (caveNoise > 0.5f) {} else { //if (Main.player.creative) {Main.player.creative = false; Main.player.pos.set(x, y, z);}
//                                    chunk.setBlock(lX, lY, lZ, caveNoise > 0.2f ? BlockTypes.MARBLE.id : BlockTypes.STONE.id, 0);
//                                    float materialChance = rand.nextFloat();
//                                    if (rand.nextFloat()*0.2f > foliageNoise+0.05f || rand.nextFloat() < 0.00034f) {
//                                        if (materialChance < 0.975f) {
//                                            CoveredBlob.generate(bounds, x, y, z, BlockTypes.DIRT.id, 0, BlockTypes.PORECAP.id, 0, (int) (2 + (rand.nextFloat() * 5)), 0.2f);
//                                        } else {
//                                            Blob.generate(bounds, x, y, z, materialChance < 0.985f ? BlockTypes.FLINT.id : BlockTypes.MARBLE.id, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                        }
//                                    } else if (materialChance < 0.0001f) {
//                                        chunk.setBlock(lX, lY, lZ, BlockTypes.KYANITE.id, 0);
//                                    }
//                                }
//                            }
//                        }
//                    }
                }
            }
        }
    }
    public static JNoise noisePipeline = JNoise.newBuilder().fastSimplex(3301, Simplex2DVariant.IMPROVE_X, Simplex3DVariant.IMPROVE_XY, Simplex4DVariant.IMPROVE_XYZ_IMPROVE_XZ)
            .octavate(4,1,1.25f, FractalFunction.RIDGED_MULTI,false).build();
    public static JNoise whitenoisePipeline = JNoise.newBuilder().white(3301).build();
    public static JNoise detailNoisePipeline = JNoise.newBuilder().fastSimplex(135131, Simplex2DVariant.IMPROVE_X, Simplex3DVariant.IMPROVE_XY, Simplex4DVariant.IMPROVE_XYZ_IMPROVE_XZ)
            .octavate(4,1,1.25f, FractalFunction.RIDGED_MULTI,false).build();

    public static void generateNoises(int cXStart, int cXEnd, int cZStart, int cZEnd, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
        for (int x = cXStart * chunkSize; x < cXEnd * chunkSize; x++) {
            for (int z = cZStart * chunkSize; z < cZEnd * chunkSize; z ++) {
                int rlX = x - (cXStart * chunkSize), rlZ = z - (cZStart * chunkSize);
                int packed = (rlX * regionSize) + rlZ;

                regionNoises.continents()[packed] = SimplexNoise.noise(x / 15000.f, z / 15000.f);
                regionNoises.vegetation()[packed] = SimplexNoise.noise(x / 725.f, z / 725.f);
                regionNoises.dunes()[packed] = noisePipeline.evaluateNoise(x / 525.d, z / 525.d);
                regionNoises.detail()[packed] = SimplexNoise.noise(z / 50.f, x / 50.f);
                regionNoises.plains()[packed] = SimplexNoise.noise(x / 100.f, z / 100.f);
                regionNoises.hills()[packed] = SimplexNoise.noise(z / 600.f, x / 600.f);
                regionNoises.whiteNoise()[packed] = whitenoisePipeline.evaluateNoise(x, z);
                regionNoises.ridges()[packed] = noisePipeline.evaluateNoise(x / 1250.d, z / 1250.d);
                regionNoises.geographic()[packed] = SimplexNoise.noise(x / 1666.f, z / 1666.f);
                regionNoises.biome()[packed] = SimplexNoise.noise(x / 1200.f, z / 1200.f);
            }
        }
    }
    public static void generateHeightAndBiomes(int cXStart, int cXEnd, int cZStart, int cZEnd, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
        for (int x = cXStart * chunkSize; x < cXEnd * chunkSize; x++) {
            for (int z = cZStart * chunkSize; z < cZEnd * chunkSize; z++) {
                int rlX = x - (cXStart * chunkSize), rlZ = z - (cZStart * chunkSize);
                int packed = (rlX * regionSize) + rlZ;
                double detailNoise = regionNoises.detail()[packed];
                double plainsNoise = regionNoises.plains()[packed];
                double continentsNoise = regionNoises.continents()[packed];
                double continents = Math.abs((continentsNoise*0.985f)+(plainsNoise*0.005f));
                double beachiness = Math.min(1, 13*(Math.clamp(continents, 0.1, 1.0)-0.1f));
                continents += Math.abs(detailNoise*0.005f);
                double oceans = 4 * (0.25f - Math.min(0.25f, continents));
                double tempX = (plainsNoise*50)+x;
                double temperature = tempX < HOT ? Utils.gradient(tempX, HOT-TEMP_RANGE, HOT, 0.1f, 1.f) : (tempX < MID ? 0.1f : (tempX > COLD ? -1 : -0.1f));//regionNoises.temperature()[packed];
                double geographicNoise = regionNoises.geographic()[packed];
                double desertness = ((Math.clamp(temperature, 0.25f, 0.35f) - 0.3f) * 20);
                double dunesNoise = regionNoises.dunes()[packed];
                double hillsNoise = regionNoises.hills()[packed];
                double ridgesNoise = regionNoises.ridges()[packed];
                double base = Utils.mix(100+plainsNoise+detailNoise, 8, oceans);
                double ridges = (128*(1+desertness))*Math.max(0, Utils.mix(Math.pow(ridgesNoise, 3+(desertness*2)), 0, Math.clamp((geographicNoise-0.34f)*50, 0, 1)));
                base += ridges;
                double hilliness = (geographicNoise+0.34f)*-50;
                double coastalness = Utils.mix(oceans, 1-beachiness, Math.clamp((geographicNoise+0.5f)*-2, 0, 1));
                double hillCutouts = (Math.min(1, coastalness*50)*0.175f*detailNoise);
                double hills = Math.max(0, (32*Utils.mix(Math.abs(hillsNoise), hillsNoise*0.5f, Math.clamp(hilliness, 0, 1)))-Math.max(0, 500*(coastalness-hillCutouts)));
                base += hills;
                double continentalTerraceOffset = (detailNoise*Math.max(0.5f, plainsNoise)*2)+278;
                double prevBase = base;
                base += Utils.mix(0, Math.max(0, getTerrace((Math.clamp((geographicNoise+0.7f)*0.589, 0, 1)*170)+continentalTerraceOffset, Math.max(2, 180*Math.max(Math.pow(Math.max(-geographicNoise, 0.f), 10), 0.2f*((1-ridgesNoise)-0.5f))))-continentalTerraceOffset-30), Math.clamp((continents-0.125f)*(16+Math.max(0, 200*plainsNoise)), 0, 1));
                base = Math.max(base, (getTerraceSmall(base+detailNoise)-detailNoise)*Math.clamp(base*0.125f, 0, 1));
                double continentalTerrace = base-prevBase;
                double dunes = Utils.mix(((4 + (45 * dunesNoise)) * desertness)+108, 0, oceans);
                double badlands = Utils.mix(((112 + (80 * Math.clamp((hillsNoise - Math.abs(dunesNoise*0.5f) - 0.34f - Math.max(0, continentalTerrace*0.01f))*10, 0, 1))) * desertness)-Math.max(0, 0.5f*(dunes-110)), 0, oceans);
                boolean isBadlands = badlands > base && badlands > dunes;
                base = Math.max(badlands, base);
                boolean isDune = dunes > base;
                base = Math.max(dunes, base);
                double beaches = (96+(Math.max(-1, 1+(2*detailNoise))))*beachiness;
                boolean isBeach = beaches > base;
                base = Math.max(beaches, base);
                double biomeNoise = regionNoises.biome()[packed];;
                int elevation = (int) Math.max(GROUND_LEVEL + 6, GROUND_LEVEL+base);
                region2D.heights[packed] = (short) Math.clamp(elevation - GROUND_LEVEL, 0, halfHeight-1);
                Biome temperate = (biomeNoise < -0.5f ? Biomes.TEMPERATE_FOREST : biomeNoise < -0.25f ? Biomes.TEMPERATE_WOODS : Biomes.TEMPERATE);
                Biome biome = isBadlands ? Biomes.BADLANDS : !isDune && ridges+(10*detailNoise) > 30 ? Biomes.STONY_RIDGE : !isDune && ridges-(5*detailNoise) > 24 ? Biomes.GRAVELLY_HILL : isBeach ? Biomes.BEACH : isDune || (geographicNoise < -0.9f && desertness > 0.015f) ? ((dunesNoise*0.06f)+continents <= 0.3f ? Biomes.PALMY_PLAINS : Biomes.DESERT) : (temperature > 0.1f ? (biomeNoise > 0.f ? Biomes.RAINFOREST : temperate) : (temperature > 0 ? temperate : (temperature < -0.1f ? Biomes.SNOWY_TAIGA : (biomeNoise > 0.f ? Biomes.TAIGA : Biomes.CHERRY_GROVE))));
                biomes[packed] = biome.id();
            }
        }
    }
    public static boolean generateSurface(java.util.Random rand, Bounds bounds, int cXStart, int cXEnd, int cYStart, int cYEnd, int cZStart, int cZEnd, Region region, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
        boolean continueGenerating = false;
        for (int cX = cXStart; cX < cXEnd; cX++) {
            for (int cZ = cZStart; cZ < cZEnd; cZ++) {
                int minElevation = Short.MAX_VALUE, maxElevation = SEA_LEVEL-GROUND_LEVEL;
                for (int lX = 0; lX < chunkSize; lX++) {
                    for (int lZ = 0; lZ < chunkSize; lZ++) {
                        int x = (cX * chunkSize) + lX, z = (cZ * chunkSize) + lZ;
                        int rlX = (x - (cXStart * chunkSize)), rlZ = (z - (cZStart * chunkSize));
                        int packed = (rlX * regionSize) + rlZ;
                        int elevation = region2D.heights[packed];
                        minElevation = Math.min(elevation, minElevation);
                        maxElevation = Math.max(elevation, maxElevation);
                    }
                }
                for (int cY = cYStart; cY < cYEnd; cY++) {
                    int cP = Region.packLocalPos(cX%regionSizeChunks, cY%regionSizeChunks, cZ%regionSizeChunks);
                    Chunk chunk = region.getChunk(cP);
                    if (cY*chunkSize > maxElevation+GROUND_LEVEL) {continue;} else if (((cY+1)*chunkSize) < minElevation+GROUND_LEVEL) {
                        chunk.blockPalette.set(0, Chunk.packInts(BlockTypes.STONE.id, 0));
                        chunk.lightPalette.set(0, 0);
                        //chunk.lods = Chunk.fullLods.clone();
                        continue;
                    }
                    continueGenerating = true;
                    for (int lX = 0; lX < chunkSize; lX++) {
                        for (int lZ = 0; lZ < chunkSize; lZ++) {
                            int x = (cX * chunkSize) + lX, z = (cZ * chunkSize) + lZ;
                            int rlX = (x - (cXStart * chunkSize)), rlZ = (z - (cZStart * chunkSize));
                            int packed = (rlX * regionSize) + rlZ;
                            int elevation = region2D.heights[packed]+GROUND_LEVEL;
//                            double continentsNoise = Math.abs(regionNoises.continents()[packed]);
//                            double dunesNoise = regionNoises.dunes()[packed];
//                            double hillCracks = ((Math.max(0.25f, dunesNoise) - 0.25f)) * Math.min(1.f, 100 * (0.15f - Math.min(0.15f, continentsNoise)));
                            double hillsNoise = regionNoises.hills()[packed];// - hillCracks;//-(dunesNoise*0.2f);
                            byte biomeId = biomes[packed];
                            Biome biome = Biomes.biomes[biomeId];
//                            int topType = elevation <= SEA_LEVEL ? BlockTypes.WET_SAND.id : (elevation <= SEA_LEVEL + 3 || biomeId == Biomes.DESERT.id ? BlockTypes.SAND.id : (hillCracks > 0.02f && hillsNoise > 0.02f ? BlockTypes.STONE.id : (biomeId == Biomes.SNOWY_TAIGA.id ? BlockTypes.SNOW.id : BlockTypes.GRASS.id)));
//                            int midType = topType == BlockTypes.GRASS.id || topType == BlockTypes.SNOW.id ? BlockTypes.DIRT.id : (topType == BlockTypes.STONE.id ? BlockTypes.STONE.id : BlockTypes.SANDSTONE.id);
//                            int topDepth = topType == BlockTypes.GRASS.id ? 1 : (topType == BlockTypes.SNOW.id ? 3 : 7);
                            if (SEA_LEVEL < ((cY + 1) * chunkSize) && SEA_LEVEL >= (cY * chunkSize) && SEA_LEVEL > elevation) {
                                chunk.setFluid(lX, SEA_LEVEL % chunkSize, lZ, BlockTypes.WATER.id, 13);
                                //chunk.setBlock(lX, SEA_LEVEL % chunkSize, lZ, BlockTypes.ICE.id, 0);
                                //chunk.setBlock(lX, SEA_LEVEL % chunkSize, lZ, (lX%8) < 2 ? BlockTypes.BLUE_STAINED_GLASS.id : (lX%8) < 4 ? BlockTypes.RED_STAINED_GLASS.id : (lX%8) < 6 ? BlockTypes.LIME_STAINED_GLASS.id : BlockTypes.MAGENTA_STAINED_GLASS.id, 0);
                            }
                            int localYOffset = cY * chunkSize;
                            int startY = Math.min(((cY + 1) * chunkSize) - 1, SEA_LEVEL - 1) - localYOffset;
                            int endY = Math.max(elevation + 1, cY * chunkSize) - localYOffset;
                            for (int lY = startY; lY >= endY; lY--) {
                                chunk.setFluid(lX, lY, lZ, BlockTypes.WATER.id, 15);
                            }
                            if (biome == Biomes.BADLANDS) {
                                double plainsNoise = regionNoises.plains()[packed];
                                startY = Math.min(((cY + 1) * chunkSize) - 1, elevation);
                                endY = Math.max(cY * chunkSize, GROUND_LEVEL);
                                for (int y = startY; y >= endY; y--) {
                                    chunk.setBlock(lX, y-(cY * chunkSize), lZ, getBadlandsBands((int) (y+(((24*plainsNoise+y))%8)), (int) (3+Math.abs(hillsNoise*3))), 0);
                                }
                            } else {
                                int topType = biome.surfaceBlockType();
                                int topSubtype = biome.surfaceBlockSubtype();
                                int midType = biome.subsurfaceBlockType();
                                int midSubtype = biome.subsurfaceBlockSubtype();
                                int groundType = biome.groundBlockType();
                                int groundSubtype = biome.groundBlockSubtype();
                                if (elevation <= SEA_LEVEL) {
                                    topType = BlockTypes.WET_SAND.id;
                                    topSubtype = 0;
                                    midType = BlockTypes.WET_SAND.id;
                                    midSubtype = 0;
                                    groundType = BlockTypes.SANDSTONE.id;
                                    groundSubtype = 0;
                                }
                                int surfaceDepth = biome.surfaceDepth();
                                int subsurfaceDepth = biome.subsurfaceDepth();
                                startY = Math.min(((cY + 1) * chunkSize) - 1, elevation) - localYOffset;
                                endY = Math.max(elevation + 1 - surfaceDepth, cY * chunkSize) - localYOffset;
                                for (int lY = startY; lY >= endY; lY--) {
                                    chunk.setBlock(lX, lY, lZ, topType, topSubtype);
                                }
                                startY = Math.min(((cY + 1) * chunkSize) - 1, elevation - surfaceDepth) - localYOffset;
                                endY = Math.max(elevation + 1 - subsurfaceDepth, cY * chunkSize) - localYOffset;
                                for (int lY = startY; lY >= endY; lY--) {
                                    chunk.setBlock(lX, lY, lZ, midType, midSubtype);
                                }
                                startY = Math.min(((cY + 1) * chunkSize) - 1, elevation - subsurfaceDepth) - localYOffset;
                                endY = Math.max(cY * chunkSize, GROUND_LEVEL) - localYOffset;
                                for (int lY = startY; lY >= endY; lY--) {
                                    chunk.setBlock(lX, lY, lZ, groundType, groundSubtype);
                                }
                            }
                            if (elevation < SKY_LEVEL && elevation >= GROUND_LEVEL) {
                                region2D.heights[packed] = (short) (elevation - GROUND_LEVEL);
                            }
                        }
                    }
                }
            }
        }
        return continueGenerating;
    }
    public static void generateFeatures(java.util.Random rand, Bounds bounds, int cXStart, int cXEnd, int cZStart, int cZEnd, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
        for (int cX = cXStart; cX < cXEnd; cX++) {
            for (int cZ = cZStart; cZ < cZEnd; cZ++) {
                for (int lX = 0; lX < chunkSize; lX++) {
                    for (int lZ = 0; lZ < chunkSize; lZ++) {
                        int x = (cX * chunkSize) + lX, z = (cZ * chunkSize) + lZ;
                        int packed = ((x - (cXStart * chunkSize)) * regionSize) + (z - (cZStart * chunkSize));
                        int surface = GROUND_LEVEL + region2D.heights[packed];
                        if (surface >= GROUND_LEVEL && surface < SKY_LEVEL) {
                            byte biome = biomes[packed];
                            double detailNoise = regionNoises.detail()[packed];
                            double absDetailNoise = Math.abs(detailNoise);
                            double vegetationNoise = regionNoises.vegetation()[packed];
                            double foliageNoise = Math.abs(regionNoises.plains()[packed]);
                            double foliageChance = Math.abs(regionNoises.whiteNoise()[packed]);
                            int blockIn = getBlockWorldgen(x, surface+1, z);
                            int fluidIn = getFluidWorldgen(x, surface+1, z);
                            int blockOn = getBlockWorldgen(x, surface, z);
                            if (blockOn >> 16 == BlockTypes.GRASS.id || blockOn >> 16 == BlockTypes.PODZOL.id || blockOn >> 16 == BlockTypes.SNOW.id) {
                                if (biome == Biomes.SNOWY_TAIGA.id()) {
                                    if (foliageChance < foliageNoise * 0.05f * vegetationNoise) {
                                        int maxHeight = rand.nextInt(19) + 5;
                                        if (PineTree.generate(rand, bounds, x, surface + 1, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance < 0.00003f) {
                                        int maxHeight = rand.nextInt(6) + 12;
                                        if (SpruceTree.generate(rand, bounds, x, surface + 1, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99995f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.HYDRAMGEA_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.9999f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    }
                                } else if (biome == Biomes.TAIGA.id()) {
                                    if (foliageChance < foliageNoise * 0.05f * vegetationNoise) {
                                        int maxHeight = rand.nextInt(6) + 12;
                                        if (SpruceTree.generate(rand, bounds, x, surface + 1, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance < 0.00003f) {
                                        int maxHeight = rand.nextInt(19) + 5;
                                        if (PineTree.generate(rand, bounds, x, surface + 1, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99995f) {
                                        int maxHeight = rand.nextInt(10, 16);
                                        int radius = rand.nextInt(12, 16);
                                        if (RoseTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.ROSE_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.9999f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    }
                                } else if (biome == Biomes.CHERRY_GROVE.id()) {
                                    if (foliageChance < foliageNoise * 0.002f) {
                                        int maxHeight = rand.nextInt(13, 16);
                                        int radius = rand.nextInt(9, 12);
                                        int count = rand.nextInt(2, 3);
                                        if (CherryTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.CHERRY_LOG.id, 0, BlockTypes.CHERRY_LEAVES.id, 0, count, 4, 2.f)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (25 + (10*rand.nextFloat())), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance < 0.0022f) {
                                        int maxHeight = rand.nextInt(8, 11);
                                        int radius = rand.nextInt(6, 8);
                                        int leavesHeight = maxHeight/3;
                                        int count = rand.nextInt(1, 2);
                                        if (WillowTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, leavesHeight, BlockTypes.WILLOW_LOG.id, 0, BlockTypes.WILLOW_LEAVES.id, 0, count)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (3 + (rand.nextFloat()*3)), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99995f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.HYDRAMGEA_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.9999f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(2, 4);
                                        if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DANDELION_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99985f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    }
                                } else if (biome == Biomes.TEMPERATE.id()) {
                                    if (foliageChance > 0.99999f) {
                                        int maxHeight = rand.nextInt(13, 16);
                                        int radius = rand.nextInt(9, 12);
                                        int count = rand.nextInt(2, 3);
                                        if (OakTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0, count, 4, 2.f)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (25 + (10*rand.nextFloat())), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99995f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(6, 8);
                                        if (BirchTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.BIRCH_LOG.id, 0, BlockTypes.BIRCH_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance < foliageNoise * 0.0015f * vegetationNoise) {
                                        int maxHeight = rand.nextInt(4, 10);
                                        int radius = rand.nextInt(6, 8);
                                        if (SmallOakTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance < Math.max(0.001f, foliageNoise * 0.006f * vegetationNoise)) {
                                        float variant = rand.nextFloat();
                                        if (variant < 0.34f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(2, 4);
                                            if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DANDELION_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else if (variant < 0.67f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(4, 6);
                                            if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.HYDRAMGEA_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else if (variant < 0.85f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(4, 6);
                                            if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(5, 7);
                                            if (LilyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.LILY_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        }
                                    } else if (foliageChance < Math.max(0.001f, foliageNoise * 0.03f * vegetationNoise) || foliageChance > 0.9999f) {
                                        int maxHeight = rand.nextInt(10, 16);
                                        int radius = rand.nextInt(12, 16);
                                        if (RoseTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.ROSE_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.9995f) {
                                        int radius = rand.nextInt(8, 15);
                                        Pond.generate(rand, bounds, x, surface, z, BlockTypes.WATER.id, 13, radius, new int[]{BlockTypes.GRASS.id, BlockTypes.DIRT.id}, true);
                                    }
                                } else if (biome == Biomes.TEMPERATE_WOODS.id()) {
                                    if (foliageChance > 0.9998f) {
                                        int maxHeight = rand.nextInt(10, 13);
                                        int radius = rand.nextInt(9, 12);
                                        if (SmallOakTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (10 + (10*rand.nextFloat())), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance < Math.max(0.001f, foliageNoise * 0.001f * vegetationNoise)) {
                                        float variant = rand.nextFloat();
                                        if (variant < 0.34f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(2, 4);
                                            if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DANDELION_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else if (variant < 0.67f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(4, 6);
                                            if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.HYDRAMGEA_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else if (variant < 0.85f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(4, 6);
                                            if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(5, 7);
                                            if (LilyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.LILY_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        }
                                    } else if (foliageChance > 0.995f) {
                                        int maxHeight = rand.nextInt(4, 10);
                                        int radius = rand.nextInt(6, 8);
                                        if (SmallOakTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.9942f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(6, 8);
                                        if (BirchTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.BIRCH_LOG.id, 0, BlockTypes.BIRCH_LEAVES.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    }
                                } else if (biome == Biomes.TEMPERATE_FOREST.id()) {
                                    if (foliageChance > 0.99f) {
                                        int maxHeight = rand.nextInt(13, 16);
                                        int radius = rand.nextInt(9, 12);
                                        int count = rand.nextInt(2, 3);
                                        if (OakTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0, count, 4, 2.f)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (25 + (10*rand.nextFloat())), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance < Math.max(0.001f, foliageNoise * 0.0005f * vegetationNoise)) {
                                        float variant = rand.nextFloat();
                                        if (variant < 0.34f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(2, 4);
                                            if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DANDELION_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else if (variant < 0.67f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(4, 6);
                                            if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.HYDRAMGEA_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else if (variant < 0.85f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(4, 6);
                                            if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(5, 7);
                                            if (LilyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.LILY_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        }
                                    } else if (foliageChance > 0.989f) {
                                        if (foliageNoise < 0.2f) {
                                            int maxHeight = rand.nextInt(10, 16);
                                            int radius = rand.nextInt(12, 16);
                                            if (RoseTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.ROSE_PETALS.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else if (foliageChance > 0.995f) {
                                            int maxHeight = rand.nextInt(6, 10);
                                            int radius = rand.nextInt(6, 8);
                                            if (BirchTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.BIRCH_LOG.id, 0, BlockTypes.BIRCH_LEAVES.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        } else {
                                            int maxHeight = rand.nextInt(4, 10);
                                            int radius = rand.nextInt(6, 8);
                                            if (SmallOakTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0)) {
                                                Disc.generate(bounds, x, surface, z, BlockTypes.PODZOL.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                            }
                                        }
                                    } else if (foliageChance > 0.985f) {
                                        int radius = rand.nextInt(8, 15);
                                        Pond.generate(rand, bounds, x, surface, z, BlockTypes.WATER.id, 13, radius, new int[]{BlockTypes.GRASS.id, BlockTypes.DIRT.id}, true);
                                    }
                                } else if (biome == Biomes.RAINFOREST.id()) {
                                    if (foliageChance < 0.0034f) {
                                        Disc.generate(bounds, x, surface + 1, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)), 2);
                                    } else if (foliageChance < 0.0075f) {
                                        int maxHeight = rand.nextInt(15, 28);
                                        int radius = rand.nextInt(5, 8);
                                        int leavesHeight = 4;
                                        int branchChance = 3;
                                        if (RainforestTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, leavesHeight, BlockTypes.MAHOGANY_LOG.id, 0, BlockTypes.MAHOGANY_LEAVES.id, 0, branchChance)) {
                                            Disc.generate(bounds, x, surface + 1, z, BlockTypes.MUD.id, 0, (int) (40 + ((rand.nextFloat() + 1) * 10)), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99995f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.HYDRAMGEA_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.9999f) {
                                        int maxHeight = rand.nextInt(10, 16);
                                        int radius = rand.nextInt(12, 16);
                                        if (RoseTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.ROSE_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99985f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(2, 4);
                                        if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DANDELION_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.9998f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99975f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(5, 7);
                                        if (LilyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.LILY_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    }
                                }
                            } else if (fluidIn >> 16 == BlockTypes.WATER.id) {
                                if (surface < SEA_LEVEL-25) {
                                    if (foliageChance < 0.001f) {
                                        Disc.generate(bounds, x, surface, z, BlockTypes.MUD.id, 0, (int) (40 + ((rand.nextFloat() + 1) * 10)), 2, new int[]{BlockTypes.WET_SAND.id});
                                    } else if (foliageChance < 0.003f) {
                                        Blob.generate(bounds, x, surface + rand.nextInt((int) Math.max(1, (SEA_LEVEL - surface) * 0.25f)), z, BlockTypes.MARBLE.id, 0, (int) (10 + ((rand.nextFloat() + 1) * 30)), true);
                                    } else if (foliageChance < 0.0034f) {
                                        CoveredBlob.generate(bounds, x, surface, z, BlockTypes.MAGMA.id, 0, BlockTypes.MAGMA.id, 0, rand.nextInt(2, 5), 0.f, true);
                                    }
                                }
                            } else if (blockOn >> 16 == BlockTypes.WET_SAND.id) {
                                if (biome == Biomes.DESERT.id()) {
                                    if (foliageChance + 0.02f < foliageNoise * 0.05f * vegetationNoise || foliageChance > 0.998f) {
                                        PalmTree.generate(rand, bounds, x, surface + 1, z, rand.nextInt(3, 22), 25, 0, 27, 0);
                                    }
                                } else if (biome == Biomes.BEACH.id()) {
                                    if (foliageChance > 0.998f) {
                                        PalmTree.generate(rand, bounds, x, surface + 1, z, rand.nextInt(8, 22), 25, 0, 27, 0);
                                    }
                                }
                            } else if (blockOn >> 16 == BlockTypes.SAND.id) {
                                if (biome == Biomes.DESERT.id()) {
                                    if (foliageChance + 0.02f < foliageNoise * 0.05f * vegetationNoise || foliageChance > 0.99998f) {
                                        if (PalmTree.generate(rand, bounds, x, surface + 1, z, rand.nextInt(2, 5), 25, 0, 27, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.ORANGE_SAND.id, 0, (int) (4 + (rand.nextFloat() * 15)), 2, new int[]{BlockTypes.SAND.id});
                                        }
                                    }
                                } else if (biome == Biomes.BEACH.id()) {
                                    if (foliageChance > 0.99998f) {
                                        if (PalmTree.generate(rand, bounds, x, surface + 1, z, rand.nextInt(3, 22), 25, 0, 27, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.ORANGE_SAND.id, 0, (int) (4 + (rand.nextFloat() * 15)), 2, new int[]{BlockTypes.SAND.id});
                                        }
                                    }
                                }
                            } else if (blockOn >> 16 == BlockTypes.ORANGE_SAND.id) {
                                if (biome == Biomes.PALMY_PLAINS.id()) {
                                    if (absDetailNoise > 0.7f) {
                                        int height = (int) (surface+Math.max(0, 24*(absDetailNoise-0.7f)));
                                        for (int y = surface; y <= height; y++) {
                                            setBlockWorldgen(x, y, z, BlockTypes.ORANGE_SANDSTONE.id, 0);
                                        }
                                    } else if (absDetailNoise > 0.2f) {
                                        setBlockWorldgen(x, surface, z, BlockTypes.GRASS.id, 3);
                                    } else {
                                        setBlockWorldgen(x, surface, z, 0, 0);
                                    }
                                    if (foliageChance < foliageNoise * 0.05f * vegetationNoise || foliageChance > 0.99996f) {
                                        if (PalmTree.generate(rand, bounds, x, surface + 1, z, rand.nextInt(8, 22), 25, 0, 27, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.GRASS.id, 3, (int) (4 + (rand.nextFloat()*15)), 2, new int[]{BlockTypes.ORANGE_SAND.id, BlockTypes.SAND.id});
                                        }
                                    } else if (foliageChance+0.02f < foliageNoise * 0.015f * (1-vegetationNoise) || foliageChance > 0.99965f) {
                                        if (PalmTree.generate(rand, bounds, x, surface + 1, z, rand.nextInt(2, 5), 25, 0, 27, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.GRASS.id, 3, (int) (4 + (rand.nextFloat()*15)), 2, new int[]{BlockTypes.ORANGE_SAND.id, BlockTypes.SAND.id});
                                        }
                                    } else if (foliageChance > 0.9996f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(5, 7);
                                        if (LilyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.LILY_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99955f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(4, 6);
                                        if (DaisyTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DAISY_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    } else if (foliageChance > 0.99952f) {
                                        int maxHeight = rand.nextInt(6, 10);
                                        int radius = rand.nextInt(2, 4);
                                        if (HydrangeaTree.generate(rand, bounds, x, surface + 1, z, maxHeight, radius, BlockTypes.STEM.id, 0, BlockTypes.DANDELION_PETALS.id, 0)) {
                                            Disc.generate(bounds, x, surface, z, BlockTypes.DRY_MUD.id, 0, (int) (2 + rand.nextFloat()), 2, new int[]{BlockTypes.GRASS.id});
                                        }
                                    }
                                }
                            } else if (blockOn >> 16 == BlockTypes.MAGMA.id) {
                                if (absDetailNoise > 0.7f) {
                                    int height = (int) (surface+Math.max(0, 24*(absDetailNoise-0.7f)));
                                    for (int y = surface-3; y <= height; y++) {
                                        setBlockWorldgen(x, y, z, BlockTypes.FLINT.id, 0);
                                    }
                                } else if (absDetailNoise > 0.2f) {
                                    for (int y = surface-3; y <= surface; y++) {
                                        setBlockWorldgen(x, y, z, BlockTypes.OBSIDIAN_DUST.id, 0);
                                    }
                                } else {
                                    setBlockWorldgen(x, surface, z, 0, 0);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    public static void generateCover(java.util.Random rand, Bounds bounds, int cXStart, int cXEnd, int cZStart, int cZEnd, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
        for (int cX = cXStart; cX < cXEnd; cX++) {
            for (int cZ = cZStart; cZ < cZEnd; cZ++) {
                for (int lX = 0; lX < chunkSize; lX++) {
                    for (int lZ = 0; lZ < chunkSize; lZ++) {
                        int x = (cX * chunkSize) + lX, z = (cZ * chunkSize) + lZ;
                        int packed = ((x - (cXStart * chunkSize)) * regionSize) + (z - (cZStart * chunkSize));
                        int surface = GROUND_LEVEL + region2D.heights[packed];
                        if (surface >= GROUND_LEVEL && surface < SKY_LEVEL) {
                            double foliageNoise = Math.abs(regionNoises.plains()[packed]);
                            double foliageChance = Math.abs(regionNoises.whiteNoise()[packed]);
                            int blockOn = getBlockWorldgen(x, surface, z);
                            int blockIn = getBlockWorldgen(x, surface + 1, z);
                            if (blockIn >> 16 == 0) {
                                if (blockOn >> 16 == BlockTypes.GRASS.id || blockOn >> 16 == BlockTypes.PODZOL.id) {
                                    if (foliageChance < 0.367f) {
                                        int type;
                                        if ((blockOn & 0xFFFF) == 3) {
                                            type = foliageNoise < 0.1f ? BlockTypes.HYDRANGEA.id : (foliageChance < 0.02f ? BlockTypes.DAISY.id : (foliageChance < 0.132f ? BlockTypes.LILY.id : BlockTypes.TALL_GRASS.id));
                                        } else if ((blockOn & 0xFFFF) == 1) {
                                            type = foliageNoise < 0.16f ? BlockTypes.ROSE.id : (foliageChance < 0.01f ? BlockTypes.DANDELION.id : BlockTypes.TALL_GRASS.id);
                                        } else {
                                            type = foliageNoise < 0.03f ? BlockTypes.ROSE.id : (foliageChance < 0.006f ? BlockTypes.HYDRANGEA.id : (foliageChance < 0.1f ? BlockTypes.DANDELION.id : BlockTypes.TALL_GRASS.id));
                                        }
                                        setBlockWorldgen(x, surface + 1, z, type, (type == BlockTypes.TALL_GRASS.id ? ((blockOn & 0xFFFF) * 4) : 0) + rand.nextInt(4));
                                    }
                                } else if (blockOn >> 16 == BlockTypes.SAND.id) {
                                    if (foliageChance < foliageNoise * 0.002f) {
                                        int height = surface + rand.nextInt(5) + 2;
                                        for (int y = surface + 1; y <= height; y++) {
                                            setBlockWorldgen(x, y, z, BlockTypes.CACTUS.id, 0);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    @Override
    public void generate() throws InterruptedException {
        generating = true;
    }
}
