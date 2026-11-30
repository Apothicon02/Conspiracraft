package org.conspiracraft.physics;

public class AABB {
    public double xMin, xMax, yMin, yMax, zMin, zMax;
    public AABB(double xMin, double xMax, double yMin, double yMax, double zMin, double zMax) {
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
        this.zMin = zMin;
        this.zMax = zMax;
    }
    public AABB copy() {
        return new AABB(xMin, xMax, yMin, yMax, zMin, zMax);
    }
    public AABB set(AABB source) {
        this.xMin = source.xMin;
        this.xMax = source.xMax;
        this.yMin = source.yMin;
        this.yMax = source.yMax;
        this.zMin = source.zMin;
        this.zMax = source.zMax;
        return this;
    }
    public AABB set(double xMin, double xMax, double yMin, double yMax, double zMin, double zMax) {
        this.xMin = xMin;
        this.xMax = xMax;
        this.yMin = yMin;
        this.yMax = yMax;
        this.zMin = zMin;
        this.zMax = zMax;
        return this;
    }
    public AABB expand(double x, double y, double z) {
        if (x > 0) {xMax += x;} else {xMin += x;}
        if (y > 0) {yMax += y;} else {yMin += y;}
        if (z > 0) {zMax += z;} else {zMax += z;}
        return this;
    }
    public AABB grow(double xyz) {
        return grow(xyz, xyz, xyz);
    }
    public AABB grow(double x, double y, double z) {
        this.xMin -= x;
        this.xMax += x;
        this.yMin -= y;
        this.yMax += y;
        this.zMin -= z;
        this.zMax += z;
        return this;
    }
    public AABB move(double x, double y, double z) {
        this.xMin += x;
        this.xMax += x;
        this.yMin += y;
        this.yMax += y;
        this.zMin += z;
        this.zMax += z;
        return this;
    }

    public boolean intersectsX(AABB against) {
        return (xMin < against.xMax && xMax > against.xMin);
    }
    public boolean intersectsY(AABB against) {
        return (yMin < against.yMax && yMax > against.yMin);
    }
    public boolean intersectsZ(AABB against) {
        return (zMin < against.zMax && zMax > against.zMin);
    }
    public boolean intersects(AABB against) {
        return intersectsX(against) && intersectsY(against) && intersectsZ(against);
    }
    public double clipX(AABB against, double deltaX) {
        if(intersectsY(against) && intersectsZ(against)) {
            if(deltaX > 0 && xMax <= against.xMin) {
                double clip = against.xMin - xMax;
                if (deltaX > clip) {
                    deltaX = clip;
                }
            }
            if (deltaX < 0 && xMin >= against.xMax) {
                double clip = against.xMax - xMin;
                if (deltaX < clip) {
                    deltaX = clip;
                }
            }
            return deltaX;
        }
        return deltaX;
    }
    public double clipY(AABB against, double deltaY) {
        if (intersectsX(against) && intersectsZ(against)) {
            if (deltaY > 0 && yMax <= against.yMin) {
                double clip = against.yMin - yMax;
                if (deltaY > clip) {
                    deltaY = clip;
                }
            }
            if (deltaY < 0 && yMin >= against.yMax) {
                double clip = against.yMax - yMin;
                if (deltaY < clip) {
                    deltaY = clip;
                }
            }
            return deltaY;
        }
        return deltaY;
    }
    public double clipZ(AABB against, double deltaZ) {
        if (intersectsX(against) && intersectsY(against)) {
            if (deltaZ > 0 && zMax <= against.zMin) {
                double clip = against.zMin - zMax;
                if (deltaZ > clip) {
                    deltaZ = clip;
                }
            }
            if (deltaZ < 0 && zMin >= against.zMax) {
                double clip = against.zMax - zMin;
                if (deltaZ < clip) {
                    deltaZ = clip;
                }
            }
            return deltaZ;
        }
        return deltaZ;
    }
    public boolean intersectsLine(double x1, double y1, double z1, double x2, double y2, double z2) {
        double halfX = (xMax - xMin) * 0.5f, halfY = (yMax - yMin) * 0.5f, halfZ = (zMax - zMin) * 0.5f,
                midX = (x1 + x2 - xMin - xMax) * 0.5f, midY = (y1 + y2 - yMin - yMax) * 0.5f, midZ = (z1 + z2 - zMin - zMax) * 0.5f,
                lengthX = (x2 - x1) * 0.5f, lengthY = (y2 - y1) * 0.5f, lengthZ = (z2 - z1) * 0.5f;
        double lengthAbsX = Math.abs(lengthX), lengthAbsY = Math.abs(lengthY), lengthAbsZ = Math.abs(lengthZ);
        return !(Math.abs(midX) > halfX + lengthAbsX || Math.abs(midY) > halfY + lengthAbsY || Math.abs(midZ) > halfZ + lengthAbsZ ||
                Math.abs(midY * lengthZ - midZ * lengthY) > halfY * lengthAbsZ + halfZ * lengthAbsY ||
                Math.abs(midZ * lengthX - midX * lengthZ) > halfZ * lengthAbsX + halfX * lengthAbsZ ||
                Math.abs(midX * lengthY - midY * lengthX) > halfX * lengthAbsY + halfY * lengthAbsX);
    }
}
