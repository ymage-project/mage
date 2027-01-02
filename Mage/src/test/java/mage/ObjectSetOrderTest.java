package mage;

import mage.abilities.Ability;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.effects.ContinuousEffects;
import mage.abilities.effects.RestrictionEffect;
import mage.abilities.effects.common.ExileGraveyardAllTargetPlayerEffect;
import mage.abilities.effects.common.ReturnToHandFromBattlefieldAllEffect;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.decks.Deck;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.RangeOfInfluence;
import mage.constants.Rarity;
import mage.constants.Zone;
import mage.filter.StaticFilters;
import mage.game.FakeGame;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.game.permanent.PermanentCard;
import mage.players.Player;
import mage.players.StubPlayer;
import mage.players.net.UserData;
import mage.target.targetpointer.FixedTarget;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Verifies deterministic iteration order for game-object sets in core Mage effects and state queries.
 *
 * @author JayDi85
 */
public class ObjectSetOrderTest {

    @Test
    public void test_ReturnToHandFromBattlefieldAllEffect_MovesPermanentsInBattlefieldOrder() {
        Game game = new FakeGame();
        List<Card> capturedMoveOrder = new ArrayList<>();
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL) {
            @Override
            public boolean moveCards(Set<? extends Card> cards, Zone toZone, Ability source, Game game) {
                capturedMoveOrder.addAll(cards);
                return true;
            }
        };
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        // Hash order is the reverse of battlefield insertion order (bucket 0 before bucket 1).
        Card firstCard = cardWithHash(player.getId(), "First Permanent", new UUID(0L, 1L), 1);
        Card secondCard = cardWithHash(player.getId(), "Second Permanent", new UUID(0L, 0L), 0);
        Permanent first = addPermanentWithHash(game, player.getId(), firstCard, 1);
        Permanent second = addPermanentWithHash(game, player.getId(), secondCard, 0);

        Ability source = new SimpleActivatedAbility(null, null);
        source.setControllerId(player.getId());
        Assert.assertTrue(new ReturnToHandFromBattlefieldAllEffect(StaticFilters.FILTER_PERMANENT).apply(game, source));
        Assert.assertEquals(Arrays.asList(first, second), capturedMoveOrder);
    }

    @Test
    public void test_ContinuousEffects_PreservesAbilityOrderOnAddAndCopy() {
        Game game = new FakeGame();
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL);
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        Permanent permanent = addPermanentWithHash(
                game, player.getId(), cardWithHash(player.getId(), "Creature", new UUID(0L, 2L), 2), 2
        );
        RestrictionEffect sharedEffect = new RestrictionEffect(Duration.EndOfGame) {
            @Override
            public boolean applies(Permanent permanent, Ability source, Game game) {
                return true;
            }

            @Override
            public RestrictionEffect copy() {
                return this;
            }
        };

        // Hash order is the reverse of registration order.
        Ability firstAbility = abilityWithHash(player.getId(), new UUID(0L, 1L), 1);
        Ability secondAbility = abilityWithHash(player.getId(), new UUID(0L, 0L), 0);

        ContinuousEffects effects = new ContinuousEffects();
        effects.addEffect(sharedEffect, firstAbility);
        effects.addEffect(sharedEffect, secondAbility);

        Map<RestrictionEffect, Set<Ability>> liveApplicable = effects.getApplicableRestrictionEffects(permanent, game);
        List<UUID> liveIds = new ArrayList<>();
        for (Ability ability : liveApplicable.get(sharedEffect)) {
            liveIds.add(ability.getId());
        }
        Assert.assertEquals(Arrays.asList(firstAbility.getId(), secondAbility.getId()), liveIds);

        ContinuousEffects copied = effects.copy();
        Map<RestrictionEffect, Set<Ability>> copiedApplicable = copied.getApplicableRestrictionEffects(permanent, game);
        List<UUID> copiedIds = new ArrayList<>();
        for (Ability ability : copiedApplicable.get(sharedEffect)) {
            copiedIds.add(ability.getId());
        }
        Assert.assertEquals(Arrays.asList(firstAbility.getId(), secondAbility.getId()), copiedIds);
    }

    @Test
    public void test_ExileGraveyardAllTargetPlayerEffect_MovesCardsInGraveyardOrder() {
        Game game = new FakeGame();
        List<Card> capturedExileOrder = new ArrayList<>();
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL) {
            @Override
            public boolean moveCards(Set<? extends Card> cards, Zone toZone, Ability source, Game game) {
                capturedExileOrder.addAll(cards);
                return true;
            }
        };
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        // Hash order is the reverse of graveyard insertion order.
        Card firstCard = cardWithHash(player.getId(), "First Graveyard Card", new UUID(0L, 1L), 1);
        Card secondCard = cardWithHash(player.getId(), "Second Graveyard Card", new UUID(0L, 0L), 0);
        game.loadCards(Collections.singleton(firstCard), player.getId());
        game.loadCards(Collections.singleton(secondCard), player.getId());
        player.getGraveyard().add(firstCard);
        player.getGraveyard().add(secondCard);
        game.getState().setZone(firstCard.getId(), Zone.GRAVEYARD);
        game.getState().setZone(secondCard.getId(), Zone.GRAVEYARD);

        Ability source = new SimpleActivatedAbility(null, null);
        source.setControllerId(player.getId());
        ExileGraveyardAllTargetPlayerEffect effect = new ExileGraveyardAllTargetPlayerEffect();
        effect.setTargetPointer(new FixedTarget(player.getId()));
        Assert.assertTrue(effect.apply(game, source));
        Assert.assertEquals(Arrays.asList(firstCard, secondCard), capturedExileOrder);
    }

    private static Card cardWithHash(UUID ownerId, String name, UUID fixedId, int hash) {
        return new CardImpl(ownerId, new CardSetInfo(name, "10E", "1", Rarity.COMMON), new CardType[]{CardType.ARTIFACT}, "") {
            {
                this.objectId = fixedId;
            }

            @Override
            public int hashCode() {
                return hash;
            }

            @Override
            public Card copy() {
                return this;
            }
        };
    }

    private static Permanent addPermanentWithHash(Game game, UUID controllerId, Card card, int hash) {
        game.loadCards(Collections.singleton(card), controllerId);
        Permanent permanent = new PermanentCard(card, controllerId, game) {
            @Override
            public int hashCode() {
                return hash;
            }
        };
        permanent.setZone(Zone.BATTLEFIELD, game);
        game.getState().setZone(card.getId(), Zone.BATTLEFIELD);
        game.getBattlefield().addPermanent(permanent);
        return permanent;
    }

    private static SimpleActivatedAbility abilityWithHash(UUID controllerId, UUID sourceId, int hash) {
        HashedAbility ability = new HashedAbility(hash);
        ability.setControllerId(controllerId);
        ability.setSourceId(sourceId);
        return ability;
    }

    private static final class HashedAbility extends SimpleActivatedAbility {
        private final int hash;

        HashedAbility(int hash) {
            super(null, null);
            this.hash = hash;
        }

        private HashedAbility(HashedAbility ability) {
            super(ability);
            this.hash = ability.hash;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public HashedAbility copy() {
            return new HashedAbility(this);
        }
    }
}
