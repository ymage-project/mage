package org.mage.test.cards.single.dft;

import mage.abilities.keyword.DeathtouchAbility;
import mage.abilities.keyword.HasteAbility;
import mage.abilities.keyword.MenaceAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class CoalstokeGearhulkTest extends CardTestPlayerBase {

    @Test
    public void test_ReanimatedCreature_GainsMenaceDeathtouchHasteAndExiledAtNextEndStep() {
        // When this creature enters, put target creature card with mana value 4 or less from a
        // graveyard onto the battlefield under your control with a finality counter on it.
        // That creature gains menace, deathtouch, and haste. At the beginning of your next end step,
        // exile that creature.
        addCard(Zone.HAND, playerA, "Coalstoke Gearhulk"); // {1}{B}{B}{R}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        //
        addCard(Zone.GRAVEYARD, playerB, "Grizzly Bears"); // mana value 2

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Coalstoke Gearhulk");
        addTarget(playerA, "Grizzly Bears");

        checkPermanentCount("reanimated under playerA's control", 1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", 1);
        checkPermanentCounters("has finality counter", 1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", CounterType.FINALITY, 1);
        checkAbility("gains menace", 1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", MenaceAbility.class, true);
        checkAbility("gains deathtouch", 1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", DeathtouchAbility.class, true);
        checkAbility("gains haste", 1, PhaseStep.BEGIN_COMBAT, playerA, "Grizzly Bears", HasteAbility.class, true);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 0);
        assertExileCount(playerB, "Grizzly Bears", 1);
    }

    @Test
    public void test_DelayedExileCountered_GrantedAbilitiesPersistOnLaterTurns() {
        // When this creature enters, put target creature card with mana value 4 or less from a
        // graveyard onto the battlefield under your control with a finality counter on it.
        // That creature gains menace, deathtouch, and haste. At the beginning of your next end step,
        // exile that creature.
        addCard(Zone.HAND, playerA, "Coalstoke Gearhulk"); // {1}{B}{B}{R}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        //
        // Counter target activated or triggered ability.
        addCard(Zone.HAND, playerA, "Stifle"); // {U}
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears"); // mana value 2

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {B}", 3);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {R}", 2);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Coalstoke Gearhulk");
        addTarget(playerA, "Grizzly Bears");

        // Counter the delayed exile trigger at end step
        castSpell(1, PhaseStep.END_TURN, playerA, "Stifle", "stack ability (At the beginning of your next end step");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
        assertCounterCount(playerA, "Grizzly Bears", CounterType.FINALITY, 1);
        assertAbility(playerA, "Grizzly Bears", new MenaceAbility(false), true);
        assertAbility(playerA, "Grizzly Bears", DeathtouchAbility.getInstance(), true);
        assertAbility(playerA, "Grizzly Bears", HasteAbility.getInstance(), true);
    }

    @Test
    public void test_GrafdiggersCage_PreventsReanimation() {
        // When this creature enters, put target creature card with mana value 4 or less from a
        // graveyard onto the battlefield under your control with a finality counter on it.
        addCard(Zone.HAND, playerA, "Coalstoke Gearhulk"); // {1}{B}{B}{R}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        //
        // Creature cards in graveyards and libraries can't enter the battlefield.
        addCard(Zone.BATTLEFIELD, playerB, "Grafdigger's Cage");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Coalstoke Gearhulk");
        addTarget(playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 0);
        assertGraveyardCount(playerA, "Grizzly Bears", 1);
    }
}
