package org.conspiracraft.graphics;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import org.apache.commons.math3.random.HaltonSequenceGenerator;
import org.conspiracraft.Constants;
import org.conspiracraft.Settings;
import org.conspiracraft.blocks.Materials;
import org.conspiracraft.blocks.types.BlockTypes;
import org.conspiracraft.effects.Effect;
import org.conspiracraft.entities.ComplexEntityTypes;
import org.conspiracraft.entities.Entity;
import org.conspiracraft.entities.EntityTypes;
import org.conspiracraft.graphics.buffers.Buffer;
import org.conspiracraft.Main;
import org.conspiracraft.graphics.buffers.BufferHelper;
import org.conspiracraft.graphics.buffers.ubos.PushUBO;
import org.conspiracraft.graphics.models.Index;
import org.conspiracraft.graphics.models.Models;
import org.conspiracraft.graphics.models.Vertex;
import org.conspiracraft.graphics.textures.Texture;
import org.conspiracraft.gui.GUI;
import org.conspiracraft.items.Item;
import org.conspiracraft.items.types.ItemTypes;
import org.conspiracraft.space.Celestials;
import org.conspiracraft.space.Planet;
import org.conspiracraft.utils.Utils;
import org.conspiracraft.graphics.buffers.CmdBufferHelper;
import org.conspiracraft.graphics.textures.ImageHelper;
import org.conspiracraft.graphics.textures.Textures;
import org.conspiracraft.world.*;
import org.conspiracraft.space.StarSystem;
import org.conspiracraft.world.types.Earth;
import org.joml.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.VmaVirtualAllocationCreateInfo;
import org.lwjgl.util.vma.VmaVirtualBlockCreateInfo;
import org.lwjgl.vulkan.*;

import java.io.IOException;
import java.lang.Math;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;

import static org.conspiracraft.Main.player;
import static org.conspiracraft.graphics.Graphics.*;
import static org.conspiracraft.graphics.Graphics.indexBuf;
import static org.conspiracraft.graphics.Pipelines.pipelineLayout;
import static org.conspiracraft.graphics.buffers.CmdBuffer.cmdBuffers;
import static org.conspiracraft.graphics.Device.*;
import static org.conspiracraft.graphics.Swapchain.*;
import static org.conspiracraft.graphics.SyncObjects.*;
import static org.conspiracraft.world.Chunk.lodsPerChunk;
import static org.conspiracraft.world.World.*;
import static org.lwjgl.system.MemoryUtil.*;
import static org.lwjgl.util.vma.Vma.*;
import static org.lwjgl.vulkan.EXTExtendedDynamicState3.vkCmdSetPolygonModeEXT;
import static org.lwjgl.vulkan.KHRSwapchain.*;
import static org.lwjgl.vulkan.VK14.*;

public class Renderer {
    public static int totalFrames = 0;
    static final Long2LongOpenHashMap duplicateChunks = new Long2LongOpenHashMap();
    public static int imageIdx = 0;
    public static int frameIdx = 0;
    public static boolean firstImages = true;
    public static boolean initialized = false;
    public static boolean clearedDepth = false;
    public static VkCommandBuffer currentCmdBuffer;
    public static PushUBO pushUBO = new PushUBO();
    public static Pipeline currentPipeline;
    public static ComputePipeline currentComputePipeline;
    public static boolean reloadAtlas = false;
    public static boolean reloadTextures = true;
    public static int jitterFrame = 0;
    public static HaltonSequenceGenerator halton = new HaltonSequenceGenerator(2);
    public static float[] xOffsets = new float[8];
    public static float[] yOffsets = new float[8];
    public static final Vector3f viewPos = new Vector3f();
    public static final Vector3f modelOffset = new Vector3f();
    public static final Vector3d warpOffset = new Vector3d();
    public static long wgStart = -1;
    public static final MemoryStack renderStack = MemoryStack.create(100000000);
    public static void render() throws Exception {
        if (!initialized && !LightHelper.lightQueue.isEmpty()) {return;}
        try (MemoryStack stack = renderStack.push()) {
            boolean drawStuff = true;
            if (startCommandBuffers(stack)) {
                clearedDepth = false;
                if (!initialized) {
                    //System.out.println("atlas = " + Long.toHexString(Textures.atlas.image));System.out.println("noises = " + Long.toHexString(Textures.noises.image));System.out.println("colors1 = " + Long.toHexString(Textures.colors1.image));System.out.println("depth1 = " + Long.toHexString(Textures.depth1.image));System.out.println("norms1 = " + Long.toHexString(Textures.norms1.image));System.out.println("colors2 = " + Long.toHexString(Textures.colors2.image));System.out.println("depth2 = " + Long.toHexString(Textures.depth2.image));System.out.println("norms2 = " + Long.toHexString(Textures.norms2.image));System.out.println("gui = " + Long.toHexString(Textures.gui.image));System.out.println("items = " + Long.toHexString(Textures.items.image));System.out.println("entities = " + Long.toHexString(Textures.entities.image));System.out.println("blurred_horizontally = " + Long.toHexString(Textures.blurred_horizontally.image));System.out.println("blurred = " + Long.toHexString(Textures.blurred.image));System.out.println("blueNoise = " + Long.toHexString(Textures.blueNoise.image));System.out.println("vrs = " + Long.toHexString(Textures.vrs.image));System.out.println("colorsOld = " + Long.toHexString(Textures.colorsOld.image));
                    generating = false;
                    for (int i = 0; i < xOffsets.length; i++) {
                        double[] haltonVec = halton.nextVector();
                        xOffsets[i] = (float) (haltonVec[0]-0.5f)*2;
                        yOffsets[i] = (float) (haltonVec[1]-0.5f)*2;
                    }
                    fillSSBOs(stack);
                    if (reloadTextures) {
                        reloadTextures(stack);
                    }
                    initialized = true;
                    drawStuff = false;
                } else {
                    if (wgStart == -1) {wgStart = System.currentTimeMillis();}
                    World.worldType.tickWorldgen();
                    if (World.regionsGenerated > 200 && wgStart != -2) {System.out.println("First 200 regions took "+String.format("%.2f", (System.currentTimeMillis()-wgStart)/1000.f)+"s to generate"); wgStart = -2;}
                    stagingPos = 0;
                    boolean wasEmpty = updateQueue.isEmpty();
                    duplicateChunks.clear();
                    while (!updateQueue.isEmpty()) {
                        long chunkPos = updateQueue.pollFirst();
                        if (!updateChunk(stack, chunkPos)) {updateQueue.add(chunkPos); break;}
                        updateSet.remove(chunkPos);
                    }
                    //updateSet.clear();
                    while (!uploadQueue.isEmpty()) {
                        long cRP = uploadQueue.pollFirst();
                        Region region = getRegion(cRP);
                        if (region != null) {region.uploadMeshSolid(stack);}
                        //uploadSet.remove(cRP);
                    }
                    uploadSet.clear();
                    while (!fluidUploadQueue.isEmpty()) {
                        long cRP = fluidUploadQueue.pollFirst();
                        Region region = getRegion(cRP);
                        if (region != null) {region.uploadFluidMesh(stack);}
                        //fluidUploadSet.remove(cRP);
                    }
                    fluidUploadSet.clear();
                    if (!wasEmpty) {
                        ssboBarriers(stack);
                        //System.out.println("SSBO uploads took " + String.format("%.2f", (System.nanoTime() - startTime)/1000000.d) + "ms");
                    }
                    if (reloadTextures) {
                        reloadTextures(stack);
                        drawStuff = false;
                    } else if (reloadAtlas) {
                        reloadAtlas = false;
                        long startTime = System.currentTimeMillis();
                        Materials.fillTexture(stack);
                        BlockTypes.fillTexture(stack);
                        //atlasBarriers();
                        System.out.println("Atlas reloading took "+(System.currentTimeMillis()-startTime)+"ms");
                    }
                }
                if (drawStuff) {
                    viewPos.set(Main.player.getCameraTranslationInterpolated());
                    warpOffset.set(Main.player.getCameraTranslationInterpolatedUnwrapped());
                    warpOffset.set(((int)(warpOffset.x()/size))*size, ((int)(warpOffset.y()/height))*height, ((int)(warpOffset.z()/size))*size);
                    globalUBO.update(stack);
                    globalUBO.push(stack);
                    vkCmdBindDescriptorSets(currentCmdBuffer, VK_PIPELINE_BIND_POINT_GRAPHICS, pipelineLayout, 0, stack.longs(Descriptors.descriptorSet), null);
                    vkCmdBindDescriptorSets(currentCmdBuffer, VK_PIPELINE_BIND_POINT_COMPUTE, pipelineLayout, 0, stack.longs(Descriptors.descriptorSet), null);
                    vkCmdSetPolygonModeEXT(currentCmdBuffer, VK_POLYGON_MODE_FILL);

                    VkDebugUtilsLabelEXT labelInfo = VkDebugUtilsLabelEXT.calloc(stack);
                    labelInfo.sType(EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_LABEL_EXT);
                    labelInfo.pLabelName(stack.UTF8("Rstr"));
                    EXTDebugUtils.vkCmdBeginDebugUtilsLabelEXT(currentCmdBuffer, labelInfo);
                    drawRaster(stack);
                    if (Main.currentTick-player.tickDied > 150) {
                        EXTDebugUtils.vkCmdEndDebugUtilsLabelEXT(currentCmdBuffer);
                        labelInfo = VkDebugUtilsLabelEXT.calloc(stack);
                        labelInfo.sType(EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_LABEL_EXT);
                        labelInfo.pLabelName(stack.UTF8("DDA"));
                        EXTDebugUtils.vkCmdBeginDebugUtilsLabelEXT(currentCmdBuffer, labelInfo);
                        drawDDA(stack);
                        EXTDebugUtils.vkCmdEndDebugUtilsLabelEXT(currentCmdBuffer);
                        labelInfo = VkDebugUtilsLabelEXT.calloc(stack);
                        labelInfo.sType(EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_LABEL_EXT);
                        labelInfo.pLabelName(stack.UTF8("AO"));
                        EXTDebugUtils.vkCmdBeginDebugUtilsLabelEXT(currentCmdBuffer, labelInfo);
                        drawSSAO(stack);
                        EXTDebugUtils.vkCmdEndDebugUtilsLabelEXT(currentCmdBuffer);
                        labelInfo = VkDebugUtilsLabelEXT.calloc(stack);
                        labelInfo.sType(EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_LABEL_EXT);
                        labelInfo.pLabelName(stack.UTF8("AA"));
                        EXTDebugUtils.vkCmdBeginDebugUtilsLabelEXT(currentCmdBuffer, labelInfo);
                        drawAA(stack);
                        EXTDebugUtils.vkCmdEndDebugUtilsLabelEXT(currentCmdBuffer);
                    }
                    labelInfo = VkDebugUtilsLabelEXT.calloc(stack);
                    labelInfo.sType(EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_LABEL_EXT);
                    labelInfo.pLabelName(stack.UTF8("Blur"));
                    EXTDebugUtils.vkCmdBeginDebugUtilsLabelEXT(currentCmdBuffer, labelInfo);
                    drawBlur(stack);
                    EXTDebugUtils.vkCmdEndDebugUtilsLabelEXT(currentCmdBuffer);
                    labelInfo = VkDebugUtilsLabelEXT.calloc(stack);
                    labelInfo.sType(EXTDebugUtils.VK_STRUCTURE_TYPE_DEBUG_UTILS_LABEL_EXT);
                    labelInfo.pLabelName(stack.UTF8("GUI"));
                    EXTDebugUtils.vkCmdBeginDebugUtilsLabelEXT(currentCmdBuffer, labelInfo);
                    drawGUI(stack);
                    EXTDebugUtils.vkCmdEndDebugUtilsLabelEXT(currentCmdBuffer);

                    pushUBO.updateTex(Textures.colors1);
                    pushUBO.push();
                    bindPresentImage(stack);
                    vkCmdDraw(currentCmdBuffer, 3, 1, 0, 0);
                    unbindPresentImage(stack);
                } else {
                    bindPresentImage(stack);
                    unbindPresentImage(stack);
                }
                submitCommandBuffers(stack);
                if (Settings.taaEnabled) {
                    Main.window.jitterX=(xOffsets[jitterFrame]/Settings.width);
                    Main.window.jitterY=(yOffsets[jitterFrame]/Settings.height);
                    jitterFrame++;
                    if (jitterFrame >= xOffsets.length) {jitterFrame = 0;}
                }
            }
        }
    }

