package prediction_market.server.entities;

public class PositionEntity extends BasicEntity {
    private UserEntity userEntity;
    private MarketEntity marketEntity;
    private OutcomeEntity outcomeEntity;
    private Double quantity;
    private Double averagePrice;

    public PositionEntity() {
        this.quantity = 0.0;
        this.averagePrice = 0.0;
    }

    public UserEntity getUserEntity() {
        return userEntity;
    }

    public void setUserEntity(UserEntity userEntity) {
        this.userEntity = userEntity;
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

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Double getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(Double averagePrice) {
        this.averagePrice = averagePrice;
    }
}
