package prediction_market.server.controllers;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import prediction_market.server.entities.MarketEntity;
import prediction_market.server.entities.OutcomeEntity;
import prediction_market.server.entities.PositionEntity;
import prediction_market.server.entities.PriceHistoryEntity;
import prediction_market.server.entities.TradeEntity;
import prediction_market.server.entities.UserEntity;
import prediction_market.server.entities.WalletMovementEntity;
import prediction_market.server.responses.BasicResponse;
import prediction_market.server.responses.MarketModel;
import prediction_market.server.responses.PriceHistoryModel;
import prediction_market.server.responses.TradeModel;
import prediction_market.server.service.AiMarketSuggestionService;
import prediction_market.server.service.MarketEventService;
import prediction_market.server.service.MarketPricingService;
import prediction_market.server.service.Persist;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
public class MarketController extends BasicController {
    private final Persist persist;
    private final MarketEventService marketEventService;
    private final MarketPricingService marketPricingService;
    private final AiMarketSuggestionService aiMarketSuggestionService;

    public MarketController(Persist persist,
                            MarketEventService marketEventService,
                            MarketPricingService marketPricingService,
                            AiMarketSuggestionService aiMarketSuggestionService) {
        this.persist = persist;
        this.marketEventService = marketEventService;
        this.marketPricingService = marketPricingService;
        this.aiMarketSuggestionService = aiMarketSuggestionService;
    }

    @PostConstruct
    public void init() {
        if (!persist.loadList(UserEntity.class).isEmpty() || !persist.loadList(MarketEntity.class).isEmpty()) {
            ensureDemoAccounts();
            normalizeExistingMarketPrices();
            return;
        }

        ensureDemoAccounts();

        createDemoMarket(
                "Will Team A win the final?",
                "A demo sports market. Users can buy YES or NO using virtual points.",
                "Sports",
                14,
                180.0
        );
        createDemoMarket(
                "Will a new AI phone launch this year?",
                "A technology market about a possible product launch before the end of the year.",
                "Technology",
                45,
                250.0
        );
        createDemoMarket(
                "Will the city train project open on time?",
                "A public infrastructure prediction market with virtual trading only.",
                "Politics",
                30,
                140.0
        );
        normalizeExistingMarketPrices();
    }

    private void ensureDemoAccounts() {
        UserEntity admin = persist.getUserByUsername("admin");
        if (admin == null) {
            admin = new UserEntity("admin", "admin@example.com", AuthController.generateMD5("admin1234"));
        }
        admin.setRoleType("ADMIN");
        admin.setEmail("admin@example.com");
        admin.setPassword(AuthController.generateMD5("admin1234"));
        persist.save(admin);

        UserEntity regularUser = persist.getUserByUsername("user");
        UserEntity oldDemoUser = persist.getUserByUsername("marwa");
        if (regularUser == null && oldDemoUser != null) {
            regularUser = oldDemoUser;
            regularUser.setUsername("user");
        }
        if (regularUser == null) {
            regularUser = new UserEntity("user", "user@example.com", AuthController.generateMD5("user1234"));
        }
        regularUser.setRoleType("USER");
        regularUser.setEmail("user@example.com");
        regularUser.setPassword(AuthController.generateMD5("user1234"));
        persist.save(regularUser);

        UserEntity oldStudentUser = persist.getUserByUsername("student");
        if (oldStudentUser != null) {
            oldStudentUser.setUsername("disabled_student_" + oldStudentUser.getId());
            oldStudentUser.setRoleType("DISABLED");
            oldStudentUser.setToken(null);
            persist.save(oldStudentUser);
        }
    }

    private void normalizeExistingMarketPrices() {
        List<MarketEntity> markets = persist.loadList(MarketEntity.class);
        for (MarketEntity marketEntity : markets) {
            List<OutcomeEntity> outcomes = persist.getOutcomesByMarket(marketEntity.getId());
            marketPricingService.normalizeOutcomePrices(outcomes, marketEntity.getLiquidity());
            boolean shouldSeedHistory = persist.getPriceHistoryByMarket(marketEntity.getId()).isEmpty();
            for (OutcomeEntity outcomeEntity : outcomes) {
                persist.save(outcomeEntity);
                if (shouldSeedHistory) {
                    savePriceHistory(marketEntity, outcomeEntity, "INITIAL_PRICE");
                }
            }
        }
    }

