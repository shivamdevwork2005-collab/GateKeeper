package in.coderarmy.gatekeeper.gateway.service;

import in.coderarmy.gatekeeper.gateway.client.ManagementApiClient;
import in.coderarmy.gatekeeper.gateway.dto.GatewayRoute;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class GatewayConfigurationLoader implements ApplicationRunner {

    private final ManagementApiClient managementApiClient;
    private final RouteRegistry routeRegistry;

    @Autowired
    public GatewayConfigurationLoader(ManagementApiClient managementApiClient,
                                      RouteRegistry routeRegistry) {
        this.managementApiClient = managementApiClient;
        this.routeRegistry = routeRegistry;
    }


    @Override
    public void run(ApplicationArguments args) throws Exception {
        refresh();
    }

    public void refresh() {
        System.out.println("Starting to fetch routes from Management API...");
        try {
            List<GatewayRoute> routes = managementApiClient.fetchActiveRoutes();

            //demo
            for(GatewayRoute route : routes) {
                System.out.println("Route : " + route.getTargetPathPrefix());
            }

            // TODO: Store routes in memory using atomic references.
            routeRegistry.replaceAll(routes);


        } catch (Exception e) {
            System.err.println("Failed to fetch routes: " + e.getMessage());
            e.printStackTrace();
        }

    }


}



//Application Runner : Used to run code at startup automatically.