package prediction_market.server.service;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import prediction_market.server.entities.MarketEntity;
import prediction_market.server.entities.OutcomeEntity;
import prediction_market.server.entities.PositionEntity;
import prediction_market.server.entities.PriceHistoryEntity;
import prediction_market.server.entities.TradeEntity;
import prediction_market.server.entities.UserEntity;
import prediction_market.server.entities.WalletMovementEntity;

import java.util.List;

@Transactional
@Component
@SuppressWarnings("unchecked")
public class Persist {
    private final SessionFactory sessionFactory;

    public Persist(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void save(Object object) {
        sessionFactory.getCurrentSession().saveOrUpdate(object);
    }

    public void delete(Object object) {
        sessionFactory.getCurrentSession().delete(object);
    }

    public void flush() {
        sessionFactory.getCurrentSession().flush();
    }

    public <T> T loadObject(Class<T> clazz, int id) {
        return sessionFactory.getCurrentSession().get(clazz, id);
    }

    public <T> List<T> loadList(Class<T> clazz) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM " + clazz.getSimpleName())
                .list();
    }

    public UserEntity getUserByUsername(String username) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM UserEntity WHERE username = :username", UserEntity.class)
                .setParameter("username", username)
                .setMaxResults(1)
                .uniqueResult();
    }

    public UserEntity getUserByToken(String token) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM UserEntity WHERE token = :token", UserEntity.class)
                .setParameter("token", token)
                .setMaxResults(1)
                .uniqueResult();
    }

    public List<OutcomeEntity> getOutcomesByMarket(int marketId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM OutcomeEntity WHERE marketEntity.id = :marketId", OutcomeEntity.class)
                .setParameter("marketId", marketId)
                .list();
    }

    public List<MarketEntity> getOpenMarkets() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM MarketEntity WHERE status = :status", MarketEntity.class)
                .setParameter("status", "OPEN")
                .list();
    }

    public List<MarketEntity> getAllMarkets() {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM MarketEntity ORDER BY creationDate DESC", MarketEntity.class)
                .list();
    }

    public List<MarketEntity> getMarketsByStatus(String status) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM MarketEntity WHERE status = :status ORDER BY creationDate DESC", MarketEntity.class)
                .setParameter("status", status)
                .list();
    }

    public PositionEntity getPosition(int userId, int marketId, int outcomeId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM PositionEntity WHERE userEntity.id = :userId AND marketEntity.id = :marketId AND outcomeEntity.id = :outcomeId", PositionEntity.class)
                .setParameter("userId", userId)
                .setParameter("marketId", marketId)
                .setParameter("outcomeId", outcomeId)
                .setMaxResults(1)
                .uniqueResult();
    }

    public List<PositionEntity> getPositionsByUser(int userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM PositionEntity WHERE userEntity.id = :userId ORDER BY creationDate DESC", PositionEntity.class)
                .setParameter("userId", userId)
                .list();
    }

    public List<PositionEntity> getPositionsByMarketAndOutcome(int marketId, int outcomeId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM PositionEntity WHERE marketEntity.id = :marketId AND outcomeEntity.id = :outcomeId", PositionEntity.class)
                .setParameter("marketId", marketId)
                .setParameter("outcomeId", outcomeId)
                .list();
    }

    public List<TradeEntity> getTradesByUser(int userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM TradeEntity WHERE userEntity.id = :userId ORDER BY creationDate DESC", TradeEntity.class)
                .setParameter("userId", userId)
                .list();
    }

    public List<TradeEntity> getRecentTradesByMarket(int marketId, int maxResults) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM TradeEntity WHERE marketEntity.id = :marketId ORDER BY creationDate DESC", TradeEntity.class)
                .setParameter("marketId", marketId)
                .setMaxResults(maxResults)
                .list();
    }

    public List<WalletMovementEntity> getWalletMovementsByUser(int userId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM WalletMovementEntity WHERE userEntity.id = :userId ORDER BY creationDate DESC", WalletMovementEntity.class)
                .setParameter("userId", userId)
                .list();
    }

    public List<PriceHistoryEntity> getPriceHistoryByMarket(int marketId) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM PriceHistoryEntity WHERE marketEntity.id = :marketId ORDER BY creationDate ASC", PriceHistoryEntity.class)
                .setParameter("marketId", marketId)
                .list();
    }

    public List<PriceHistoryEntity> getRecentPriceHistoryByMarket(int marketId, int maxResults) {
        return sessionFactory.getCurrentSession()
                .createQuery("FROM PriceHistoryEntity WHERE marketEntity.id = :marketId ORDER BY creationDate DESC", PriceHistoryEntity.class)
                .setParameter("marketId", marketId)
                .setMaxResults(maxResults)
                .list();
    }

    public void deletePriceHistoryByMarket(int marketId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM PriceHistoryEntity WHERE marketEntity.id = :marketId")
                .setParameter("marketId", marketId)
                .executeUpdate();
    }

    public void deleteOutcomesByMarket(int marketId) {
        sessionFactory.getCurrentSession()
                .createQuery("DELETE FROM OutcomeEntity WHERE marketEntity.id = :marketId")
                .setParameter("marketId", marketId)
                .executeUpdate();
    }
}
