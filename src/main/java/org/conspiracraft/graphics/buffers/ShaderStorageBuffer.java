package org.conspiracraft.graphics.buffers;

import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.List;

import static org.lwjgl.vulkan.VK10.*;

public class ShaderStorageBuffer extends Buffer {
    public static List<ShaderStorageBuffer> storageBuffers = new ArrayList<>();

    public int stageFlags;
    public ShaderStorageBuffer(MemoryStack stack, int bufferSize, int stageFlags, boolean temporary) {
        super(stack, bufferSize, VK_BUFFER_USAGE_STORAGE_BUFFER_BIT | VK_BUFFER_USAGE_TRANSFER_DST_BIT, VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT, temporary);
        this.stageFlags = stageFlags;
        storageBuffers.add(this);
    }
}