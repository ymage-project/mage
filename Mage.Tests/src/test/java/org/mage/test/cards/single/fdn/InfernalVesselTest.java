package org.mage.test.cards.single.fdn;

import mage.constants.CardType;
import mage.constants.PhaseStep;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class InfernalVesselTest extends CardTestPlayerBase {

    @Test
    public void test_DiesNotDemon_ReturnsWithCountersAndBecomesDemon() {
        // When this creature dies, if it wasn't a Demon, return it to the battlefield under its owner's control
        // with two +1/+1 counters on it. It's a Demon in addition to its other types.
        addCard(Zone.BATTLEFIELD, playerA, "Infernal Vessel"); // 2/1 Human Cleric
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerA, "Murder", 2); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 6);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Infernal Vessel");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPT("returned with two +1/+1 counters", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Infernal Vessel", 2 + 2, 1 + 2);
        checkSubType("returned is a Demon", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Infernal Vessel", SubType.DEMON, true);

        // Second death: it is a Demon now, so it stays in the graveyard.
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Murder", "Infernal Vessel");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Infernal Vessel", 0);
        assertGraveyardCount(playerA, "Infernal Vessel", 1);
    }

    @Test
    public void test_StolenThenDies_ReturnsUnderOwnersControl() {
        // When this creature dies, if it wasn't a Demon, return it to the battlefield under its owner's control
        // with two +1/+1 counters on it. It's a Demon in addition to its other types.
        addCard(Zone.BATTLEFIELD, playerA, "Infernal Vessel"); // 2/1 Human Cleric
        //
        // Enchant creature
        // You control enchanted creature.
        addCard(Zone.HAND, playerB, "Control Magic"); // {2}{U}{U}
        addCard(Zone.BATTLEFIELD, playerB, "Island", 4);
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerB, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 3);

        activateManaAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{T}: Add {U}", 4);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Control Magic", "Infernal Vessel");
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        castSpell(2, PhaseStep.POSTCOMBAT_MAIN, playerB, "Murder", "Infernal Vessel");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerB, "Infernal Vessel", 0);
        assertPermanentCount(playerA, "Infernal Vessel", 1);
        assertCounterCount(playerA, "Infernal Vessel", CounterType.P1P1, 2);
        assertPowerToughness(playerA, "Infernal Vessel", 2 + 2, 1 + 2);
        assertType("Infernal Vessel", CardType.CREATURE, SubType.DEMON);
        assertType("Infernal Vessel", CardType.CREATURE, SubType.HUMAN);
    }

    @Test
    public void test_LeavesAndReentersGraveyardBeforeTriggerResolves_DoesNotReturn() {
        // When this creature dies, if it wasn't a Demon, return it to the battlefield under its owner's control
        // with two +1/+1 counters on it. It's a Demon in addition to its other types.
        addCard(Zone.BATTLEFIELD, playerA, "Infernal Vessel");
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerA, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        //
        // {G}: Exile target card from a graveyard. If it was a creature card, put a +1/+1 counter on this creature and you gain 1 life.
        addCard(Zone.BATTLEFIELD, playerB, "Scavenging Ooze");
        addCard(Zone.BATTLEFIELD, playerB, "Forest");
        //
        // Put target face-up exiled card into its owner's graveyard.
        addCard(Zone.HAND, playerB, "Pull from Eternity"); // {W}
        addCard(Zone.BATTLEFIELD, playerB, "Plains");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Infernal Vessel");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1); // Murder resolves; dies trigger is on stack
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerB, "{G}: Exile target card", "Infernal Vessel");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1); // Scavenging Ooze exiles Infernal Vessel
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Pull from Eternity", "Infernal Vessel");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        // Infernal Vessel became a new object in the graveyard, so the dies trigger cannot return it.
        assertPermanentCount(playerA, "Infernal Vessel", 0);
        assertGraveyardCount(playerA, "Infernal Vessel", 1);
    }

    @Test
    public void test_GrafdiggersCage_PreventsReturnFromGraveyard() {
        // When this creature dies, if it wasn't a Demon, return it to the battlefield under its owner's control
        // with two +1/+1 counters on it. It's a Demon in addition to its other types.
        addCard(Zone.BATTLEFIELD, playerA, "Infernal Vessel");
        //
        // Creature cards in graveyards and libraries can't enter the battlefield.
        addCard(Zone.BATTLEFIELD, playerB, "Grafdigger's Cage");
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerA, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Infernal Vessel");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Infernal Vessel", 0);
        assertGraveyardCount(playerA, "Infernal Vessel", 1);
    }
}
