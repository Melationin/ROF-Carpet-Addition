package com.carpet.rof.entity.mobAi;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.jspecify.annotations.NonNull;

import java.util.Set;

public abstract class BCWrapper<E extends LivingEntity> implements BehaviorControl<E>
{

    private final BehaviorControl<E> originalBC;

    protected abstract boolean condition(E entity);

    public BCWrapper(BehaviorControl<E> originalBC)
    {
        this.originalBC = originalBC;
    }

    public static <E extends LivingEntity> BehaviorControl<E> markKeep(BehaviorControl<E> originalBC)
    {
        return new KeepMarker<>(originalBC);
    }

    @SuppressWarnings("unchecked")
    public static <E extends LivingEntity> BehaviorControl<E> unwrapKeep(BehaviorControl<? super E> behaviorControl)
    {
        return behaviorControl instanceof KeepMarker<?> marker ? (BehaviorControl<E>) ((BCWrapper<?>) marker).originalBC : null;
    }

    private static final class KeepMarker<E extends LivingEntity> extends BCWrapper<E>
    {
        private KeepMarker(BehaviorControl<E> originalBC)
        {
            super(originalBC);
        }

        @Override
        protected boolean condition(E entity)
        {
            return true;
        }
    }

    @Override
    public Behavior.Status getStatus()
    {
        return originalBC.getStatus();
    }

    // 1.21.11 的 BehaviorControl 没有 getRequiredMemories()；记忆需求移到了那里的
    // Behavior#hasRequiredMemories 中，因此包装器不能覆盖它。
    //? if >=26.1 {
    @Override
    public @NonNull Set<MemoryModuleType<?>> getRequiredMemories()
    {
        return originalBC.getRequiredMemories();
    }
    //?}

    @Override
    public boolean tryStart(ServerLevel level, E body, long timestamp)
    {
        if (condition(body)) {
            return originalBC.tryStart(level, body, timestamp);
        }
        return false;
    }

    @Override
    public void tickOrStop(ServerLevel level, E body, long timestamp)
    {
        originalBC.tickOrStop(level, body, timestamp);
    }

    @Override
    public void doStop(ServerLevel level, E body, long timestamp)
    {
        originalBC.doStop(level, body, timestamp);
    }

    @Override
    public @NonNull String debugString()
    {
        return "Wrapper[" + originalBC.debugString() + "]";
    }
}
