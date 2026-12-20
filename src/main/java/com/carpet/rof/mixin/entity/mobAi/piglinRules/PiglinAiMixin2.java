package com.carpet.rof.mixin.entity.mobAi.piglinRules;

import com.carpet.rof.entity.mobAi.BCWrapper;
import com.carpet.rof.entity.mobAi.piglinRules.PiglinBCWrapper;
import com.carpet.rof.mixinAccessor.PiglinAccessor;
import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if >=26.1 {
import net.minecraft.world.entity.ai.ActivityData;
//?}
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin2
{

    @Inject(method = "wantsToPickup",
            at = @At(value = "HEAD"),
            cancellable = true)
    private static void cancelGather(Piglin piglin, ItemStack stack, CallbackInfoReturnable<Boolean> cir)
    {
        if (stack.getItem() == Items.GOLD_INGOT) {
            return;
        }
        if (PiglinAccessor.of(piglin).rof$getSuppressingAI()) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }

    // 精准标记交易必需的行为；在 rof$wrap 中会被直接解包原样放行，不再依赖活动/行为下标。
    @ModifyExpressionValue(
            method = "initCoreActivity",
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/piglin/StopHoldingItemIfNoLongerAdmiring;create()Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/piglin/StartAdmiringItemIfSeen;create(I)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;")
            }
    )
    private static <E extends LivingEntity> BehaviorControl<E> rof$markCoreTradeBehaviors(BehaviorControl<E> original)
    {
        return BCWrapper.markKeep(original);
    }

    @ModifyExpressionValue(
            method = "initAdmireItemActivity",
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/piglin/StopAdmiringIfItemTooFarAway;create(I)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;"),
                    @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/piglin/StopAdmiringIfTiredOfTryingToReachItem;create(II)Lnet/minecraft/world/entity/ai/behavior/BehaviorControl;")
            }
    )
    private static <E extends LivingEntity> BehaviorControl<E> rof$markAdmireTradeBehaviors(BehaviorControl<E> original)
    {
        return BCWrapper.markKeep(original);
    }

    //? if >=26.1 {
    @WrapOperation(method = {"initCoreActivity","initIdleActivity"},at = @At(value = "INVOKE",
                                                        target = "Lnet/minecraft/world/entity/ai/ActivityData;create(Lnet/minecraft/world/entity/schedule/Activity;ILcom/google/common/collect/ImmutableList;)Lnet/minecraft/world/entity/ai/ActivityData;"))
    private static ActivityData<Piglin> CoreAndIdleWrapper(Activity activity, int priorityOfFirstBehavior,
                                                     ImmutableList<? extends BehaviorControl<? super Piglin>> behaviorList,
                                                      Operation<ActivityData<Piglin>> original)
    {
        return original.call(activity, priorityOfFirstBehavior, rof$wrap(behaviorList));
    }

    @WrapOperation(method = {
            "initAdmireItemActivity",
            "initFightActivity",
            "initCelebrateActivity",
            "initRetreatActivity",
            "initRideHoglinActivity"
    },at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/ActivityData;create(Lnet/minecraft/world/entity/schedule/Activity;ILcom/google/common/collect/ImmutableList;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)Lnet/minecraft/world/entity/ai/ActivityData;"))
    private static ActivityData<Piglin> OtherWrapper(Activity activity, int priorityOfFirstBehavior,
                                                          ImmutableList<? extends BehaviorControl<? super Piglin>> behaviorList,
                                                          MemoryModuleType<?> memoryToEraseWhenStopped,
                                                          Operation<ActivityData<Piglin>> original)
    {
        return original.call(activity, priorityOfFirstBehavior, rof$wrap(behaviorList), memoryToEraseWhenStopped);
    }
    //?}else{
    /*@WrapOperation(method = {"initCoreActivity","initIdleActivity"},at = @At(value = "INVOKE",
                                                        target = "Lnet/minecraft/world/entity/ai/Brain;addActivity(Lnet/minecraft/world/entity/schedule/Activity;ILcom/google/common/collect/ImmutableList;)V"))
    private static void rof$coreAndIdleWrapper(Brain<Piglin> brain, Activity activity, int priorityOfFirstBehavior,
                                               ImmutableList<? extends BehaviorControl<? super Piglin>> behaviorList,
                                               Operation<Void> original)
    {
        original.call(brain, activity, priorityOfFirstBehavior, rof$wrap(behaviorList));
    }

    @WrapOperation(method = {
            "initAdmireItemActivity",
            "initFightActivity",
            "initCelebrateActivity",
            "initRetreatActivity",
            "initRideHoglinActivity"
    },at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/Brain;addActivityAndRemoveMemoryWhenStopped(Lnet/minecraft/world/entity/schedule/Activity;ILcom/google/common/collect/ImmutableList;Lnet/minecraft/world/entity/ai/memory/MemoryModuleType;)V"))
    private static void rof$otherWrapper(Brain<Piglin> brain, Activity activity, int priorityOfFirstBehavior,
                                                          ImmutableList<? extends BehaviorControl<? super Piglin>> behaviorList,
                                                          MemoryModuleType<?> memoryToEraseWhenStopped,
                                                          Operation<Void> original)
    {
        original.call(brain, activity, priorityOfFirstBehavior, rof$wrap(behaviorList), memoryToEraseWhenStopped);
    }
    *///?}


    @Unique
    @SuppressWarnings("unchecked")
    private static ImmutableList<BehaviorControl<Piglin>> rof$wrap(ImmutableList<? extends BehaviorControl<? super Piglin>> behaviorList)
    {
        ImmutableList.Builder<BehaviorControl<Piglin>> builder = ImmutableList.builder();
        for (BehaviorControl<? super Piglin> behaviorControl : behaviorList)
        {
            BehaviorControl<Piglin> kept = BCWrapper.unwrapKeep(behaviorControl);
            if (kept != null) {
                builder.add(kept);
            } else {
                builder.add(new PiglinBCWrapper((BehaviorControl<Piglin>) behaviorControl));
            }
        }
        return builder.build();
    }
}
