package com.minecart.createaddon.fluid;

import com.minecart.createaddon.ModDataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * Item-stack fluid capability: fill/drain toward {@link LabwareFluidContents#targetMb()} using {@link LabwareFluidContents#actualMb()} as the live level.
 * When empty with target 0, fills may use the full {@link #capacityMb} as the effective target (fresh stacks).
 */
public final class LabwareItemFluidHandler implements IFluidHandlerItem {
    private final ItemStack container;
    private final int capacityMb;

    public LabwareItemFluidHandler(ItemStack container, int capacityMb) {
        this.container = container;
        this.capacityMb = capacityMb;
    }

    private LabwareFluidContents getContent() {
        LabwareFluidContents contents = container.getOrDefault(ModDataComponents.LABWARE_CONTENTS.get(), LabwareFluidContents.EMPTY);
        return LabwareFluidContents.clamp(contents, capacityMb);
    }

    private void apply(FluidStack fluid, int actualMb, int targetMb) {
        actualMb = Mth.clamp(actualMb, 0, capacityMb);
        targetMb = Mth.clamp(targetMb, 0, capacityMb);
        container.set(ModDataComponents.LABWARE_CONTENTS.get(), new LabwareFluidContents(fluid, actualMb, targetMb));
    }

    public boolean canBeEmptied() {
        LabwareFluidContents c = getContent();
        return c.actualMb() > c.targetMb();
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return getContent().fluidForHandler();
    }

    @Override
    public int getTankCapacity(int tank) {
        return capacityMb;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return true;
    }

    @Override
    public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (container.getCount() != 1 || resource.isEmpty() || !isFluidValid(0, resource)) {
            return 0;
        }

        LabwareFluidContents c = getContent();
        FluidStack currentFluid = c.fluidForHandler();

        if (!currentFluid.isEmpty() && !FluidStack.isSameFluidSameComponents(currentFluid, resource)) {
            return 0;
        }

        int effectiveTarget = c.targetMb() > 0 ? c.targetMb() : capacityMb;
        int availableSpace = effectiveTarget - c.actualMb();

        if (availableSpace <= 0) {
            return 0;
        }

        int amountToFill = Math.min(resource.getAmount(), availableSpace);

        if (action.execute()) {
            apply(resource, c.actualMb() + amountToFill, effectiveTarget);
        }

        return amountToFill;
    }

    @Override
    public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
        if (container.getCount() != 1 || resource.isEmpty()) {
            return FluidStack.EMPTY;
        }

        FluidStack currentFluid = getContent().fluidForHandler();

        if (currentFluid.isEmpty() || !FluidStack.isSameFluidSameComponents(currentFluid, resource)) {
            return FluidStack.EMPTY;
        }

        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
        if (container.getCount() != 1 || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }

        LabwareFluidContents c = getContent();
        FluidStack currentFluid = c.fluidForHandler();

        if (currentFluid.isEmpty() || c.actualMb() <= 0) {
            return FluidStack.EMPTY;
        }

        int effectiveTarget = c.targetMb();
        int availableSpace = c.actualMb() - effectiveTarget;

        if (availableSpace <= 0) {
            return FluidStack.EMPTY;
        }

        int drainAmount = Math.min(maxDrain, availableSpace);

        FluidStack out = currentFluid.copyWithAmount(drainAmount);

        if (action.execute()) {
            int remainingMb = c.actualMb() - drainAmount;
            apply(currentFluid, remainingMb, c.targetMb());
        }

        return out;
    }
}
