package prediction_market.server.entities;

public class OutcomeEntity extends BasicEntity {
    private MarketEntity marketEntity;
    private String name;
    private Double currentPrice;
    private Double totalUnits;

    public OutcomeEntity() {
        this.currentPrice = 0.5;
        this.totalUnits = 100.0;
    }

    public OutcomeEntity(MarketEntity marketEntity, String name) {
        this();
        this.marketEntity = marketEntity;
        this.name = name;
    }

    public MarketEntity getMarketEntity() {
        return marketEntity;
    }

    public void setMarketEntity(MarketEntity marketEntity) {
        this.marketEntity = marketEntity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Double getTotalUnits() {
        return totalUnits;
    }

    public void setTotalUnits(Double totalUnits) {
        this.totalUnits = totalUnits;
    }
}
