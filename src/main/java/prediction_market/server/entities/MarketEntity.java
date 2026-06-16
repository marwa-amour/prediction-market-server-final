package prediction_market.server.entities;

import java.util.Date;

public class MarketEntity extends BasicEntity {
    private String title;
    private String description;
    private String category;
    private Date tradingCloseDate;
    private Date resolutionDate;
    private String resolutionSource;
    private String status;
    private Double liquidity;
    private OutcomeEntity resolvedOutcome;

    public MarketEntity() {
        this.status = "OPEN";
        this.liquidity = 100.0;
    }

    public MarketEntity(String title, String description, String category, Date tradingCloseDate) {
        this();
        this.title = title;
        this.description = description;
        this.category = category;
        this.tradingCloseDate = tradingCloseDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Date getTradingCloseDate() {
        return tradingCloseDate;
    }

    public void setTradingCloseDate(Date tradingCloseDate) {
        this.tradingCloseDate = tradingCloseDate;
    }

    public Date getResolutionDate() {
        return resolutionDate;
    }

    public void setResolutionDate(Date resolutionDate) {
        this.resolutionDate = resolutionDate;
    }

    public String getResolutionSource() {
        return resolutionSource;
    }

    public void setResolutionSource(String resolutionSource) {
        this.resolutionSource = resolutionSource;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getLiquidity() {
        return liquidity;
    }

    public void setLiquidity(Double liquidity) {
        this.liquidity = liquidity;
    }

    public OutcomeEntity getResolvedOutcome() {
        return resolvedOutcome;
    }

    public void setResolvedOutcome(OutcomeEntity resolvedOutcome) {
        this.resolvedOutcome = resolvedOutcome;
    }
}
