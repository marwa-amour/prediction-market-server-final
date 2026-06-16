package prediction_market.server.responses;

import prediction_market.server.entities.UserEntity;

public class UserModel {
    private int id;
    private String username;
    private String email;
    private String roleType;
    private String token;
    private Integer reputationScore;
    private Double walletBalance;

    public UserModel() {
    }

    public UserModel(UserEntity userEntity) {
        this.id = userEntity.getId();
        this.username = userEntity.getUsername();
        this.email = userEntity.getEmail();
        this.roleType = userEntity.getRoleType();
        this.token = userEntity.getToken();
        this.reputationScore = userEntity.getReputationScore();
        this.walletBalance = userEntity.getWalletBalance();
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRoleType() {
        return roleType;
    }

    public String getToken() {
        return token;
    }

    public Integer getReputationScore() {
        return reputationScore;
    }

    public Double getWalletBalance() {
        return walletBalance;
    }
}
