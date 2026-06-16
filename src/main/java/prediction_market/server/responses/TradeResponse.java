package prediction_market.server.responses;

public class TradeResponse extends BasicResponse {
    private Double priceBeforeTrade;
    private Double totalCost;
    private Double walletBalanceAfter;
    private MarketModel market;

    public TradeResponse() {
    }

    public TradeResponse(boolean success, Integer errorCode, String message) {
        super(success, errorCode, message);
    }

    public Double getPriceBeforeTrade() {
        return priceBeforeTrade;
    }

    public void setPriceBeforeTrade(Double priceBeforeTrade) {
        this.priceBeforeTrade = priceBeforeTrade;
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

    public MarketModel getMarket() {
        return market;
    }

    public void setMarket(MarketModel market) {
        this.market = market;
    }
}
