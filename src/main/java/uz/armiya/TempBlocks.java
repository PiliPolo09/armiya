package uz.armiya;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** Botlar qo'ygan bloklar vaqt o'tgach yo'qoladi, arena buzilmaydi. */
public final class TempBlocks {
    private record Placed(ServerWorld world, BlockPos pos, Block block, int expires) { }

    private static final List<Placed> LIST = new ArrayList<>();
    private static int now = 0;

    public static boolean place(ServerWorld world, BlockPos pos, BlockState state, int ticks) {
        if (!world.getBlockState(pos).isAir()) return false;
        // O'yinchi kabi: havoga qo'yib bo'lmaydi, yonida tayanch blok kerak
        if (!hasSupport(world, pos) || !state.canPlaceAt(world, pos)) return false;
        world.setBlockState(pos, state);
        LIST.add(new Placed(world, pos.toImmutable(), state.getBlock(), now + ticks));
        return true;
    }

    private static boolean hasSupport(ServerWorld world, BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos next = pos.offset(side);
            if (!world.getBlockState(next).getCollisionShape(world, next).isEmpty()) return true;
        }
        return false;
    }

    public static void tick(MinecraftServer server) {
        now++;
        Iterator<Placed> it = LIST.iterator();
        while (it.hasNext()) {
            Placed p = it.next();
            if (p.expires() <= now) {
                remove(p);
                it.remove();
            }
        }
    }

    public static void clear() {
        for (Placed p : LIST) remove(p);
        LIST.clear();
    }

    private static void remove(Placed p) {
        if (p.world().getBlockState(p.pos()).isOf(p.block())) {
            p.world().setBlockState(p.pos(), Blocks.AIR.getDefaultState());
        }
    }
}
