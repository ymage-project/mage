package mage;

import mage.abilities.Ability;
import mage.abilities.common.SimpleActivatedAbility;
import mage.abilities.costs.Cost;
import mage.abilities.costs.CostImpl;
import mage.abilities.costs.OrCost;
import mage.abilities.effects.common.ExileTargetForSourceEffect;
import mage.abilities.effects.common.counter.AddCounterChoiceSourceEffect;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.decks.Deck;
import mage.choices.Choice;
import mage.choices.ChoiceLandType;
import mage.choices.VoteHandler;
import mage.constants.CardType;
import mage.constants.CommanderCardType;
import mage.constants.Outcome;
import mage.constants.RangeOfInfluence;
import mage.constants.Rarity;
import mage.constants.SubType;
import mage.constants.SubTypeSet;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.game.FakeGame;
import mage.game.Game;
import mage.game.events.GameEvent;
import mage.game.events.RollDieEvent;
import mage.game.permanent.Permanent;
import mage.game.permanent.PermanentCard;
import mage.players.Player;
import mage.players.StubPlayer;
import mage.players.net.UserData;
import mage.target.targetpointer.FixedTargets;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Verifies deterministic order for user-facing choices, exile/move targets, votes,
 * and commander queries built from stream collectors in core Mage.
 *
 * @author JayDi85
 */
public class StreamSetOrderTest {

    @Test
    public void test_PlayerRollDieChoice_PreservesSortedOrder() {
        Game game = new FakeGame() {
            @Override
            public boolean replaceEvent(GameEvent event) {
                if (event instanceof RollDieEvent) {
                    ((RollDieEvent) event).doubleRollsAmount();
                }
                return false;
            }
        };
        List<String> capturedChoices = new ArrayList<>();
        int[] rolls = {11, 1};
        int[] rollIndex = {0};
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL) {
            @Override
            public boolean isComputer() {
                return false;
            }

            @Override
            public int rollDieResult(int sides, Game game) {
                return rolls[rollIndex[0]++];
            }

            @Override
            public boolean choose(Outcome outcome, Choice choice, Game game) {
                capturedChoices.addAll(choice.getChoices());
                choice.setChoice(choice.getChoices().iterator().next());
                return true;
            }
        };
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        Ability source = new SimpleActivatedAbility(null, null);
        source.setControllerId(player.getId());
        player.rollDice(Outcome.Benefit, source, game, 20, 1, 0);

