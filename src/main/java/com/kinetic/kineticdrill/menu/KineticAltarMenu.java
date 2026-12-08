package com.kinetic.kineticdrill.menu;

import com.kinetic.kineticdrill.enchantment.ModEnchantmentHelper;
import com.kinetic.kineticdrill.item.BhopBootsItem;
import com.kinetic.kineticdrill.registry.ModItems;
import com.kinetic.kineticdrill.registry.ModMenus;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.equipment.Equippable;

import java.util.ArrayList;
import java.util.List;

public class KineticAltarMenu extends AbstractContainerMenu {
    private final Container container = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            KineticAltarMenu.this.slotsChanged(this);
        }
    };

    private final ContainerLevelAccess access;
    private final RandomSource random = RandomSource.create();
    public final int[] enchantIds = new int[]{-1, -1, -1};
    public final int[] enchantLevels = new int[]{0, 0, 0};
    public final int[] costs = new int[]{3, 6, 10};

    public KineticAltarMenu(int containerId, Inventory playerInv) {
        this(containerId, playerInv, ContainerLevelAccess.NULL);
    }

    public KineticAltarMenu(int containerId, Inventory playerInv, ContainerLevelAccess access) {
        super(ModMenus.KINETIC_ALTAR_MENU.get(), containerId);
        this.access = access;

        this.addSlot(new Slot(this.container, 0, 15, 26) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !getPoolForItem(stack).isEmpty();
            }
        });

        this.addSlot(new Slot(this.container, 1, 35, 26) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.SUGAR) || stack.is(Items.REDSTONE)
                        || stack.is(Items.BLAZE_POWDER) || stack.is(Items.RABBIT_FOOT);
            }
        });

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }

        for (int i = 0; i < 3; i++) {
            final int idx = i;
            this.addDataSlot(new DataSlot() {
                @Override public int get() { return enchantIds[idx]; }
                @Override public void set(int val) { enchantIds[idx] = val; }
            });
            this.addDataSlot(new DataSlot() {
                @Override public int get() { return enchantLevels[idx]; }
                @Override public void set(int val) { enchantLevels[idx] = val; }
            });
        }
    }

    @Override
    public void slotsChanged(Container inventory) {
        ItemStack target = this.container.getItem(0);
        ItemStack catalyst = this.container.getItem(1);

        for (int i = 0; i < 3; i++) {
            enchantIds[i] = -1;
            enchantLevels[i] = 0;
        }

        if (target.isEmpty() || catalyst.isEmpty()) {
            this.broadcastChanges();
            return;
        }

        this.access.execute((level, pos) -> {
            List<ResourceKey<Enchantment>> pool = getPoolForItem(target);
            if (pool.isEmpty()) return;

            var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            for (int i = 0; i < 3; i++) {
                ResourceKey<Enchantment> key = pool.get(random.nextInt(pool.size()));
                Holder<Enchantment> holder = registry.get(key).orElse(null);
                if (holder != null) {
                    int nextLvl = Math.min(holder.value().getMaxLevel(), target.getEnchantmentLevel(holder) + 1);
                    if (target.getEnchantmentLevel(holder) < holder.value().getMaxLevel()) {
                        enchantIds[i] = registry.getId(holder.value());
                        enchantLevels[i] = nextLvl;
                    }
                }
            }
            this.broadcastChanges();
        });
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id < 0 || id > 2 || enchantIds[id] < 0) return false;
        ItemStack target = this.container.getItem(0);
        ItemStack catalyst = this.container.getItem(1);
        int cost = costs[id];

        if (target.isEmpty() || catalyst.isEmpty()) return false;
        if (!player.isCreative() && (player.experienceLevel < cost || catalyst.getCount() < (id + 1))) return false;

        this.access.execute((level, pos) -> {
            var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var holderOpt = registry.get(enchantIds[id]);
            if (holderOpt.isPresent()) {
                target.enchant(holderOpt.get(), enchantLevels[id]);
                if (!player.isCreative()) {
                    player.giveExperienceLevels(-cost);
                    catalyst.shrink(id + 1);
                }
                level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0f, 1.15f);
                this.slotsChanged(this.container);
            }
        });
        return true;
    }

    public static List<ResourceKey<Enchantment>> getPoolForItem(ItemStack stack) {
        List<ResourceKey<Enchantment>> list = new ArrayList<>();
        Item item = stack.getItem();
        Equippable eq = stack.get(DataComponents.EQUIPPABLE);
        EquipmentSlot slot = eq != null ? eq.slot() : null;

        if (item instanceof BhopBootsItem || slot == EquipmentSlot.FEET) {
            list.addAll(List.of(ModEnchantmentHelper.BUNNYHOP, ModEnchantmentHelper.SPRING_JUMP,
                    ModEnchantmentHelper.UPDRAFT, ModEnchantmentHelper.FLOW_EFFICIENCY,
                    ModEnchantmentHelper.SECOND_WIND, ModEnchantmentHelper.OVERDRIVE));
        } else if (slot == EquipmentSlot.LEGS) {
            list.addAll(List.of(ModEnchantmentHelper.IMPACT_DASH, ModEnchantmentHelper.WALL_SKIM,
                    ModEnchantmentHelper.ENDURANCE, ModEnchantmentHelper.SECOND_WIND));
        } else if (slot == EquipmentSlot.CHEST || slot == EquipmentSlot.HEAD) {
            list.addAll(List.of(ModEnchantmentHelper.ENDURANCE, ModEnchantmentHelper.ADRENALINE_RUSH, ModEnchantmentHelper.SLIPSTREAM));
        } else if (stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS)) {
            list.addAll(List.of(ModEnchantmentHelper.DRILL, ModEnchantmentHelper.MAGNETISM, ModEnchantmentHelper.SEISMIC_STRIKE));
        }
        return list;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack raw = slot.getItem();
            copy = raw.copy();
            if (index < 2) {
                if (!this.moveItemStackTo(raw, 2, 38, true)) return ItemStack.EMPTY;
            } else if (!this.moveItemStackTo(raw, 0, 2, false)) {
                return ItemStack.EMPTY;
            }
            if (raw.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModItems.KINETIC_ALTAR.get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.container));
    }
}
