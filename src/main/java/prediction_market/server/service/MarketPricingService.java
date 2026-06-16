package prediction_market.server.service;

import org.springframework.stereotype.Service;
import prediction_market.server.entities.OutcomeEntity;

import java.util.List;

@Service
public class MarketPricingService {
    private static final double DEFAULT_UNITS = 100.0;

    public void normalizeOutcomePrices(List<OutcomeEntity> outcomes) {
        normalizeOutcomePrices(outcomes, 0.0);
    }

    public void normalizeOutcomePrices(List<OutcomeEntity> outcomes, Double liquidity) {
        double safeLiquidity = liquidity == null || liquidity < 0 ? 0.0 : liquidity;
        double totalUnits = 0.0;
        for (OutcomeEntity outcomeEntity : outcomes) {
            if (outcomeEntity.getTotalUnits() == null || outcomeEntity.getTotalUnits() <= 0) {
                outcomeEntity.setTotalUnits(DEFAULT_UNITS);
            }
            totalUnits += outcomeEntity.getTotalUnits() + safeLiquidity;
        }

        if (totalUnits <= 0) {
            return;
        }

        for (OutcomeEntity outcomeEntity : outcomes) {
            outcomeEntity.setCurrentPrice(calculatePrice(outcomeEntity.getTotalUnits() + safeLiquidity, totalUnits));
        }
    }

    public Double calculateEstimatedCost(OutcomeEntity outcomeEntity, Double quantity) {
        if (outcomeEntity == null || quantity == null || quantity <= 0) {
            return 0.0;
        }
        return outcomeEntity.getCurrentPrice() * quantity;
    }

    public Double calculatePayout(Double winningQuantity) {
        if (winningQuantity == null || winningQuantity <= 0) {
            return 0.0;
        }
        return winningQuantity;
    }

    private double calculatePrice(Double outcomeUnits, double totalUnits) {
        return outcomeUnits / totalUnits;
    }
}