    private void createDemoMarket(String title, String description, String category, int daysFromNow, Double liquidity) {
        Date closeDate = Date.from(LocalDateTime.now()
                .plusDays(daysFromNow)
                .atZone(ZoneId.systemDefault())
                .toInstant());

        MarketEntity marketEntity = new MarketEntity(title, description, category, closeDate);
        marketEntity.setLiquidity(liquidity);
        persist.save(marketEntity);

        createOutcomesForMarket(marketEntity, "YES,NO");
    }

    private void savePriceHistory(MarketEntity marketEntity, OutcomeEntity outcomeEntity, String eventType) {
        PriceHistoryEntity priceHistoryEntity = new PriceHistoryEntity(
                marketEntity,
                outcomeEntity,
                outcomeEntity.getCurrentPrice(),
                eventType
        );
        persist.save(priceHistoryEntity);
    }

    @PostMapping("/create-market")
    public BasicResponse createMarket(@CookieValue(value = "token", required = false) String token,
                                      @RequestBody CreateMarketRequest request) {
        System.out.println("[CREATE_MARKET][server][1] POST /create-market received: " + request);
        if (request == null) {
            System.out.println("[CREATE_MARKET][server][blocked] Missing request body");
            return new BasicResponse(false, 400, "Missing market data");
        }

        Date tradingCloseDate;
        try {
            tradingCloseDate = parseTradingCloseDate(request.getTradingCloseDate());
            System.out.println("[CREATE_MARKET][server][2] Trading close date parsed: " + tradingCloseDate);
        } catch (Exception exception) {
            System.out.println("[CREATE_MARKET][server][blocked] Invalid trading close date: " + request.getTradingCloseDate());
            return new BasicResponse(false, 400, "Invalid trading close date");
        }

        return createMarketFromValues(
                token,
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                tradingCloseDate,
                request.getLiquidity(),
                request.getOutcomes()
        );
    }

    @GetMapping("/create-market")
    public BasicResponse createMarket(@CookieValue(value = "token", required = false) String token,
                                      @RequestParam String title,
                                      @RequestParam String description,
                                      @RequestParam String category,
                                      @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") Date tradingCloseDate,
                                      @RequestParam(required = false) Double liquidity,
                                      @RequestParam(required = false) List<String> outcomes) {
        return createMarketFromValues(token, title, description, category, tradingCloseDate, liquidity, outcomes);
    }