    public static void reloadTextures(MemoryStack stack) throws IOException {
        reloadTextures = false;
        long startTime = System.currentTimeMillis();
        Materials.fillTexture(stack);
        BlockTypes.fillTexture(stack);
        ByteBuffer noisesBuffer = Utils.imagesToBuffer(Utils.loadImage("generic/texture/waves"), Utils.loadImage("generic/texture/coherent_noise"));
        ImageHelper.fillImage(stack, Textures.noises, noisesBuffer);
        memFree(noisesBuffer);
        ByteBuffer blueNoiseBuffer = Utils.imageToBuffer(Utils.loadImage("generic/texture/blue_noise"));
        ImageHelper.fillImage(stack, Textures.blueNoise, blueNoiseBuffer);
        memFree(blueNoiseBuffer);
        GUI.fillTexture();
        EntityTypes.fillTexture(stack);
        ComplexEntityTypes.fillTexture(stack);
        Celestials.fillTexture(stack);
        int texSize = Textures.skybox.width*Textures.skybox.height*6;
        Buffer stagingBuffer = new Buffer(stack, texSize*4, VK_BUFFER_USAGE_TRANSFER_SRC_BIT, VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT, true);
        ByteBuffer skyboxBuf = Utils.imageToBuffer(Utils.loadImage("generic/texture/skybox"));
        memCopy(memAddress(skyboxBuf), stagingBuffer.pointer.get(0), texSize*4L);
        memFree(skyboxBuf);
        ImageHelper.fillImage(stack, Textures.skybox, stagingBuffer);
        System.out.println("Texture initialization took " + (System.currentTimeMillis() - startTime) + "ms");
    }
    public static boolean updateChunk(MemoryStack stack, long packedChunkPos) {
        Chunk chunk = getChunkGlobalPos(packedChunkPos);
        if (chunk != null) {
            Vector3i chunkPos = new Vector3i((int) chunk.cX, (int) chunk.cY, (int) chunk.cZ);
            long wrappedPackedChunkPos = World.wrapChunkPos(chunk.cX, chunk.cY, chunk.cZ);
            Long prev = duplicateChunks.getOrDefault(wrappedPackedChunkPos, Long.MAX_VALUE);
            if (prev != Long.MAX_VALUE) {
                System.out.println("Duplicate: x" + (chunkPos.x()+" y"+chunkPos.y()+" z"+chunkPos.z()) + " Current: "+packedChunkPos+" Prev: "+prev);
                return true;
            }
            duplicateChunks.put(wrappedPackedChunkPos, packedChunkPos);
            if (!updateChunkBlocks(stack, wrappedPackedChunkPos, chunkPos, packedChunkPos, chunk)) {return false;}
            if (!updateChunkLights(stack, wrappedPackedChunkPos, chunkPos, packedChunkPos, chunk)) {return false;}
        }
        return true;
    }
    public static final int lodsByteSize = lodsPerChunk*8;
    public static boolean updateChunkBlocks(MemoryStack stack, long wPackedChunkPos, Vector3i chunkPos, long packedChunkPos, Chunk chunk) {
        //long chunkPtr = chunkSSBO.stagingBuffer.pointer.get(0);
        //long voxelPtr = voxelSSBO.stagingBuffer.pointer.get(0);
        VmaVirtualAllocationCreateInfo allocCreateInfo = VmaVirtualAllocationCreateInfo.calloc(stack);
        allocCreateInfo.alignment(4);
        int paletteSize = chunk.getBlockPaletteSize();
        int bitsPerValue = chunk.bitsPerBlock();
        int valueMask = chunk.blockValueMask();
        int[] compressedBlocks = chunk.getBlockData();
        int[] blockPalette = chunk.getBlockPalette();
        long[] lodData = chunk.getLodData();
        long lodsBytes = 0;
        if (compressedBlocks == null) {
            allocCreateInfo.size((paletteSize) * 4L);
            if (blockPalette[0] != 0) {bitsPerValue = -1; valueMask = blockPalette[0];}
        } else {
            if (lodData != null) {
                lodsBytes = lodsByteSize;
            }
            allocCreateInfo.size(((paletteSize + compressedBlocks.length) * 4L)+lodsBytes);
        }
        int reqSpace = ((7+paletteSize+(compressedBlocks != null ? compressedBlocks.length : 0))*4) + (lodData != null ? lodsByteSize : 0);
        long stagingOffset = alignStaging(reqSpace);
        if (stagingOffset < 0) {return false;}
        long ptr = stagingOffset+stagingBuffer.pointer.get(0);

        PointerBuffer alloc = BufferUtils.createPointerBuffer(1);
        LongBuffer offset = BufferUtils.createLongBuffer(1);
        long res = vmaVirtualAllocate(blocks.get(0), allocCreateInfo, alloc, offset);
        if (res == VK_SUCCESS) {
            if (initialized) {
                vmaVirtualFree(blocks.get(0), chunkBlockAllocs.get(wPackedChunkPos));
            }
            chunkBlockAllocs.put(wPackedChunkPos, alloc.get());
            int pointer = (int) offset.get(0);
            long chunkBufOffset = (long)wPackedChunkPos*chunkByteSize;
            MemoryUtil.memIntBuffer(ptr, chunkByteSize/4)
                    .put(0, pointer/4).put(1, paletteSize).put(2, bitsPerValue).put(3, valueMask)
                    .put(4, chunkPos.x()).put(5, chunkPos.y()).put(6, chunkPos.z());
            ptr+=chunkByteSize;
            MemoryUtil.memIntBuffer(ptr, paletteSize)
                    .put(0, blockPalette);
            if (compressedBlocks != null) {
                ptr+=paletteSize*4;
                MemoryUtil.memIntBuffer(ptr, compressedBlocks.length)
                        .put(0, compressedBlocks);
                if (lodData != null) {
                    ptr+=compressedBlocks.length*4;
                    MemoryUtil.memLongBuffer(ptr, lodsPerChunk)
                            .put(0, lodData);
                }
            }
            if (initialized) {
                VkBufferCopy.Buffer chunkBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(stagingOffset).dstOffset(chunkBufOffset).size(chunkByteSize);
                vkCmdCopyBuffer(currentCmdBuffer, stagingBuffer.buffer[0], chunkSSBO.buffer[0], chunkBufferCopy);
                if (compressedBlocks != null) {
                    VkBufferCopy.Buffer voxelBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(stagingOffset+chunkByteSize).dstOffset(pointer).size(((paletteSize + compressedBlocks.length) * 4L)+lodsBytes);
                    vkCmdCopyBuffer(currentCmdBuffer, stagingBuffer.buffer[0], voxelSSBO.buffer[0], voxelBufferCopy);
                } else {
                    VkBufferCopy.Buffer voxelBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(stagingOffset+chunkByteSize).dstOffset(pointer).size(paletteSize * 4L);
                    vkCmdCopyBuffer(currentCmdBuffer, stagingBuffer.buffer[0], voxelSSBO.buffer[0], voxelBufferCopy);
                }
            }
        } else {
            System.out.print("blocksSSBO ran out of space! \n");
            Main.isClosing = true;
            return false;
        }
        return true;
    }
    public static boolean updateChunkLights(MemoryStack stack, long wPackedChunkPos, Vector3i chunkPos, long packedChunkPos, Chunk chunk) {
        if (!getRegion(packRegionPos(chunkPos.x()>>regionBitsChunks, chunkPos.y()>>regionBitsChunks, chunkPos.z()>>regionBitsChunks)).neighborsGenerated) {
            return true;
        }
        //long chunkPtr = lightChunkSSBO.stagingBuffer.pointer.get(0);
        //long lightPtr = lightSSBO.stagingBuffer.pointer.get(0);
        VmaVirtualAllocationCreateInfo allocCreateInfo = VmaVirtualAllocationCreateInfo.calloc(stack);
        allocCreateInfo.alignment(4);
        int paletteSize = chunk.getLightPaletteSize();
        int bitsPerValue = chunk.bitsPerLight();
        int valueMask = chunk.lightValueMask();
        int[] compressedLights = chunk.getLightData();
        if (compressedLights == null) {
            allocCreateInfo.size((paletteSize) * 4L);
        } else {
            allocCreateInfo.size((paletteSize + compressedLights.length) * 4L);
        }
        int reqSpace = ((7+paletteSize+(compressedLights != null ? compressedLights.length : 0))*4);
        long stagingOffset = alignStaging(reqSpace);
        if (stagingOffset < 0) {return false;}
        long ptr = stagingOffset+stagingBuffer.pointer.get(0);

        PointerBuffer alloc = BufferUtils.createPointerBuffer(1);
        LongBuffer offset = BufferUtils.createLongBuffer(1);
        long res = vmaVirtualAllocate(lights.get(0), allocCreateInfo, alloc, offset);
        if (res == VK_SUCCESS) {
            if (initialized) {
                vmaVirtualFree(lights.get(0), chunkLightBlockAllocs.get(wPackedChunkPos));
            }
            chunkLightBlockAllocs.put(wPackedChunkPos, alloc.get());
            int pointer = (int) offset.get(0);
            long chunkBufOffset = (long)wPackedChunkPos*chunkByteSize;
            MemoryUtil.memIntBuffer(ptr, 7)
                    .put(0, pointer/4).put(1, paletteSize).put(2, bitsPerValue == 0 ? (chunk.blockPalette.getFirst() == 0 ? -1 : 0) : bitsPerValue).put(3, valueMask)
                    .put(4, chunkPos.x()).put(5, chunkPos.y()).put(6, chunkPos.z());
            ptr+=chunkByteSize;
            MemoryUtil.memIntBuffer(ptr, paletteSize)
                    .put(0, chunk.getLightPalette());
            if (compressedLights != null) {
                ptr+=paletteSize*4;
                MemoryUtil.memIntBuffer(ptr, compressedLights.length)
                        .put(0, compressedLights);
            }
            if (initialized) {
                VkBufferCopy.Buffer chunkBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(stagingOffset).dstOffset(chunkBufOffset).size(chunkByteSize);
                vkCmdCopyBuffer(currentCmdBuffer, stagingBuffer.buffer[0], lightChunkSSBO.buffer[0], chunkBufferCopy);
                if (compressedLights != null) {
                    VkBufferCopy.Buffer lightBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(stagingOffset+chunkByteSize).dstOffset(pointer).size((paletteSize + compressedLights.length) * 4L);
                    vkCmdCopyBuffer(currentCmdBuffer, stagingBuffer.buffer[0], lightSSBO.buffer[0], lightBufferCopy);
                }
            }
        } else {
            System.out.println("lightsSSBO ran out of space!");
            Main.isClosing = true;
            return false;
        }
        return true;
    }

