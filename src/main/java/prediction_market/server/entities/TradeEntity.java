package prediction_market.server.entities;

public class TradeEntity extends BasicEntity {
    private UserEntity userEntity;
    private MarketEntity marketEntity;
    private OutcomeEntity outcomeEntity;
    private String tradeType;
    private Double quantity;
    private Double pricePerUnit;
    private Double totalCost;
    private Double walletBalanceAfter;

    public TradeEntity() {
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

    public String getTradeType() {
        return tradeType;
    }

    public void setTradeType(String tradeType) {
        this.tradeType = tradeType;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Double getPricePerUnit() {
        return pricePerUnit;
    }

    public void setPricePerUnit(Double pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(Double totalCost) {
        this.totalCost = totalCost;
    }

    public Double getWalletBalanceAfter() {
        return walletBalanceAfter;
    }

    public void setWalletBalanceAfter(Double walletBalanceAfter) {
        this.walletBalanceAfter = walletBalanceAfter;
    }
}