    private BasicResponse createMarketFromValues(String token,
                                                 String title,
                                                 String description,
                                                 String category,
                                                 Date tradingCloseDate,
                                                 Double liquidity,
                                                 List<String> outcomes) {
        System.out.println("[CREATE_MARKET][server][3] Raw values: title=" + title
                + ", description=" + description
                + ", category=" + category
                + ", tradingCloseDate=" + tradingCloseDate
                + ", liquidity=" + liquidity
                + ", outcomes=" + outcomes);

        UserEntity userEntity = persist.getUserByToken(token);
        if (userEntity == null) {
            System.out.println("[CREATE_MARKET][server][blocked] User is not authenticated");
            return new BasicResponse(false, 403, "Not authenticated");
        }
        System.out.println("[CREATE_MARKET][server][4] User authenticated: id=" + userEntity.getId()
                + ", username=" + userEntity.getUsername()
                + ", role=" + userEntity.getRoleType());

        if (!"ADMIN".equals(userEntity.getRoleType())) {
            System.out.println("[CREATE_MARKET][server][blocked] User is not admin");
            return new BasicResponse(false, 403, "Only admin can create markets");
        }

        if (isBlank(title)) {
            System.out.println("[CREATE_MARKET][server][blocked] Missing title");
            return new BasicResponse(false, 400, "Question title is required");
        }
        if (isBlank(description)) {
            System.out.println("[CREATE_MARKET][server][blocked] Missing description");
            return new BasicResponse(false, 400, "Description is required");
        }
        if (isBlank(category)) {
            System.out.println("[CREATE_MARKET][server][blocked] Missing category");
            return new BasicResponse(false, 400, "Category is required");
        }
        if (tradingCloseDate == null) {
            System.out.println("[CREATE_MARKET][server][blocked] Missing trading close date");
            return new BasicResponse(false, 400, "Trading close date is required");
        }
        if (liquidity != null && liquidity <= 0) {
            System.out.println("[CREATE_MARKET][server][blocked] Liquidity must be positive");
            return new BasicResponse(false, 400, "Liquidity must be positive");
        }

        List<String> outcomeNames = parseOutcomeNames(outcomes);
        System.out.println("[CREATE_MARKET][server][5] Clean outcomes: " + outcomeNames);
        if (outcomeNames.size() < 2) {
            System.out.println("[CREATE_MARKET][server][blocked] Less than two outcomes");
            return new BasicResponse(false, 400, "Please enter at least two outcomes");
        }

        MarketEntity marketEntity = new MarketEntity(title.trim(), description.trim(), category.trim(), tradingCloseDate);
        if (liquidity != null && liquidity > 0) {
            marketEntity.setLiquidity(liquidity);
        }
        persist.save(marketEntity);
        persist.flush();
        System.out.println("[CREATE_MARKET][server][6] Market saved: id=" + marketEntity.getId());

        createOutcomesForMarket(marketEntity, outcomeNames);
        System.out.println("[CREATE_MARKET][server][7] Outcomes saved: count=" + outcomeNames.size());

        marketEventService.sendMarketChanged("market-created");
        System.out.println("[CREATE_MARKET][server][8] SSE market-created event sent");
        return new BasicResponse(true, null, "Market created with " + outcomeNames.size() + " outcomes: " + String.join(", ", outcomeNames));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Date parseTradingCloseDate(String tradingCloseDate) {
        if (tradingCloseDate == null || tradingCloseDate.trim().isEmpty()) {
            return null;
        }
        return Date.from(LocalDateTime.parse(tradingCloseDate)
                .atZone(ZoneId.systemDefault())
                .toInstant());
    }

    public static class CreateMarketRequest {
        private String title;
        private String description;
        private String category;
        private String tradingCloseDate;
        private Double liquidity;
        private List<String> outcomes;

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

        public String getTradingCloseDate() {
            return tradingCloseDate;
        }

        public void setTradingCloseDate(String tradingCloseDate) {
            this.tradingCloseDate = tradingCloseDate;
        }

        public Double getLiquidity() {
            return liquidity;
        }

        public void setLiquidity(Double liquidity) {
            this.liquidity = liquidity;
        }

        public List<String> getOutcomes() {
            return outcomes;
        }

        public void setOutcomes(List<String> outcomes) {
            this.outcomes = outcomes;
        }

        @Override
        public String toString() {
            return "CreateMarketRequest{" +
                    "title='" + title + '\'' +
                    ", description='" + description + '\'' +
                    ", category='" + category + '\'' +
                    ", tradingCloseDate='" + tradingCloseDate + '\'' +
                    ", liquidity=" + liquidity +
                    ", outcomes=" + outcomes +
                    '}';
        }
    }

    private void createOutcomesForMarket(MarketEntity marketEntity, String outcomesText) {
        createOutcomesForMarket(marketEntity, parseOutcomeNames(outcomesText));
    }

    private void createOutcomesForMarket(MarketEntity marketEntity, List<String> outcomeNames) {
        List<OutcomeEntity> outcomeEntities = new ArrayList<>();
        for (String outcomeName : outcomeNames) {
            OutcomeEntity outcomeEntity = new OutcomeEntity(marketEntity, outcomeName);
            outcomeEntities.add(outcomeEntity);
        }

        marketPricingService.normalizeOutcomePrices(outcomeEntities, marketEntity.getLiquidity());
        for (OutcomeEntity outcomeEntity : outcomeEntities) {
            persist.save(outcomeEntity);
            savePriceHistory(marketEntity, outcomeEntity, "INITIAL_PRICE");
        }
    }

    private List<String> parseOutcomeNames(String outcomesText) {
        List<String> values = new ArrayList<>();
        if (outcomesText != null) {
            values.add(outcomesText);
        }
        return parseOutcomeNames(values);
    }

    private List<String> parseOutcomeNames(List<String> outcomesValues) {
        Set<String> outcomeNames = new LinkedHashSet<>();
        if (outcomesValues != null) {
            for (String outcomesText : outcomesValues) {
                if (outcomesText == null) {
                    continue;
                }
                String[] parts = outcomesText.split("[,;|\\n]");
                for (String part : parts) {
                    String cleanName = part == null ? "" : part.trim();
                    if (!cleanName.isEmpty()) {
                        outcomeNames.add(cleanName);
                    }
                }
            }
        }
        return new ArrayList<>(outcomeNames);
    }

    private List<OutcomeEntity> getNormalizedOutcomes(int marketId) {
        MarketEntity marketEntity = persist.loadObject(MarketEntity.class, marketId);
        List<OutcomeEntity> outcomes = persist.getOutcomesByMarket(marketId);
        if (marketEntity == null || outcomes.isEmpty()) {
            return outcomes;
        }

        marketPricingService.normalizeOutcomePrices(outcomes, marketEntity.getLiquidity());
        for (OutcomeEntity outcomeEntity : outcomes) {
            persist.save(outcomeEntity);
        }
        return outcomes;
    }

    @RequestMapping("/get-open-markets")
    public List<MarketModel> getOpenMarkets() {
        List<MarketModel> result = new ArrayList<>();
        List<MarketEntity> markets = persist.getOpenMarkets();
        for (MarketEntity marketEntity : markets) {
            result.add(new MarketModel(
                    marketEntity,
                    getNormalizedOutcomes(marketEntity.getId()),
                    persist.getRecentPriceHistoryByMarket(marketEntity.getId(), 80)
            ));
        }
        return result;
    }

    @RequestMapping("/get-all-markets")
    public List<MarketModel> getAllMarkets(@CookieValue(value = "token", required = false) String token) {
        UserEntity userEntity = persist.getUserByToken(token);
        List<MarketModel> result = new ArrayList<>();
        if (userEntity == null || !"ADMIN".equals(userEntity.getRoleType())) {
            return result;
        }

        List<MarketEntity> markets = persist.getAllMarkets();
        for (MarketEntity marketEntity : markets) {
            result.add(new MarketModel(
                    marketEntity,
                    getNormalizedOutcomes(marketEntity.getId()),
                    persist.getRecentPriceHistoryByMarket(marketEntity.getId(), 80)
            ));
        }
        return result;
    }

    @RequestMapping("/get-ai-market-suggestions")
    public List<MarketModel> getAiMarketSuggestions(@CookieValue(value = "token", required = false) String token) {
        UserEntity userEntity = persist.getUserByToken(token);
        List<MarketModel> result = new ArrayList<>();
        if (userEntity == null || !"ADMIN".equals(userEntity.getRoleType())) {
            return result;
        }

        List<MarketEntity> markets = persist.getMarketsByStatus(AiMarketSuggestionService.AI_DRAFT_STATUS);
        for (MarketEntity marketEntity : markets) {
            result.add(new MarketModel(
                    marketEntity,
                    getNormalizedOutcomes(marketEntity.getId()),
                    persist.getRecentPriceHistoryByMarket(marketEntity.getId(), 80)
            ));
        }
        return result;
    }

    @RequestMapping("/generate-ai-market-suggestions")
    public BasicResponse generateAiMarketSuggestions(@CookieValue(value = "token", required = false) String token) {
        UserEntity userEntity = persist.getUserByToken(token);
        if (userEntity == null) {
            return new BasicResponse(false, 403, "Not authenticated");
        }
        if (!"ADMIN".equals(userEntity.getRoleType())) {
            return new BasicResponse(false, 403, "Only admin can generate AI suggestions");
        }
        int createdCount = aiMarketSuggestionService.generateDailySuggestions();
        return new BasicResponse(true, null, "AI suggestions created: " + createdCount);
    }

    @RequestMapping("/approve-ai-market-suggestion")
    public BasicResponse approveAiMarketSuggestion(@CookieValue(value = "token", required = false) String token, int marketId) {
        UserEntity userEntity = persist.getUserByToken(token);
        if (userEntity == null) {
            return new BasicResponse(false, 403, "Not authenticated");
        }
        if (!"ADMIN".equals(userEntity.getRoleType())) {
            return new BasicResponse(false, 403, "Only admin can approve AI suggestions");
        }

        MarketEntity marketEntity = persist.loadObject(MarketEntity.class, marketId);
        if (marketEntity == null) {
            return new BasicResponse(false, 404, "Market not found");
        }
        if (!AiMarketSuggestionService.AI_DRAFT_STATUS.equals(marketEntity.getStatus())) {
            return new BasicResponse(false, 400, "Only AI draft markets can be approved");
        }
        marketEntity.setStatus("OPEN");
        persist.save(marketEntity);
        marketEventService.sendMarketChanged("ai-market-approved");
        return new BasicResponse(true, null, "AI suggestion approved");
    }

    @RequestMapping("/reject-ai-market-suggestion")
    public BasicResponse rejectAiMarketSuggestion(@CookieValue(value = "token", required = false) String token, int marketId) {
        UserEntity userEntity = persist.getUserByToken(token);
        if (userEntity == null) {
            return new BasicResponse(false, 403, "Not authenticated");
        }
        if (!"ADMIN".equals(userEntity.getRoleType())) {
            return new BasicResponse(false, 403, "Only admin can reject AI suggestions");
        }

        MarketEntity marketEntity = persist.loadObject(MarketEntity.class, marketId);
        if (marketEntity == null) {
            return new BasicResponse(false, 404, "Market not found");
        }
        if (!AiMarketSuggestionService.AI_DRAFT_STATUS.equals(marketEntity.getStatus())) {
            return new BasicResponse(false, 400, "Only AI draft markets can be rejected");
        }
        marketEntity.setStatus(AiMarketSuggestionService.AI_REJECTED_STATUS);
        persist.save(marketEntity);
        return new BasicResponse(true, null, "AI suggestion rejected");
    }

    @RequestMapping("/get-market-details")
    public MarketModel getMarketDetails(int marketId) {
        MarketEntity marketEntity = persist.loadObject(MarketEntity.class, marketId);
        if (marketEntity == null) {
            return null;
        }
        return new MarketModel(
                marketEntity,
                getNormalizedOutcomes(marketId),
                persist.getPriceHistoryByMarket(marketId)
        );
    }

    @RequestMapping("/get-market-price-history")
    public List<PriceHistoryModel> getMarketPriceHistory(int marketId) {
        List<PriceHistoryModel> result = new ArrayList<>();
        List<PriceHistoryEntity> priceHistoryEntities = persist.getPriceHistoryByMarket(marketId);
        for (PriceHistoryEntity priceHistoryEntity : priceHistoryEntities) {
            result.add(new PriceHistoryModel(priceHistoryEntity));
        }
        return result;
    }

    @RequestMapping("/get-market-trades")
    public List<TradeModel> getMarketTrades(int marketId) {
        List<TradeModel> result = new ArrayList<>();
        List<TradeEntity> tradeEntities = persist.getRecentTradesByMarket(marketId, 12);
        for (TradeEntity tradeEntity : tradeEntities) {
            result.add(new TradeModel(tradeEntity));
        }
        return result;
    }

    @RequestMapping("/resolve-market")
    public BasicResponse resolveMarket(@CookieValue(value = "token", required = false) String token,
                                       int marketId,
                                       int outcomeId,
                                       String resolutionSource) {
        UserEntity admin = persist.getUserByToken(token);
        if (admin == null) {
            return new BasicResponse(false, 403, "Not authenticated");
        }
        if (!"ADMIN".equals(admin.getRoleType())) {
            return new BasicResponse(false, 403, "Only admin can resolve markets");
        }

        MarketEntity marketEntity = persist.loadObject(MarketEntity.class, marketId);
        if (marketEntity == null) {
            return new BasicResponse(false, 404, "Market not found");
        }
        if (!"OPEN".equals(marketEntity.getStatus())) {
            return new BasicResponse(false, 400, "Market is already closed");
        }

        OutcomeEntity resolvedOutcome = persist.loadObject(OutcomeEntity.class, outcomeId);
        if (resolvedOutcome == null || resolvedOutcome.getMarketEntity().getId() != marketId) {
            return new BasicResponse(false, 400, "Outcome does not belong to this market");
        }

        marketEntity.setStatus("RESOLVED");
        marketEntity.setResolvedOutcome(resolvedOutcome);
        marketEntity.setResolutionDate(new Date());
        marketEntity.setResolutionSource(resolutionSource);
        persist.save(marketEntity);

        List<PositionEntity> winningPositions = persist.getPositionsByMarketAndOutcome(marketId, outcomeId);
        for (PositionEntity positionEntity : winningPositions) {
            UserEntity userEntity = positionEntity.getUserEntity();
            Double payout = marketPricingService.calculatePayout(positionEntity.getQuantity());
            userEntity.setWalletBalance(userEntity.getWalletBalance() + payout);
            userEntity.setReputationScore(userEntity.getReputationScore() + 10);

            WalletMovementEntity walletMovement = new WalletMovementEntity();
            walletMovement.setUserEntity(userEntity);
            walletMovement.setMovementType("MARKET_PAYOUT");
            walletMovement.setAmount(payout);
            walletMovement.setBalanceAfter(userEntity.getWalletBalance());
            walletMovement.setDescription("Payout for market: " + marketEntity.getTitle());

            persist.save(userEntity);
            persist.save(walletMovement);
        }

        marketEventService.sendMarketChanged("market-resolved");
        return new BasicResponse(true, null, "Market resolved");
    }
}
