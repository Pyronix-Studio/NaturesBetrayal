package es.pyronixstudio.natures_betrayal.common.entity.custom_phantom;

import es.pyronixstudio.natures_betrayal.common.NaturesBetrayal;
import es.pyronixstudio.natures_betrayal.common.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

public final class PhantomDebug {

    public static final boolean ENABLED = true;

    private PhantomDebug() {
    }

    public static void log(Entity entity, String tag, String format, Object... args) {
        if (!ENABLED) {
            return;
        }
        String where = entity == null ? "-" : String.format(Locale.ROOT, "%.2f/%.2f/%.2f",
                entity.getX(), entity.getY(), entity.getZ());
        long id = entity == null ? -1L : entity.getId();
        String uuid = entity == null ? "-" : entity.getUUID().toString();
        NaturesBetrayal.LOGGER.info("[NB-PHANTOM][{}][{}][#{}][{}] {}", tag, uuid, id, where,
                String.format(Locale.ROOT, format, args));
    }

    public static String pos(BlockPos pos) {
        return pos == null ? "-" : "(" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + ")";
    }

    public static String vec(Vec3 vec) {
        return vec == null ? "-" : String.format(Locale.ROOT, "(%.2f,%.2f,%.2f)", vec.x, vec.y, vec.z);
    }

    public static BlockPos firstSolid(Level level, AABB box) {
        return BlockPos.betweenClosedStream(box.deflate(0.01D))
                .filter(pos -> BlockUtils.isSolid(level, pos))
                .map(BlockPos::immutable)
                .findFirst()
                .orElse(null);
    }
}
