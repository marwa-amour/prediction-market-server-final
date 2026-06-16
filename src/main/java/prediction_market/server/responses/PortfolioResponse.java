package prediction_market.server.responses;

import java.util.List;

public class PortfolioResponse extends BasicResponse {
    private Double walletBalance;
    private List<PositionModel> positions;
    private List<TradeModel> trades;
    private List<WalletMovementModel> walletMovements;

    public PortfolioResponse() {
    }

    public PortfolioResponse(boolean success, Integer errorCode, String message) {
        super(success, errorCode, message);
    }

    public Double getWalletBalance() {
        return walletBalance;
    }

    public void setWalletBalance(Double walletBalance) {
        this.walletBalance = walletBalance;
    }

    public List<PositionModel> getPositions() {
        return positions;
    }

    public void setPositions(List<PositionModel> positions) {
        this.positions = positions;
    }

    public List<TradeModel> getTrades() {
        return trades;
    }

    public void setTrades(List<TradeModel> trades) {
        this.trades = trades;
    }

    public List<WalletMovementModel> getWalletMovements() {
        return walletMovements;
    }

    public void setWalletMovements(List<WalletMovementModel> walletMovements) {
        this.walletMovements = walletMovements;
    }
}
