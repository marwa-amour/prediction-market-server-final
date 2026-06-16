package prediction_market.server.responses;

import prediction_market.server.entities.PositionEntity;

public class PositionModel {
    private int id;
    private int marketId;
    private String marketTitle;
    private int outcomeId;
    private String outcomeName;
    private Double quantity;
    private Double averagePrice;
    private Double currentPrice;
    private Double estimatedValue;

    public PositionModel() {
    }

    public PositionModel(PositionEntity positionEntity) {
        this.id = positionEntity.getId();
        this.marketId = positionEntity.getMarketEntity().getId();
        this.marketTitle = positionEntity.getMarketEntity().getTitle();
        this.outcomeId = positionEntity.getOutcomeEntity().getId();
        this.outcomeName = positionEntity.getOutcomeEntity().getName();
        this.quantity = positionEntity.getQuantity();
        this.averagePrice = positionEntity.getAveragePrice();
        this.currentPrice = positionEntity.getOutcomeEntity().getCurrentPrice();
        this.estimatedValue = this.quantity * this.currentPrice;
    }

    public int getId() {
        return id;
    }

    public int getMarketId() {
        return marketId;
    }

    public String getMarketTitle() {
        return marketTitle;
    }

    public int getOutcomeId() {
        return outcomeId;
    }

    public String getOutcomeName() {
        return outcomeName;
    }

    public Double getQuantity() {
        return quantity;
    }

    public Double getAveragePrice() {
        return averagePrice;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public Double getEstimatedValue() {
        return estimatedValue;
    }
}
