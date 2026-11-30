package org.conspiracraft.items.types;

import org.conspiracraft.Main;
import org.conspiracraft.blocks.BlockTag;
import org.conspiracraft.blocks.Recipes;
import org.conspiracraft.entities.Entity;
import org.conspiracraft.items.DurableItem;
import org.conspiracraft.items.Item;
import org.conspiracraft.items.ItemUseResult;
import org.conspiracraft.physics.DDAResult;
import org.conspiracraft.player.HandManager;
import org.conspiracraft.world.World;
import org.joml.Vector3d;
import org.joml.Vector3f;

import java.util.List;

import static org.conspiracraft.player.HandManager.lmbDown;
import static org.conspiracraft.player.HandManager.rmbDown;

public class HatchetItemType extends ToolItemType {
    public HatchetItemType(String name, int strength, int maxDurability, BlockTag[] uses) {
        super(name, strength, maxDurability, uses);
    }
    @Override
    public ItemUseResult use(DDAResult dda, Item item) {
        if (lmbDown && item instanceof DurableItem durableItem) {
            List<Entity> entities = World.getEntities(Main.player.pos, 5.f, true);
            if (!entities.isEmpty()) {
                boolean hitAnything = false;
                for (Entity entity : entities) {
                    Vector3d camPos = Main.player.getCameraTranslationGlobal();
                    Vector3f forward = Main.player.camera.getForward();
                    if (entity.aabb.intersectsLine(camPos.x(), camPos.y(), camPos.z(), camPos.x()+(forward.x()*5.f), camPos.y()+(forward.y()*5.f), camPos.z()+(forward.z()*5.f))) {
                        entity.hurt(7, forward.mul(1.5f));
                        hitAnything = true;
                        break;
                    }
                }
                if (hitAnything) {
                    item = durableItem.damage(1);
                    HandManager.tiltSpeedOverride = 6;
                    return new ItemUseResult(1, item, 0.f);
                }
            }
            int block = World.getBlock(dda.hit.x(), dda.hit.y(), dda.hit.z());
            boolean rightTool = false;
            for (BlockTag tag : uses) {
                if (tag.tagged.contains(block >> 16)) {
                    rightTool = true;
                    break;
                }
            }
            int delay = HandManager.mine(rightTool ? strength : 24);
            if (rightTool && delay > 1) {item = durableItem.damage(1);}
            return new ItemUseResult(delay, item, 1.f);
        } else if (rmbDown && item instanceof DurableItem durableItem) {
            int block = World.getBlock(dda.hit.x(), dda.hit.y(), dda.hit.z());
            Integer result = Recipes.strippingRecipes.get(block >> 16);
            if (result != null) {
                World.setBlock(dda.hit.x(), dda.hit.y(), dda.hit.z(), result, (block & 0xFFFF));
                item = durableItem.damage(1);
                return new ItemUseResult(1, item, 1.f);
            } else {
                return new ItemUseResult(1, item, 1.f);
            }
        } else {
            return new ItemUseResult(0, item, 0.f);
        }
    }
}
