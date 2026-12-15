package io.github.nbcss.logisticscontrol.order;

import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import io.github.nbcss.logisticscontrol.ServerConfig;
import io.github.nbcss.logisticscontrol.filter.FilterPlan;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Ties an order's plan to the order ids its packages get. Every dispatch path goes through a
 * {@code findPackagersForRequest} (Create's, CFA's for Mobile Packages, or Deployer's for non-item packages), which picks
 * the order id and hands it to the packagers; the packagers create every package of it in the same tick. The registry is
 * cleared at the end of each tick.
 */
public final class Dispatch {
    private static final Map<Integer, FilterPlan> PLANS = new ConcurrentHashMap<>();

    private Dispatch() {}

    /** Called after {@code findPackagersForRequest} picked {@code orderIds} for {@code order}. */
    public static void onPackagersFound(PackageOrderWithCrafts order, String address, Iterable<Integer> orderIds) {
        if (!ServerConfig.filterLinkEnabled()) return;
        FilterPlan plan = PlanScope.current();
        if (plan == null) plan = PendingPlans.claim(order, address, RequestingPlayer.current());
        register(plan, orderIds);
    }

    /** The same for a part of an order that can't be matched to a plan itself: it only takes the plan in scope. */
    public static void onScopedPackagersFound(Iterable<Integer> orderIds) {
        if (ServerConfig.filterLinkEnabled()) register(PlanScope.current(), orderIds);
    }

    private static void register(@Nullable FilterPlan plan, Iterable<Integer> orderIds) {
        if (plan == null || plan.filters().isEmpty()) return;
        for (int orderId : orderIds) PLANS.put(orderId, plan);
    }

    /** Runs the dispatch of an order sent in several parts with the plan of the whole order in scope, if it has one. */
    public static <T> T withOrderPlan(PackageOrderWithCrafts order, String address, Supplier<T> dispatch) {
        FilterPlan plan = ServerConfig.filterLinkEnabled() && PlanScope.current() == null
            ? PendingPlans.claim(order, address, RequestingPlayer.current()) : null;
        if (plan == null) return dispatch.get();
        PlanScope.push(plan);
        try {
            return dispatch.get();
        } finally {
            PlanScope.pop();
        }
    }

    @Nullable
    public static FilterPlan planOf(int orderId) {
        return PLANS.isEmpty() ? null : PLANS.get(orderId);
    }

    public static void endTick() {
        PLANS.clear();
    }
}
