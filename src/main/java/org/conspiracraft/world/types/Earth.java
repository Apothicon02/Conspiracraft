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
import org.conspiracraft.utils.CavernNoise;
import org.conspiracraft.utils.Utils;
import org.conspiracraft.world.*;
import org.conspiracraft.world.shapes.Blob;
import org.conspiracraft.world.shapes.CoveredBlob;
import org.conspiracraft.world.shapes.Disc;
import org.conspiracraft.world.shapes.Pond;
import org.conspiracraft.world.trees.*;
import org.joml.*;
import org.lwjgl.system.MemoryStack;

import java.io.IOException;
import java.lang.Math;
import java.lang.Runtime;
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
    public static int prevPlayerRX = -1, prevPlayerRY = -1, prevPlayerRZ = -1;
    public static final int GROUND_LEVEL = 0, SEA_FLOOR_LEVEL = GROUND_LEVEL+127, SEA_LEVEL = GROUND_LEVEL+255, SKY_LEVEL = GROUND_LEVEL+640;
    public static final int GROUND_LEVEL_C = GROUND_LEVEL>>chunkBits, SEA_FLOOR_LEVEL_C = SEA_FLOOR_LEVEL>>chunkBits, SEA_LEVEL_C = SEA_LEVEL>>chunkBits, SKY_LEVEL_C = SKY_LEVEL>>chunkBits;
    public static final int GROUND_LEVEL_R = GROUND_LEVEL>>regionBits, SEA_FLOOR_LEVEL_R = SEA_FLOOR_LEVEL>>regionBits, SEA_LEVEL_R = SEA_LEVEL>>regionBits, SKY_LEVEL_R = SKY_LEVEL>>regionBits;
    public static final int MID = 500000, HOT = MID-1000, COLD = MID+1000, TEMP_RANGE = 2000;
    private void generateRegion(int t, int rX, int rZ) throws IOException {
        final java.util.Random rand = new java.util.Random(seed + t);
        int rYStart = 0;
        int rYEnd = 0;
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
        //generateNoises(cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
        generateHeightAndBiomes(cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
        if (generateSurface(rand, bounds, cXStart, cXEnd, cYStart, cYEnd, cZStart, cZEnd, region, region2D, biomes, regionNoises)) {
            generateFeatures(rand, bounds, cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
            //generateFeaturesOld(rand, bounds, cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
            //generateCover(rand, bounds, cXStart, cXEnd, cZStart, cZEnd, region2D, biomes, regionNoises);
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

//    public static void generateNoises(int cXStart, int cXEnd, int cZStart, int cZEnd, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
//        for (int x = cXStart * chunkSize; x < cXEnd * chunkSize; x++) {
//            for (int z = cZStart * chunkSize; z < cZEnd * chunkSize; z ++) {
//                int rlX = x - (cXStart * chunkSize), rlZ = z - (cZStart * chunkSize);
//                int packed = (rlX * regionSize) + rlZ;
//
//                regionNoises.continents()[packed] = SimplexNoise.noise(x / 15000.f, z / 15000.f);
//                regionNoises.vegetation()[packed] = SimplexNoise.noise(x / 725.f, z / 725.f);
//                regionNoises.dunes()[packed] = noisePipeline.evaluateNoise(x / 525.d, z / 525.d);
//                regionNoises.detail()[packed] = SimplexNoise.noise(z / 50.f, x / 50.f);
//                regionNoises.plains()[packed] = SimplexNoise.noise(x / 100.f, z / 100.f);
//                regionNoises.hills()[packed] = SimplexNoise.noise(z / 600.f, x / 600.f);
//                regionNoises.whiteNoise()[packed] = whitenoisePipeline.evaluateNoise(x, z);
//                regionNoises.ridges()[packed] = noisePipeline.evaluateNoise(x / 1250.d, z / 1250.d);
//                regionNoises.geographic()[packed] = SimplexNoise.noise(x / 1666.f, z / 1666.f);
//                regionNoises.biome()[packed] = SimplexNoise.noise(x / 1200.f, z / 1200.f);
//            }
//        }
//    }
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
    public static void generateFeaturesOld(java.util.Random rand, Bounds bounds, int cXStart, int cXEnd, int cZStart, int cZEnd, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
        for (int cX = cXStart; cX < cXEnd; cX++) {
            for (int cZ = cZStart; cZ < cZEnd; cZ++) {
                for (int lX = 0; lX < chunkSize; lX++) {
                    for (int lZ = 0; lZ < chunkSize; lZ++) {
                        int x = (cX * chunkSize) + lX, z = (cZ * chunkSize) + lZ;
                        int packed = ((x - (cXStart * chunkSize)) * regionSize) + (z - (cZStart * chunkSize));
                        int surface = GROUND_LEVEL + region2D.heights[packed];
                        if (surface >= GROUND_LEVEL && surface < SKY_LEVEL) {
                            double foliageNoise = regionNoises.plains()[packed];
                            double foliageChance = Math.abs(regionNoises.whiteNoise()[packed]);
                            int blockOn = getBlockWorldgen(x, surface, z);
                            if (blockOn >> 16 == BlockTypes.GRASS.id || blockOn >> 16 == BlockTypes.SNOW.id) {
                                if (foliageChance < 0.05f*foliageNoise && lX >= 2 && lZ >= 2 && lX < chunkSize-2 && lZ < chunkSize-2) {
                                    int maxHeight = rand.nextInt(5, 8);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight+1, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight+1, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight+1, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight+1, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight+1, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z-1, BlockTypes.OAK_LEAVES.id, 0);

                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-1, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z-2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z+2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-1, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-1, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z+2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z-2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z+2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z-2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z+2, BlockTypes.OAK_LEAVES.id, 0);

                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z-2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-2, z, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z+2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-2, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z+1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-2, z-1, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z+2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z-2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z+2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z-2, BlockTypes.OAK_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z-2, BlockTypes.OAK_LEAVES.id, 0);
                                    for (int y = surface+1; y < surface+1+maxHeight; y++) {
                                        World.setBlockWorldgen(bounds, x, y, z, BlockTypes.OAK_LOG.id, 0);
                                    }
                                } else if (foliageChance < 0.058f*foliageNoise && lX >= 2 && lZ >= 2 && lX < chunkSize-2 && lZ < chunkSize-2) {
                                    int maxHeight = rand.nextInt(9, 12);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight+1, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight+1, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight+1, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight+1, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight+1, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z-1, BlockTypes.BIRCH_LEAVES.id, 0);

                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-1, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z-2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-1, z+2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-1, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-1, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z+2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z-2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-1, z+2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-1, z-2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-1, z+2, BlockTypes.BIRCH_LEAVES.id, 0);

                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z-2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-2, z, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x, surface+maxHeight-2, z+2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-2, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z+1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+2, surface+maxHeight-2, z-1, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z+2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z-2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-1, surface+maxHeight-2, z+2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x+1, surface+maxHeight-2, z-2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    World.setBlockWorldgen(bounds, x-2, surface+maxHeight-2, z-2, BlockTypes.BIRCH_LEAVES.id, 0);
                                    for (int y = surface+1; y < surface+1+maxHeight; y++) {
                                        World.setBlockWorldgen(bounds, x, y, z, BlockTypes.BIRCH_LOG.id, 0);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
//    public static void generateCover(java.util.Random rand, Bounds bounds, int cXStart, int cXEnd, int cZStart, int cZEnd, Region2D region2D, byte[] biomes, RegionNoises regionNoises) {
//        for (int cX = cXStart; cX < cXEnd; cX++) {
//            for (int cZ = cZStart; cZ < cZEnd; cZ++) {
//                for (int lX = 0; lX < chunkSize; lX++) {
//                    for (int lZ = 0; lZ < chunkSize; lZ++) {
//                        int x = (cX * chunkSize) + lX, z = (cZ * chunkSize) + lZ;
//                        int packed = ((x - (cXStart * chunkSize)) * regionSize) + (z - (cZStart * chunkSize));
//                        int surface = GROUND_LEVEL + region2D.heights[packed];
//                        if (surface >= GROUND_LEVEL && surface < SKY_LEVEL) {
//                            double foliageNoise = Math.abs(regionNoises.plains()[packed]);
//                            double foliageChance = Math.abs(regionNoises.whiteNoise()[packed]);
//                            int blockOn = getBlockWorldgen(x, surface, z);
//                            int blockIn = getBlockWorldgen(x, surface + 1, z);
//                            if (blockIn >> 16 == 0) {
//                                if (blockOn >> 16 == BlockTypes.GRASS.id || blockOn >> 16 == BlockTypes.PODZOL.id) {
//                                    if (foliageChance < 0.367f) {
//                                        int type;
//                                        if ((blockOn & 0xFFFF) == 3) {
//                                            type = foliageNoise < 0.1f ? BlockTypes.HYDRANGEA.id : (foliageChance < 0.02f ? BlockTypes.DAISY.id : (foliageChance < 0.132f ? BlockTypes.LILY.id : BlockTypes.TALL_GRASS.id));
//                                        } else if ((blockOn & 0xFFFF) == 1) {
//                                            type = foliageNoise < 0.16f ? BlockTypes.ROSE.id : (foliageChance < 0.01f ? BlockTypes.DANDELION.id : BlockTypes.TALL_GRASS.id);
//                                        } else {
//                                            type = foliageNoise < 0.03f ? BlockTypes.ROSE.id : (foliageChance < 0.006f ? BlockTypes.HYDRANGEA.id : (foliageChance < 0.1f ? BlockTypes.DANDELION.id : BlockTypes.TALL_GRASS.id));
//                                        }
//                                        setBlockWorldgen(x, surface + 1, z, type, (type == BlockTypes.TALL_GRASS.id ? ((blockOn & 0xFFFF) * 4) : 0) + rand.nextInt(4));
//                                    }
//                                } else if (blockOn >> 16 == BlockTypes.SAND.id) {
//                                    if (foliageChance < foliageNoise * 0.002f) {
//                                        int height = surface + rand.nextInt(5) + 2;
//                                        for (int y = surface + 1; y <= height; y++) {
//                                            setBlockWorldgen(x, y, z, BlockTypes.CACTUS.id, 0);
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }

    public static boolean fillLake(int x, int y, int z, Lake lake) {
        int packedPos = packPos(x, z);
        if (lake.pos.distance(x, y, z) > 300) {
            return false;
        }
        if (!lake.visited.get(packedPos)) {
            lake.visited.set(packedPos,  true);
            if (oldHeightmap[packPos(x + 1, z)] < y) {if (!fillLake(x + 1, y, z, lake)) {return false;}}
            if (oldHeightmap[packPos(x - 1, z)] < y) {if (!fillLake(x - 1, y, z, lake)) {return false;}}
            if (oldHeightmap[packPos(x, z + 1)] < y) {if (!fillLake(x, y, z + 1, lake)) {return false;}}
            if (oldHeightmap[packPos(x, z - 1)] < y) {if (!fillLake(x, y, z - 1, lake)) {return false;}}
        }
        return true;
    }

    public void initRegions(int t, int rX, int rZ) {
        long r2DPos = packRegionPos(rX, 0, rZ);
        Region2D region2D = new Region2D(r2DPos);
        putRegion2D(r2DPos, region2D);
        for (int rY = 0; rY < heightRegions; rY++) {
            long cRP = packRegionPos(rX, rY, rZ);
            Region region = new Region(cRP);
            if (rY <= SEA_FLOOR_LEVEL_R) {
                for (Chunk chunk : region.chunks) {
                    chunk.blockPalette.set(0, Chunk.packInts(BlockTypes.BASALT.id, 0));
                }
                region.setGenerated();
            }
            putRegion(cRP, region);
        }
    }
    public void generateNoises(int t, int rX, int rZ) {
        long r2DPos = packRegionPos(rX, 0, rZ);
        Region2D region2D = World.getRegion2D(r2DPos);
        int cXStart = rX * regionSizeChunks, cZStart = rZ * regionSizeChunks;
        int cXEnd = cXStart + regionSizeChunks, cZEnd = cZStart + regionSizeChunks;
        for (int x = cXStart * chunkSize; x < cXEnd * chunkSize; x++) {
            for (int z = cZStart * chunkSize; z < cZEnd * chunkSize; z ++) {
                int rlX = x - (cXStart * chunkSize), rlZ = z - (cZStart * chunkSize);
                int packed = (rlX * regionSize) + rlZ;

                region2D.noises.continents()[packed] = SimplexNoise.noise(x / 15000.f, z / 15000.f);
                region2D.noises.vegetation()[packed] = SimplexNoise.noise(x / 725.f, z / 725.f);
                region2D.noises.dunes()[packed] = noisePipeline.evaluateNoise(x / 525.d, z / 525.d);
                region2D.noises.detail()[packed] = SimplexNoise.noise(z / 50.f, x / 50.f);
                region2D.noises.plains()[packed] = SimplexNoise.noise(x / 100.f, z / 100.f);
                region2D.noises.hills()[packed] = SimplexNoise.noise(z / 600.f, x / 600.f);
                region2D.noises.whiteNoise()[packed] = whitenoisePipeline.evaluateNoise(x, z);
                region2D.noises.ridges()[packed] = noisePipeline.evaluateNoise(x / 1250.d, z / 1250.d);
                region2D.noises.geographic()[packed] = SimplexNoise.noise(x / 1666.f, z / 1666.f);
                region2D.noises.biome()[packed] = SimplexNoise.noise(x / 1200.f, z / 1200.f);
            }
        }
    }
    public void generateHeightsAndBiomes(int t, int rX, int rZ) {
        long r2DPos = packRegionPos(rX, 0, rZ);
        Region2D region2D = World.getRegion2D(r2DPos);
        int cXStart = rX * regionSizeChunks, cZStart = rZ * regionSizeChunks;
        int cXEnd = cXStart + regionSizeChunks, cZEnd = cZStart + regionSizeChunks;
        for (int x = cXStart * chunkSize; x < cXEnd * chunkSize; x++) {
            for (int z = cZStart * chunkSize; z < cZEnd * chunkSize; z ++) {
                int rlX = x - (cXStart * chunkSize), rlZ = z - (cZStart * chunkSize);
                int packed = (rlX * regionSize) + rlZ;

                region2D.heights[packed] = (short) (SEA_LEVEL+15+(region2D.noises.hills()[packed]*20)+(region2D.noises.plains()[packed]*10));
                double biomeNoise = region2D.noises.biome()[packed];
                double detailNoise = region2D.noises.detail()[packed];
                double ridges = region2D.noises.ridges()[packed];
                double geographicNoise = region2D.noises.geographic()[packed];
                double dunesNoise = region2D.noises.dunes()[packed];
                double continents = region2D.noises.continents()[packed];
                double temperature = 0.f;
                boolean isBadlands = false;
                boolean isDune = false;
                boolean isBeach = false;
                double desertness = 0.f;
                Biome temperate = (biomeNoise < -0.5f ? Biomes.TEMPERATE_FOREST : biomeNoise < -0.25f ? Biomes.TEMPERATE_WOODS : Biomes.TEMPERATE);
                Biome biome = isBadlands ? Biomes.BADLANDS : !isDune && ridges+(10*detailNoise) > 30 ? Biomes.STONY_RIDGE : !isDune && ridges-(5*detailNoise) > 24 ? Biomes.GRAVELLY_HILL : isBeach ? Biomes.BEACH : isDune || (geographicNoise < -0.9f && desertness > 0.015f) ? ((dunesNoise*0.06f)+continents <= 0.3f ? Biomes.PALMY_PLAINS : Biomes.DESERT) : (temperature > 0.1f ? (biomeNoise > 0.f ? Biomes.RAINFOREST : temperate) : (temperature > 0 ? temperate : (temperature < -0.1f ? Biomes.SNOWY_TAIGA : (biomeNoise > 0.f ? Biomes.TAIGA : Biomes.CHERRY_GROVE))));
                region2D.biomes[packed] = biome.id();
            }
        }
    }
    public static void generateFeatures(int t, int rX, int rZ) {
        final java.util.Random rand = new java.util.Random(seed + t);
        long r2DPos = packRegionPos(rX, 0, rZ);
        Region2D region2D = World.getRegion2D(r2DPos);
        Bounds bounds = new Bounds(0, size, 0, height, 0, size);
        for (int cX = 0; cX < regionSizeChunks; cX++) {
            for (int cZ = 0; cZ < regionSizeChunks; cZ++) {
                for (int lX = 0; lX < chunkSize; lX++) {
                    for (int lZ = 0; lZ < chunkSize; lZ++) {
                        int rlX = lX + (cX * chunkSize), rlZ = lZ + (cZ * chunkSize);
                        int packed = (rlX * regionSize) + rlZ;
                        short surface = region2D.heights[packed];
                        int x = rlX+(rX*regionSize), z = rlZ+(rZ*regionSize);

                        byte biome = region2D.biomes[packed];
                        double detailNoise = region2D.noises.detail()[packed];
                        double absDetailNoise = Math.abs(detailNoise);
                        double vegetationNoise = region2D.noises.vegetation()[packed];
                        double foliageNoise = Math.abs(region2D.noises.plains()[packed]);
                        double foliageChance = Math.abs(region2D.noises.whiteNoise()[packed]);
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
    public static void generateCover(int t, int rX, int rZ) {
        final java.util.Random rand = new java.util.Random(seed + t);
        long r2DPos = packRegionPos(rX, 0, rZ);
        Region2D region2D = World.getRegion2D(r2DPos);
        for (int cX = 0; cX < regionSizeChunks; cX++) {
            for (int cZ = 0; cZ < regionSizeChunks; cZ++) {
                for (int lX = 0; lX < chunkSize; lX++) {
                    for (int lZ = 0; lZ < chunkSize; lZ++) {
                        int rlX = lX + (cX * chunkSize), rlZ = lZ + (cZ * chunkSize);
                        int packed = (rlX * regionSize) + rlZ;
                        short surface = region2D.heights[packed];
                        int x = rlX+(rX*regionSize), z = rlZ+(rZ*regionSize);

                        double foliageNoise = Math.abs(region2D.noises.plains()[packed]);
                        double foliageChance = Math.abs(region2D.noises.whiteNoise()[packed]);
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
                            }
                        }
                    }
                }
            }
        }
    }
    public void generateSurface(int t, int rX, int rZ) {
        long r2DPos = packRegionPos(rX, 0, rZ);
        Region2D region2D = World.getRegion2D(r2DPos);
        for (int rY = 0; rY < heightRegions; rY++) {
            long cRP = packRegionPos(rX, rY, rZ);
            Region region = getRegion(cRP);
            for (int cX = 0; cX < regionSizeChunks; cX++) {
                for (int cZ = 0; cZ < regionSizeChunks; cZ++) {
                    for (int cY = regionSizeChunks - 1; cY >= 0; cY--) {
                        int cP = Region.packLocalPos(cX, cY, cZ);
                        Chunk chunk = region.getChunk(cP);
                        for (int lX = 0; lX < chunkSize; lX++) {
                            for (int lZ = 0; lZ < chunkSize; lZ++) {
                                int rlX = lX + (cX * chunkSize), rlZ = lZ + (cZ * chunkSize);
                                int packed = (rlX * regionSize) + rlZ;
                                short elevation = region2D.heights[packed];
//                                int endY = Math.max(elevation, (rY*regionSize)+(cY*chunkSize));
//                                int startY = Math.min(SEA_LEVEL, endY+chunkSize-1);
//                                for (int gY = startY; gY >= endY; gY--) {
//                                    chunk.setFluid(lX, gY%chunkSize, lZ, BlockTypes.WATER.id, gY == elevation ? 13 : 15);
//                                }
//                                endY = (rY*regionSize)+(cY*chunkSize);
//                                startY = Math.min(elevation, endY+chunkSize-1);
//                                int type = elevation > SEA_LEVEL+2 ? BlockTypes.DIRT.id : (elevation > SEA_LEVEL ? BlockTypes.SAND.id : BlockTypes.WET_SAND.id);
//                                for (int gY = startY; gY >= endY; gY--) {
//                                    chunk.setBlock(lX, gY%chunkSize, lZ, type, 0);
//                                }

                                double hillsNoise = region2D.noises.hills()[packed];// - hillCracks;//-(dunesNoise*0.2f);
                                byte biomeId = region2D.biomes[packed];
                                Biome biome = Biomes.biomes[biomeId];
//                                int topType = elevation <= SEA_LEVEL ? BlockTypes.WET_SAND.id : (elevation <= SEA_LEVEL + 3 || biomeId == Biomes.DESERT.id ? BlockTypes.SAND.id : (hillCracks > 0.02f && hillsNoise > 0.02f ? BlockTypes.STONE.id : (biomeId == Biomes.SNOWY_TAIGA.id ? BlockTypes.SNOW.id : BlockTypes.GRASS.id)));
//                                int midType = topType == BlockTypes.GRASS.id || topType == BlockTypes.SNOW.id ? BlockTypes.DIRT.id : (topType == BlockTypes.STONE.id ? BlockTypes.STONE.id : BlockTypes.SANDSTONE.id);
//                                int topDepth = topType == BlockTypes.GRASS.id ? 1 : (topType == BlockTypes.SNOW.id ? 3 : 7);
                                int localYOffset = (rY * regionSize)+(cY * chunkSize);
                                if (SEA_LEVEL < localYOffset + chunkSize && SEA_LEVEL >= (localYOffset) && SEA_LEVEL > elevation) {
                                    chunk.setFluid(lX, SEA_LEVEL % chunkSize, lZ, BlockTypes.WATER.id, 13);
                                    //chunk.setBlock(lX, SEA_LEVEL % chunkSize, lZ, BlockTypes.ICE.id, 0);
                                    //chunk.setBlock(lX, SEA_LEVEL % chunkSize, lZ, (lX%8) < 2 ? BlockTypes.BLUE_STAINED_GLASS.id : (lX%8) < 4 ? BlockTypes.RED_STAINED_GLASS.id : (lX%8) < 6 ? BlockTypes.LIME_STAINED_GLASS.id : BlockTypes.MAGENTA_STAINED_GLASS.id, 0);
                                }
                                int startY = Math.min(localYOffset + chunkSize - 1, SEA_LEVEL - 1) - localYOffset;
                                int endY = Math.max(elevation + 1, localYOffset) - localYOffset;
                                for (int lY = startY; lY >= endY; lY--) {
                                    chunk.setFluid(lX, lY, lZ, BlockTypes.WATER.id, 15);
                                }
                                if (biome == Biomes.BADLANDS) {
                                    double plainsNoise = region2D.noises.plains()[packed];
                                    startY = Math.min(localYOffset + chunkSize - 1, elevation);
                                    endY = Math.max(localYOffset, GROUND_LEVEL);
                                    for (int y = startY; y >= endY; y--) {
                                        chunk.setBlock(lX, y-(localYOffset), lZ, getBadlandsBands((int) (y+(((24*plainsNoise+y))%8)), (int) (3+Math.abs(hillsNoise*3))), 0);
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
                                    startY = Math.min(localYOffset + chunkSize - 1, elevation) - localYOffset;
                                    endY = Math.max(elevation + 1 - surfaceDepth, localYOffset) - localYOffset;
                                    for (int lY = startY; lY >= endY; lY--) {
                                        chunk.setBlock(lX, lY, lZ, topType, topSubtype);
                                    }
                                    startY = Math.min(localYOffset + chunkSize - 1, elevation - surfaceDepth) - localYOffset;
                                    endY = Math.max(elevation + 1 - subsurfaceDepth, localYOffset) - localYOffset;
                                    for (int lY = startY; lY >= endY; lY--) {
                                        chunk.setBlock(lX, lY, lZ, midType, midSubtype);
                                    }
                                    startY = Math.min(localYOffset + chunkSize - 1, elevation - subsurfaceDepth) - localYOffset;
                                    endY = Math.max(localYOffset, GROUND_LEVEL) - localYOffset;
                                    for (int lY = startY; lY >= endY; lY--) {
                                        chunk.setBlock(lX, lY, lZ, groundType, groundSubtype);
                                    }
                                }
//                                if (elevation < SKY_LEVEL && elevation >= GROUND_LEVEL) {
//                                    region2D.heights[packed] = (short) (elevation - GROUND_LEVEL);
//                                }
                            }
                        }
                    }
                }
            }
        }
    }
    public void initLighting(int t, int rX, int rZ) {
        long r2DPos = packRegionPos(rX, 0, rZ);
        Region2D region2D = World.getRegion2D(r2DPos);
        Arrays.fill(region2D.heights, (short)-1);
        for (int rY = SKY_LEVEL_R-1; rY > SEA_FLOOR_LEVEL_R; rY--) {
            long cRP = packRegionPos(rX, rY, rZ);
            Region region = getRegion(cRP);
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
        for (int x = rX*regionSize; x < (rX*regionSize)+regionSize; x++) {
            for (int z = rZ*regionSize; z < (rZ*regionSize)+regionSize; z++) {
                int height = region2D.heights[Region2D.packLocalPos(x%regionSize, z%regionSize)];
                if (height > 0) {
                    int gY = height+1;
                    int nBlock1 = getBlock(x + 1, gY, z), nBlock2 = getBlock(x, gY, z + 1), nBlock3 = getBlock(x - 1, gY, z), nBlock4 = getBlock(x, gY, z - 1);
                    if ((getLight(x + 1, gY, z).s() == 0 && !BlockTypes.blockTypes[nBlock1 >> 16].blocksLight(nBlock1)) ||
                            (getLight(x, gY, z + 1).s() == 0 && !BlockTypes.blockTypes[nBlock2 >> 16].blocksLight(nBlock2)) ||
                            (getLight(x - 1, gY, z).s() == 0 && !BlockTypes.blockTypes[nBlock3 >> 16].blocksLight(nBlock3)) ||
                            (getLight(x, gY, z - 1).s() == 0 && !BlockTypes.blockTypes[nBlock4 >> 16].blocksLight(nBlock4))) {
                        LightHelper.queueLightUpdate(LightHelper.lightQueueWG, new Vector3i(x, gY, z));
                    }
                }
            }
        }
    }
    public void finalizeRegions(int t, int rX, int rZ) {
        for (int rY = 0; rY < heightRegions; rY++) {
            Region2D region2D = getRegion2D(packRegionPos(rX, 0, rZ));
            region2D.noises = null;
            region2D.biomes = null;
            long cRP = packRegionPos(rX, rY, rZ);
            Region region = World.getRegion(cRP);
            if (!region.generated) {
                region.setGenerated();
            }
        }
    }

    @Override
    public void generate() throws InterruptedException, IOException {
        long startTime = System.currentTimeMillis();
        int threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        final int initInterval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * initInterval;
            final int endX = Math.min(startX + initInterval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        initRegions(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to init regions. \n");

        startTime = System.currentTimeMillis();
        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        pool = Executors.newFixedThreadPool(threads);
        final int noisesInterval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * noisesInterval;
            final int endX = Math.min(startX + noisesInterval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        generateNoises(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to generate noises. \n");

        startTime = System.currentTimeMillis();
        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        pool = Executors.newFixedThreadPool(threads);
        final int heightInterval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * heightInterval;
            final int endX = Math.min(startX + heightInterval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        generateHeightsAndBiomes(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to generate heights. \n");

        startTime = System.currentTimeMillis();
        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        pool = Executors.newFixedThreadPool(threads);
        final int surfaceInterval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * surfaceInterval;
            final int endX = Math.min(startX + surfaceInterval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        generateSurface(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to generate surface. \n");

        startTime = System.currentTimeMillis();
        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        pool = Executors.newFixedThreadPool(threads);
        final int featuresInterval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * featuresInterval;
            final int endX = Math.min(startX + featuresInterval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        generateFeatures(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to generate features. \n");

        startTime = System.currentTimeMillis();
        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        pool = Executors.newFixedThreadPool(threads);
        final int coverInterval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * coverInterval;
            final int endX = Math.min(startX + coverInterval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        generateCover(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to generate cover. \n");

        startTime = System.currentTimeMillis();
        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        pool = Executors.newFixedThreadPool(threads);
        final int lightingInterval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * lightingInterval;
            final int endX = Math.min(startX + lightingInterval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        initLighting(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to init lighting. \n");

        startTime = System.currentTimeMillis();
        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeRegions);
        pool = Executors.newFixedThreadPool(threads);
        final int interval = sizeRegions/threads;
        for (int thread = 0; thread < threads; thread++) {
            final int threadId = thread;
            final int startX = thread * interval;
            final int endX = Math.min(startX + interval, sizeRegions);
            pool.execute(() -> {
                for (int rX = startX; rX < endX; rX++) {
                    for (int rZ = 0; rZ < sizeRegions; rZ++) {
                        finalizeRegions(threadId, rX, rZ);
                    }
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
        System.out.print("Took "+String.format("%.2f", (System.currentTimeMillis()-startTime)/1000.f)+"s to finalize regions. \n");
//        for (int cX = 0; cX < 135; cX++) {
//            for (int cZ = 0; cZ < 175; cZ++) {
//                for (int cY = 0; cY < heightChunks; cY++) {
//                    long cP = packChunkPos(cX, cY, cZ);
//                    Chunk chunk = new Chunk(cP);
//                    boolean setAnything = false;
//                    for (int lX = 0; lX < chunkSize; lX++) {
//                        for (int lZ = 0; lZ < chunkSize; lZ++) {
//                            int x = (cX*chunkSize)+lX, z = (cZ*chunkSize)+lZ;
//                            int elevation = (int) (10 + (SimplexNoise.noise(x / 100.f, z / 100.f)*5) + Math.max(0, SimplexNoise.noise(x / 1000.f, z / 1000.f) * 125));
//                            for (int lY = 0; lY < chunkSize; lY++) {
//                                int y = (cY*chunkSize)+lY;
//                                if (y <= elevation) {
//                                    chunk.setBlock(lX, lY, lZ, BlockTypes.DIRT.id, 0);
//                                    setAnything = true;
//                                }
//                            }
//                        }
//                    }
//                    if (setAnything) {
//                        chunks.put(cP, chunk);
//                    }
//                }
//            }
//        }
//        long startTime = System.currentTimeMillis();
//        final byte[] biomes = new byte[size*size];
//        final short[] chunksMinElevations = new short[sizeChunks*sizeChunks];
//        final short[] chunksMaxElevations = new short[sizeChunks*sizeChunks];
//        final short[] lakesMaxElevations = new short[size*size];
//        final Queue<Lake> lakes = new ConcurrentLinkedQueue<>();
//        int threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeChunks);
//        ExecutorService pool = Executors.newFixedThreadPool(threads);
//        final int heightmapInterval = sizeChunks/threads;
//        for (int thread = 0; thread < threads; thread++) {
//            final int threadId = thread;
//            final int startX = thread * heightmapInterval;
//            final int endX  = Math.min(startX + heightmapInterval, sizeChunks);
//            pool.execute(() -> {
//                final Random rand = new Random(World.seed+threadId);
//                for (int cX = startX; cX < endX; cX++) {
//                    for (int cZ = 0; cZ < sizeChunks; cZ++) {
//                        short minElevation = (short) (height - 1);
//                        short maxElevation = (short) 0;
//                        for (int x = cX * chunkSize; x < (cX * chunkSize) + chunkSize; x++) {
//                            for (int z = cZ * chunkSize; z < (cZ * chunkSize) + chunkSize; z++) {
//                                double centDist = Math.clamp(Math.max(Math.abs(x - 2048), Math.abs(z - 2048)), 0, 2048) / 2048.f;
//                                double seaDist = new Vector2i(generationSize-750).distance(x, z);
//                                double unseaness = (Math.clamp(seaDist, 300, 600)-300) / 300.f;
//                                double seaness = 1-unseaness;
//                                double uncoastalness = (Math.clamp(seaDist, 600, 900)-600) / 300.f;
//                                double roofedForestDist = new Vector2f(0, generationSize*0.67f).distance(x, z);
//                                double unroofedForestness = (Math.clamp(roofedForestDist, 1948, 2148)-1948) / 200.f;
//                                double roofedForestness = 1-unroofedForestness;
//                                double birchPlainsDist = Math.min(new Vector2f(generationSize*0.4f, generationSize*0.95f).distance(x, z), new Vector2f(generationSize*0.4f, generationSize*0.835f).distance(x, z));
//                                double unBirchPlainsness = (Math.clamp(birchPlainsDist, 500, 600)-500) / 100.f;
//                                double birchPlainsness = 1-unBirchPlainsness;
//                                double floweryFieldDist = new Vector2i(size, 0).distance(x, z);
//                                double unfloweryFieldness = (Math.clamp(floweryFieldDist, 1580, 1600)-1580) / 20.f;
//                                double desertDist = new Vector2i(0).distance(x, z);
//                                double undesertness = (Math.clamp(desertDist, 1000, 1200)-1000) / 200.f;
//                                double unrainforestness = (Math.clamp(Math.min(new Vector2i(-750, 1250).distance(x, z), new Vector2i(1250, -750).distance(x, z)), 1000, 1200)-1000) / 200.f;
//                                double rainforestness = 1-unrainforestness;
//                                double unsavannaness = (Math.clamp(new Vector2i(1250, 0).distance(x, z), 1000, 1200)-1000) / 200.f;
//                                double savannaness = 1-unsavannaness;
//                                double unpalmyPlainness = (Math.clamp(desertDist, 1800, 2000)-1800) / 200.f;
//                                double palmyPlainness = 1-unpalmyPlainness;
//                                double desertness = 1-undesertness;
//                                double ogMoutainness = SimplexNoise.noise(x / 500.f, z / 500.f);
//                                //double riverness = Math.min(0, Math.abs(ogMoutainness)-0.25f)*50;
//                                double mountainness = ogMoutainness;
//                                double badlandness = 0;
//                                if (mountainness < 0.f) {
//                                    mountainness *= Utils.mix(-0.2f, -0.15f, undesertness);
//                                } else {
//                                    mountainness *= Math.max(undesertness, 0.4f);
//                                    double badlandnessBase = savannaness*Math.max(1, 1 + (((savannaness - desertness) - 0.9f) * 100));
//                                    double badlandsTerrain = Math.min((mountainness - 0.5f) * badlandnessBase, 1);
//                                    badlandness = Math.clamp((mountainness - 0.45f) * badlandnessBase, 0, 1);
//                                    mountainness *= Math.max(unsavannaness, Math.min(0.34f, badlandsTerrain));
//                                    mountainness += badlandsTerrain*0.34f;
//                                }
//                                double elevationNoise = Math.max(savannaness, (noisePipeline.evaluateNoise((x - generationSize) / 333.d, (z - generationSize) / 333.d) +
//                                        ((noisePipeline.evaluateNoise((x - generationSize) / 125.d, (z - generationSize) / 125.d) * 0.33f)))*undesertness*uncoastalness);
//                                if (desertness > 0.f) {
//                                    elevationNoise += noisePipeline.evaluateNoise((x - generationSize) / 525.d, (z - generationSize) / 525.d)*desertness;
//                                }
//                                double riverNoise = Math.clamp(new Vector2f(size, 0).distance(x, z)/(size*0.8f), 0, 1);
//                                riverNoise = riverNoise > 0.5f ? 1-riverNoise : riverNoise;
//                                riverNoise = Math.max(0, riverNoise-0.48f)*50;
//                                double unriverness = 1-riverNoise;
//                                mountainness *= 1+((0.1f-(Math.clamp(centDist, 0.1f, 0.2f)-0.1f))*25);
//                                double snowPlateauness = (0.05f-(Math.clamp(centDist, 0.1f, 0.15f)-0.1f))*20;
//                                double unsnowPlateauness = 1-snowPlateauness;
//                                mountainness*=unsnowPlateauness;
//                                double elevation = (elevationNoise * (125 * Math.max(desertness/3, mountainness)) * Math.max(0.03f, unriverness))-(25*(1+mountainness)*Math.max(0, riverNoise-0.5f));
//                                double midElevation = ((0.15f - (Math.clamp(centDist, 0.2f, 0.35f) - 0.2f))+(snowPlateauness*0.2f)) * 6.667f;
//                                double baseHilliness = SimplexNoise.noise((x + generationSize) / 500.f, (z + generationSize) / 500.f);
//                                double detailNoise = noisePipeline.evaluateNoise(x/150.d, z/150.d)*unriverness;
//                                double plateauDist = Math.max(0, detailNoise*0.34f)+Math.clamp(Math.min(new Vector2f(halfSize+(eigthSize*1.35f), halfSize).distance(x, z), Math.min(new Vector2f(halfSize+eigthSize, halfSize-eigthSize).distance(x, z), Math.min(new Vector2f(halfSize-eigthSize, halfSize+eigthSize).distance(x, z), new Vector2f(size-eigthSize, eigthSize*1.35f).distance(x, z))))/250, 0, 1);
//                                if (SimplexNoise.noise(z / 500.f, x / 500.f) > 0.6f) {
//                                    plateauDist -= 0.05f;
//                                }
//                                if (plateauDist < 1) {
//                                    double unplateauness = Math.max(0, (Math.max(0.9f, plateauDist)-0.9f)*10);
//                                    baseHilliness*=unplateauness;
//                                    elevation*=unplateauness;
//                                    midElevation = Math.max(midElevation, 1-unplateauness);
//                                }
//                                if (baseHilliness < 0.f) {
//                                    baseHilliness *= -0.5;
//                                }
//                                double hilliness = (Math.max(0, baseHilliness) * 35)  * midElevation * undesertness * unsnowPlateauness;
//                                //riverness *= 1-centerElevation;
//                                double ogIslandsNoise = SimplexNoise.noise(x / 200.f, z / 200.f);
//                                double islandsNoise = ogIslandsNoise;
//                                if (islandsNoise < 0.f) {islandsNoise *= -4*(5*baseHilliness);}
//                                double islands = ((60+(islandsNoise*10))+Math.max(0, (-islandsNoise)*Math.abs(elevationNoise*20)))*seaness;
//                                short finalElevation = (short) Math.max(60, Math.max(islands, 10 + (56*Math.min(1, unseaness+Math.max(0, ogIslandsNoise*0.15f))) + (midElevation * 40) + Math.max(0, detailNoise*5*undesertness) + hilliness + elevation));
//                                double snowiness = Utils.gradient(finalElevation, 96, 120, 0, 1);
//                                double centBiomeFactor = centDist + (elevationNoise * 0.05f);
//                                double redwoodness = 1-Math.clamp(new Vector2f(halfSize+quarterSize, halfSize+quarterSize).distance(x, z)/quarterSize, 0, 1);
//                                double volcanicness = 1-Math.clamp(new Vector2f(halfSize+quarterSize, halfSize+quarterSize).distance(x, z)/(quarterSize*1.2f), 0, 1);
//                                double biomeNoise = Math.abs(detailNoise * 0.25f);
//                                boolean isDesert = Math.max(rainforestness-(desertDist/1500), desertness)-biomeNoise > 0;
//                                boolean isSavanna = savannaness-biomeNoise > 0;
//                                boolean isRainforest = rainforestness-biomeNoise > 0;
//                                boolean isPalmyPlains = palmyPlainness-biomeNoise > 0;
//                                boolean isBeach = uncoastalness < 0.3f;
//                                boolean isIslands = seaness > 0.5f;
//                                boolean isRoofedForest = roofedForestness > 0;
//                                boolean isBirchPlains = birchPlainsness > 0;
//                                boolean isFloweryField = unfloweryFieldness < 1;
//                                biomes[x * size + z] = (byte) (isBeach ? (isIslands ? Biomes.TROPICAL_ISLAND.id : Biomes.BEACH.id) : (badlandness > 0 ? Biomes.BADLANDS.id : (isDesert ? Biomes.DESERT.id : isSavanna ? Biomes.SAVANNA.id : (isRainforest ? Biomes.RAINFOREST.id : (((elevationNoise * ogMoutainness) + (detailNoise * 0.05f) > snowiness ? Biomes.SNOWY_PEAK.id : (centBiomeFactor < 0.2f ? (volcanicness > 0.f ? Biomes.VOLCANIC_SNOWY_TAIGA.id : Biomes.SNOWY_TAIGA.id) : (ogMoutainness > 0.1 ? ((isRainforest || isPalmyPlains) ? Biomes.PALMY_HILLS.id : (isRoofedForest ? Biomes.ROOFED_FOREST_HILLS.id : Biomes.CHERRY_GROVE.id)) : (centBiomeFactor < 0.4f ? (redwoodness > 0.f ? Biomes.REDWOOD_FOREST.id : (volcanicness > 0.f ? Biomes.VOLCANIC_TAIGA.id : Biomes.TAIGA.id)) : (isPalmyPlains ? Biomes.PALMY_PLAINS.id : (isBirchPlains ? Biomes.BIRCH_PLAINS.id : (isRoofedForest ? Biomes.ROOFED_FOREST.id : (isFloweryField ? Biomes.FLOWERY_FIELD.id : Biomes.TEMPERATE.id)))))))))))));
//                                heightmap[packPos(x, z)] = finalElevation;
//                                minElevation = (short) Math.min(minElevation, finalElevation);
//                                maxElevation = (short) Math.max(maxElevation, finalElevation);
//                                if (finalElevation > 66 && rand.nextFloat() < 0.0001f*unsavannaness*(1+(9*palmyPlainness))) {
//                                    lakes.add(new Lake(new Vector3i(x, finalElevation+1, z)));
//                                }
//                            }
//                        }
//                        chunksMinElevations[packChunkPos(cX, cZ)] = minElevation;
//                        chunksMaxElevations[packChunkPos(cX, cZ)] = maxElevation;
//                    }
//                }
//            });
//        }
//        pool.shutdown();
//        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
//        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to generate heightmap from noise. \n");
//
//        startTime = System.currentTimeMillis();
//        threads = Math.min(Runtime.getRuntime().availableProcessors(), lakes.size());
//        pool = Executors.newFixedThreadPool(threads);
//        int lakeInterval = lakes.size()/threads;
//        for (int thread = 0; thread < threads; thread++) { //multithreading may break if lakes overlap, but not sure.
//            int iterations = Math.min(lakeInterval, lakes.size());
//            pool.execute(() -> {
//                BitSet threadBitSet = new BitSet(size*size);
//                for (int i = 0; i < iterations; i++) {
//                    Lake lake = lakes.poll();
//                    threadBitSet.clear();
//                    lake.visited = threadBitSet;
//                    boolean ogBiomeFrozen = new Vector2f(halfSize, halfSize).distance(lake.pos.x(), lake.pos.z()) < size/8.f;
//                    boolean filledLake = fillLake(lake.pos.x(), lake.pos.y(), lake.pos.z(), lake);
//                    if (filledLake) {
//                        for (int x = 0; x < size; x++) {
//                            for (int z = 0; z < size; z++) {
//                                int packedPos = packPos(x, z);
//                                if (lake.visited.get(packedPos)) {
//                                    int biome = biomes[packedPos];
//                                    if (biome != Biomes.OASIS.id && biome != Biomes.POND.id && biome != Biomes.RAINY_POND.id && biome != Biomes.ROOFED_POND.id && biome != Biomes.FROZEN_LAKE.id) {
//                                        biomes[packedPos] = biome == Biomes.DESERT.id || biome == Biomes.SAVANNA.id ? Biomes.OASIS.id :
//                                                (biome == Biomes.RAINFOREST.id ? Biomes.RAINY_POND.id : (biome == Biomes.ROOFED_FOREST.id || biome == Biomes.ROOFED_FOREST_HILLS.id) ? Biomes.ROOFED_POND.id : (biome == Biomes.PALMY_PLAINS.id || biome == Biomes.PALMY_HILLS.id) ? Biomes.POND.id : (ogBiomeFrozen ? Biomes.FROZEN_LAKE.id : Biomes.LAKE.id));
//                                    }
//                                    int packedCP = packChunkPos(x>>chunkBits, z>>chunkBits);
//                                    chunksMaxElevations[packedCP] = (short) Math.max(lake.pos.y(), chunksMaxElevations[packedCP]);
//                                    lakesMaxElevations[packedPos] = (short) Math.max(lake.pos.y(), lakesMaxElevations[packedPos]);
//                                }
//                            }
//                        }
//                    }
//                }
//            });
//        }
//        pool.shutdown();
//        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
//        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to fill lakes. \n");
//
//        startTime = System.currentTimeMillis();
//        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeChunks);
//        pool = Executors.newFixedThreadPool(threads);
//        final int surfaceInterval = (sizeChunks + threads - 1) / threads;
//        for (int thread = 0; thread < threads; thread++) {
//            final int threadId = thread;
//            final int startX = thread * surfaceInterval;
//            final int endX  = Math.min(startX + surfaceInterval, sizeChunks);
//            pool.execute(() -> {
//                final Random rand = new Random(World.seed+threadId);
//                for (int cX = startX; cX < endX; cX++) {
//                    for (int cZ = 0; cZ < sizeChunks; cZ++) {
//                        final int minChunkElevation = chunksMinElevations[packChunkPos(cX, cZ)]>>chunkBits;
//                        for (int cY = 0; cY < minChunkElevation; cY++) {
//                            final int packedCP = World.packChunkPos(cX, cY, cZ);
//                            final Chunk chunk = new Chunk(packedCP);
//                            chunk.blockPalette.set(0, Chunk.packInts(BlockTypes.STONE.id, 0));
//                            World.oldchunks[packedCP] = chunk;
//                            updateRegion(cX, cY, cZ, false);
//                            for (int x = cX * chunkSize; x < (cX * chunkSize) + chunkSize; x+=lodSize) {
//                                for (int z = cZ * chunkSize; z < (cZ * chunkSize) + chunkSize; z+=lodSize) {
//                                    for (int y = cY * chunkSize; y < (cY * chunkSize) + chunkSize; y+=lodSize) {
//                                        int lodIdx = packLodPos(x >>lodBits, y >>lodBits, z >>lodBits);
//                                        lods[lodIdx] = 0xFFFFFFFFFFFFFFFFL;
//                                    }
//                                }
//                            }
//                        }
//                        final int maxChunkElevation = Math.max(seaLevel, chunksMaxElevations[packChunkPos(cX, cZ)])>>chunkBits;
//                        Chunk chunkAbove = null;
//                        for (int cY = maxChunkElevation; cY >= minChunkElevation; cY--) {
//                            final int packedCP = World.packChunkPos(cX, cY, cZ);
//                            final Chunk chunk = new Chunk(packedCP);
//                            boolean setAnything = false;
//                            for (int x = cX * chunkSize; x < (cX * chunkSize) + chunkSize; x++) {
//                                for (int z = cZ * chunkSize; z < (cZ * chunkSize) + chunkSize; z++) {
//                                    final int packedPos = packPos(x, z);
//                                    final short elevation = heightmap[packedPos];
//                                    final byte biome = biomes[packedPos];
//                                    int maxSteepness = 0;
//                                    if (biome != Biomes.DESERT.id) {
//                                        for (int i = 0; i < xOffset.length; i++) {
//                                            int packedOffPos = packPos(x + xOffset[i], z + zOffset[i]);
//                                            if (packedOffPos >= 0 && packedOffPos < heightmap.length) {
//                                                int nY = heightmap[packedOffPos];
//                                                int steepness = Math.abs(elevation - nY);
//                                                maxSteepness = Math.max(maxSteepness, steepness);
//                                            }
//                                        }
//                                    }
//                                    final boolean flat = maxSteepness < 4;
//                                    final int floor = (cY * chunkSize);
//                                    final int ceil = floor + chunkSize;
//                                    final int seafloor = Math.min(elevation+1, ceil);
//                                    final int seafloorAbove = Math.min(elevation+2, ceil);
//                                    final boolean isFrozenLake = biome == Biomes.FROZEN_LAKE.id;
//                                    if ((biome == Biomes.LAKE.id || biome == Biomes.OASIS.id || biome == Biomes.POND.id || biome == Biomes.RAINY_POND.id || biome == Biomes.ROOFED_POND.id || isFrozenLake) || elevation <= seaLevel) {
//                                        int waterSurface = Math.min(Math.max(seaLevel, lakesMaxElevations[packedPos]-1), ceil);
//                                        int waterSurfaceBelow = waterSurface-1;
//                                        if (waterSurface > elevation) {
//                                            if (waterSurface < ceil) {
//                                                setAnything = true;
//                                                updateLod(x, waterSurface, z, false);
//                                                chunk.setBlock(x & 15, waterSurface & 15, z & 15, isFrozenLake ? BlockTypes.ICE.id : BlockTypes.WATER.id, isFrozenLake ? 0 : 14);
//                                            }
//                                            for (int y = waterSurfaceBelow; y >= Math.max(floor, seafloor); y--) {
//                                                setAnything = true;
//                                                updateLod(x, y, z, false);
//                                                chunk.setBlock(x & 15, y & 15, z & 15, isFrozenLake ? BlockTypes.ICE.id : BlockTypes.WATER.id, isFrozenLake ? 0 : 15);
//                                            }
//                                        }
//                                    }
//
//                                    double centDist = Math.clamp(Math.max(Math.abs(x - 2048), Math.abs(z - 2048)), 0, 2048) / 2048.f;
//                                    boolean warm = new Vector2i(0, 0).distance(x, z) < 2048;
//                                    float foliageNoise = SimplexNoise.noise(x / 100.f, z / 100.f);
//                                    for (int y = floor; y < seafloorAbove; y++) {
//                                        final int block = flat ? Biomes.getSurfaceBlock(biome, elevation, y) : (biome == Biomes.BADLANDS.id ? Chunk.packInts(Biomes.getBadlandsBands(y+(int)(5*foliageNoise)), 0) : Chunk.packInts(centDist < 0.4f ? (maxSteepness < 6 ? BlockTypes.GRAVEL.id : BlockTypes.FLINT.id) : (warm ? (maxSteepness < 6 ? BlockTypes.MUD.id : BlockTypes.DRY_MUD.id) : (maxSteepness < 6 ? BlockTypes.GRAVEL.id : BlockTypes.STONE.id)), 0));
//                                        final int blockType = block >> 16;
//                                        if (blockType > 0) {
//                                            final int blockSubtype = block & 0xFFFF;
//                                            final int lX = x & 15, lY = y & 15, lZ = z & 15;
//                                            if (y == seafloor) {
//                                                if (blockType == BlockTypes.GRASS.id || blockType == BlockTypes.DIRT.id || (blockType == BlockTypes.MUD.id && chunk.getBlock(Chunk.condenseLocalPos(lX, lY, lZ)).x() == 0)) {
//                                                    if (rand.nextBoolean() && rand.nextFloat() < foliageNoise - 0.2f && biome != Biomes.SAVANNA.id && biome != Biomes.FLOWERY_FIELD.id) {
//                                                        setAnything = true;
//                                                        updateLod(x, y, z, false);
//                                                        chunk.setBlock(lX, lY, lZ, BlockTypes.ROSE.id, rand.nextInt(4));
//                                                    } else if (rand.nextFloat() < 0.003f && biome != Biomes.FLOWERY_FIELD.id) {
//                                                        setAnything = true;
//                                                        updateLod(x, y, z, false);
//                                                        chunk.setBlock(lX, lY, lZ, BlockTypes.HYDRANGEA.id, rand.nextInt(4));
//                                                    } else if (rand.nextFloat() < 0.3f && (rand.nextFloat() > foliageNoise || biome == Biomes.SAVANNA.id)) {
//                                                        setAnything = true;
//                                                        updateLod(x, y, z, false);
//                                                        chunk.setBlock(lX, lY, lZ, BlockTypes.TALL_GRASS.id, (blockSubtype * 4) + rand.nextInt(4));
//                                                    }
//                                                }
//                                            } else {
//                                                setAnything = true;
//                                                updateLod(x, y, z, false);
//                                                chunk.setBlock(lX, lY, lZ, blockType, blockSubtype);
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                            World.oldchunks[packedCP] = chunk;
//                            if (setAnything) {updateRegion(cX, cY, cZ, false);}
//                            chunkAbove = chunk;
//                        }
//                        for (int cY = maxChunkElevation+1; cY < heightChunks; cY++) {
//                            int packedCP = World.packChunkPos(cX, cY, cZ);
//                            World.oldchunks[packedCP] = new Chunk(packedCP);
//                        }
//                    }
//                }
//            });
//        }
//        pool.shutdown();
//        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
//        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to generate surface. \n");
//
//        final Random islandRand = new Random(World.seed);
//        for (int x = 0; x < Math.min(size, generationSize*0.4f); x++) {
//            for (int z = (int)(generationSize*0.6f); z < Math.min(size, generationSize); z++) {
////                double roofedForestDist = new Vector2f(0, size*0.67f).distance(x, z);
////                double unroofedForestness = (Math.clamp(roofedForestDist, 1000, 2000)-1000) / 1000.f;
////                double roofedForestness = 1-unroofedForestness;
//                double erosion = (noisePipeline.evaluateNoise(x / 1500.d, z / 1500.d)-0.5f)*2;
//                if (erosion > 0.f) {
//                    double stalacites = noisePipeline.evaluateNoise(z / 100.d, x / 100.d);
//                    double simplex = SimplexNoise.noise(x / 400.f, z / 400.f);
//                    int offset = (int) (simplex*20);
//                    int ogMinElevation = (int) (400-(erosion * 200))+offset;
//                    int stalaciteLength = (int) Math.max(0, stalacites*20);
//                    int minElevation = ogMinElevation-stalaciteLength;
//                    int maxElevation = (int) ((Math.sqrt(erosion) * 75) + 300)+offset;
//                    if (maxElevation > minElevation) {
//                        World.setBlock(x, maxElevation, z, BlockTypes.GRASS.id, 0);
//                        float odds = islandRand.nextFloat();
//                        if (odds < 0.02f) {
//                            int maxHeight = islandRand.nextInt(20, 23);
//                            int radius = islandRand.nextInt(13, 17);
//                            int leavesHeight = maxHeight/3;
//                            int count = islandRand.nextInt(3, 6);
//                            WillowTree.generate(islandRand, new Vector2i(BlockTypes.GRASS.id, 0), x, maxElevation+1, z, maxHeight, radius, leavesHeight, BlockTypes.WILLOW_LOG.id, 0, BlockTypes.WILLOW_LEAVES.id, 0, count);
//                        } else if (odds < 0.024f) {
//                            Blob.generate(new Vector2i(BlockTypes.GRASS.id, 0), x, maxElevation+1, z, BlockTypes.CHERRY_LEAVES.id, 0, (int) (2 + (islandRand.nextFloat() * 5)));
//                        } else if (odds < 0.36f) {
//                            World.setBlock(x, maxElevation+1, z, BlockTypes.TALL_GRASS.id, islandRand.nextInt(0, 3));
//                        } else if (odds < 0.4f) {
//                            World.setBlock(x, maxElevation+1, z, BlockTypes.HYDRANGEA.id, islandRand.nextInt(0, 3));
//                        }
//                        for (int y = maxElevation-1; y >= minElevation; y--) {
//                            World.setBlock(x, y, z, erosion+(stalacites/3) > 0.5f ? (erosion+(stalacites*0.75f) > 0.75f ? BlockTypes.MARBLE.id : BlockTypes.DRY_MUD.id) : BlockTypes.DIRT.id, 0);
//                        }
//                        float cloudChance = islandRand.nextFloat();
//                        double cloudNoise = SimplexNoise.noise((x / 200.f)+(z/100.f), ogMinElevation / 75.f);
//                        if (Math.abs(cloudNoise) < 0.05f && cloudChance < 0.34f) {
//                            Cube.generate(new Vector2i(0, 0), x+islandRand.nextInt(-5, 5), minElevation, z+islandRand.nextInt(-5, 5), BlockTypes.CLOUD.id, 0, islandRand.nextInt(1, 3));
//                        }
//                    }
//                }
//            }
//        }
//
//        startTime = System.currentTimeMillis();
//        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeChunks);
//        pool = Executors.newFixedThreadPool(threads);
//        int featuresInterval = (sizeChunks + threads - 1) / threads;
//        for (int thread = 0; thread < threads; thread++) {
//            int threadId = thread;
//            int startX = thread * featuresInterval;
//            int endX  = Math.min(startX + featuresInterval, sizeChunks);
//            pool.execute(() -> {
//                final Random rand = new Random(World.seed+threadId);
//                for (int cX = startX; cX < endX; cX++) {
//                    for (int cZ = 0; cZ < sizeChunks; cZ++) {
//                        for (int x = cX * chunkSize; x < (cX * chunkSize) + chunkSize; x++) {
//                            for (int z = cZ * chunkSize; z < (cZ * chunkSize) + chunkSize; z++) {
//                                int elevation = heightmap[(x * size) + z];
//                                byte biome = biomes[x * size + z];
//                                int blockOn = getBlock(x, elevation, z);
//                                if (blockOn.x() != BlockTypes.WATER.id && blockOn.x() != BlockTypes.ICE.id) {
//                                    int blockIn = getBlock(x, elevation+1, z);
//                                    float randomNumber = rand.nextFloat();
//                                    float featureNoise = SimplexNoise.noise(x / 300.f, z / 300.f);
//                                    float featureNoiseSmall = SimplexNoise.noise(x / 100.f, z / 100.f);
//                                    double flowerNoise = SimplexNoise.noise(x / 150.f, z / 150.f);
//                                    double rockNoise = Math.abs(flowerNoise);
//                                    double eleFactor = elevation + (rockNoise * 50);
//                                    boolean snowy = eleFactor > 136;
//                                    int springSand = rand.nextBoolean() ? BlockTypes.RED_SAND.id : BlockTypes.ORANGE_SAND.id;
//                                    if (biome == Biomes.VOLCANIC_SNOWY_TAIGA.id) {
//                                        if (randomNumber < 0.0067f) {
//                                            Spring.generate(x, elevation, z, springSand, 0, (int) (10 + (rand.nextFloat() * 10)));
//                                        }
//                                    } else if ((biome == Biomes.REDWOOD_FOREST.id || biome == Biomes.VOLCANIC_TAIGA.id) && (randomNumber < 0.0005f || randomNumber < 0.015f*(featureNoise-0.15f))) {
//                                        Spring.generate(x, elevation, z, springSand, 0, (int) (10 + (rand.nextFloat() * 10)));
//                                    }
//                                    double centDist = Math.clamp(Math.max(Math.abs(x - 2048), Math.abs(z - 2048)), 0, 2048) / 2048.f;
//                                    if (blockOn.x == 55 && (randomNumber < 0.2f && eleFactor < (136 + Math.abs(randomNumber * 250))-((Math.clamp(centDist, 0.2, 0.35)-0.2)*400))) {
//                                        Cube.generate(blockOn, x, elevation, z, (rockNoise < 0.05f ? 56 : 10), 0, (int) (1 + (rand.nextFloat() * (Utils.gradient((int) eleFactor, 131, 181, 0, 2)))));
//                                    } else if (blockOn.x == BlockTypes.SNOW.id) {
//                                        if (biome == Biomes.SNOWY_TAIGA.id || biome == Biomes.VOLCANIC_SNOWY_TAIGA.id) {
//                                            if (randomNumber < 0.0005f || randomNumber < featureNoise / 50) {
//                                                int maxHeight = rand.nextInt(19) + 5;
//                                                PineTree.generate(rand, blockOn, x, elevation, z, maxHeight, true, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0);
//                                            } else if (randomNumber < 0.001f) {
//                                                int maxHeight = rand.nextInt(6) + 12;
//                                                SpruceTree.generate(rand, blockOn, x, elevation, z, maxHeight,true, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0);
//                                            }
//                                        }
//                                    } else if (!snowy && blockOn.x == BlockTypes.GRASS.id) {
//                                        if (biome == Biomes.FLOWERY_FIELD.id) {
//                                            if (randomNumber < 0.0024f) {
//                                                SpruceTree.generate(rand, blockOn, x, elevation, z, 1, false, BlockTypes.BIRCH_LOG.id, 0, BlockTypes.BIRCH_LEAVES.id, 0);
//                                            } else if (randomNumber < 0.00334f) {
//                                                int maxHeight = rand.nextInt(20, 23);
//                                                int radius = rand.nextInt(13, 17);
//                                                int leavesHeight = maxHeight/3;
//                                                int count = rand.nextInt(3, 6);
//                                                WillowTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, leavesHeight, BlockTypes.WILLOW_LOG.id, 0, BlockTypes.WILLOW_LEAVES.id, 0, count);
//                                            } else if (rand.nextFloat() < 0.15f) {
//                                                if (flowerNoise < -0.5f) {
//                                                    World.setBlock(x, elevation+1, z, BlockTypes.ROSE.id, rand.nextInt(4));
//                                                } else if (flowerNoise < 0.f) {
//                                                    World.setBlock(x, elevation+1, z, BlockTypes.HYDRANGEA.id, rand.nextInt(4));
//                                                }
//                                            } else if (rand.nextFloat() < 0.05f && flowerNoise >= 0) {
//                                                if (flowerNoise < 0.5f) {
//                                                    World.setBlock(x, elevation+1, z, BlockTypes.HIBISCUS.id, 2);
//                                                    World.setBlock(x, elevation+2, z, BlockTypes.HIBISCUS.id, 1);
//                                                    World.setBlock(x, elevation+3, z, BlockTypes.HIBISCUS.id, 0);
//                                                } else {
//                                                    World.setBlock(x, elevation+1, z, BlockTypes.BLUE_HIBISCUS.id, 2);
//                                                    World.setBlock(x, elevation+2, z, BlockTypes.BLUE_HIBISCUS.id, 1);
//                                                    World.setBlock(x, elevation+3, z, BlockTypes.BLUE_HIBISCUS.id, 0);
//                                                }
//                                            }
//                                        } else if (biome == Biomes.ROOFED_FOREST.id || biome == Biomes.ROOFED_FOREST_HILLS.id) {
//                                            if (randomNumber < 0.0004f) {
//                                                Blob.generate(blockOn, x, elevation, z, BlockTypes.OAK_LEAVES.id, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            } else if (randomNumber < (featureNoise+0.5f) / 15) {
//                                                int maxHeight = rand.nextInt(20) + 12;
//                                                int radius = rand.nextInt(3) + 5;
//                                                boolean overgrown = rand.nextInt(4) == 0;
//                                                if (JungleTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, 10, BlockTypes.WILLOW_LOG.id, 0, BlockTypes.WILLOW_LEAVES.id, 0, overgrown)) {
//                                                    Blob.generate(blockOn, x, elevation, z, BlockTypes.MUD.id, 0, (int) (10 + ((rand.nextFloat() + 1) * 5)), new int[]{BlockTypes.GRASS.id}, true);
//                                                }
//                                            }
//                                        } else if (biome == Biomes.RAINFOREST.id) {
//                                            if (randomNumber < 0.0012f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(8, 22), 25, 0, 27, 0);
//                                            } else if (randomNumber < Math.max(0, 0.02f*featureNoiseSmall)-0.005f || randomNumber < 0.0021f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(2, 3), 20, 0, 21, 0);
//                                            } else if (randomNumber < 0.01f) {
//                                                if (randomNumber < 0.0034f) {
//                                                    Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                                } else {
//                                                    int maxHeight = rand.nextInt(35, 42);
//                                                    int radius = rand.nextInt(5, 8);
//                                                    int leavesHeight = 4;
//                                                    int branchChance = 1;
//                                                    if (RainforestTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, leavesHeight, BlockTypes.MAHOGANY_LOG.id, 0, BlockTypes.MAHOGANY_LEAVES.id, 0, branchChance)) {
//                                                        Blob.generate(blockOn, x, elevation, z, BlockTypes.MUD.id, 0, (int) (40 + ((rand.nextFloat() + 1) * 10)), new int[]{BlockTypes.GRASS.id}, true);
//                                                    }
//                                                }
//                                            }
//                                        } else if (biome == Biomes.PALMY_PLAINS.id) {
//                                            if (randomNumber < Math.max(0, 0.02f*featureNoiseSmall)-0.001f || randomNumber < 0.0011f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(2, 3), 20, 0, 21, 0);
//                                            } else if (randomNumber < 0.002f) {
//                                                Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            }
//                                        } else if (biome == Biomes.PALMY_HILLS.id) {
//                                            if (randomNumber < 0.0067f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(8, 22), 25, 0, 27, 0);
//                                            } else if (randomNumber < Math.max(0, 0.06f*featureNoiseSmall)-0.02f || randomNumber < 0.0071f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(2, 3), 20, 0, 21, 0);
//                                            }
//                                        } else if (biome == Biomes.TROPICAL_ISLAND.id) {
//                                            if (randomNumber < 0.0067f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(8, 22), 25, 0, 27, 0);
//                                            } else if (randomNumber < 0.02f+Math.max(0, 0.06f*featureNoiseSmall)) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(2, 3), 20, 0, 21, 0);
//                                            }
//                                        } else if (biome == Biomes.REDWOOD_FOREST.id) {
//                                            if (randomNumber < 0.0004f) {
//                                                Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            } else if (randomNumber < 0.006) {
//                                                int maxHeight = rand.nextInt(42, 54);
//                                                int radius = rand.nextInt(3, 4);
//                                                int leavesHeight = 3;
//                                                int branchChance = rand.nextInt(4, 7);
//                                                RedwoodTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, leavesHeight, BlockTypes.REDWOOD_LOG.id, 0, BlockTypes.REDWOOD_LEAVES.id, 0, 3, branchChance);
//                                            } else if (randomNumber < 0.0061f || randomNumber < featureNoise / 50) {
//                                                int maxHeight = rand.nextInt(19) + 5;
//                                                PineTree.generate(rand, blockOn, x, elevation, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0);
//                                            } else if (randomNumber < 0.0062f) {
//                                                int maxHeight = rand.nextInt(6) + 12;
//                                                SpruceTree.generate(rand, blockOn, x, elevation, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0);
//                                            }
//                                        } else if (biome == Biomes.TAIGA.id || biome == Biomes.VOLCANIC_TAIGA.id) {
//                                            if (randomNumber < 0.0004f) {
//                                                Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            } else if (randomNumber < 0.00045f || randomNumber < featureNoise / 50) {
//                                                int maxHeight = rand.nextInt(19) + 5;
//                                                PineTree.generate(rand, blockOn, x, elevation, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0);
//                                            } else if (randomNumber < 0.0015f) {
//                                                int maxHeight = rand.nextInt(6) + 12;
//                                                SpruceTree.generate(rand, blockOn, x, elevation, z, maxHeight, false, BlockTypes.SPRUCE_LOG.id, 0, BlockTypes.SPRUCE_LEAVES.id, 0);
//                                            }
//                                        } else if (biome == Biomes.CHERRY_GROVE.id) {
//                                            if (randomNumber < 0.0004f) {
//                                                Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            } else if (randomNumber < 0.0043f) {
//                                                int maxHeight = rand.nextInt(24, 30);
//                                                int radius = rand.nextInt(26, 34);
//                                                int count = rand.nextInt(6, 8);
//                                                CherryTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, BlockTypes.CHERRY_LOG.id, 0, BlockTypes.CHERRY_LEAVES.id, 0, count, 3);
//                                            }
//                                        } else if (biome == Biomes.SAVANNA.id) {
//                                            if (randomNumber < 0.0003f) {
//                                                Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            } else if (randomNumber < 0.0005f) {
//                                                int maxHeight = rand.nextInt(17, 20);
//                                                AcaciaTree.generate(rand, blockOn, x, elevation, z, maxHeight, BlockTypes.ACACIA_LOG.id, 0, BlockTypes.ACACIA_LEAVES.id, 0);
//                                            }
//                                        } else if (biome == Biomes.BIRCH_PLAINS.id) {
//                                            if (randomNumber < 0.0003f) {
//                                                Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            } else if (randomNumber < 0.0004f || randomNumber < (featureNoise-0.25f) / 100) {
//                                                int maxHeight = rand.nextInt(6) + 12;
//                                                SpruceTree.generate(rand, blockOn, x, elevation, z, maxHeight, false, BlockTypes.BIRCH_LOG.id, 0, BlockTypes.BIRCH_LEAVES.id, 0);
//                                            } else if (randomNumber < 0.000425f) {
//                                                int maxHeight = rand.nextInt(24, 30);
//                                                int radius = rand.nextInt(26, 34);
//                                                int count = rand.nextInt(6, 8);
//                                                CherryTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, BlockTypes.CHERRY_LOG.id, 0, BlockTypes.CHERRY_LEAVES.id, 0, count, 3);
//                                            }
//                                        } else {
//                                            if (randomNumber < 0.001f) {
//                                                Blob.generate(blockOn, x, elevation, z, 48, 0, (int) (2 + (rand.nextFloat() * 7)));
//                                            } else if (randomNumber < featureNoise / 25) {
//                                                if (randomNumber < 0.0013f) {
//                                                    int maxHeight = rand.nextInt(25, 32);
//                                                    int radius = rand.nextInt(20, 32);
//                                                    int leavesHeight = 8;
//                                                    int branchChance = 1;
//                                                    GiantOakTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, leavesHeight, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0, branchChance);
//                                                } else {
//                                                    int maxHeight = rand.nextInt(24, 30);
//                                                    int radius = rand.nextInt(26, 34);
//                                                    int count = rand.nextInt(6, 8);
//                                                    CherryTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, BlockTypes.OAK_LOG.id, 0, BlockTypes.OAK_LEAVES.id, 0, count, 3);
//                                                }
//                                            } else if (randomNumber > 0.002 && randomNumber < 0.00212f) {
//                                                int maxHeight = rand.nextInt(20, 23);
//                                                int radius = rand.nextInt(13, 17);
//                                                int leavesHeight = maxHeight/3;
//                                                int count = rand.nextInt(3, 6);
//                                                WillowTree.generate(rand, blockOn, x, elevation, z, maxHeight, radius, leavesHeight, BlockTypes.WILLOW_LOG.id, 0, BlockTypes.WILLOW_LEAVES.id, 0, count);
//                                            } else if (randomNumber > 0.00212 && randomNumber < 0.00215f) {
//                                                int maxHeight = (int) (rand.nextFloat() * 6) + 12;
//                                                DeadOakTree.generate(rand, blockOn, x, elevation, z, maxHeight, 16, 0);
//                                                Blob.generate(blockOn, x, elevation, z, BlockTypes.MUD.id, 0, (int) (2 + ((rand.nextFloat() + 1) * 3)), new int[]{2, 23}, true);
//                                            }
//                                        }
//                                    } else if ((blockOn.x() == BlockTypes.MUD.id || blockOn.x() == BlockTypes.WET_SAND.id || blockOn.x() == BlockTypes.GRASS.id) && blockIn.x() == 0 && (biome == Biomes.RAINY_POND.id || biome == Biomes.ROOFED_POND.id || biome == Biomes.ROOFED_FOREST_HILLS.id)) {
//                                        if (randomNumber < (blockOn.x() == BlockTypes.WET_SAND.id ? 0.02f : 0.1f)) {
//                                            Pillar.generate(blockOn, x, elevation + 1, z, (int) (rand.nextFloat() * 10) + 3, BlockTypes.BAMBOO.id, 0);
//                                        }
//                                    } else if ((blockOn.x == BlockTypes.WET_SAND.id && biome == Biomes.OASIS.id) || (blockOn.x == BlockTypes.MUD.id && biome == Biomes.POND.id) || ((blockOn.x == BlockTypes.SAND.id || blockOn.x == BlockTypes.WET_SAND.id) && (biome == Biomes.BEACH.id || biome == Biomes.TROPICAL_ISLAND.id || biome == Biomes.PALMY_PLAINS.id))) {
//                                        if (blockIn.x() != 1) {
//                                            if (randomNumber < 0.0067f*(blockOn.x == BlockTypes.SAND.id ? 0.25f : 1.f)) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(8, 22), 25, 0, 27, 0);
//                                            } else if (biome == Biomes.OASIS.id && randomNumber < 0.0115f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(2, 3), 20, 0, 21, 0);
//                                            }
//                                        }
//                                    } else if ((blockOn.x == BlockTypes.SAND.id && biome == Biomes.DESERT.id) || (blockOn.x == BlockTypes.RED_SAND.id && biome == Biomes.BADLANDS.id)) {
//                                        if (biome == Biomes.BADLANDS.id) {
//                                            if (randomNumber < 0.0067f) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(8, 22), 25, 0, 27, 0);
//                                            } else if (randomNumber < 0.02f+Math.max(0, 0.06f*featureNoiseSmall)) {
//                                                PalmTree.generate(rand, blockOn, x, elevation, z, rand.nextInt(2, 3), 20, 0, 21, 0);
//                                            }
//                                        }
//                                        if (randomNumber < 0.002f) {
//                                            double deadBushChance = rand.nextFloat();
//                                            if (deadBushChance < 0.03) {
//                                                int variant = deadBushChance < 0.015 ? 0 : 1;
//                                                Blob.generate(blockOn, x, elevation - 3 + variant, z + variant, 24, 0, 3 + variant);
//                                                Blob.generate(blockOn, x, elevation, z + variant, 24, 0, 2 + variant);
//                                                Blob.generate(blockOn, x, elevation + 2 + variant, z + variant, 24, 0, 1);
//                                                Blob.generate(blockOn, x, elevation + 4 + variant, z + 1 + variant, 24, 0, 1);
//                                                variant *= 2;
//                                                Blob.generate(blockOn, x, elevation + 7 + variant, z + 1 + variant, 24, 0, 2 + variant);
//                                                Blob.generate(blockOn, x - 1 - variant, elevation + 7 + variant, z + variant, 24, 0, 2 + variant);
//                                                Blob.generate(blockOn, x + 1 + variant, elevation + 7 + variant, z + variant, 24, 0, 2 + variant);
//                                            } else if (deadBushChance < 0.2) {
//                                                if (deadBushChance > 0.19) {
//                                                    int maxHeight = (int) (rand.nextFloat() * 6) + 12;
//                                                    DeadOakTree.generate(rand, blockOn, x, elevation, z, maxHeight, 16, 0);
//                                                    Blob.generate(blockOn, x, elevation, z, 33, 0, (int) (2 + ((rand.nextFloat() + 1) * 3)), new int[]{2, 23}, true);
//                                                } else {
//                                                    setBlock(x, elevation + 1, z, 30, deadBushChance < 0.1 ? 0 : 1);
//                                                }
//                                            } else {
//                                                Pillar.generate(blockOn, x, elevation + 1, z, (int) (rand.nextFloat() * 6) + 2, BlockTypes.CACTUS.id, 0);
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            });
//        }
//        pool.shutdown();
//        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
//        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to generate features. \n");
//
////        startTime = System.currentTimeMillis();
////        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeChunks);
////        pool = Executors.newFixedThreadPool(threads);
////        final int cloudInterval = (sizeChunks + threads - 1) / threads;
////        for (int thread = 0; thread < threads; thread++) {
////            final int threadId = thread;
////            final int startX = thread * cloudInterval;
////            final int endX = Math.min(startX + cloudInterval, sizeChunks);
////            pool.execute(() -> {
////                final Random rand = new Random(World.seed+threadId);
////                for (int cX = startX; cX < endX; cX++) {
////                    for (int cZ = 0; cZ < sizeChunks; cZ++) {
////                        if (cX > 0 && cX < sizeChunks-1 && cZ > 0 && cZ < sizeChunks-1) { //skip outer chunks
////                            for (int x = cX * chunkSize; x < (cX * chunkSize) + chunkSize; x++) {
////                                for (int z = cZ * chunkSize; z < (cZ * chunkSize) + chunkSize; z++) {
////                                    double cloudNoise = Math.abs(SimplexNoise.noise(x / 400.f, z / 400.f));
////                                    double cloudSecondaryNoise = Math.abs(SimplexNoise.noise(x / 600.f, z / 600.f));
////                                    if (cloudNoise < 0.4f && cloudSecondaryNoise > 0.5f && rand.nextFloat() > 0.95f && heightmap[packPos(x, z)] < 166) {
////                                        int cloudHeight = 216 + (int) Math.abs(SimplexNoise.noise(x/800.f, z/800.f) * 84);
////                                        boolean isRainCloud = rand.nextFloat() < 0.0005f;
////                                        int radius = (int) ((((isRainCloud ? 6 : 0) + rand.nextInt(2, 6)) * (1+(150*Math.pow(0.4f-Math.min(0.4f, cloudNoise), 2))))/15);
////                                        if (radius > 0) {
////                                            Cloud.generate(x, cloudHeight, z, isRainCloud ? 32 : 31, 0, radius);
////                                            Cloud.generate(size-x, cloudHeight+75, z, 31, 0, radius);
////                                            Cloud.generate(x, cloudHeight+150, size-z, 31, 0, radius);
////                                            Cloud.generate(size-x, cloudHeight+200, size-z, 31, 0, radius+1);
////                                        }
////                                    }
////                                }
////                            }
////                        }
////                    }
////                }
////            });
////        }
////        pool.shutdown();
////        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
////        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to generate clouds. \n");
//
//        startTime = System.currentTimeMillis();
//        for (int cX = 0; cX < sizeChunks; cX++) {
//            for (int cZ = 0; cZ < sizeChunks; cZ++) {
//                boolean foundMax = false;
//                for (short cY = (short) (heightChunks - 1); cY >= 0; cY--) {
//                    Chunk chunk = World.oldchunks[packChunkPos(cX, cY, cZ)];
//                    if (chunk.blockPalette != null) {
//                        for (int data : chunk.blockPalette) {
//                            int block = Chunk.unpackInt(data);
//                            boolean obstructingHeightmap = BlockTypes.blockTypes[block >> 16].obstructingHeightmap(block);
//                            if (!foundMax && obstructingHeightmap) {
//                                foundMax = true;
//                                chunksMaxElevations[packChunkPos(cX, cZ)] = cY;
//                                chunksMinElevations[packChunkPos(cX, cZ)] = cY;
//                                break;
//                            } else if (foundMax && !obstructingHeightmap) {
//                                chunksMinElevations[packChunkPos(cX, cZ)] = cY;
//                                break;
//                            }
//                        }
//                    }
//                }
//            }
//        }
//
//        Arrays.fill(heightmap, (short) 0);
//
//        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeChunks);
//        pool = Executors.newFixedThreadPool(threads);
//        final int heightInterval = (sizeChunks + threads - 1) / threads;
//        for (int thread = 0; thread < threads; thread++) {
//            final int startX = thread * heightInterval;
//            final int endX = Math.min(startX + heightInterval, sizeChunks);
//            pool.execute(() -> {
//                for (int cX = startX; cX < endX; cX++) {
//                    for (int cZ = 0; cZ < sizeChunks; cZ++) {
//                        int packedHorizontalCP = packChunkPos(cX, cZ);
//                        int maxCy = chunksMaxElevations[packedHorizontalCP];
//                        int minCy = chunksMinElevations[packedHorizontalCP];
//                        for (int cY = maxCy; cY >= minCy; cY--) {
//                            Chunk chunk = World.oldchunks[packChunkPos(cX, cY, cZ)];
//                            for (int x = 0; x < chunkSize; x++) {
//                                for (int z = 0; z < chunkSize; z++) {
//                                    for (int y = chunkSize - 1; y >= 0; y--) {
//                                        int localPos = Chunk.condenseLocalPos(x, y, z);
//                                        int block = chunk.getBlock(localPos);
//                                        int pos = packPos((cX*chunkSize)+x, (cZ*chunkSize)+z);
//                                        int gY = (cY*chunkSize)+y;
//                                        short elevation = heightmap[pos];
//                                        if (BlockTypes.blockTypes[block >> 16].obstructingHeightmap(block)) {
//                                            heightmap[pos] = (short) Math.max(elevation, gY);
//                                            chunk.setLight(x, y, z, 0);
//                                        } else if (gY <= elevation) {
//                                            chunk.setLight(x, y, z, 0);
//                                        }
//                                    }
//                                }
//                            }
//                        }
//                    }
//                }
//            });
//        }
//        pool.shutdown();
//        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
//        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to update heightmap. \n");
//
//        startTime = System.currentTimeMillis();
//        threads = Math.min(Runtime.getRuntime().availableProcessors(), sizeChunks);
//        pool = Executors.newFixedThreadPool(threads);
//        final int lightInterval = (sizeChunks + threads - 1) / threads;
//        for (int thread = 0; thread < threads; thread++) {
//            final int startX = thread * lightInterval;
//            final int endX = Math.min(startX + lightInterval, sizeChunks);
//            pool.execute(() -> {
//                for (int cX = startX; cX < endX; cX++) {
//                    for (int cZ = 0; cZ < sizeChunks; cZ++) {
//                        int packedHorizontalCP = packChunkPos(cX, cZ);
//                        int minY = chunksMinElevations[packedHorizontalCP] * chunkSize;
//                        for (int x = cX * chunkSize; x < (cX * chunkSize) + chunkSize; x++) {
//                            for (int z = cZ * chunkSize; z < (cZ * chunkSize) + chunkSize; z++) {
//                                int packedHorizontalPos = packPos(x, z);
//                                int maxY = heightmap[packedHorizontalPos];
//                                boolean prevBlocking = false;
//                                for (int y = maxY; y >= minY; y--) {
//                                    int block = World.getBlock(x, y, z);
//                                    boolean blocking = BlockTypes.blockTypes[block >> 16].obstructingHeightmap(block);
//                                    if (prevBlocking && !blocking) {
//                                        if (getLight(x, y, z).s() == 0 && (getLight(x + 1, y, z).s() >= maxSunlightLevel || getLight(x, y, z + 1).s() >= maxSunlightLevel || getLight(x - 1, y, z).s() >= maxSunlightLevel || getLight(x, y, z - 1).s() >= maxSunlightLevel)) {
//                                            LightHelper.queueLightUpdate(new Vector3i(x, y, z));
//                                        }
//                                    }
//                                    prevBlocking = blocking;
//                                }
//                            }
//                        }
//                    }
//                }
//            });
//        }
//        pool.shutdown();
//        pool.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
//        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to init light queue. \n");
//        startTime = System.currentTimeMillis();
//        iterateLightQueueMultithreaded();
//        System.out.print("Took "+(System.currentTimeMillis()-startTime)+"ms to fill lighting. \n");
    }
}
