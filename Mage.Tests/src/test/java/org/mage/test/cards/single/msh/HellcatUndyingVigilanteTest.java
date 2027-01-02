package org.mage.test.cards.single.msh;

import mage.abilities.keyword.HasteAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class HellcatUndyingVigilanteTest extends CardTestPlayerBase {

    @Test
    public void test_Dies_ReturnsWithCounterLosesAbilitiesAndGainsHaste() {
        // Haste
        // When Hellcat dies, return her to the battlefield under her owner's control with a +1/+1 counter on her.
        // She loses all abilities and gains haste.
        addCard(Zone.BATTLEFIELD, playerA, "Hellcat, Undying Vigilante"); // 2/2
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerA, "Murder", 2); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 6);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Hellcat, Undying Vigilante");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPT("returned with +1/+1 counter", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Hellcat, Undying Vigilante", 2 + 1, 2 + 1);
        checkAbility("returned has haste", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Hellcat, Undying Vigilante", HasteAbility.class, true);

        // Second death: lost dies trigger, so stays in graveyard.
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Murder", "Hellcat, Undying Vigilante");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Hellcat, Undying Vigilante", 0);
        assertGraveyardCount(playerA, "Hellcat, Undying Vigilante", 1);
    }

    @Test
    public void test_StolenThenDies_ReturnsUnderOwnersControl() {
        // Haste
        // When Hellcat dies, return her to the battlefield under her owner's control with a +1/+1 counter on her.
        // She loses all abilities and gains haste.
        addCard(Zone.BATTLEFIELD, playerA, "Hellcat, Undying Vigilante"); // 2/2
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
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Control Magic", "Hellcat, Undying Vigilante");
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        castSpell(2, PhaseStep.POSTCOMBAT_MAIN, playerB, "Murder", "Hellcat, Undying Vigilante");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerB, "Hellcat, Undying Vigilante", 0);
        assertPermanentCount(playerA, "Hellcat, Undying Vigilante", 1);
        assertCounterCount(playerA, "Hellcat, Undying Vigilante", CounterType.P1P1, 1);
        assertPowerToughness(playerA, "Hellcat, Undying Vigilante", 2 + 1, 2 + 1);
        assertAbility(playerA, "Hellcat, Undying Vigilante", HasteAbility.getInstance(), true);
    }

    @Test
    public void test_LeavesAndReentersGraveyardBeforeTriggerResolves_DoesNotReturn() {
        // Haste
        // When Hellcat dies, return her to the battlefield under her owner's control with a +1/+1 counter on her.
        // She loses all abilities and gains haste.
        addCard(Zone.BATTLEFIELD, playerA, "Hellcat, Undying Vigilante"); // 2/2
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

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Hellcat, Undying Vigilante");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1); // Murder resolves; dies trigger is on stack
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerB, "{G}: Exile target card", "Hellcat, Undying Vigilante");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1); // Scavenging Ooze exiles Hellcat
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Pull from Eternity", "Hellcat, Undying Vigilante");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        // Hellcat became a new object in the graveyard, so the dies trigger cannot return her.
        assertPermanentCount(playerA, "Hellcat, Undying Vigilante", 0);
        assertGraveyardCount(playerA, "Hellcat, Undying Vigilante", 1);
    }

    @Test
    public void test_GrafdiggersCage_PreventsReturnFromGraveyard() {
        // Haste
        // When Hellcat dies, return her to the battlefield under her owner's control with a +1/+1 counter on her.
        // She loses all abilities and gains haste.
        addCard(Zone.BATTLEFIELD, playerA, "Hellcat, Undying Vigilante");
        //
        // Creature cards in graveyards and libraries can't enter the battlefield.
        addCard(Zone.BATTLEFIELD, playerB, "Grafdigger's Cage");
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerA, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Murder", "Hellcat, Undying Vigilante");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Hellcat, Undying Vigilante", 0);
        assertGraveyardCount(playerA, "Hellcat, Undying Vigilante", 1);
    }
}
