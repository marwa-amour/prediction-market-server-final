package prediction_market.server.controllers;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import prediction_market.server.entities.MarketEntity;
import prediction_market.server.entities.OutcomeEntity;
import prediction_market.server.entities.PositionEntity;
import prediction_market.server.entities.PriceHistoryEntity;
import prediction_market.server.entities.TradeEntity;
import prediction_market.server.entities.UserEntity;
import prediction_market.server.entities.WalletMovementEntity;
import prediction_market.server.responses.MarketModel;
import prediction_market.server.responses.TradeResponse;
import prediction_market.server.service.MarketEventService;
import prediction_market.server.service.MarketPricingService;
import prediction_market.server.service.Persist;

import java.util.List;

@RestController
public class TradeController extends BasicController {
    private final Persist persist;
    private final MarketEventService marketEventService;
    private final MarketPricingService marketPricingService;

    public TradeController(Persist persist,
                           MarketEventService marketEventService,
                           MarketPricingService marketPricingService) {
        this.persist = persist;
        this.marketEventService = marketEventService;
        this.marketPricingService = marketPricingService;
    }

    @RequestMapping("/buy-outcome")
    public synchronized TradeResponse buyOutcome(@CookieValue(value = "token", required = false) String token,
                                                 int outcomeId,
                                                 Double quantity) {
        UserEntity userEntity = persist.getUserByToken(token);
        if (userEntity == null) {
            return new TradeResponse(false, 403, "Not authenticated");
        }
        if (quantity == null || quantity <= 0) {
            return new TradeResponse(false, 400, "Quantity must be positive");
        }

        OutcomeEntity selectedOutcome = persist.loadObject(OutcomeEntity.class, outcomeId);
        if (selectedOutcome == null) {
            return new TradeResponse(false, 404, "Outcome not found");
        }

        MarketEntity marketEntity = selectedOutcome.getMarketEntity();
        if (!"OPEN".equals(marketEntity.getStatus())) {
            return new TradeResponse(false, 400, "Market is not open");
        }

        Double priceBeforeTrade = selectedOutcome.getCurrentPrice();
        Double totalCost = marketPricingService.calculateEstimatedCost(selectedOutcome, quantity);
        if (userEntity.getWalletBalance() < totalCost) {
            return new TradeResponse(false, 400, "Not enough wallet balance");
        }

        userEntity.setWalletBalance(userEntity.getWalletBalance() - totalCost);
        selectedOutcome.setTotalUnits(selectedOutcome.getTotalUnits() + quantity);
        persist.save(selectedOutcome);
        persist.flush();
        updateMarketPrices(marketEntity.getId());

        PositionEntity position = persist.getPosition(userEntity.getId(), marketEntity.getId(), selectedOutcome.getId());
        if (position == null) {
            position = new PositionEntity();
            position.setUserEntity(userEntity);
            position.setMarketEntity(marketEntity);
            position.setOutcomeEntity(selectedOutcome);
        }
        Double oldQuantity = position.getQuantity();
        Double newQuantity = oldQuantity + quantity;
        Double newAverage = ((oldQuantity * position.getAveragePrice()) + totalCost) / newQuantity;
        position.setQuantity(newQuantity);
        position.setAveragePrice(newAverage);

        TradeEntity tradeEntity = new TradeEntity();
        tradeEntity.setUserEntity(userEntity);
        tradeEntity.setMarketEntity(marketEntity);
        tradeEntity.setOutcomeEntity(selectedOutcome);
        tradeEntity.setTradeType("BUY");
        tradeEntity.setQuantity(quantity);
        tradeEntity.setPricePerUnit(priceBeforeTrade);
        tradeEntity.setTotalCost(totalCost);
        tradeEntity.setWalletBalanceAfter(userEntity.getWalletBalance());

        WalletMovementEntity walletMovement = new WalletMovementEntity();
        walletMovement.setUserEntity(userEntity);
        walletMovement.setMovementType("BUY_OUTCOME");
        walletMovement.setAmount(-totalCost);
        walletMovement.setBalanceAfter(userEntity.getWalletBalance());
        walletMovement.setDescription("Buy " + quantity + " units of " + selectedOutcome.getName());

        persist.save(userEntity);
        persist.save(selectedOutcome);
        persist.save(position);
        persist.save(tradeEntity);
        persist.save(walletMovement);

        TradeResponse response = new TradeResponse(true, null, "Trade completed");
        response.setPriceBeforeTrade(priceBeforeTrade);
        response.setTotalCost(totalCost);
        response.setWalletBalanceAfter(userEntity.getWalletBalance());
        response.setMarket(new MarketModel(
                marketEntity,
                persist.getOutcomesByMarket(marketEntity.getId()),
                persist.getPriceHistoryByMarket(marketEntity.getId())
        ));
        marketEventService.sendMarketChanged("trade-completed");
        return response;
    }

