package io.github.bagdad.agent;

import io.github.bagdad.behaviour.MakePurchaseBehaviour;
import io.github.bagdad.util.Logger;
import jade.core.Agent;

public class CustomerAgent extends Agent {

    @Override
    protected void setup() {
        Logger.log(getLocalName(), "Запуск агента \"Покупатель\"");
        addBehaviour(new MakePurchaseBehaviour(this));
    }

    @Override
    protected void takeDown() {
        Logger.log(getLocalName(), "Завершение работы");
    }
}