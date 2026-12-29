package uz.armiya;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;

/** Sozlamalar tayoqning o'zida saqlanadi: 0-35 inventar, 36-39 zirh, 40 offhand. */
public final class Loadout {
    public static final int SIZE = 41;

    public static DefaultedList<ItemStack> read(ItemStack staff) {
        DefaultedList<ItemStack> list = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
        staff.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT).copyTo(list);
        return list;
    }

    public static void write(ItemStack staff, DefaultedList<ItemStack> list) {
        staff.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(list));
    }

    public static int count(ItemStack staff) {
        return staff.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                .copyNbt().getInt("count", 10);
    }

    public static void setCount(ItemStack staff, int count) {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("count", Math.max(1, Math.min(100, count)));
        staff.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }
}
