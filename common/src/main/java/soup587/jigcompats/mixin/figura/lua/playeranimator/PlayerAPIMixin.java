package soup587.jigcompats.mixin.figura.lua.playeranimator;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.figuramc.figura.avatar.Avatar;
import org.figuramc.figura.avatar.AvatarManager;
import org.figuramc.figura.lua.LuaNotNil;
import org.figuramc.figura.lua.LuaWhitelist;
import org.figuramc.figura.lua.api.entity.LivingEntityAPI;
import org.figuramc.figura.lua.api.entity.PlayerAPI;
import org.figuramc.figura.lua.docs.LuaMethodDoc;
import org.figuramc.figura.utils.LuaUtils;
import org.luaj.vm2.LuaError;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import soup587.jigcompats.playeranimator.PlayerAnimatorCompat;
import soup587.jigcompats.playeranimator.ducks.RendererAPIAccessor;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = PlayerAPI.class, remap = false)
public abstract class PlayerAPIMixin extends LivingEntityAPI<LivingEntity> {

    public PlayerAPIMixin(LivingEntity entity) {
        super(entity); // this is also just here to keep the compiler happy
    }

    @Unique HashMap<ResourceLocation, PlayerAnimatorCompat.CancelModifier> jigplanimator$animCancels;

    @Inject(
            method = "<init>",
            at = @At("TAIL")
    )
    public void jigplanimator$init(Player entity, CallbackInfo ci) {
        Avatar a = AvatarManager.getAvatar(entity);
        jigplanimator$animCancels = ((RendererAPIAccessor) a.luaRuntime.renderer).jigplanimator$getAnimCancels();
    }

    @Unique
    private static Field jigplanimator$animData;
    // and She wept
    static {
        try {
            jigplanimator$animData = Player.class.getDeclaredField("modAnimationData");
            jigplanimator$animData.setAccessible(true);
        } catch (ReflectiveOperationException ignored) {}
    }

    @LuaWhitelist
    @LuaMethodDoc("player.playeranimator.get_anim")
    public HashMap<String, Object> playeranimGet(String id) {
        HashMap<String, Object> data = new HashMap<>();
        IAnimation anim = PlayerAnimationAccess.getPlayerAssociatedData((AbstractClientPlayer) this.entity).get(LuaUtils.parsePath(id));
        if (anim == null) {
            throw new LuaError("No such animation: " + id);
        }
        data.put("Active", anim.isActive());
        return data;
    }

    @LuaWhitelist
    @LuaMethodDoc("player.playeranimator.anim_is_active")
    public boolean playeranimIsActive(@LuaNotNil String id) {
        IAnimation anim = PlayerAnimationAccess.getPlayerAssociatedData((AbstractClientPlayer) this.entity).get(LuaUtils.parsePath(id));
        if (anim == null) {
            throw new LuaError("No such animation: " + id);
        }
        return anim.isActive();
    }

    @LuaWhitelist
    @LuaMethodDoc("player.playeranimator.get_anim_list")
    public List<String> playeranimGetList(String path) {
        List<String> animations = new ArrayList<>();

        Map<ResourceLocation, IAnimation> animData;
        try {
            animData = (Map<ResourceLocation, IAnimation>) jigplanimator$animData.get(this.entity);
        } catch (IllegalAccessException e) {
            throw new LuaError("animData somehow exists but is still private? (This is just here to keep the compiler happy)");
        }

        for (Map.Entry<ResourceLocation, IAnimation> entry : animData.entrySet()) {
            animations.add(entry.getKey().toString());
        }
        return animations;
    }
}
