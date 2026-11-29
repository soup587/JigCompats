package soup587.jigcompats.mixin.accessories.figura.lua;

import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.slot.SlotEntryReference;
import io.wispforest.accessories.api.slot.SlotReference;
import io.wispforest.accessories.impl.ExpandedSimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.entity.EntityAPI;
import org.figuramc.figura.lua.api.entity.LivingEntityAPI;
import org.figuramc.figura.lua.api.world.ItemStackAPI;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = LivingEntityAPI.class, remap = false)
public abstract class LivingEntityAPIMixin extends EntityAPI<LivingEntity> {

    public LivingEntityAPIMixin(LivingEntity entity) {
        super(entity);
    }

    @LuaWhitelist
    @LuaMethodDoc("living_entity.accessories.get_accessories")
    public Map<String, List<Map<String, Object>>> getAccessories(boolean cosmetic) {
        Map<String, List<Map<String, Object>>> accessories = new HashMap<>();
        AccessoriesCapability cap = AccessoriesCapability.get(this.entity);
        if (cap == null) { return accessories; }
        cap.getContainers().forEach((slotType, container) -> {
            List<Map<String, Object>> list = new ArrayList<>();
            ExpandedSimpleContainer acc = cosmetic ? container.getCosmeticAccessories() : container.getAccessories();
            acc.forEach((item) -> {
                Map<String, Object> info = new HashMap<>();
                info.put("visible",container.shouldRender(item.getFirst()));
                info.put("item", ItemStackAPI.verify(item.getSecond()));
                list.add(item.getFirst(), info);
            });
            accessories.put(slotType, list);
        });
        return accessories;
    }
}
