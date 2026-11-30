package org.conspiracraft.player;

import org.conspiracraft.audio.*;
import org.conspiracraft.blocks.types.BlockType;
import org.conspiracraft.blocks.types.BlockTypes;
import org.conspiracraft.entities.CracksEntity;
import org.conspiracraft.entities.Entity;
import org.conspiracraft.entities.EntityTypes;
import org.conspiracraft.gui.GUI;
import org.conspiracraft.items.ItemUseResult;
import org.conspiracraft.items.types.ItemType;
import org.conspiracraft.physics.DDAResult;
import org.conspiracraft.physics.PhysicsHelper;
import org.conspiracraft.utils.Utils;
import org.conspiracraft.world.World;
import org.joml.*;
import org.conspiracraft.Main;
import org.conspiracraft.Window;
import org.conspiracraft.items.Item;

import java.lang.Math;

import static org.conspiracraft.Main.player;
import static org.conspiracraft.Main.window;

public class HandManager {
    public static int hotbarSlot = 0;
    public static float prevTilt = 0;
    public static float tilt = 0;
    public static float tiltTarget = 0;
    public static long delayStart = 0;
    public static int delay = 0;
    public static float tiltSpeedOverride = 0.f;

    public static boolean lmbDown = false, mmbDown = false, rmbDown = false;
    public static void input() {
        if (!GUI.inventoryOpen) {
            if (player.inputHandler.scroll.y > 0) {
                hotbarSlot++;
                if (hotbarSlot >= player.inv.menu.slotAmt) {
                    hotbarSlot = 0;
                }
            } else if (player.inputHandler.scroll.y < 0) {
                hotbarSlot--;
                if (hotbarSlot < 0) {
                    hotbarSlot = player.inv.menu.slotAmt - 1;
                }
            }
        }
        lmbDown = player.inputHandler.leftButtonPressed;
        mmbDown = player.inputHandler.middleButtonPressed;
        rmbDown = player.inputHandler.rightButtonPressed;
    }
    public static DDAResult ddaResult = null;
    public static void useHands(Window window) {
        Item selectedItem = player.inv.getSelectedItem(true);
        ddaResult = PhysicsHelper.dda(player.getCameraTranslationGlobal(), new Vector3d(player.camera.getForward()), 1000);
        if (ddaResult != null && ddaResult.hitAnything) {
            player.selectedBlock.set(ddaResult.hit.x(), ddaResult.hit.y(), ddaResult.hit.z());
            player.prevSelectedBlock.set(ddaResult.prevHit.x(), ddaResult.prevHit.y(), ddaResult.prevHit.z());
        } else {
            player.selectedBlock.set(-1);
            player.prevSelectedBlock.set(-1);
        }
        if (Main.timeMsLong - delayStart >= delay) {
            delayStart = Main.timeMsLong;
            delay = 0;
            int block = World.getBlock(player.selectedBlock.x(), player.selectedBlock.y(), player.selectedBlock.z());
            if (rmbDown && !player.crouching) {
                BlockType blockType = BlockTypes.blockTypes[block >> 16];
                if (blockType != null) {
                    delay = blockType.use(player.selectedBlock, block);
                }
            }
            if (delay == 0) { //if block did no interaction
                float blockSoundGain = 0.f;
                if (!(selectedItem == null || selectedItem.amount <= 0)) {
                    ItemUseResult result = selectedItem.use(ddaResult);
                    delay = result.delay();
                    selectedItem = result.item();
                    blockSoundGain = result.blockSoundGain();
                    player.inv.menu.setItem(hotbarSlot, selectedItem);
                }
                if (delay == 0) { //if item did no interaction
                    if (lmbDown) {
                        delay = mine(player.creative ? 2400 : 24);
                        blockSoundGain = 1.f;
                    }
                }
                if (blockSoundGain > 0.f) {
                    BlockSFX sfx = BlockTypes.blockTypes[block >> 16].blockProperties.blockSFX;
                    Source source = new Source(new Vector3f(ddaResult.hitD), blockSoundGain*(sfx.placeGain + ((sfx.placeGain * Player.playerRand.nextFloat()) / 3)), sfx.placePitch + ((sfx.placePitch * Player.playerRand.nextFloat()) / 3), 0.f, 0);
                    source.play(sfx.placeIds[sfx.placeIds.length == 1 ? 0 : Player.playerRand.nextInt(sfx.placeIds.length - 1)], true);
                    AudioController.disposableSources.add(source);
                }
            }
        }
    }

