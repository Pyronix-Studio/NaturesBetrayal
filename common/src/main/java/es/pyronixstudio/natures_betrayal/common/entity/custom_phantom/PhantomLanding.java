package es.pyronixstudio.natures_betrayal.common.entity.custom_phantom;

import es.pyronixstudio.natures_betrayal.common.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class PhantomLanding {

    private PhantomLanding() {
    }

    public static boolean fits(Level level, Entity passenger, BlockPos stand) {
        if (!BlockUtils.isSolid(level, stand.below())) {
            return false;
        }
        AABB box = boxAt(passenger, stand);
        return BlockPos.betweenClosedStream(box.deflate(0.01D))
                .noneMatch(pos -> BlockUtils.isSolid(level, pos));
    }

    public static boolean fitsPhantom(Level level, Mob phantom, BlockPos stand) {
        Entity passenger = phantom.getFirstPassenger();
        if (passenger != null) {
            return fits(level, passenger, stand);
        }
        return BlockUtils.isSolid(level, stand.below())
                && !BlockUtils.isSolid(level, stand)
                && !BlockUtils.isSolid(level, stand.above());
    }

    @Nullable
    public static BlockPos findStand(Level level, Entity passenger, BlockPos center, int radius, int down) {
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int dy = 1; dy >= -down; dy--) {
            for (int r = 0; r <= radius; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        double score = dx * dx + dz * dz + dy * dy * 2.0D;
                        if (score >= bestScore) {
                            continue;
                        }
                        BlockPos stand = center.offset(dx, dy, dz);
                        if (fits(level, passenger, stand)) {
                            best = stand;
                            bestScore = score;
                        }
                    }
                }
            }
        }
        return best;
    }

    public static AABB riderBoxAt(Mob phantom, Vec3 pos) {
        return riderBoxAt(phantom, phantom.getFirstPassenger(), pos);
    }

    public static AABB riderBoxAt(Mob phantom, @Nullable Entity passenger, Vec3 pos) {
        if (passenger == null) {
            return new AABB(pos.x - 0.45D, pos.y, pos.z - 0.45D,
                    pos.x + 0.45D, pos.y + 0.5D, pos.z + 0.45D);
        }
        Vec3 attach = phantom.getPassengerRidingPosition(passenger).subtract(phantom.position());
        Vec3 offset = passenger.getVehicleAttachmentPoint(phantom);
        Vec3 feet = pos.add(attach).subtract(offset);
        AABB box = passenger.getBoundingBox();
        double centerX = (box.minX + box.maxX) * 0.5D;
        double centerZ = (box.minZ + box.maxZ) * 0.5D;
        return box.move(feet.x - centerX, feet.y - box.minY, feet.z - centerZ);
    }

    public static boolean fitsAt(Level level, Mob phantom, Vec3 pos) {
        return fitsAt(level, phantom, phantom.getFirstPassenger(), pos);
    }

    public static boolean fitsAt(Level level, Mob phantom, @Nullable Entity passenger, Vec3 pos) {
        AABB box = riderBoxAt(phantom, passenger, pos);
        return BlockPos.betweenClosedStream(box.deflate(0.01D))
                .noneMatch(p -> BlockUtils.isSolid(level, p));
    }

    @Nullable
    public static Double findClearLift(Level level, Mob phantom, Entity passenger, Vec3 pos) {
        for (int step = 0; step <= 32; step++) {
            double lift = step * 0.25D;
            if (fitsAt(level, phantom, passenger, pos.add(0.0D, lift, 0.0D))) {
                return lift;
            }
        }
        return null;
    }

    public static int headroomBlocks(Mob phantom) {
        Entity passenger = phantom.getFirstPassenger();
        if (passenger == null) {
            return 1;
        }
        Vec3 attach = phantom.getPassengerRidingPosition(passenger);
        Vec3 offset = passenger.getVehicleAttachmentPoint(phantom);
        double top = attach.y - offset.y + passenger.getBbHeight() - phantom.getY();
        return Mth.clamp(Mth.ceil(top + 1.0E-3D), 1, 8);
    }

    public static AABB standBoxAt(Entity passenger, Vec3 feet) {
        AABB box = passenger.getBoundingBox();
        double centerX = (box.minX + box.maxX) * 0.5D;
        double centerZ = (box.minZ + box.maxZ) * 0.5D;
        return box.move(feet.x - centerX, feet.y - box.minY, feet.z - centerZ);
    }

    public static boolean fitsStand(Level level, Entity passenger, Vec3 feet) {
        AABB box = standBoxAt(passenger, feet);
        return BlockPos.betweenClosedStream(box.deflate(0.01D))
                .noneMatch(pos -> BlockUtils.isSolid(level, pos));
    }

    public static boolean clearStandPath(Level level, Entity passenger, Vec3 fromFeet,
                                         BlockPos stand) {
        Vec3 to = new Vec3(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D);
        int steps = Math.max(1, Mth.ceil(fromFeet.distanceTo(to) / 0.25D));
        for (int i = 0; i <= steps; i++) {
            Vec3 feet = fromFeet.lerp(to, i / (double) steps);
            if (!fitsStand(level, passenger, feet)) {
                return false;
            }
        }
        return true;
    }

    private static AABB boxAt(Entity passenger, BlockPos stand) {
        return standBoxAt(passenger, new Vec3(stand.getX() + 0.5D, stand.getY(),
                stand.getZ() + 0.5D));
    }
}