    public static void drawRaster(MemoryStack stack) throws IOException {
        updatePipeline(Pipelines.CUBE);
        bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colors2, Textures.norms2}, Textures.depth2, 1, true, true);
        vkCmdBindVertexBuffers(currentCmdBuffer, 0, stack.longs(vertexBuf.buffer), stack.longs(0));
        vkCmdBindIndexBuffer(currentCmdBuffer, indexBuf.buffer[0], 0, VK_INDEX_TYPE_UINT32);
        pushUBO.update(0); //draw non-instanced stuff
        if (player.pos.y() > Earth.GROUND_LEVEL) {
            modelOffset.set(player.pos).mul(-1);
            pushUBO.updateSize(new Vector2i(Celestials.celestialTexWidth));
            StarSystem.render(stack);
            modelOffset.set(viewPos);
            pushUBO.updateTex(null); //use no texture
            //drawClouds();
            drawStars();
        }
        modelOffset.set(0);
        pushUBO.updateTex(null); //use no texture
        //drawHeightmapDebug();
        //for (AmbientParticle particle : Main.player.ambientParticles) {particle.draw();}
        for (Effect effect : effects) {effect.draw();}
        for (Entity entity : entities) {entity.draw();}
        for (Entity entity : entitiesComplex) {entity.draw();}
        if (Main.currentTick-player.tickDied > 150) {
            updatePipeline(Pipelines.BLOCK);
            pushUBO.updateTex(Textures.materials);
            pushUBO.updateSize(new Vector2i(Materials.materialWidth));
            int material = Materials.TALL_GRASS.id()*3;//(int) Math.max(1, region.condensedRegionPos%Materials.materials.length);
            pushUBO.updateAtlasOffset(new Vector2i((material * Materials.materialWidth) % Textures.materials.width, Materials.materialHeight * (material / (Textures.materials.width / Materials.materialWidth))));
            for (Region region : World.getAllRegions()) {
                region.drawSolids(stack);
            }
            vkCmdBindVertexBuffers(currentCmdBuffer, 0, stack.longs(vertexBuf.buffer), stack.longs(0));
            vkCmdBindIndexBuffer(currentCmdBuffer, indexBuf.buffer[0], 0, VK_INDEX_TYPE_UINT32);
        }

        updatePipeline(Pipelines.RASTER);
        pushUBO.updateTex(Textures.items);
        pushUBO.updateSize(new Vector2i(ItemTypes.itemTexSize));
        for (Item item : World.items) {
            pushUBO.updateAtlasOffset(item.type.atlasOffset);
            Vector3d interpolatedPos = Utils.getInterpolatedVec(item.prevPos, item.pos).add(0, item.hover, 0);
            drawDoubleQuad(new Matrix4f().rotateY((float) Math.toRadians(item.rot)).setTranslation((float) (interpolatedPos.x()-warpOffset.x()), (float) (interpolatedPos.y()-warpOffset.y()), (float) (interpolatedPos.z()-warpOffset.z())).scale(0.5f), new Vector4f(1.f));
        }
        player.draw();
        unbindImagesDrawingTo(stack, new long[]{Textures.colors2.image, Textures.norms2.image}, Textures.depth2.image);
        updatePipeline(Pipelines.RASTER_VIEW);
        bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colors2, Textures.norms2}, Textures.depth3, 1, false, true);
        player.drawView();
        unbindImagesDrawingTo(stack, new long[]{Textures.colors2.image, Textures.norms2.image}, Textures.depth3.image);
        updatePipeline(Pipelines.FLUID);
        bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.fluid}, Textures.fluidDepth, 1, true, true);
        //vkCmdSetPolygonModeEXT(currentCmdBuffer, VK_POLYGON_MODE_LINE);
        Vector3d globalCam = player.getCameraTranslationInterpolatedUnwrapped();
        if ((getFluid(globalCam.x(), globalCam.y(), globalCam.z()) & 0xFFFF) > 0) {
//            Vector3f forward = player.camera.getForward().mul(0.05f);
//            drawQuad(new Matrix4f().lookAlong(forward, Directions.UPF).invert().setTranslation((float) (globalCam.x()+forward.x()-warpOffset.x()), (float) (globalCam.y()+forward.y()-warpOffset.y()), (float) (globalCam.z()+forward.z()-warpOffset.z())).translate(-2.5f, -2.5f, 0.f).scale(5), new Vector4f(1));
            pushUBO.updateAtlasOffset(new Vector2i(10));
        } else {
            pushUBO.updateAtlasOffset(new Vector2i(0));
        }
        for (Region region : World.getAllRegions()) {
            region.drawFluids(stack);
        }
        vkCmdBindVertexBuffers(currentCmdBuffer, 0, stack.longs(vertexBuf.buffer), stack.longs(0));
        vkCmdBindIndexBuffer(currentCmdBuffer, indexBuf.buffer[0], 0, VK_INDEX_TYPE_UINT32);
        //vkCmdSetPolygonModeEXT(currentCmdBuffer, VK_POLYGON_MODE_FILL);
        unbindImagesDrawingTo(stack, new long[]{Textures.fluid.image}, Textures.fluidDepth.image);
    }
    public static final int swizzle = 16;
    public static void drawDDA(MemoryStack stack) {
        Vector3d interpolatedPlayerPos = player.getCameraTranslationInterpolatedUnwrapped();
        pushUBO.update(new Matrix4f().setTranslation(((int)interpolatedPlayerPos.x())+0.5f, ((int)interpolatedPlayerPos.y())+0.5f, ((int)interpolatedPlayerPos.z())+0.5f), new Vector4f(1));
        pushUBO.updateTex(Textures.depth3, Textures.colors2, Textures.depth2, Textures.norms2);
        pushUBO.updateTex2(Textures.fluid, Textures.fluidDepth, Textures.emissive, Textures.skybox);
        pushUBO.updateWriteTex(Textures.colors1, Textures.depth1, Textures.norms1, Textures.reflections);
        pushUBO.push();
        updateComputePipeline(Pipelines.DDA);
        bindComputeImages(stack, new Texture[]{Textures.colors1, Textures.norms1}, Textures.depth1);
        float scale = Settings.upscaled ? 16.f : 8.f;
        int x = ((int)Math.ceil(eWidth/scale)), y = ((int)Math.ceil(eHeight/scale));
        int tilesPerRow = (x+swizzle-1)/swizzle;
        VkMemoryBarrier2.Buffer barrier = VkMemoryBarrier2.calloc(1, stack)
                .sType(VK13.VK_STRUCTURE_TYPE_MEMORY_BARRIER_2)
                .srcStageMask(VK13.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT)
                .srcAccessMask(VK13.VK_ACCESS_2_MEMORY_READ_BIT | VK13.VK_ACCESS_2_MEMORY_WRITE_BIT)
                .dstStageMask(VK13.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT)
                .dstAccessMask(VK13.VK_ACCESS_2_MEMORY_READ_BIT | VK13.VK_ACCESS_2_MEMORY_WRITE_BIT);
        VkDependencyInfo dependencyInfo = VkDependencyInfo.calloc(stack)
                .sType(VK13.VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
                .pMemoryBarriers(barrier);
        vkCmdPipelineBarrier2(currentCmdBuffer, dependencyInfo);
        vkCmdDispatch(currentCmdBuffer, tilesPerRow*swizzle*y, 1, 1);
        vkCmdPipelineBarrier2(currentCmdBuffer, dependencyInfo);
        unbindComputeImages(stack, new long[]{Textures.colors1.image, Textures.norms1.image}, Textures.depth1.image);
    }
    public static void drawSSAO(MemoryStack stack) {
        pushUBO.updateTex(Textures.blueNoise, Textures.colors1, Textures.depth1, Textures.norms1);
        pushUBO.updateWriteTex(Textures.reflections, Textures.reflections, Textures.reflections, Textures.reflections);
        pushUBO.push();
        updatePipeline(Pipelines.SSAO);
        bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colors2}, Textures.depth2, 1, true, true);
        vkCmdDraw(currentCmdBuffer, 3, 1, 0, 0);
        unbindImagesDrawingTo(stack, new long[]{Textures.colors2.image}, Textures.depth2.image);
    }
    public static void drawAA(MemoryStack stack) {
        if (Settings.taaEnabled || Settings.upscaled) {
            updatePipeline(Pipelines.AA);
            bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colorsOld}, Textures.depthOld, 1, false, false);
            unbindImagesDrawingTo(stack, new long[]{Textures.colorsOld.image}, Textures.depthOld.image);

            pushUBO.updateTex(Textures.colors2, Textures.depth1, Textures.norms1);
            pushUBO.updateWriteTex(Textures.colorsOld, Textures.depthOld, null, null);
            pushUBO.push();
            bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colors1}, Textures.depth2, 1, true, true);
            vkCmdDraw(currentCmdBuffer, 3, 1, 0, 0);
            unbindImagesDrawingTo(stack, new long[]{Textures.colors1.image}, Textures.depth2.image);

            pushUBO.updateTex(Textures.colors1, Textures.depth1, null);
            pushUBO.push();
            updatePipeline(Pipelines.AA_HISTORY);
            bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colorsOld}, Textures.depthOld, 1, true, true);
            vkCmdDraw(currentCmdBuffer, 3, 1, 0, 0);
            unbindImagesDrawingTo(stack, new long[]{Textures.colorsOld.image}, Textures.depthOld.image);

            bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colors2}, Textures.depth2, 1, true, true);
            vkCmdDraw(currentCmdBuffer, 3, 1, 0, 0);
            unbindImagesDrawingTo(stack, new long[]{Textures.colors2.image}, Textures.depth2.image);
        }
    }
    public static void drawBlur(MemoryStack stack) {
        pushUBO.updateTex(Textures.colors2, Textures.emissive, null);
        pushUBO.push();
        updatePipeline(Pipelines.BLUR_HORIZONTAL);
        bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.blurred_horizontally, Textures.bloom_horizontally}, Textures.depth2, 4, true, true);
        vkCmdDraw(currentCmdBuffer, 3, 1, 0, 0);
        unbindImagesDrawingTo(stack, new long[]{Textures.blurred_horizontally.image, Textures.bloom_horizontally.image}, Textures.depth2.image);
        pushUBO.updateTex(Textures.bloom_horizontally, Textures.blurred_horizontally, null);
        pushUBO.push();
        updatePipeline(Pipelines.BLUR_VERTICAL);
        bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.blurred, Textures.bloom}, Textures.depth2, 4, true, true);
        vkCmdDraw(currentCmdBuffer, 3, 1, 0, 0);
        unbindImagesDrawingTo(stack, new long[]{Textures.blurred.image, Textures.bloom.image}, Textures.depth2.image);
    }
    public static void drawGUI(MemoryStack stack) {
        pushUBO.updateTex(Textures.colors2, Textures.blurred, Textures.bloom);
        pushUBO.updateWriteTex(Textures.gui, Textures.items, null, null);
        pushUBO.push();
        updatePipeline(Pipelines.GUI);
        bindImagesToDrawTo(stack, currentPipeline.vkPipeline, new Texture[]{Textures.colors1}, Textures.depth2, 1, true, true);
        Renderer.drawQuad(new Matrix4f().translate(-1.f, -1.f, 0.f).scale(2), new Vector4f(-1.f));
        if (Main.currentTick-player.tickDied > 150) {
            GUI.draw();
        }
        unbindImagesDrawingTo(stack, new long[]{Textures.colors1.image}, Textures.depth2.image);
    }

    public static void updatePipeline(Pipeline pipeline) {
        currentPipeline = pipeline;
        vkCmdBindPipeline(currentCmdBuffer, VK_PIPELINE_BIND_POINT_GRAPHICS, currentPipeline.vkPipeline);
    }
    public static void updateComputePipeline(ComputePipeline pipeline) {
        currentComputePipeline = pipeline;
        vkCmdBindPipeline(currentCmdBuffer, VK_PIPELINE_BIND_POINT_COMPUTE, currentComputePipeline.vkPipeline);
    }

    public static void drawHeightmapDebug() {
        int playerRX = (int)(player.pos.x()/regionSize), playerRZ = (int)(player.pos.z()/regionSize);
        long rP2D = packRegionPos(playerRX, 0, playerRZ);
        Region2D region2D = getRegion2D(rP2D);
        if (region2D != null) {
            int offX = region2D.rXI*regionSize, offZ = region2D.rZI*regionSize;
            for (int x = 0; x < regionSize; x++) {
                for (int z = 0; z < regionSize; z++) {
                    drawCube(new Matrix4f().setTranslation((float)((offX+x+0.5d)-warpOffset.x()), (float)((Earth.GROUND_LEVEL+region2D.heights[Region2D.packLocalPos(x, z)]+0.5d)-warpOffset.y()), (float)((offZ+z+0.5d)-warpOffset.z())).scale(1.05f), new Vector4f(((float)x)/regionSize, 0.5f, ((float)z)/regionSize, 1.f));
                }
            }
        }
    }
    public static void drawClouds() {
        if (worldType.getFogginess() > 0.5f) {
            double yOffset = Main.player.getCameraTranslationInterpolatedUnwrapped().y();
            float wrapElevationNegation = (float)(yOffset-(yOffset%World.height))+modelOffset.y();
            Random cloudRand = new Random(911);
            float dist = worldType.getPlanet().pos.distance(StarSystem.pos);
            float brightness = 1+Math.clamp((Math.min(0, StarSystem.relativePos.y()/(0.001f*dist)))/300, -0.7f, -0.01f);
            for (int i = 0; i < 196; i++) {
                float b = Math.max(0.25f, brightness - (cloudRand.nextFloat()*0.34f));
                Vector3f pos = new Vector3f(0, 0, 2000 * (cloudRand.nextFloat() + 0.05f)).rotateY((float) ((cloudRand.nextFloat() * 10) + ((Main.timeMs*0.000005f) * (3 + cloudRand.nextInt(2)))));
                drawCube(new Matrix4f().rotateY(cloudRand.nextFloat() / 10).setTranslation(pos.set(pos.x, cloudRand.nextInt(200) + Earth.SKY_LEVEL - ((Math.abs(pos.x) + Math.abs(pos.z)) / 10) - wrapElevationNegation, pos.z)).scale(50 + cloudRand.nextInt(50), 10 + cloudRand.nextInt(20), 50 + cloudRand.nextInt(50)), new Vector4f(b, b, b, 1.f));
            }
        }
    }
    public static Vector3f[] starColors = new Vector3f[]{new Vector3f(1.0f, 1.05f, 1.1f), new Vector3f(1.f, 0.95f, 0.4f), new Vector3f(1.f, 0.07f, 0), new Vector3f(0.42f, 0.85f, 1.f), new Vector3f(1.f, 1.f, 0.1f)};
    public static void drawStars() {
        //Vector3f interpolatedPlayerPos = Utils.getInterpolatedVec(player.prevPos, player.pos);
        Planet activePlanet = Main.player.getPlanet();
        Quaternionf quaternion = new Quaternionf();
        int amt = 256;
        if (activePlanet != null && Main.currentTick-player.tickDied > 150) {
            quaternion.rotationXYZ(-activePlanet.rot.x, -activePlanet.rot.y, -activePlanet.rot.z);
            float dist = activePlanet.pos.distance(StarSystem.pos);
            amt = (int) -Math.min(0, StarSystem.relativePos.y()/(0.001f*dist));
            amt = Math.min(amt, 256);
        }
        int starDist = Constants.CENTER;
        Random starRand = new Random(seed);
        for (int i = 0; i < amt; i++) {
            Vector3f starPos = new Vector3f(0, starDist * 2, 0)
                    .rotateX(starRand.nextFloat() * 10)
                    .rotateY(starRand.nextFloat() * 10)
                    .rotateZ(starRand.nextFloat() * 10)
                    .rotate(quaternion);
            starPos.set(starPos.x + (starDist / 2f), starPos.y, starPos.z + (starDist / 2f));
            Matrix4f starMatrix = new Matrix4f()
                    .rotateXYZ(starRand.nextFloat(), starRand.nextFloat(), starRand.nextFloat())
                    .setTranslation(starPos)
                    .scale(4000000);
            Vector3f color = (starRand.nextFloat() < 0.64f ? new Vector3f(0.97f, 0.98f, 1.f) : starColors[starRand.nextInt(starColors.length - 1)]);
            drawCube(starMatrix, new Vector4f(color.x()*9, color.y()*9, color.z()*9, 1.f));
        }
    }

    public static void drawLine(Vector3f og, Vector3f dest, float width, Vector4f color) {
        Vector3f dir = new Vector3f(dest).sub(og);
        float length = dir.length();
        Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), Utils.normalize(dir));
        width *= Math.max(1, (Math.max(og.distance((float) player.pos.x(), (float) player.pos.y(), (float) player.pos.z()), dest.distance((float) player.pos.x(), (float) player.pos.y(), (float) player.pos.z()))/(width*300f))-1.5f);
        Renderer.drawCube(new Matrix4f().rotation(rot).setTranslation(og).translate(0, length*0.5f, 0).scale(width, length, width), color);
    }
    public static void drawLineFixedWidth(Vector3f og, Vector3f dest, float width, Vector4f color) {
        Vector3f dir = new Vector3f(dest).sub(og);
        float length = dir.length();
        Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), Utils.normalize(dir));
        Renderer.drawCube(new Matrix4f().rotation(rot).setTranslation(og).translate(0, length*0.5f, 0).scale(width, length, width), color);
    }
    public static void drawLineFixedWidth(Vector3f og, Vector3f dest, Quaternionf rotation, float width, float thickness, Vector4f color) {
        Vector3f dir = new Vector3f(dest).sub(og);
        float length = dir.length();
        Quaternionf rot = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), Utils.normalize(dir)).mul(rotation);
        Renderer.drawCube(new Matrix4f().rotation(rot).setTranslation(og).translate(0, length*0.5f, 0).scale(width, length, thickness), color);
    }
    public static void drawCube(Matrix4f modelMatrix, Vector4f color) {
        pushUBO.update(modelMatrix, color);
        pushUBO.push();
        vkCmdDrawIndexed(currentCmdBuffer, Models.CUBE.indexCount, 1, Models.CUBE.indexOffset/Index.SIZE, 0, 0);
    }
    public static void drawCubeInv(Matrix4f modelMatrix, Vector4f color) {
        pushUBO.update(modelMatrix, color);
        pushUBO.push();
        vkCmdDrawIndexed(currentCmdBuffer, Models.CUBE_INV.indexCount, 1, Models.CUBE_INV.indexOffset/Index.SIZE, Models.CUBE_INV.vertexOffset/Vertex.SIZE, 0);
    }
    public static void drawCubeUncentered(Matrix4f modelMatrix, Vector4f color) {
        pushUBO.update(modelMatrix, color);
        pushUBO.push();
        vkCmdDrawIndexed(currentCmdBuffer, Models.CUBE_UNCENTERED.indexCount, 1, Models.CUBE_UNCENTERED.indexOffset/Index.SIZE, Models.CUBE_UNCENTERED.vertexOffset/Vertex.SIZE, 0);
    }
    public static void drawDoubleQuad(Matrix4f modelMatrix, Vector4f color) {
        pushUBO.update(modelMatrix, color);
        pushUBO.push();
        vkCmdDrawIndexed(currentCmdBuffer, Models.DOUBLE_QUAD.indexCount, 1, Models.DOUBLE_QUAD.indexOffset/Index.SIZE, Models.DOUBLE_QUAD.vertexOffset/Vertex.SIZE, 0);
    }
    public static void drawQuad(Matrix4f modelMatrix, Vector4f color) {
        pushUBO.update(modelMatrix, color);
        pushUBO.push();
        vkCmdDrawIndexed(currentCmdBuffer, Models.QUAD.indexCount, 1, Models.QUAD.indexOffset/Index.SIZE, Models.QUAD.vertexOffset/Vertex.SIZE, 0);
    }
    public static void drawQuadCentered(Matrix4f modelMatrix, Vector4f color) {
        pushUBO.update(modelMatrix, color);
        pushUBO.push();
        vkCmdDrawIndexed(currentCmdBuffer, Models.QUAD_CENTERED.indexCount, 1, Models.QUAD_CENTERED.indexOffset/Index.SIZE, Models.QUAD_CENTERED.vertexOffset/Vertex.SIZE, 0);
    }

    public static boolean startCommandBuffers(MemoryStack stack) {
        long startTime = System.currentTimeMillis();
        VkSemaphoreWaitInfo semaphoreWaitInfo = VkSemaphoreWaitInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_SEMAPHORE_WAIT_INFO)
                .flags(0)
                .semaphoreCount(1)
                .pSemaphores(stack.longs(SyncObjects.timelineSemaphore))
                .pValues(stack.longs(timeline));
        int waitResult = vkWaitSemaphores(vkDevice, semaphoreWaitInfo, Long.MAX_VALUE);
        if (waitResult != VK_SUCCESS) {throw new RuntimeException("Failed to wait for timeline semaphore: "+waitResult);}
        long took = (System.currentTimeMillis()-startTime);
        if (took > 100) {
            System.out.println("Took " + took + "ms to start cmd buffer on frame "+totalFrames+" with frame idx "+frameIdx+" and image idx "+imageIdx+". ");
        }

        IntBuffer imageIdxBuf = stack.mallocInt(1);
        int result = vkAcquireNextImageKHR(vkDevice, vkSwapchain, Long.MAX_VALUE, imageAvailableSemaphores[frameIdx], VK_NULL_HANDLE, imageIdxBuf);
        if (result == VK_ERROR_OUT_OF_DATE_KHR) {
            System.out.print("Out of date!");
            Graphics.rebuild();
            return false;
        } else if (result != VK_SUCCESS && result != VK_SUBOPTIMAL_KHR) {System.err.println("Failed to acquire next image!");}
        imageIdx = imageIdxBuf.get(0);

        currentCmdBuffer = cmdBuffers[frameIdx];

