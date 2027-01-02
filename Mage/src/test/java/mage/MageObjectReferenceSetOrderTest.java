package mage;

import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.cards.decks.Deck;
import mage.constants.CardType;
import mage.constants.RangeOfInfluence;
import mage.constants.Rarity;
import mage.constants.Zone;
import mage.game.FakeGame;
import mage.game.Game;
import mage.game.events.BlockerDeclaredEvent;
import mage.game.events.DamagedPermanentEvent;
import mage.game.events.DefenderAttackedEvent;
import mage.game.events.GameEvent;
import mage.game.permanent.Permanent;
import mage.game.permanent.PermanentCard;
import mage.players.Player;
import mage.players.StubPlayer;
import mage.players.net.UserData;
import mage.watchers.common.BlockedThisTurnWatcher;
import mage.watchers.common.DamageDoneWatcher;
import mage.watchers.common.WasBlockedThisTurnWatcher;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Verifies deterministic insertion order for iterated MageObjectReference sets and maps
 * in core Mage watchers and combat events.
 *
 * @author JayDi85
 */
public class MageObjectReferenceSetOrderTest {

    @Test
    public void test_BlockedAndWasBlockedWatchers_PreserveBlockingOrder() {
        Game game = new FakeGame();
        // MageObjectReference hashCode = 119 + uuid.hashCode() + zcc:
        // (0L, 1L) -> 120 (bucket 8), (0L, 9L) -> 128 (bucket 0), so HashSet reverses insertion order.
        UUID firstBlocker = new UUID(0L, 1L);
        UUID secondBlocker = new UUID(0L, 9L);
        UUID firstAttacker = new UUID(0L, 2L);
        UUID secondAttacker = new UUID(0L, 10L);

        BlockedThisTurnWatcher blockedWatcher = new BlockedThisTurnWatcher();
        WasBlockedThisTurnWatcher wasBlockedWatcher = new WasBlockedThisTurnWatcher();
        GameEvent firstBlock = new BlockerDeclaredEvent(firstAttacker, firstBlocker, null);
        GameEvent secondBlock = new BlockerDeclaredEvent(secondAttacker, secondBlocker, null);

        blockedWatcher.watch(firstBlock, game);
        blockedWatcher.watch(secondBlock, game);
        wasBlockedWatcher.watch(firstBlock, game);
        wasBlockedWatcher.watch(secondBlock, game);

        Assert.assertEquals(
                Arrays.asList(new MageObjectReference(firstBlocker, game), new MageObjectReference(secondBlocker, game)),
                new ArrayList<>(blockedWatcher.getBlockedThisTurnCreatures())
        );
        Assert.assertEquals(
                Arrays.asList(new MageObjectReference(firstAttacker, game), new MageObjectReference(secondAttacker, game)),
                new ArrayList<>(wasBlockedWatcher.getWasBlockedThisTurnCreatures())
        );
    }

    @Test
    public void test_DefenderAttackedEvent_PreservesAttackerOrder() {
        List<GameEvent> capturedEvents = new ArrayList<>();
        Game game = new FakeGame() {
            @Override
            public void addSimultaneousEvent(GameEvent event) {
                capturedEvents.add(event);
            }
        };
        Player player = new StubPlayer("PlayerA", RangeOfInfluence.ALL);
        game.addPlayer(player, new Deck());
        player.setUserData(UserData.getDefaultUserDataView());
        player.init(game);

        Permanent firstAttacker = addPermanent(game, player.getId(), "First Attacker", new UUID(0L, 1L));
        Permanent secondAttacker = addPermanent(game, player.getId(), "Second Attacker", new UUID(0L, 9L));

        Map<UUID, Set<MageObjectReference>> morMap = new LinkedHashMap<>();
        morMap.put(player.getId(), new LinkedHashSet<>(Arrays.asList(
                new MageObjectReference(firstAttacker, game),
                new MageObjectReference(secondAttacker, game)
        )));
        DefenderAttackedEvent.makeAddEvents(morMap, player.getId(), game);

        Assert.assertEquals(1, capturedEvents.size());
        DefenderAttackedEvent event = (DefenderAttackedEvent) capturedEvents.get(0);
        Assert.assertEquals(Arrays.asList(firstAttacker, secondAttacker), event.getAttackers(game));
    }

    @Test
    public void test_DamageDoneWatcher_PreservesDamageOrder() {
        Game game = new FakeGame();
        UUID firstSource = new UUID(0L, 1L);
        UUID secondSource = new UUID(0L, 9L);
        UUID firstTarget = new UUID(0L, 2L);
        UUID secondTarget = new UUID(0L, 10L);

        DamageDoneWatcher watcher = new DamageDoneWatcher();
        watcher.watch(new DamagedPermanentEvent(firstTarget, firstSource, null, 2, false), game);
        watcher.watch(new DamagedPermanentEvent(secondTarget, secondSource, null, 3, false), game);

        Assert.assertEquals(
                Arrays.asList(new MageObjectReference(firstSource, game), new MageObjectReference(secondSource, game)),
                new ArrayList<>(watcher.getDamagingObjects().keySet())
        );
        Assert.assertEquals(
                Arrays.asList(new MageObjectReference(firstTarget, game), new MageObjectReference(secondTarget, game)),
                new ArrayList<>(watcher.getDamagedObjects().keySet())
        );
    }

    private static Permanent addPermanent(Game game, UUID controllerId, String name, UUID fixedId) {
        Card card = new CardImpl(controllerId, new CardSetInfo(name, "10E", "1", Rarity.COMMON), new CardType[]{CardType.CREATURE}, "") {
            {
                this.objectId = fixedId;
            }

            @Override
            public Card copy() {
                return this;
            }
        };
        game.loadCards(Collections.singleton(card), controllerId);
        Permanent permanent = new PermanentCard(card, controllerId, game);
        permanent.setZone(Zone.BATTLEFIELD, game);
        game.getState().setZone(card.getId(), Zone.BATTLEFIELD);
        game.getBattlefield().addPermanent(permanent);
        return permanent;
    }
}
