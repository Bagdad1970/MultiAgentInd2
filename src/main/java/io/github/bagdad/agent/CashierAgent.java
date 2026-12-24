package io.github.bagdad.agent;

import io.github.bagdad.behaviour.ServeCustomerBehaviour;
import io.github.bagdad.util.Logger;
import jade.core.Agent;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;

public class CashierAgent extends Agent {

    public static final String SERVICE_TYPE = "store-cashier";
    public static final String SERVICE_NAME = "Cashier";

    @Override
    protected void setup() {
        Logger.log(getLocalName(), "Запуск агента \"Кассир\"");
        registerInDF();
        addBehaviour(new ServeCustomerBehaviour(this));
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
        Logger.log(getLocalName(), "Завершение работы");
    }
}