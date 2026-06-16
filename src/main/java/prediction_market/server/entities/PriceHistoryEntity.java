package prediction_market.server.entities;

public class PriceHistoryEntity extends BasicEntity {
    private MarketEntity marketEntity;
    private OutcomeEntity outcomeEntity;
    private Double price;
    private String eventType;

    public PriceHistoryEntity() {
    }

    public PriceHistoryEntity(MarketEntity marketEntity, OutcomeEntity outcomeEntity, Double price, String eventType) {
        this.marketEntity = marketEntity;
        this.outcomeEntity = outcomeEntity;
        this.price = price;
        this.eventType = eventType;
    }

    public MarketEntity getMarketEntity() {
        return marketEntity;
    }

    public void setMarketEntity(MarketEntity marketEntity) {
        this.marketEntity = marketEntity;
    }

    public OutcomeEntity getOutcomeEntity() {
        return outcomeEntity;
    }

    public void setOutcomeEntity(OutcomeEntity outcomeEntity) {
        this.outcomeEntity = outcomeEntity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
}
