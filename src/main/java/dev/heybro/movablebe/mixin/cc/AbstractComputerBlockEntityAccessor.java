package dev.heybro.movablebe.mixin.cc;

import dan200.computercraft.shared.computer.blocks.AbstractComputerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractComputerBlockEntity.class)
public interface AbstractComputerBlockEntityAccessor {
    @Invoker("transferStateFrom")
    void movablebe$transferStateFrom(AbstractComputerBlockEntity source);
}