    public static int mine(int damage) {
        CracksEntity entity = null;
        for (Entity maybeEntity : World.entities) {
            if (maybeEntity instanceof CracksEntity cracksEntity && (int)maybeEntity.prevPos.x() == (int)player.selectedBlock.x()
                    && (int)maybeEntity.prevPos.y() == (int)player.selectedBlock.y()  && (int)maybeEntity.prevPos.z() == (int)player.selectedBlock.z()) {
                entity = cracksEntity;
                break;
            }
        }
        Vector3i selectedBlockI = new Vector3i((int)player.selectedBlock.x(), (int)player.selectedBlock.y(), (int)player.selectedBlock.z());
        int block = World.getBlock(selectedBlockI);
        float resistance = BlockTypes.blockTypes[block >> 16].getResistance();
        if (resistance <= 0) {damage = 10000000;} else {damage = (int)(((float)damage)/resistance);}
        if (entity == null) {
            entity = new CracksEntity(EntityTypes.SLIGHTLY_CRACKED, new Vector3d(player.selectedBlock).add(0.5d, 0.5d, 0.5d), new Matrix4f().translate(0.5f, 0.5f, 0.5f).scale(1.01f), 0);
            World.entities.add(entity);
        } else if (entity.mine(damage, BlockTypes.blockTypes[block >> 16].blockProperties.blockSFX)) {
            World.breakBlock((int)player.selectedBlock.x(), (int)player.selectedBlock.y(), (int)player.selectedBlock.z());
            return 300;
        }
        return 1;
    }

    public static final SFX[] swingSFXs = new SFX[]{Sounds.SWING, Sounds.SWING2, Sounds.SWING3};
    public static void tick() {
        swingSource.setPos(player.pos.x(), player.pos.y()+player.eyeHeight, player.pos.z());
        //swingSource.setVel(player.vel);
        Item selectedItem = player.inv.getSelectedItem(true);
        if (selectedItem != null) {
            selectedItem.tick();
        }
        if (tiltSpeedOverride == 0) {
            if (lmbDown || rmbDown) {
                if (tiltTarget == 0) {
                    tiltTarget = 30;
                }
            } else {
                tiltTarget = 0;
            }
        }
        prevTilt = tilt;
        if (tiltTarget == 0 && Math.abs(tilt - tiltTarget) < 10f) {
            tilt = 0;
        } else {
            float tiltSpeed = ItemType.DEFAULT_USE_SPEED;
            if (tiltSpeedOverride != 0.f) {
                tiltSpeed = tiltSpeedOverride;
            } else {
                if (!(selectedItem == null || selectedItem.amount <= 0)) {
                    tiltSpeed = selectedItem.useSpeed();
                }
            }
            if (tilt < tiltTarget) {
                tilt = Math.min(tiltTarget, tilt+tiltSpeed);
            } else if (tilt > tiltTarget) {
                tilt = Math.max(tiltTarget, tilt-tiltSpeed);
            }
            if (tilt >= 30) {
                tiltTarget = -30;
                tiltSpeedOverride = 0;
                if (!GUI.inventoryOpen && !GUI.pauseMenuOpen) {
                    HandManager.useHands(window);
                    swingSource.play(swingSFXs[(int)(Math.random()*swingSFXs.length)], true);
                }
            } else if (tilt <= -30) {
                tiltTarget = 30;
                tiltSpeedOverride = 0;
            }
        }
    }

    public static float getTilt() {
        return Utils.getInterpolatedFloat(prevTilt, tilt);
    }

    public static Source swingSource;
    public static void init() {
        swingSource = new Source(new Vector3f(), 0.175f, 1.25f, 0.f, 0);
    }
}
