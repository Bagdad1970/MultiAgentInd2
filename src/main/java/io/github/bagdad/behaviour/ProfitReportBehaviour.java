package io.github.bagdad.behaviour;

import io.github.bagdad.agent.DatabaseAgent;
import io.github.bagdad.model.ProfitReport;
import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;

public class ProfitReportBehaviour extends TickerBehaviour {

    private final DatabaseAgent db;

    public ProfitReportBehaviour(DatabaseAgent db, long periodMs) {
        super(db, periodMs);
        this.db = db;
    }

    @Override
    protected void onTick() {
        double profit = db.getProfitPeriod();
        ProfitReport report = new ProfitReport(profit, getPeriod());
        System.out.println("\n[ОТЧЁТ О ПРИБЫЛИ] " + report + "\n");
        db.resetProfitPeriod();
    }
}