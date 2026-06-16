package prediction_market.server.responses;

import prediction_market.server.entities.PriceHistoryEntity;

import java.util.Date;

public class PriceHistoryModel {
    private int id;
    private int marketId;
    private int outcomeId;
    private String outcomeName;
    private Double price;
    private String eventType;
    private Date creationDate;

    public PriceHistoryModel() {
    }

    public PriceHistoryModel(PriceHistoryEntity priceHistoryEntity) {
        this.id = priceHistoryEntity.getId();
        this.marketId = priceHistoryEntity.getMarketEntity().getId();
        this.outcomeId = priceHistoryEntity.getOutcomeEntity().getId();
        this.outcomeName = priceHistoryEntity.getOutcomeEntity().getName();
        this.price = priceHistoryEntity.getPrice();
        this.eventType = priceHistoryEntity.getEventType();
        this.creationDate = priceHistoryEntity.getCreationDate();
    }

    public int getId() {
        return id;
    }

    public int getMarketId() {
        return marketId;
    }

    public int getOutcomeId() {
        return outcomeId;
    }

    public String getOutcomeName() {
        return outcomeName;
    }

    public Double getPrice() {
        return price;
    }

    public String getEventType() {
        return eventType;
    }

    public Date getCreationDate() {
        return creationDate;
    }
}
