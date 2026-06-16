package prediction_market.server.responses;

import prediction_market.server.entities.WalletMovementEntity;

import java.util.Date;

public class WalletMovementModel {
    private int id;
    private Date creationDate;
    private String movementType;
    private Double amount;
    private Double balanceAfter;
    private String description;

    public WalletMovementModel() {
    }

    public WalletMovementModel(WalletMovementEntity walletMovementEntity) {
        this.id = walletMovementEntity.getId();
        this.creationDate = walletMovementEntity.getCreationDate();
        this.movementType = walletMovementEntity.getMovementType();
        this.amount = walletMovementEntity.getAmount();
        this.balanceAfter = walletMovementEntity.getBalanceAfter();
        this.description = walletMovementEntity.getDescription();
    }

    public int getId() {
        return id;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public String getMovementType() {
        return movementType;
    }

    public Double getAmount() {
        return amount;
    }

    public Double getBalanceAfter() {
        return balanceAfter;
    }

    public String getDescription() {
        return description;
    }
}