//        waitResult = vkWaitForFences(vkDevice, cmdFences[frameIdx], true, Long.MAX_VALUE);
//        if (waitResult != VK_SUCCESS) {throw new RuntimeException("Failed to wait for cmd fence: "+waitResult);}
//        vkResetFences(vkDevice, cmdFences[frameIdx]);
        vkResetCommandBuffer(currentCmdBuffer, 0);
        CmdBufferHelper.recordCmdBuffer(stack, currentCmdBuffer);

        BufferHelper.endCopyCmdBuffer(stack);
        BufferHelper.startCopyCmdBuffer(stack);
        return true;
    }
    public static void submitCommandBuffers(MemoryStack stack) {
        vkEndCommandBuffer(currentCmdBuffer);
        timeline++;
        VkTimelineSemaphoreSubmitInfo timelineInfo = VkTimelineSemaphoreSubmitInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_TIMELINE_SEMAPHORE_SUBMIT_INFO)
                .pWaitSemaphoreValues(stack.longs())
                .pSignalSemaphoreValues(stack.longs(0L, timeline));
        VkSubmitInfo submitInfo = VkSubmitInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_SUBMIT_INFO)
                .pNext(timelineInfo.address())
                .waitSemaphoreCount(1)
                .pWaitSemaphores(stack.longs(imageAvailableSemaphores[frameIdx]))
                .pWaitDstStageMask(stack.ints(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT))
                .pCommandBuffers(stack.pointers(currentCmdBuffer.address()))
                .pSignalSemaphores(stack.longs(renderFinishedSemaphores[imageIdx], timelineSemaphore));
        int result = vkQueueSubmit(graphicsQueue, submitInfo, VK_NULL_HANDLE); //cmdFences[frameIdx]
        if (result != VK_SUCCESS) {throw new RuntimeException("Failed to submit queue: "+result);}

        VkPresentInfoKHR presentInfo = VkPresentInfoKHR.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_PRESENT_INFO_KHR)
                .pWaitSemaphores(stack.longs(renderFinishedSemaphores[imageIdx]))
                .swapchainCount(1)
                .pSwapchains(stack.longs(vkSwapchain))
                .pImageIndices(stack.ints(imageIdx));
        result = vkQueuePresentKHR(graphicsQueue, presentInfo);
        if (result != VK_ERROR_OUT_OF_DATE_KHR && result != VK_SUCCESS && result != VK_SUBOPTIMAL_KHR) {throw new RuntimeException("Failed to queue present!");}
        incFrameIdx();
    }
    public static void incFrameIdx() {
        totalFrames++;
        frameIdx++;
        if (imageIdx >= Swapchain.images.length) {
            firstImages = false;
        }
        if (frameIdx >= FRAMES_IN_FLIGHT) {frameIdx = 0;}
    }
    public static void unbindImagesDrawingTo(MemoryStack stack, long[] images, long depthImage) {
        vkCmdEndRendering(currentCmdBuffer);
        for (long image : images) {
            ImageHelper.transitionImageLayout(stack, currentCmdBuffer, VK_IMAGE_ASPECT_COLOR_BIT, image, 1,
                    VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL, VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                    VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT, VK_ACCESS_2_SHADER_SAMPLED_READ_BIT,
                    VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT, VK_PIPELINE_STAGE_2_FRAGMENT_SHADER_BIT);
        }
        ImageHelper.transitionImageLayout(stack, currentCmdBuffer, VK_IMAGE_ASPECT_DEPTH_BIT, depthImage, 1,
                VK_IMAGE_LAYOUT_DEPTH_ATTACHMENT_OPTIMAL, VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT, VK_ACCESS_2_SHADER_SAMPLED_READ_BIT,
                VK_PIPELINE_STAGE_2_EARLY_FRAGMENT_TESTS_BIT | VK_PIPELINE_STAGE_2_LATE_FRAGMENT_TESTS_BIT, VK_PIPELINE_STAGE_2_FRAGMENT_SHADER_BIT);
    }
    public static void bindImagesToDrawTo(MemoryStack stack, long pipeline, Texture[] textures, Texture depthTex, int upscaling, boolean clearColor, boolean clearDepth) {
        VkRenderingAttachmentInfo.Buffer colorAttachments = getColorAttachments(stack, currentCmdBuffer, textures, clearColor);
        VkRenderingAttachmentInfo depthAttachment = getDepthAttachment(stack, currentCmdBuffer, depthTex.image, depthTex.imageView, depthTex.isLayoutUnset() ? VK_IMAGE_LAYOUT_UNDEFINED : VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL, clearDepth);
        depthTex.layoutUnset = false;
        int w = eWidth/upscaling, h = eHeight/upscaling;
        VkRect2D renderArea = VkRect2D.calloc(stack)
                .offset(VkOffset2D.calloc(stack).set(0, 0))
                .extent(VkExtent2D.calloc(stack).width(w).height(h));
        VkRenderingInfo renderingInfo = VkRenderingInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_RENDERING_INFO)
                .renderArea(renderArea)
                .layerCount(1)
                .pColorAttachments(colorAttachments)
                .pDepthAttachment(depthAttachment);
