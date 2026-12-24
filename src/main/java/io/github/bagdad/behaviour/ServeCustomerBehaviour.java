package io.github.bagdad.behaviour;

import io.github.bagdad.model.Order;
import io.github.bagdad.model.SaleRequest;
import io.github.bagdad.util.Logger;
import io.github.bagdad.util.RandomDelay;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

public class ServeCustomerBehaviour extends CyclicBehaviour {

    private static final long TIMEOUT_MS = 5_000L;

    public ServeCustomerBehaviour(Agent agent) {
        super(agent);
    }

    @Override
    public void action() {
        ACLMessage msg = myAgent.receive();
        RandomDelay.sleep(0, 1_000);

        if (msg == null) {
            block();
            return;
        }

        Logger.logReceive(msg, myAgent.getLocalName());

        if (msg.getPerformative() != ACLMessage.REQUEST) {
            return;
        }

        Order order;
        try {
            order = (Order) msg.getContentObject();
        }
        catch (Exception e) {
            Logger.log(myAgent.getLocalName(), "Ошибка разбора Order: " + e.getMessage());
            return;
        }

        AID dbAid = findDatabase();
        if (dbAid == null) {
            Logger.log(myAgent.getLocalName(), "База данных не найдена в DF");
            return;
        }

        // отправляем SaleRequest в БД
        SaleRequest saleRequest = new SaleRequest(order.getItems());
        ACLMessage toDb = new ACLMessage(ACLMessage.REQUEST);
        toDb.addReceiver(dbAid);
        try {
            toDb.setContentObject(saleRequest);
        } catch (Exception e) {
            Logger.log(myAgent.getLocalName(), "Ошибка сериализации SaleRequest: " + e.getMessage());
            return;
        }
        myAgent.send(toDb);
        Logger.logSend(toDb);

        // ждем ответ от БД
        MessageTemplate template = MessageTemplate.or(
                MessageTemplate.MatchPerformative(ACLMessage.INFORM),
                MessageTemplate.MatchPerformative(ACLMessage.REFUSE)
        );
        ACLMessage dbReply = myAgent.blockingReceive(template, TIMEOUT_MS);

        if (dbReply == null) {
            Logger.log(myAgent.getLocalName(), "Таймаут ответа от БД");
            block();
            return;
        }
        Logger.logReceive(dbReply, myAgent.getLocalName());

        // пересылаем ответ покупателю
        ACLMessage toCustomer = msg.createReply();
        toCustomer.setPerformative(dbReply.getPerformative());
        try {
            toCustomer.setContentObject(dbReply.getContentObject());
        }
        catch (Exception e) {
            toCustomer.setContent(dbReply.getContent());
        }
        myAgent.send(toCustomer);
        Logger.logSend(toCustomer);

        block();
    }

    private AID findDatabase() {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("store-database");
        template.addServices(sd);

        try {
            DFAgentDescription[] result = DFService.search(myAgent, template);
            if (result.length > 0) {
                return result[0].getName();
            }
        }
        catch (FIPAException e) {
            Logger.log(myAgent.getLocalName(), "Ошибка поиска в DF: " + e.getMessage());
        }
        return null;
    }
}