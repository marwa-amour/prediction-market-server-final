package prediction_market.server.service;

import org.junit.jupiter.api.Test;
import prediction_market.server.entities.OutcomeEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarketPricingServiceTest {
    private final MarketPricingService marketPricingService = new MarketPricingService();

    @Test
    void normalizeOutcomePricesCalculatesProbabilityFromUnits() {
        OutcomeEntity yes = new OutcomeEntity();
        yes.setTotalUnits(150.0);
        OutcomeEntity no = new OutcomeEntity();
        no.setTotalUnits(50.0);
        List<OutcomeEntity> outcomes = Arrays.asList(yes, no);

        marketPricingService.normalizeOutcomePrices(outcomes);

        assertEquals(0.75, yes.getCurrentPrice(), 0.0001);
        assertEquals(0.25, no.getCurrentPrice(), 0.0001);
    }

    @Test
    void normalizeOutcomePricesUsesLiquidityToReducePriceImpact() {
        OutcomeEntity yes = new OutcomeEntity();
        yes.setTotalUnits(150.0);
        OutcomeEntity no = new OutcomeEntity();
        no.setTotalUnits(50.0);

        marketPricingService.normalizeOutcomePrices(Arrays.asList(yes, no), 100.0);

        assertEquals(0.625, yes.getCurrentPrice(), 0.0001);
        assertEquals(0.375, no.getCurrentPrice(), 0.0001);
    }

    @Test
    void normalizedOutcomePricesAlwaysSumToOne() {
        OutcomeEntity first = new OutcomeEntity();
        first.setTotalUnits(10000.0);
        OutcomeEntity second = new OutcomeEntity();
        second.setTotalUnits(5.0);
        OutcomeEntity third = new OutcomeEntity();
        third.setTotalUnits(5.0);

        marketPricingService.normalizeOutcomePrices(Arrays.asList(first, second, third), 10.0);

        double totalPrice = first.getCurrentPrice() + second.getCurrentPrice() + third.getCurrentPrice();
        assertEquals(1.0, totalPrice, 0.0001);
    }


    @Test
    void normalizeOutcomePricesUsesDefaultUnitsWhenMissing() {
        OutcomeEntity yes = new OutcomeEntity();
        yes.setTotalUnits(null);
        OutcomeEntity no = new OutcomeEntity();
        no.setTotalUnits(100.0);

        marketPricingService.normalizeOutcomePrices(Arrays.asList(yes, no));

        assertEquals(100.0, yes.getTotalUnits(), 0.0001);
        assertEquals(0.5, yes.getCurrentPrice(), 0.0001);
        assertEquals(0.5, no.getCurrentPrice(), 0.0001);
    }

    @Test
    void calculateEstimatedCostUsesCurrentPriceAndQuantity() {
        OutcomeEntity outcomeEntity = new OutcomeEntity();
        outcomeEntity.setCurrentPrice(0.64);

        Double cost = marketPricingService.calculateEstimatedCost(outcomeEntity, 25.0);

        assertEquals(16.0, cost, 0.0001);
    }

    @Test
    void calculatePayoutReturnsWinningQuantity() {
        assertEquals(70.0, marketPricingService.calculatePayout(70.0), 0.0001);
        assertEquals(0.0, marketPricingService.calculatePayout(null), 0.0001);
    }
}
