package com.carpet.rof.entity.mobAi.piglinRules;

import com.carpet.rof.entity.mobAi.BCWrapper;
import com.carpet.rof.mixinAccessor.PiglinAccessor;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.monster.piglin.Piglin;

public class PiglinBCWrapper extends BCWrapper<Piglin>
{
    public PiglinBCWrapper(BehaviorControl<Piglin> originalBC)
    {
        super(originalBC);
    }

    @Override
    public boolean condition(Piglin piglin)
    {
        return !PiglinAccessor.of(piglin).rof$getSuppressingAI();
    }
}
