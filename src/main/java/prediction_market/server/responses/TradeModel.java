package prediction_market.server.responses;

import prediction_market.server.entities.TradeEntity;

import java.util.Date;

public class TradeModel {
    private int id;
    private Date creationDate;
    private String username;
    private int marketId;
    private String marketTitle;
    private String outcomeName;
    private String tradeType;
    private Double quantity;
    private Double pricePerUnit;
    private Double totalCost;
    private Double walletBalanceAfter;

    public TradeModel() {
    }

    public TradeModel(TradeEntity tradeEntity) {
        this.id = tradeEntity.getId();
        this.creationDate = tradeEntity.getCreationDate();
        this.username = tradeEntity.getUserEntity().getUsername();
        this.marketId = tradeEntity.getMarketEntity().getId();
        this.marketTitle = tradeEntity.getMarketEntity().getTitle();
        this.outcomeName = tradeEntity.getOutcomeEntity().getName();
        this.tradeType = tradeEntity.getTradeType();
        this.quantity = tradeEntity.getQuantity();
        this.pricePerUnit = tradeEntity.getPricePerUnit();
        this.totalCost = tradeEntity.getTotalCost();
        this.walletBalanceAfter = tradeEntity.getWalletBalanceAfter();
    }

    public int getId() {
        return id;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public String getUsername() {
        return username;
    }

    public int getMarketId() {
        return marketId;
    }

    public String getMarketTitle() {
        return marketTitle;
    }

    public String getOutcomeName() {
        return outcomeName;
    }

    public String getTradeType() {
        return tradeType;
    }

    public Double getQuantity() {
        return quantity;
    }

    public Double getPricePerUnit() {
        return pricePerUnit;
    }

    public Double getTotalCost() {
        return totalCost;
    }

    public Double getWalletBalanceAfter() {
        return walletBalanceAfter;
    }
}
