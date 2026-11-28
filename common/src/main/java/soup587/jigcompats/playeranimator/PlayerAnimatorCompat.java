package soup587.jigcompats.playeranimator;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractModifier;
import dev.kosmx.playerAnim.core.util.Vec3f;

public class PlayerAnimatorCompat {

    public static void init() {}

    public static class CancelModifier extends AbstractModifier {
        private boolean cancelled;

        public void setCancelled(boolean state) {
            this.cancelled = state;
        }

        @Override
        public Vec3f get3DTransform(String modelName, TransformType type, float tickDelta, Vec3f value0) {
            if (cancelled) return value0;
            return super.get3DTransform(modelName, type, tickDelta, value0);
        }
    }

}
