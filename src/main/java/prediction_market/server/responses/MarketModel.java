package prediction_market.server.responses;

import prediction_market.server.entities.MarketEntity;
import prediction_market.server.entities.OutcomeEntity;
import prediction_market.server.entities.PriceHistoryEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MarketModel {
    private int id;
    private String title;
    private String description;
    private String category;
    private Date tradingCloseDate;
    private Date resolutionDate;
    private String resolutionSource;
    private String status;
    private Double liquidity;
    private Integer resolvedOutcomeId;
    private List<OutcomeModel> outcomes;
    private List<PriceHistoryModel> priceHistory;

    public MarketModel() {
    }

    public MarketModel(MarketEntity marketEntity, List<OutcomeEntity> outcomeEntities) {
        this(marketEntity, outcomeEntities, new ArrayList<>());
    }

    public MarketModel(MarketEntity marketEntity,
                       List<OutcomeEntity> outcomeEntities,
                       List<PriceHistoryEntity> priceHistoryEntities) {
        this.id = marketEntity.getId();
        this.title = marketEntity.getTitle();
        this.description = marketEntity.getDescription();
        this.category = marketEntity.getCategory();
        this.tradingCloseDate = marketEntity.getTradingCloseDate();
        this.resolutionDate = marketEntity.getResolutionDate();
        this.resolutionSource = marketEntity.getResolutionSource();
        this.status = marketEntity.getStatus();
        this.liquidity = marketEntity.getLiquidity();
        if (marketEntity.getResolvedOutcome() != null) {
            this.resolvedOutcomeId = marketEntity.getResolvedOutcome().getId();
        }
        this.outcomes = new ArrayList<>();
        for (OutcomeEntity outcomeEntity : outcomeEntities) {
            this.outcomes.add(new OutcomeModel(outcomeEntity));
        }
        this.priceHistory = new ArrayList<>();
        for (PriceHistoryEntity priceHistoryEntity : priceHistoryEntities) {
            this.priceHistory.add(new PriceHistoryModel(priceHistoryEntity));
        }
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public Date getTradingCloseDate() {
        return tradingCloseDate;
    }

    public Date getResolutionDate() {
        return resolutionDate;
    }

    public String getResolutionSource() {
        return resolutionSource;
    }

    public String getStatus() {
        return status;
    }

    public Double getLiquidity() {
        return liquidity;
    }

    public Integer getResolvedOutcomeId() {
        return resolvedOutcomeId;
    }

    public List<OutcomeModel> getOutcomes() {
        return outcomes;
    }

    public List<PriceHistoryModel> getPriceHistory() {
        return priceHistory;
    }
}
