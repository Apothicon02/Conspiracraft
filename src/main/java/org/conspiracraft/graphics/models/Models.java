package org.conspiracraft.graphics.models;

import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import org.conspiracraft.graphics.Renderer;
import org.conspiracraft.utils.Utils;
import org.lwjgl.system.MemoryUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class Models {
    public static List<Model> models = new ArrayList<>(List.of());

    public static Model CUBE;
    public static Model CUBE_INV;
    public static Model CUBE_UNCENTERED;
    public static Model QUAD;
    public static Model QUAD_CENTERED;
    public static Model DOUBLE_QUAD;

    public static void loadModels(long vertexPtr, long indexPtr) throws IOException {
        CUBE = loadObj(vertexPtr, indexPtr, "generic/model/cube");
        CUBE_INV = loadObj(vertexPtr, indexPtr, "generic/model/cube_inv");
        CUBE_UNCENTERED = loadObj(vertexPtr, indexPtr, "generic/model/cube_uncentered");
        QUAD = loadObj(vertexPtr, indexPtr, "generic/model/quad");
        QUAD_CENTERED = loadObj(vertexPtr, indexPtr, "generic/model/quad_centered");
        DOUBLE_QUAD = loadObj(vertexPtr, indexPtr, "generic/model/double_quad");
    }

    public static IntArrayList indices = new IntArrayList();
    public static FloatArrayList verts = new FloatArrayList();
    public static void clearArrays() {
        indices.clear();
        verts.clear();
    }

    public static Model loadObj(long vertexPtr, long indexPtr, String name) throws IOException {
        clearArrays();
        Utils.readFile("assets/base/"+name+".obj").forEach((String line) -> {
            String[] parts = line.split("\\s+");
            if (parts[0].equals("v")) {
                verts.addLast(Float.parseFloat(parts[1]));
                verts.addLast(Float.parseFloat(parts[2]));
                verts.addLast(Float.parseFloat(parts[3]));
            } else if (parts[0].equals("f")) {
                indices.addLast(Integer.parseInt(parts[1])-1);
                indices.addLast(Integer.parseInt(parts[2])-1);
                indices.addLast(Integer.parseInt(parts[3])-1);
            }
        });
        Model model = new Model(vertexPtr, indexPtr, verts.toFloatArray(), indices.toIntArray());
        models.addLast(model);
        return model;
    }

    public static void cleanup() {
        for (int i = 0; i < models.size(); i++) {
            Model model = models.get(i);
            MemoryUtil.memFree(model.indexData);
            MemoryUtil.memFree(model.vertexData);
        }
    }
}