    @RequestMapping("/sell-outcome")
    public synchronized TradeResponse sellOutcome(@CookieValue(value = "token", required = false) String token,
                                                  int outcomeId,
                                                  Double quantity) {
        try {
            UserEntity userEntity = persist.getUserByToken(token);
            if (userEntity == null) {
                return new TradeResponse(false, 403, "Not authenticated");
            }
            if (quantity == null || quantity <= 0) {
                return new TradeResponse(false, 400, "Quantity must be positive");
            }

            OutcomeEntity selectedOutcome = persist.loadObject(OutcomeEntity.class, outcomeId);
            if (selectedOutcome == null) {
                return new TradeResponse(false, 404, "Outcome not found");
            }

            MarketEntity marketEntity = selectedOutcome.getMarketEntity();
            if (!"OPEN".equals(marketEntity.getStatus())) {
                return new TradeResponse(false, 400, "Market is not open");
            }

            PositionEntity position = persist.getPosition(userEntity.getId(), marketEntity.getId(), selectedOutcome.getId());
            if (position == null || position.getQuantity() < quantity) {
                return new TradeResponse(false, 400, "Not enough units to sell");
            }

            Double priceBeforeTrade = selectedOutcome.getCurrentPrice();
            Double totalRevenue = marketPricingService.calculateEstimatedCost(selectedOutcome, quantity);

            position.setQuantity(position.getQuantity() - quantity);
            if (position.getQuantity() <= 0) {
                position.setQuantity(0.0);
                position.setAveragePrice(0.0);
            }

            userEntity.setWalletBalance(userEntity.getWalletBalance() + totalRevenue);
            selectedOutcome.setTotalUnits(Math.max(1.0, selectedOutcome.getTotalUnits() - quantity));
            persist.save(selectedOutcome);
            persist.flush();
            updateMarketPrices(marketEntity.getId());

            TradeEntity tradeEntity = new TradeEntity();
            tradeEntity.setUserEntity(userEntity);
            tradeEntity.setMarketEntity(marketEntity);
            tradeEntity.setOutcomeEntity(selectedOutcome);
            tradeEntity.setTradeType("SELL");
            tradeEntity.setQuantity(quantity);
            tradeEntity.setPricePerUnit(priceBeforeTrade);
            tradeEntity.setTotalCost(totalRevenue);
            tradeEntity.setWalletBalanceAfter(userEntity.getWalletBalance());

            WalletMovementEntity walletMovement = new WalletMovementEntity();
            walletMovement.setUserEntity(userEntity);
            walletMovement.setMovementType("SELL_OUTCOME");
            walletMovement.setAmount(totalRevenue);
            walletMovement.setBalanceAfter(userEntity.getWalletBalance());
            walletMovement.setDescription("Sell " + quantity + " units of " + selectedOutcome.getName());

            persist.save(userEntity);
            persist.save(position);
            persist.save(tradeEntity);
            persist.save(walletMovement);

            TradeResponse response = new TradeResponse(true, null, "Sell completed");
            response.setPriceBeforeTrade(priceBeforeTrade);
            response.setTotalCost(totalRevenue);
            response.setWalletBalanceAfter(userEntity.getWalletBalance());
            response.setMarket(new MarketModel(
                    marketEntity,
                    persist.getOutcomesByMarket(marketEntity.getId()),
                    persist.getPriceHistoryByMarket(marketEntity.getId())
            ));
            marketEventService.sendMarketChanged("trade-completed");
            return response;
        } catch (Exception exception) {
            return new TradeResponse(false, 500, "Sell failed: " + exception.getMessage());
        }
    }

    private void updateMarketPrices(int marketId) {
        List<OutcomeEntity> outcomes = persist.getOutcomesByMarket(marketId);
        MarketEntity marketEntity = persist.loadObject(MarketEntity.class, marketId);
        marketPricingService.normalizeOutcomePrices(outcomes, marketEntity.getLiquidity());
        for (OutcomeEntity outcomeEntity : outcomes) {
            persist.save(outcomeEntity);
            persist.save(new PriceHistoryEntity(
                    outcomeEntity.getMarketEntity(),
                    outcomeEntity,
                    outcomeEntity.getCurrentPrice(),
                    "TRADE_PRICE"
            ));
        }
    }
}
