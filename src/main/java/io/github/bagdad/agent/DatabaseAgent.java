package io.github.bagdad.agent;

import io.github.bagdad.behaviour.HandleSalesBehaviour;
import io.github.bagdad.behaviour.ProfitReportBehaviour;
import io.github.bagdad.model.ProductInfo;
import io.github.bagdad.util.Logger;
import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import lombok.Getter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DatabaseAgent extends Agent {

    public static final String SERVICE_TYPE = "store-database";
    public static final String SERVICE_NAME = "Database";

    @Getter
    private final Map<String, Integer> stock = new HashMap<>();

    @Getter
    private final Map<String, Double> price = new HashMap<>();

    @Getter
    private final Set<String> unavailable = new HashSet<>();

    @Getter
    private double profitPeriod = 0.0;

    @Override
    protected void setup() {
        Logger.log(getLocalName(), "Запуск агента \"База данных\"");

        Object[] args = getArguments();
        if (args != null && args.length > 0 && args[0] instanceof Map<?, ?> catalog) {
            for (Map.Entry<?, ?> entry : catalog.entrySet()) {
                String name = String.valueOf(entry.getKey());
                Object value = entry.getValue();
                if (value instanceof ProductInfo info) {
                    stock.put(name, info.quantity());
                    price.put(name, info.unitPrice());
                }
            }
        }

        registerInDF();
        addBehaviour(new HandleSalesBehaviour(this));
        addBehaviour(new ProfitReportBehaviour(this, 20_000L));
    }

    private void registerInDF() {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());

        ServiceDescription sd = new ServiceDescription();
        sd.setType(SERVICE_TYPE);
        sd.setName(SERVICE_NAME);
        dfd.addServices(sd);

        try {
            DFService.register(this, dfd);
            Logger.log(getLocalName(), "Зарегистрирован в DF как " + SERVICE_TYPE);
        }
        catch (FIPAException e) {
            Logger.log(getLocalName(), "Ошибка регистрации в DF: " + e.getMessage());
        }
    }

    @Override
    protected void takeDown() {
        try {
            DFService.deregister(this);
        }
        catch (FIPAException ignored) { }
        stock.clear();
        price.clear();
        unavailable.clear();
        profitPeriod = 0.0;
        Logger.log(getLocalName(), "Завершение работы");
    }

    public void addProfit(double amount) {
        this.profitPeriod += amount;
    }

    public void resetProfitPeriod() {
        this.profitPeriod = 0.0;
    }

    public boolean isAvailable(String name, int qty) {
        if (unavailable.contains(name)) {
            return false;
        }
        Integer current = stock.get(name);
        return current != null && current >= qty;
    }

    public void decrease(String name, int qty) {
        int current = stock.getOrDefault(name, 0);
        int left = Math.max(0, current - qty);
        stock.put(name, left);
        if (left == 0) {
            unavailable.add(name);
            Logger.log(getLocalName(), "Товар «" + name + "» помечен как НЕДОСТУПНЫЙ (остаток 0)");
        }
    }

    public double getUnitPrice(String name) {
        return price.getOrDefault(name, 0.0);
    }


}