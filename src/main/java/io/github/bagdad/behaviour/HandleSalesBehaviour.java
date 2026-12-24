package io.github.bagdad.behaviour;

import io.github.bagdad.agent.DatabaseAgent;
import io.github.bagdad.model.OrderItem;
import io.github.bagdad.model.Receipt;
import io.github.bagdad.model.SaleRequest;
import io.github.bagdad.model.Unavailable;
import io.github.bagdad.util.Logger;
import io.github.bagdad.util.RandomDelay;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;

public class HandleSalesBehaviour extends CyclicBehaviour {

    private final DatabaseAgent db;

    public HandleSalesBehaviour(DatabaseAgent db) {
        super(db);
        this.db = db;
    }


    @Override
    public void action() {
        ACLMessage msg = myAgent.receive();
        if (msg == null) {
            block();
            return;
        }

        Logger.logReceive(msg, myAgent.getLocalName());

        if (msg.getPerformative() != ACLMessage.REQUEST) {
            return;
        }

        String content = msg.getContent();

        // запрос каталога доступных товаров
        if ("GET_CATALOG".equals(content)) {
            ACLMessage reply = msg.createReply();
            reply.setPerformative(ACLMessage.INFORM);
            reply.setContent(buildCatalogString());
            myAgent.send(reply);
            Logger.logSend(reply);
            return;
        }

        // продажа (SaleRequest)
        try {
            SaleRequest request = (SaleRequest) msg.getContentObject();
            processSale(request, msg);
        } catch (Exception e) {
            Logger.log(myAgent.getLocalName(), "Ошибка разбора SaleRequest: " + e.getMessage());
            ACLMessage reply = msg.createReply();
            reply.setPerformative(ACLMessage.FAILURE);
            reply.setContent("BAD_REQUEST");
            myAgent.send(reply);
            Logger.logSend(reply);
        }
    }

    private String buildCatalogString() {
        StringBuilder sb = new StringBuilder();
        for (String name : db.getStock().keySet()) {
            if (!db.getUnavailable().contains(name)) {
                sb.append(name).append(";");
            }
        }
        return sb.toString();
    }

    private void processSale(SaleRequest request, ACLMessage msg) {
        RandomDelay.sleep(0, 500);
        List<OrderItem> items = request.getItems();

        // проверка доступности всех позиций
        List<String> unavailableItems = new ArrayList<>();
        for (OrderItem item : items) {
            if (!db.isAvailable(item.getName(), item.getQuantity())) {
                unavailableItems.add(item.getName());
            }
        }

        ACLMessage reply = msg.createReply();

        if (!unavailableItems.isEmpty()) {
            reply.setPerformative(ACLMessage.REFUSE);
            try {
                reply.setContentObject(new Unavailable(unavailableItems));
            }
            catch (Exception e) {
                reply.setContent("UNAVAILABLE:" + String.join(",", unavailableItems));
            }
            myAgent.send(reply);
            Logger.logSend(reply);
            return;
        }

        double total = 0.0;
        for (OrderItem item : items) {
            db.decrease(item.getName(), item.getQuantity());
            total += db.getUnitPrice(item.getName()) * item.getQuantity();
        }
        db.addProfit(total);

        reply.setPerformative(ACLMessage.INFORM);
        try {
            reply.setContentObject(new Receipt(items, total));
        } catch (Exception e) {
            reply.setContent("RECEIPT:" + total);
        }
        myAgent.send(reply);
        Logger.logSend(reply);
    }
}