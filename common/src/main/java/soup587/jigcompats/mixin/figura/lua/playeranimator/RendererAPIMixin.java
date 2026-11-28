package soup587.jigcompats.mixin.figura.lua.playeranimator;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.lua.LuaNotNil;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.RendererAPI;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.utils.EntityUtils;
import org.figuramc.figura.utils.LuaUtils;
import org.luaj.vm2.LuaError;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import soup587.jigcompats.playeranimator.PlayerAnimatorCompat;
import soup587.jigcompats.playeranimator.ducks.RendererAPIAccessor;

import java.util.HashMap;
import java.util.UUID;

@Mixin(value = RendererAPI.class, remap = false)
public class RendererAPIMixin implements RendererAPIAccessor {

    @Shadow @Final private UUID owner;

    @Unique HashMap<ResourceLocation, PlayerAnimatorCompat.CancelModifier> jigplanimator$animCancels = new HashMap<>();

    public HashMap<ResourceLocation, PlayerAnimatorCompat.CancelModifier> jigplanimator$getAnimCancels() {
        return jigplanimator$animCancels;
    }

    public void jigplanimator$setAnimCancels(HashMap<ResourceLocation, PlayerAnimatorCompat.CancelModifier> map) {
        jigplanimator$animCancels = map;
    }

    @LuaWhitelist
    @LuaMethodDoc("renderer.playeranimator.anim_set_enabled")
    public void playeranimSetEnabled(@LuaNotNil String id, boolean state) {
        ResourceLocation location = LuaUtils.parsePath(id);
        PlayerAnimatorCompat.CancelModifier cancel = jigplanimator$animCancels.get(location);
        if (cancel != null) {
            cancel.setCancelled(!state);
            return;
        }
        IAnimation anim = PlayerAnimationAccess.getPlayerAssociatedData((AbstractClientPlayer) (EntityUtils.getEntityByUUID(owner))).get(location);
        if (anim == null) {
            throw new LuaError("No such animation: " + id);
        }
        if (anim instanceof ModifierLayer<?> layer) {
            PlayerAnimatorCompat.CancelModifier newcancel = new PlayerAnimatorCompat.CancelModifier();
            layer.addModifierLast(newcancel);
            jigplanimator$animCancels.put(location, newcancel);
            newcancel.setCancelled(!state);
        }
    }

}
