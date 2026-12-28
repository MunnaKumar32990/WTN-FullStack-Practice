package com.wipro.talentnext.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Checks the gateway route configuration: one route per service,
 * each matching its public /api/... path and forwarding through
 * the load balancer (lb://) to the service registered in Eureka.
 */
// Eureka is switched off for the test: it checks the route
// configuration only, so no discovery server is needed.
@SpringBootTest(properties = "eureka.client.enabled=false")
class GatewayRoutesTest {

    // The gateway creates more than one RouteLocator bean (the
    // configured routes, discovery routes, ...), so collect the
    // routes from all of them.
    @Autowired
    private List<RouteLocator> routeLocators;

    private Map<String, Route> routesById() {
        List<Route> routes = routeLocators.stream()
                .flatMap(locator -> locator.getRoutes().collectList().block().stream())
                .toList();
        assertThat(routes).isNotNull();
        // The composite locator repeats the configured routes, so
        // keep the first route seen for each id.
        return routes.stream().collect(Collectors.toMap(
                Route::getId, Function.identity(), (first, duplicate) -> first));
    }

    @Test
    void contextLoads() {
    }

    @Test
    void threeRoutesAreConfigured() {
        assertThat(routesById()).containsOnlyKeys(
                "student-service", "course-service", "marks-service");
    }

    @Test
    void studentRouteUsesDiscoveryBasedRouting() {
        Route route = routesById().get("student-service");

        assertThat(route.getUri().toString()).isEqualTo("lb://student-service");
        assertThat(route.getPredicate().toString()).contains("/api/students/**");
    }

    @Test
    void courseRouteUsesDiscoveryBasedRouting() {
        Route route = routesById().get("course-service");

        assertThat(route.getUri().toString()).isEqualTo("lb://course-service");
        assertThat(route.getPredicate().toString()).contains("/api/courses/**");
    }

    @Test
    void marksRouteUsesDiscoveryBasedRouting() {
        Route route = routesById().get("marks-service");

        assertThat(route.getUri().toString()).isEqualTo("lb://marks-service");
        assertThat(route.getPredicate().toString()).contains("/api/marks/**");
    }
}
