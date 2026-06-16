package prediction_market.server.responses;

import prediction_market.server.entities.OutcomeEntity;

public class OutcomeModel {
    private int id;
    private String name;
    private Double currentPrice;
    private Double probabilityPercent;
    private Double totalUnits;

    public OutcomeModel() {
    }

    public OutcomeModel(OutcomeEntity outcomeEntity) {
        this.id = outcomeEntity.getId();
        this.name = outcomeEntity.getName();
        this.currentPrice = outcomeEntity.getCurrentPrice();
        this.probabilityPercent = outcomeEntity.getCurrentPrice() * 100;
        this.totalUnits = outcomeEntity.getTotalUnits();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public Double getProbabilityPercent() {
        return probabilityPercent;
    }

    public Double getTotalUnits() {
        return totalUnits;
    }
}