        // "11" hashes to bucket 0 while "1" hashes to bucket 1, so HashSet reverses ["1", "11"].
        Assert.assertEquals(Arrays.asList("1", "11"), capturedChoices);
    }

    @Test
    public void test_OrCost_PreservesCostOrderInChoiceDialog() {
        Game game = new FakeGame();
        List<String> capturedChoices = new ArrayList<>();
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL) {
            @Override
            public boolean choose(Outcome outcome, Choice choice, Game game) {
                capturedChoices.addAll(choice.getChoices());
                choice.setChoice(choice.getChoices().iterator().next());
                return true;
            }
        };
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        OrCost cost = new OrCost(
                "pay one of three costs",
                stubCost("discard a card"),
                stubCost("pay 2 life"),
                stubCost("sacrifice a creature")
        );
        Ability source = new SimpleActivatedAbility(null, null);
        source.setControllerId(player.getId());

        Assert.assertTrue(cost.pay(source, game, source, player.getId(), false));
        Assert.assertEquals(
                Arrays.asList("Discard a card", "Pay 2 life", "Sacrifice a creature"),
                capturedChoices
        );
    }

    @Test
    public void test_AddCounterChoiceSourceEffect_PreservesCounterOrderInChoiceDialog() {
        Game game = new FakeGame();
        List<String> capturedChoices = new ArrayList<>();
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL) {
            @Override
            public boolean choose(Outcome outcome, Choice choice, Game game) {
                capturedChoices.addAll(choice.getChoices());
                choice.setChoice(choice.getChoices().iterator().next());
                return true;
            }
        };
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        Card card = cardWithHash(player.getId(), "Choice Creature", new UUID(0L, 1L), 1);
        game.loadCards(Collections.singleton(card), player.getId());
        Permanent permanent = new PermanentCard(card, player.getId(), game);
        permanent.setZone(Zone.BATTLEFIELD, game);
        game.getState().setZone(card.getId(), Zone.BATTLEFIELD);
        game.getBattlefield().addPermanent(permanent);

        Ability source = new SimpleActivatedAbility(null, null);
        source.setControllerId(player.getId());
        source.setSourceId(permanent.getId());

        AddCounterChoiceSourceEffect effect = new AddCounterChoiceSourceEffect(
                CounterType.FLYING,
                CounterType.FIRST_STRIKE,
                CounterType.DEATHTOUCH,
                CounterType.LIFELINK,
                CounterType.VIGILANCE
        );
        Assert.assertTrue(effect.apply(game, source));
        Assert.assertEquals(
                Arrays.asList("Flying", "First strike", "Deathtouch", "Lifelink", "Vigilance"),
                capturedChoices
        );
    }

    @Test
    public void test_ChoiceLandType_PreservesSubTypeOrder() {
        List<String> expected = new ArrayList<>();
        for (SubType subType : SubType.values()) {
            if (subType.getSubTypeSet() == SubTypeSet.BasicLandType) {
                expected.add(subType.toString());
            }
        }
        for (SubType subType : SubType.values()) {
            if (subType.getSubTypeSet() == SubTypeSet.NonBasicLandType) {
                expected.add(subType.toString());
            }
        }
        Assert.assertEquals(expected, new ArrayList<>(new ChoiceLandType().getChoices()));
    }

    @Test
    public void test_ExileTargetForSourceEffect_ExilesTargetsInSelectionOrder() {
        Game game = new FakeGame();
        List<Card> capturedExileOrder = new ArrayList<>();
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL) {
            @Override
            public boolean moveCardsToExile(Set<? extends Card> cards, Ability source, Game game, boolean withName, UUID exileId, String exileZoneName) {
                capturedExileOrder.addAll(cards);
                return true;
            }
        };
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        Card sourceCard = cardWithHash(player.getId(), "Exile Source", new UUID(0L, 9L), 9);
        Card firstCard = cardWithHash(player.getId(), "First Target", new UUID(0L, 1L), 1);
        Card secondCard = cardWithHash(player.getId(), "Second Target", new UUID(0L, 0L), 0);
        game.loadCards(new LinkedHashSet<>(Arrays.asList(sourceCard, firstCard, secondCard)), player.getId());
        game.getState().setZone(firstCard.getId(), Zone.GRAVEYARD);
        game.getState().setZone(secondCard.getId(), Zone.GRAVEYARD);

        Ability source = new SimpleActivatedAbility(null, null);
        source.setControllerId(player.getId());
        source.setSourceId(sourceCard.getId());

        ExileTargetForSourceEffect effect = new ExileTargetForSourceEffect();
        effect.setTargetPointer(new FixedTargets(Arrays.asList(firstCard, secondCard), game));
        Assert.assertTrue(effect.apply(game, source));
        Assert.assertEquals(Arrays.asList(firstCard, secondCard), capturedExileOrder);
    }

    @Test
    public void test_VoteHandler_GetMostVotedPreservesVoteOrder() {
        Game game = new FakeGame();
        Player playerA = new StubPlayer("PlayerA", RangeOfInfluence.ALL);
        Player playerB = new StubPlayer("PlayerB", RangeOfInfluence.ALL);
        game.addPlayer(playerA, new Deck());
        game.addPlayer(playerB, new Deck());
        playerA.setUserData(UserData.getDefaultUserDataView());
        playerB.setUserData(UserData.getDefaultUserDataView());
        playerA.init(game);
        playerB.init(game);
        playerA.updateRange(game);
        playerB.updateRange(game);

        Card firstCard = cardWithHash(playerA.getId(), "First Voted", new UUID(0L, 1L), 1);
        Card secondCard = cardWithHash(playerB.getId(), "Second Voted", new UUID(0L, 0L), 0);
        VoteHandler<Card> voteHandler = new VoteHandler<Card>() {
            @Override
            protected Set<Card> getPossibleVotes(Ability source, Game game) {
                return new LinkedHashSet<>(Arrays.asList(firstCard, secondCard));
            }

            @Override
            protected Card playerChoose(String voteInfo, Player player, Player decidingPlayer, Ability source, Game game) {
                return player.getId().equals(playerA.getId()) ? firstCard : secondCard;
            }

            @Override
            protected String voteName(Card vote) {
                return vote.getName();
            }
        };

        Ability source = new SimpleActivatedAbility(null, null);
        source.setControllerId(playerA.getId());
        voteHandler.doVotes(source, game);

        Assert.assertEquals(Arrays.asList(firstCard, secondCard), new ArrayList<>(voteHandler.getMostVoted()));
    }

    @Test
    public void test_GameCommanderCards_PreservesCommandZoneOrder() {
        Game game = new FakeGame();
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL);
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        // Hash order is the reverse of commander registration order.
        Card firstCommander = cardWithHash(player.getId(), "First Partner", new UUID(0L, 1L), 1);
        Card secondCommander = cardWithHash(player.getId(), "Second Partner", new UUID(0L, 0L), 0);
        game.loadCards(new LinkedHashSet<>(Arrays.asList(firstCommander, secondCommander)), player.getId());
        game.getState().setZone(firstCommander.getId(), Zone.COMMAND);
        game.getState().setZone(secondCommander.getId(), Zone.COMMAND);
        player.addCommanderId(firstCommander.getId());
        player.addCommanderId(secondCommander.getId());

        Assert.assertEquals(
                Arrays.asList(firstCommander, secondCommander),
                new ArrayList<>(game.getCommanderCardsFromCommandZone(player, CommanderCardType.COMMANDER_OR_OATHBREAKER))
        );
        Assert.assertEquals(
                Arrays.asList(firstCommander, secondCommander),
                new ArrayList<>(game.getCommanderCardsFromAnyZones(player, CommanderCardType.COMMANDER_OR_OATHBREAKER, Zone.COMMAND))
        );
    }

    private static Cost stubCost(String costText) {
        Cost cost = new CostImpl() {
            @Override
            public boolean pay(Ability ability, Game game, Ability source, UUID controllerId, boolean noMana, Cost costToPay) {
                paid = true;
                return true;
            }

            @Override
            public boolean canPay(Ability ability, Ability source, UUID controllerId, Game game) {
                return true;
            }

            @Override
            public Cost copy() {
                return this;
            }
        };
        cost.setText(costText);
        return cost;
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
}
