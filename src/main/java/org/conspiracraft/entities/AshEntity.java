package org.conspiracraft.entities;

import org.conspiracraft.Main;
import org.conspiracraft.audio.AudioController;
import org.conspiracraft.audio.Sounds;
import org.conspiracraft.audio.Source;
import org.conspiracraft.blocks.types.BlockTypes;
import org.conspiracraft.physics.AABB;
import org.conspiracraft.physics.PhysicsHelper;
import org.conspiracraft.utils.Utils;
import org.conspiracraft.world.World;
import org.joml.Matrix4f;
import org.joml.Vector2i;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.ArrayList;

public class AshEntity extends Entity {
    public AshEntity(EntityType type, Vector3d pos, Matrix4f matrix, float scaleOffset) {
        super(type, pos, matrix, scaleOffset);
    }

    @Override
    public boolean playerCollidesWith() {return false;}
    public final static Vector3f up = new Vector3f(0, 1, 0);
    public int randomTicksAlive = 0;
    public boolean everOnSolid = false;
    @Override
    public boolean tick() {
        if (Math.random() < 0.1f) {
            randomTicksAlive++;
            if (randomTicksAlive >= 40) {
                return true;
            }
        }
        if (baseTick()) {return true;}
        Vector3f scale = new Vector3f();
        matrix.getScale(scale);
        Vector3f halfScale = new Vector3f(scale).div(2);
        float modifiedGrav = World.worldType.gravity();
        vel.y -= modifiedGrav;
        AABB footAABB = new AABB(aabb.xMin, aabb.xMax, aabb.yMin - 0.075f, aabb.yMin, aabb.zMin, aabb.zMax);
        int blockOn = PhysicsHelper.getAnyBlock(footAABB).block();
        boolean onSolid = BlockTypes.blockTypes[blockOn >> 16].blockProperties.isCollidable;
        float friction = 0.99f; //1-airFriction=maxFriction
        if (onSolid) {
            friction *= 0.75f;
            if (!everOnSolid) {
                everOnSolid = true;
                Source source = new Source(matrix.getTranslation(new Vector3f()), 0.3f+(float)(Math.random()*0.2f), 0.7f+(float)(Math.random()*0.3f), 0, 0);
                source.play(Sounds.ASH);
                AudioController.disposableSources.add(source);
            }
        }
        vel.mul(friction);
        PhysicsHelper.move(aabb, vel, new ArrayList<>());
        Utils.normalize(dir.set(vel)).negate();
        Matrix4f newMatrix = new Matrix4f().lookAlong(dir, up).invert().scale(scale);
        if (newMatrix.isFinite()) {matrix.set(newMatrix);}
        pos.set(aabb.xMin+halfScale.x(), aabb.yMin+halfScale.y(), aabb.zMin+halfScale.z());
        return false;
    }
}
