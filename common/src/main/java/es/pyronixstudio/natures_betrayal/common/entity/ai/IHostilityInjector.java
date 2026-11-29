package es.pyronixstudio.natures_betrayal.common.entity.ai;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public interface IHostilityInjector {

    void inject(Mob mob, GoalSelector goalSelector, GoalSelector targetSelector, EntityType<?> entityType, Level level);

    default void borrarGoal(GoalSelector goalSelector, Class<? extends Goal> goalClazz){
        List<WrappedGoal> existing = new ArrayList<>(goalSelector.getAvailableGoals());
        for(WrappedGoal wrappedGoal : existing){
            Goal goal = wrappedGoal.getGoal();
            if(goalClazz.isAssignableFrom(goal.getClass())){
                goalSelector.removeGoal(goal);
            }

        }
    }

    default void borrarGoal(GoalSelector goalSelector, String simpleClassName) {
        List<WrappedGoal> existing = new ArrayList<>(goalSelector.getAvailableGoals());
        for (WrappedGoal wrappedGoal : existing) {
            Goal goal = wrappedGoal.getGoal();
            if (goal.getClass().getSimpleName().equals(simpleClassName)) {
                goalSelector.removeGoal(goal);
            }
        }
    }

    default WrappedGoal cutWrappedGoal(GoalSelector goalSelector, Class<? extends Goal> goalClazz){
        List<WrappedGoal> existing = new ArrayList<>(goalSelector.getAvailableGoals());
        for(WrappedGoal wrappedGoal : existing){
            Goal goal = wrappedGoal.getGoal();
            if(goalClazz.isInstance(goal)){
                goalSelector.removeGoal(goal);
                return wrappedGoal;
            }

        }
        return null;
    }

    default boolean containsGoal(GoalSelector goalSelector, Class<? extends Goal> goalClazz){
        List<WrappedGoal> existing = new ArrayList<>(goalSelector.getAvailableGoals());
        for(WrappedGoal wrappedGoal : existing) {
            Goal goal = wrappedGoal.getGoal();
            if (goalClazz.isInstance(goal)) {
                return true;
            }
        }
        return false;
    }

    default boolean containsGoal(GoalSelector goalSelector, Class<? extends Goal> goalClazz, Predicate<Goal> predicate){
        List<WrappedGoal> existing = new ArrayList<>(goalSelector.getAvailableGoals());
        for(WrappedGoal wrappedGoal : existing) {
            Goal goal = wrappedGoal.getGoal();
            if (goalClazz.isInstance(goal) && predicate.test(goal)) {
                return true;
            }
        }
        return false;
    }

    default void desplazarGoals(int cantidad, GoalSelector goalSelector) {
        List<WrappedGoal> existing = new ArrayList<>(goalSelector.getAvailableGoals());

        for (WrappedGoal wrappedGoal : existing) {
            goalSelector.removeGoal(wrappedGoal.getGoal());
        }

        for (WrappedGoal wrappedGoal : existing) {
            goalSelector.addGoal(wrappedGoal.getPriority() + cantidad, wrappedGoal.getGoal());
        }
    }

}
