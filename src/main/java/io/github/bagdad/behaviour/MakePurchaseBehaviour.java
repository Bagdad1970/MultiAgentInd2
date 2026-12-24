package io.github.bagdad.behaviour;

import io.github.bagdad.model.Order;
import io.github.bagdad.model.OrderItem;
import io.github.bagdad.model.Receipt;
import io.github.bagdad.model.Unavailable;
import io.github.bagdad.util.Logger;
import io.github.bagdad.util.RandomDelay;
import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MakePurchaseBehaviour extends OneShotBehaviour {

    private static final int MAX_POSITIONS = 5;
    private static final int MAX_QTY = 3;
    private static final long TIMEOUT_MS = 5_000L;

    private static final long DF_WAIT_TOTAL_MS = 10_000L;
    private static final long DF_WAIT_STEP_MS = 200L;

    private final Random random = new Random();

    public MakePurchaseBehaviour(Agent agent) {
        super(agent);
    }

    @Override
    public void action() {
        AID dbAid = waitForAgent("store-database");
        AID cashierAid = waitForAgent("store-cashier");

        if (dbAid == null || cashierAid == null) {
            Logger.log(myAgent.getLocalName(),
                    "Не найдены агенты в DF за " + DF_WAIT_TOTAL_MS + " мс — завершение");
            return;
        }

        RandomDelay.sleep(0, 2_000);

        // запрос каталога
        List<String> catalog = requestCatalog(dbAid);
        if (catalog.isEmpty()) {
            Logger.log(myAgent.getLocalName(), "Каталог пуст — покупать нечего");
            return;
        }

        // формирование корзины
        Order order = buildRandomOrder(catalog);
        Logger.log(myAgent.getLocalName(), "Сформирована корзина: " + order);

        // отправка кассиру
        RandomDelay.sleep(0, 1_000);
        ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
        request.addReceiver(cashierAid);
        try {
            request.setContentObject(order);
        }
        catch (Exception e) {
            Logger.log(myAgent.getLocalName(), "Ошибка сериализации Order: " + e.getMessage());
            return;
        }
        myAgent.send(request);
        Logger.logSend(request);

        // ожидание ответа
        MessageTemplate template = MessageTemplate.or(
                MessageTemplate.MatchPerformative(ACLMessage.INFORM),
                MessageTemplate.MatchPerformative(ACLMessage.REFUSE)
        );
        ACLMessage reply = myAgent.blockingReceive(template, TIMEOUT_MS);

        if (reply == null) {
            Logger.log(myAgent.getLocalName(), "Таймаут ожидания ответа от кассира");
            return;
        }

        Logger.logReceive(reply, myAgent.getLocalName());

        if (reply.getPerformative() == ACLMessage.INFORM) {
            try {
                Receipt receipt = (Receipt) reply.getContentObject();
                Logger.log(myAgent.getLocalName(), "Покупка успешна.");
                Logger.log(myAgent.getLocalName(), "Чек: " + receipt.format());
            }
            catch (Exception e) {
                Logger.log(myAgent.getLocalName(), "Ошибка разбора Receipt: " + e.getMessage());
            }
        }
        else {
            try {
                Unavailable unavailable = (Unavailable) reply.getContentObject();
                Logger.log(myAgent.getLocalName(), "Отказ.");
                Logger.log(myAgent.getLocalName(), "Недоступные товары: " + unavailable.format());
            }
            catch (Exception e) {
                Logger.log(myAgent.getLocalName(), "Отказ (не удалось разобрать список): " + reply.getContent());
            }
        }
    }

    private AID waitForAgent(String serviceType) {
        long deadline = System.currentTimeMillis() + DF_WAIT_TOTAL_MS;
        while (System.currentTimeMillis() < deadline) {
            AID aid = findAgent(serviceType);
            if (aid != null) {
                return aid;
            }

            try {
                Thread.sleep(DF_WAIT_STEP_MS);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }

        return null;
    }

    private AID findAgent(String serviceType) {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType(serviceType);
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

    private List<String> requestCatalog(AID dbAid) {
        ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
        request.addReceiver(dbAid);
        request.setContent("GET_CATALOG");
        myAgent.send(request);
        Logger.logSend(request);

        MessageTemplate template = MessageTemplate.MatchPerformative(ACLMessage.INFORM);
        ACLMessage reply = myAgent.blockingReceive(template, TIMEOUT_MS);

        List<String> catalog = new ArrayList<>();
        if (reply == null) {
            Logger.log(myAgent.getLocalName(), "Таймаут получения каталога");
            return catalog;
        }
        Logger.logReceive(reply, myAgent.getLocalName());

        String content = reply.getContent();
        if (content != null && !content.isBlank()) {
            for (String name : content.split(";")) {
                if (!name.isBlank()) {
                    catalog.add(name);
                }
            }
        }
        return catalog;
    }

    private Order buildRandomOrder(List<String> catalog) {
        int n = 1 + random.nextInt(MAX_POSITIONS);
        int positions = Math.min(n, catalog.size());

        List<OrderItem> items = new ArrayList<>();
        List<String> pool = new ArrayList<>(catalog);

        for (int i = 0; i < positions; i++) {
            int idx = random.nextInt(pool.size());
            String name = pool.remove(idx);
            int qty = 1 + random.nextInt(MAX_QTY);
            items.add(new OrderItem(name, qty));
        }
        return new Order(items);
    }
}