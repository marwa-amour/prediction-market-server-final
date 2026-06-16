package prediction_market.server.responses;

import prediction_market.server.entities.UserEntity;

public class UserResponse extends BasicResponse {
    private UserModel user;

    public UserResponse() {
    }

    public UserResponse(boolean success, Integer errorCode, String message, UserEntity userEntity) {
        super(success, errorCode, message);
        if (userEntity != null) {
            this.user = new UserModel(userEntity);
        }
    }

    public UserModel getUser() {
        return user;
    }

    public void setUser(UserModel user) {
        this.user = user;
    }
}