//        if (upscaling == 1 && Settings.upscaled) {
//            VkRenderingFragmentShadingRateAttachmentInfoKHR rateAttachment = getRateAttachment(stack, currentCmdBuffer, Textures.vrs);
//            renderingInfo.pNext(rateAttachment);
//        }
        vkCmdBeginRendering(currentCmdBuffer, renderingInfo);
        vkCmdSetViewport(currentCmdBuffer, 0, VkViewport.calloc(1, stack).x(0).y(0).width(w).height(h).minDepth(0).maxDepth(1));
        vkCmdSetScissor(currentCmdBuffer, 0, VkRect2D.calloc(1, stack).offset(VkOffset2D.calloc(stack).set(0, 0)).extent(VkExtent2D.calloc(stack).width(w).height(h)));
    }
    public static void bindComputeImages(MemoryStack stack, Texture[] textures, Texture depthTex) {
//        VkImageSubresourceRange range = VkImageSubresourceRange.calloc(stack)
//                .aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
//                .levelCount(1)
//                .layerCount(1);
//        VkClearColorValue clearColor = VkClearColorValue.calloc(stack).float32(stack.floats(0.f, 0.f, 0.f, 0.f));
        for (Texture tex : textures) {
            ImageHelper.transitionStorageWrite(stack, currentCmdBuffer, tex);
//            vkCmdClearColorImage(currentCmdBuffer, tex.image, VK_IMAGE_LAYOUT_GENERAL, clearColor, range);
        }
        ImageHelper.transitionStorageWrite(stack, currentCmdBuffer, depthTex);
//        vkCmdClearColorImage(currentCmdBuffer, depthTex.image, VK_IMAGE_LAYOUT_GENERAL, clearColor, range);
    }
    public static void unbindComputeImages(MemoryStack stack, long[] images, long depthImage) {
        for (long image : images) {
            ImageHelper.transitionImageLayout(stack, currentCmdBuffer, VK_IMAGE_ASPECT_COLOR_BIT, image, 1,
                    VK_IMAGE_LAYOUT_GENERAL, VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                    VK_ACCESS_2_SHADER_WRITE_BIT, VK_ACCESS_2_SHADER_SAMPLED_READ_BIT,
                    VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT, VK_PIPELINE_STAGE_2_FRAGMENT_SHADER_BIT);
        }
        ImageHelper.transitionImageLayout(stack, currentCmdBuffer, VK_IMAGE_ASPECT_COLOR_BIT, depthImage, 1,
                VK_IMAGE_LAYOUT_GENERAL, VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL,
                VK_ACCESS_2_SHADER_WRITE_BIT, VK_ACCESS_2_SHADER_SAMPLED_READ_BIT,
                VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT, VK_PIPELINE_STAGE_2_FRAGMENT_SHADER_BIT);
    }
    public static VkRenderingAttachmentInfo.Buffer getColorAttachments(MemoryStack stack, VkCommandBuffer cmdBuffer, Texture[] textures, boolean clear) {
        VkRenderingAttachmentInfo.Buffer attachmentInfo = VkRenderingAttachmentInfo.calloc(textures.length, stack);
        for (int i = 0; i < textures.length; i++) {
            Texture tex = textures[i];
            int prevLayout = tex.isLayoutUnset() ? VK_IMAGE_LAYOUT_UNDEFINED : VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL;
            ImageHelper.transitionImageLayout(stack, cmdBuffer, VK_IMAGE_ASPECT_COLOR_BIT, tex.image, 1,
                    prevLayout, VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL,
                    prevLayout == VK_IMAGE_LAYOUT_UNDEFINED ? VK_ACCESS_2_NONE : VK_ACCESS_2_SHADER_SAMPLED_READ_BIT, clear ? VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT : VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT | VK_ACCESS_2_COLOR_ATTACHMENT_READ_BIT,
                    prevLayout == VK_IMAGE_LAYOUT_UNDEFINED ? VK_PIPELINE_STAGE_2_TOP_OF_PIPE_BIT : VK_PIPELINE_STAGE_2_FRAGMENT_SHADER_BIT, VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT);
            tex.layoutUnset = false;
            attachmentInfo.get(i)
                    .sType(VK_STRUCTURE_TYPE_RENDERING_ATTACHMENT_INFO)
                    .imageView(tex.imageView)
                    .imageLayout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL)
                    .loadOp(clear ? VK_ATTACHMENT_LOAD_OP_CLEAR : VK_ATTACHMENT_LOAD_OP_LOAD)
                    .storeOp(VK_ATTACHMENT_STORE_OP_STORE);
            attachmentInfo.clearValue().color().float32(0, 0.0f).float32(1, 0.0f).float32(2, 0.0f).float32(3, 0.0f);
        }
        return attachmentInfo;
    }
    public static void unbindPresentImage(MemoryStack stack) {
        vkCmdEndRendering(currentCmdBuffer);
        ImageHelper.transitionImageLayout(stack, currentCmdBuffer, VK_IMAGE_ASPECT_COLOR_BIT, Swapchain.images[imageIdx], 1,
                VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL, VK_IMAGE_LAYOUT_PRESENT_SRC_KHR,
                VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT, VK_ACCESS_2_NONE,
                VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT, VK_PIPELINE_STAGE_2_NONE);
    }
    public static void bindPresentImage(MemoryStack stack) {
        VkRenderingAttachmentInfo.Buffer colorAttachment = getPresentColorAttachment(stack, currentCmdBuffer, images[imageIdx], imageViews[imageIdx], firstImages ? VK_IMAGE_LAYOUT_UNDEFINED : VK_IMAGE_LAYOUT_PRESENT_SRC_KHR);
        VkRenderingAttachmentInfo depthAttachment = getDepthAttachment(stack, currentCmdBuffer, depthImage, depthImageView, VK_IMAGE_LAYOUT_UNDEFINED, true);
        VkRect2D renderArea = VkRect2D.calloc(stack)
                .offset(VkOffset2D.calloc(stack).set(0, 0))
                .extent(VkExtent2D.calloc(stack).width(eWidth).height(eHeight));
        VkRenderingInfo renderingInfo = VkRenderingInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_RENDERING_INFO)
                .renderArea(renderArea)
                .layerCount(1)
                .pColorAttachments(colorAttachment)
                .pDepthAttachment(depthAttachment);
        vkCmdBeginRendering(currentCmdBuffer, renderingInfo);
        updatePipeline(Pipelines.PRESENT);
        vkCmdSetViewport(currentCmdBuffer, 0, VkViewport.calloc(1, stack).x(0).y(0).width(eWidth).height(eHeight).minDepth(0).maxDepth(1));
        vkCmdSetScissor(currentCmdBuffer, 0, VkRect2D.calloc(1, stack).offset(VkOffset2D.calloc(stack).set(0, 0)).extent(VkExtent2D.calloc(stack).width(eWidth).height(eHeight)));
    }

    public static VkRenderingAttachmentInfo.Buffer getPresentColorAttachment(MemoryStack stack, VkCommandBuffer cmdBuffer, long image, long imageView, int prevLayout) {
        ImageHelper.transitionImageLayout(stack, cmdBuffer, VK_IMAGE_ASPECT_COLOR_BIT, image, 1,
                prevLayout, VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL,
                VK_ACCESS_2_NONE, VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT,
                VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT, VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT);
        VkRenderingAttachmentInfo.Buffer attachmentInfo = VkRenderingAttachmentInfo.calloc(1, stack)
                .sType(VK_STRUCTURE_TYPE_RENDERING_ATTACHMENT_INFO)
                .imageView(imageView)
                .imageLayout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL)
                .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR)
                .storeOp(VK_ATTACHMENT_STORE_OP_STORE);
        attachmentInfo.clearValue().color().float32(0, 0.0f).float32(1, 0.0f).float32(2, 0.0f).float32(3, 0.0f);
        return attachmentInfo;
    }
    public static VkRenderingAttachmentInfo getDepthAttachment(MemoryStack stack, VkCommandBuffer cmdBuffer, long image, long imageView, int prevLayout, boolean clear) {
        if (depthImage == image) {
            ImageHelper.transitionImageLayout(stack, cmdBuffer, VK_IMAGE_ASPECT_DEPTH_BIT, image, 1,
                    VK_IMAGE_LAYOUT_UNDEFINED, VK_IMAGE_LAYOUT_DEPTH_ATTACHMENT_OPTIMAL,
                    VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT, clear ? VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT : VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT | VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_READ_BIT,
                    VK_PIPELINE_STAGE_2_EARLY_FRAGMENT_TESTS_BIT | VK_PIPELINE_STAGE_2_LATE_FRAGMENT_TESTS_BIT, VK_PIPELINE_STAGE_2_EARLY_FRAGMENT_TESTS_BIT | VK_PIPELINE_STAGE_2_LATE_FRAGMENT_TESTS_BIT);
        } else {
            ImageHelper.transitionImageLayout(stack, cmdBuffer, VK_IMAGE_ASPECT_DEPTH_BIT, image, 1,
                    prevLayout, VK_IMAGE_LAYOUT_DEPTH_ATTACHMENT_OPTIMAL,
                    VK_ACCESS_2_NONE, clear ? VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT : VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT | VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_READ_BIT,
                    VK_PIPELINE_STAGE_2_NONE, VK_PIPELINE_STAGE_2_EARLY_FRAGMENT_TESTS_BIT | VK_PIPELINE_STAGE_2_LATE_FRAGMENT_TESTS_BIT);
        }
        VkRenderingAttachmentInfo attachmentInfo = VkRenderingAttachmentInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_RENDERING_ATTACHMENT_INFO)
                .imageView(imageView)
                .imageLayout(VK_IMAGE_LAYOUT_DEPTH_ATTACHMENT_OPTIMAL)
                .loadOp(clear ? VK_ATTACHMENT_LOAD_OP_CLEAR : VK_ATTACHMENT_LOAD_OP_LOAD)
                .storeOp(VK_ATTACHMENT_STORE_OP_STORE);
        attachmentInfo.clearValue().depthStencil().depth(0.f);
        return attachmentInfo;
    }

    public static int gigabyte = 1000000000;
    public static final int stagingBufSize = (int) (gigabyte*0.1f);
    public static int voxelSSBOSize = gigabyte*2;
    public static int lightSSBOSize = (int) (gigabyte*1.5f);
    public static int chunkArrSize = sizeChunks*sizeChunks*heightChunks;
    public static int chunkByteSize = 7*4;
    public static int chunkSSBOSize = chunkArrSize*chunkByteSize;
    public static PointerBuffer blocks;
    public static PointerBuffer lights;
    public static Long2LongOpenHashMap chunkBlockAllocs;
    public static Long2LongOpenHashMap chunkLightBlockAllocs;
    public static Buffer stagingBuffer = null;
    public static long stagingPos = 0;
    public static void fillSSBOs(MemoryStack stack) {
        long startTime = System.currentTimeMillis();
        if (blocks != null) {
            vmaDestroyVirtualBlock(blocks.get(0));
            vmaDestroyVirtualBlock(lights.get(0));
        }
        blocks = BufferUtils.createPointerBuffer(1);
        lights = BufferUtils.createPointerBuffer(1);
        VmaVirtualBlockCreateInfo blockCreateInfo = VmaVirtualBlockCreateInfo.calloc(stack);
        blockCreateInfo.size(voxelSSBOSize);
        vmaCreateVirtualBlock(blockCreateInfo, blocks);
        chunkBlockAllocs = new Long2LongOpenHashMap(chunkArrSize);
        VmaVirtualBlockCreateInfo lightBlockCreateInfo = VmaVirtualBlockCreateInfo.calloc(stack);
        lightBlockCreateInfo.size(lightSSBOSize);
        vmaCreateVirtualBlock(lightBlockCreateInfo, lights);
        chunkLightBlockAllocs = new Long2LongOpenHashMap(chunkArrSize);

//        Buffer chunkStaging = new Buffer(stack, chunkSSBOSize, VK_BUFFER_USAGE_TRANSFER_SRC_BIT, VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT, true);
//        VkBufferCopy.Buffer chunkBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(0).dstOffset(0).size(chunkSSBOSize);
//        vkCmdCopyBuffer(currentCmdBuffer, chunkStaging.buffer[0], chunkSSBO.buffer[0], chunkBufferCopy);
//        Buffer voxelStaging = new Buffer(stack, voxelSSBOSize, VK_BUFFER_USAGE_TRANSFER_SRC_BIT, VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT, true);
//        VkBufferCopy.Buffer voxelBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(0).dstOffset(0).size(voxelSSBOSize);
//        vkCmdCopyBuffer(currentCmdBuffer, voxelStaging.buffer[0], voxelSSBO.buffer[0], voxelBufferCopy);
//        Buffer lightChunkStaging = new Buffer(stack, chunkSSBOSize, VK_BUFFER_USAGE_TRANSFER_SRC_BIT, VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT, true);
//        VkBufferCopy.Buffer lightChunkBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(0).dstOffset(0).size(chunkSSBOSize);
//        vkCmdCopyBuffer(currentCmdBuffer, lightChunkStaging.buffer[0], lightChunkSSBO.buffer[0], lightChunkBufferCopy);
//        Buffer lightStaging = new Buffer(stack, lightSSBOSize, VK_BUFFER_USAGE_TRANSFER_SRC_BIT, VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT, true);
//        VkBufferCopy.Buffer lightBufferCopy = VkBufferCopy.calloc(1, stack).srcOffset(0).dstOffset(0).size(lightSSBOSize);
//        vkCmdCopyBuffer(currentCmdBuffer, lightStaging.buffer[0], lightSSBO.buffer[0], lightBufferCopy);
        if (stagingBuffer == null) {
            stagingBuffer = new Buffer(stack, stagingBufSize, VK_BUFFER_USAGE_TRANSFER_SRC_BIT, VK_MEMORY_PROPERTY_HOST_VISIBLE_BIT | VK_MEMORY_PROPERTY_HOST_COHERENT_BIT, false);
        }
        ssboBarriers(stack);
        System.out.println("Took "+(System.currentTimeMillis()-startTime)+"ms to fill SSBOs.");
    }
    public static void ssboBarriers(MemoryStack stack) {
        VkBufferMemoryBarrier2.Buffer barrierBuf = VkBufferMemoryBarrier2.calloc(4, stack);
        barrierBuf.get(0)
                .sType(VK_STRUCTURE_TYPE_BUFFER_MEMORY_BARRIER_2)
                .srcStageMask(VK_PIPELINE_STAGE_2_ALL_TRANSFER_BIT)
                .srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
                .dstStageMask(VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT)
                .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .buffer(chunkSSBO.buffer[0])
                .offset(0).size(chunkSSBOSize);
        barrierBuf.get(1)
                .sType(VK_STRUCTURE_TYPE_BUFFER_MEMORY_BARRIER_2)
                .srcStageMask(VK_PIPELINE_STAGE_2_ALL_TRANSFER_BIT)
                .srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
                .dstStageMask(VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT)
                .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .buffer(voxelSSBO.buffer[0])
                .offset(0).size(voxelSSBOSize);
        barrierBuf.get(2)
                .sType(VK_STRUCTURE_TYPE_BUFFER_MEMORY_BARRIER_2)
                .srcStageMask(VK_PIPELINE_STAGE_2_ALL_TRANSFER_BIT)
                .srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
                .dstStageMask(VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT)
                .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .buffer(lightChunkSSBO.buffer[0])
                .offset(0).size(chunkSSBOSize);
        barrierBuf.get(3)
                .sType(VK_STRUCTURE_TYPE_BUFFER_MEMORY_BARRIER_2)
                .srcStageMask(VK_PIPELINE_STAGE_2_ALL_TRANSFER_BIT)
                .srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
                .dstStageMask(VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT)
                .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .buffer(lightSSBO.buffer[0])
                .offset(0).size(lightSSBOSize);
        VkDependencyInfo dependencyInfo = VkDependencyInfo.calloc(stack)
                .sType(VK13.VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
                .pBufferMemoryBarriers(barrierBuf);
        vkCmdPipelineBarrier2(currentCmdBuffer, dependencyInfo);
    }
    public static void atlasBarriers(MemoryStack stack) {
        VkBufferMemoryBarrier2.Buffer barrierBuf = VkBufferMemoryBarrier2.calloc(1, stack);
        barrierBuf.get(0)
                .sType(VK_STRUCTURE_TYPE_BUFFER_MEMORY_BARRIER_2)
                .srcStageMask(VK_PIPELINE_STAGE_2_ALL_TRANSFER_BIT)
                .srcAccessMask(VK_ACCESS_TRANSFER_WRITE_BIT)
                .dstStageMask(VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT)
                .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .buffer(BlockTypes.atlasBuffer.buffer[0])
                .offset(0).size(BlockTypes.atlasBuffer.size);
        VkDependencyInfo dependencyInfo = VkDependencyInfo.calloc(stack)
                .sType(VK13.VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
                .pBufferMemoryBarriers(barrierBuf);
        vkCmdPipelineBarrier2(currentCmdBuffer, dependencyInfo);
    }
    public static final int stagingAlignment = 4;
    public static long alignStaging(int reqSpace) {
        stagingPos = (stagingPos + (stagingAlignment - 1)) & -stagingAlignment;
        long startPos = stagingPos;
        stagingPos += reqSpace;
        return stagingPos >= stagingBufSize ? -1 : startPos;
    }

    public static void cleanup() {
        System.out.println("Cleaning up renderer. ");
        long pointer = blocks.get(0);
        for (LongIterator iterator = chunkBlockAllocs.values().longIterator(); iterator.hasNext();) {
            vmaVirtualFree(pointer, iterator.nextLong());
        }
        vmaDestroyVirtualBlock(blocks.get(0));
        pointer = lights.get(0);
        for (LongIterator iterator = chunkLightBlockAllocs.values().longIterator(); iterator.hasNext();) {
            vmaVirtualFree(pointer, iterator.nextLong());
        }
        vmaDestroyVirtualBlock(lights.get(0));
    }
}
