package prediction_market.server.controllers;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import prediction_market.server.entities.PositionEntity;
import prediction_market.server.entities.TradeEntity;
import prediction_market.server.entities.UserEntity;
import prediction_market.server.entities.WalletMovementEntity;
import prediction_market.server.responses.PortfolioResponse;
import prediction_market.server.responses.PositionModel;
import prediction_market.server.responses.TradeModel;
import prediction_market.server.responses.WalletMovementModel;
import prediction_market.server.service.Persist;

import java.util.ArrayList;
import java.util.List;

@RestController
public class PortfolioController extends BasicController {
    private final Persist persist;

    public PortfolioController(Persist persist) {
        this.persist = persist;
    }

    @RequestMapping("/get-my-portfolio")
    public PortfolioResponse getMyPortfolio(@CookieValue(value = "token", required = false) String token) {
        UserEntity userEntity = persist.getUserByToken(token);
        if (userEntity == null) {
            return new PortfolioResponse(false, 403, "Not authenticated");
        }

        PortfolioResponse response = new PortfolioResponse(true, null, null);
        response.setWalletBalance(userEntity.getWalletBalance());

        List<PositionModel> positionModels = new ArrayList<>();
        List<PositionEntity> positionEntities = persist.getPositionsByUser(userEntity.getId());
        for (PositionEntity positionEntity : positionEntities) {
            positionModels.add(new PositionModel(positionEntity));
        }
        response.setPositions(positionModels);

        List<TradeModel> tradeModels = new ArrayList<>();
        List<TradeEntity> tradeEntities = persist.getTradesByUser(userEntity.getId());
        for (TradeEntity tradeEntity : tradeEntities) {
            tradeModels.add(new TradeModel(tradeEntity));
        }
        response.setTrades(tradeModels);

        List<WalletMovementModel> walletMovementModels = new ArrayList<>();
        List<WalletMovementEntity> walletMovementEntities = persist.getWalletMovementsByUser(userEntity.getId());
        for (WalletMovementEntity walletMovementEntity : walletMovementEntities) {
            walletMovementModels.add(new WalletMovementModel(walletMovementEntity));
        }
        response.setWalletMovements(walletMovementModels);

        return response;
    }
}
