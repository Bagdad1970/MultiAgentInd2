package io.github.bagdad;

import io.github.bagdad.agent.CashierAgent;
import io.github.bagdad.agent.CustomerAgent;
import io.github.bagdad.agent.DatabaseAgent;
import io.github.bagdad.model.ProductInfo;
import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

import java.util.LinkedHashMap;
import java.util.Map;

public class Main {

    private static final int CUSTOMERS = 3;

    public static void main(String[] args) {
        Runtime rt = Runtime.instance();
        rt.setCloseVM(true);

        Profile profile = new ProfileImpl();
        profile.setParameter(Profile.MAIN_HOST, "localhost");
        profile.setParameter(Profile.MAIN_PORT, "1099");
        profile.setParameter(Profile.GUI, "false");

        AgentContainer container = rt.createMainContainer(profile);

        try {
            Object[] dbArgs = new Object[]{ buildCatalog() };

            AgentController db = container.createNewAgent(
                    "Database", DatabaseAgent.class.getName(), dbArgs);
            db.start();

            AgentController cashier = container.createNewAgent(
                    "Cashier", CashierAgent.class.getName(), null);
            cashier.start();

            for (int i = 1; i <= CUSTOMERS; i++) {
                AgentController customer = container.createNewAgent(
                        "Customer" + i, CustomerAgent.class.getName(), null);
                customer.start();
            }
        }
        catch (StaleProxyException e) {
            System.err.println("[LAUNCHER] Ошибка запуска агентов: " + e.getMessage());
        }
    }

    private static Map<String, ProductInfo> buildCatalog() {
        Map<String, ProductInfo> catalog = new LinkedHashMap<>();
        catalog.put("Хлеб", new ProductInfo(500, 40.0));
        catalog.put("Молоко", new ProductInfo(500, 80.0));
        catalog.put("Крупа гречневая", new ProductInfo(500, 120.0));
        catalog.put("Масло сливочное", new ProductInfo(500, 180.0));
        catalog.put("Рыба", new ProductInfo(500, 350.0));
        catalog.put("Макароны", new ProductInfo(500, 70.0));

        return catalog;
    }
}