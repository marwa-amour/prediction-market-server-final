package prediction_market.server.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import prediction_market.server.entities.MarketEntity;
import prediction_market.server.entities.OutcomeEntity;
import prediction_market.server.entities.PriceHistoryEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Transactional
public class AiMarketSuggestionService {
    public static final String AI_DRAFT_STATUS = "AI_DRAFT";
    public static final String AI_REJECTED_STATUS = "AI_REJECTED";

    private final Persist persist;
    private final MarketPricingService marketPricingService;

    public AiMarketSuggestionService(Persist persist, MarketPricingService marketPricingService) {
        this.persist = persist;
        this.marketPricingService = marketPricingService;
    }

    @Scheduled(cron = "0 15 8 * * *")
    public void createDailySuggestions() {
        generateDailySuggestions();
    }

    public int generateDailySuggestions() {
        int changedCount = 0;
        for (SuggestedMarket suggestedMarket : buildSuggestionsForToday()) {
            MarketEntity existingDraft = findSuggestionForCategoryToday(suggestedMarket.category, AI_DRAFT_STATUS);
            if (existingDraft != null) {
                refreshDraftSuggestion(existingDraft, suggestedMarket);
                changedCount++;
                continue;
            }
            if (suggestionExistsForCategoryToday(suggestedMarket.category)) {
                continue;
            }
            createSuggestion(suggestedMarket);
            changedCount++;
        }
        return changedCount;
    }

    private List<SuggestedMarket> buildSuggestionsForToday() {
        LocalDate today = LocalDate.now();
        int variant = today.getDayOfYear() % 3;
        List<SuggestedMarket> suggestions = new ArrayList<>();

        suggestions.add(new SuggestedMarket(
                "Technology",
                pick(variant,
                        "Which technology topic will get the most attention this week?",
                        "Which AI product area will grow fastest this month?",
                        "Which device category will students use most this semester?"),
                "AI generated suggestion for a technology prediction market.",
                List.of("AI tools", "Cyber security", "Mobile apps", "Cloud platforms")
        ));
        suggestions.add(new SuggestedMarket(
                "Studies",
                pick(variant,
                        "Which course topic will students find most useful this week?",
                        "Which study method will students prefer before exams?",
                        "Which cloud topic will be discussed most in class?"),
                "AI generated suggestion connected to the study field.",
                List.of("Backend APIs", "Databases", "Frontend UI")
        ));
        suggestions.add(new SuggestedMarket(
                "Sports",
                pick(variant,
                        "Which sports result will surprise students most this week?",
                        "Which type of match will get the most attention this weekend?",
                        "Which team performance will be strongest this week?"),
                "AI generated sports market with two possible outcomes.",
                List.of("Local team wins", "Visitor team wins")
        ));
        suggestions.add(new SuggestedMarket(
                "Economy",
                pick(variant,
                        "Which cost will students feel most this month?",
                        "Which market topic will be most discussed this week?",
                        "Which budget area will change most for students?"),
                "AI generated economy and daily life prediction market.",
                List.of("Prices increase", "Prices stay stable")
        ));
        suggestions.add(new SuggestedMarket(
                "Life",
                pick(variant,
                        "Which campus activity will attract the most interest this week?",
                        "Which daily-life topic will students talk about most?",
                        "Which habit will students try most this month?"),
                "AI generated lifestyle prediction market for the class project.",
                List.of("More students join", "No clear change")
        ));

        return suggestions;
    }

    private String pick(int variant, String first, String second, String third) {
        if (variant == 0) {
            return first;
        }
        if (variant == 1) {
            return second;
        }
        return third;
    }

    private boolean suggestionExistsForCategoryToday(String category) {
        return findSuggestionForCategoryToday(category, null) != null;
    }

    private MarketEntity findSuggestionForCategoryToday(String category, String status) {
        LocalDate today = LocalDate.now();
        for (MarketEntity marketEntity : persist.loadList(MarketEntity.class)) {
            if (marketEntity.getDescription() == null || !marketEntity.getDescription().startsWith("AI generated")) {
                continue;
            }
            if (marketEntity.getCategory() == null || !marketEntity.getCategory().equalsIgnoreCase(category)) {
                continue;
            }
            if (marketEntity.getCreationDate() == null) {
                continue;
            }
            if (status != null && !status.equals(marketEntity.getStatus())) {
                continue;
            }
            if (status == null && AI_REJECTED_STATUS.equals(marketEntity.getStatus())) {
                continue;
            }
            LocalDate creationDay = marketEntity.getCreationDate().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            if (today.equals(creationDay)) {
                return marketEntity;
            }
        }
        return null;
    }

    private void refreshDraftSuggestion(MarketEntity marketEntity, SuggestedMarket suggestedMarket) {
        marketEntity.setTitle(suggestedMarket.title);
        marketEntity.setDescription(suggestedMarket.description);
        marketEntity.setCategory(suggestedMarket.category);
        marketEntity.setTradingCloseDate(Date.from(LocalDateTime.now()
                .plusDays(14)
                .atZone(ZoneId.systemDefault())
                .toInstant()));
        marketEntity.setLiquidity(100.0);
        persist.save(marketEntity);
        persist.flush();

        persist.deletePriceHistoryByMarket(marketEntity.getId());
        persist.deleteOutcomesByMarket(marketEntity.getId());
        persist.flush();

        createOutcomesForSuggestion(marketEntity, suggestedMarket.outcomes);
    }

    private void createSuggestion(SuggestedMarket suggestedMarket) {
        Date closeDate = Date.from(LocalDateTime.now()
                .plusDays(14)
                .atZone(ZoneId.systemDefault())
                .toInstant());

        MarketEntity marketEntity = new MarketEntity(
                suggestedMarket.title,
                suggestedMarket.description,
                suggestedMarket.category,
                closeDate
        );
        marketEntity.setStatus(AI_DRAFT_STATUS);
        marketEntity.setLiquidity(100.0);
        persist.save(marketEntity);
        persist.flush();

        createOutcomesForSuggestion(marketEntity, suggestedMarket.outcomes);
    }

    private void createOutcomesForSuggestion(MarketEntity marketEntity, List<String> outcomeNames) {
        List<OutcomeEntity> outcomes = new ArrayList<>();
        for (String outcomeName : outcomeNames) {
            outcomes.add(new OutcomeEntity(marketEntity, outcomeName));
        }
        marketPricingService.normalizeOutcomePrices(outcomes, marketEntity.getLiquidity());
        for (OutcomeEntity outcomeEntity : outcomes) {
            persist.save(outcomeEntity);
            persist.save(new PriceHistoryEntity(marketEntity, outcomeEntity, outcomeEntity.getCurrentPrice(), "AI_SUGGESTION"));
        }
    }

    private static class SuggestedMarket {
        private final String category;
        private final String title;
        private final String description;
        private final List<String> outcomes;

        private SuggestedMarket(String category, String title, String description, List<String> outcomes) {
            this.category = category;
            this.title = title;
            this.description = description;
            this.outcomes = outcomes;
        }
    }
}
