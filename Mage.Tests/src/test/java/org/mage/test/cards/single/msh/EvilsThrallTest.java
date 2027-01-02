package org.mage.test.cards.single.msh;

import mage.abilities.keyword.HasteAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class EvilsThrallTest extends CardTestPlayerBase {

    @Test
    public void test_NoVillain_ControlEndsAtEndOfCurrentTurn() {
        // Gain control of target creature until end of turn. If you control a Villain with greater mana value
        // than that creature, gain control of that creature until the end of your next turn instead.
        // Untap that creature. It gains haste until end of turn.
        addCard(Zone.HAND, playerA, "Evil's Thrall"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        //
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant"); // mana value 4

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Evil's Thrall", "Hill Giant");

        checkPermanentCount("turn 1: playerA controls stolen creature", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Hill Giant", 1);
        checkAbility("turn 1: stolen creature has haste", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Hill Giant", HasteAbility.class, true);
        checkPermanentCount("turn 2: control returns to playerB after current turn", 2, PhaseStep.PRECOMBAT_MAIN, playerB, "Hill Giant", 1);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Hill Giant", 0);
        assertPermanentCount(playerB, "Hill Giant", 1);
    }

    @Test
    public void test_VillainWithEqualManaValue_ControlEndsAtEndOfCurrentTurn() {
        // Gain control of target creature until end of turn. If you control a Villain with greater mana value
        // than that creature, gain control of that creature until the end of your next turn instead.
        // Untap that creature. It gains haste until end of turn.
        addCard(Zone.HAND, playerA, "Evil's Thrall"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Red Room Recruit"); // Villain, mana value 2
        //
        addCard(Zone.BATTLEFIELD, playerB, "Grizzly Bears"); // mana value 2

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Evil's Thrall", "Grizzly Bears");

        checkPermanentCount("turn 1: playerA controls stolen creature", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Grizzly Bears", 1);
        checkPermanentCount("turn 2: equal mana value Villain does not extend control", 2, PhaseStep.PRECOMBAT_MAIN, playerB, "Grizzly Bears", 1);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 0);
        assertPermanentCount(playerB, "Grizzly Bears", 1);
    }

    @Test
    public void test_VillainWithGreaterManaValue_ControlLastsUntilEndOfYourNextTurn() {
        // Gain control of target creature until end of turn. If you control a Villain with greater mana value
        // than that creature, gain control of that creature until the end of your next turn instead.
        // Untap that creature. It gains haste until end of turn.
        addCard(Zone.HAND, playerA, "Evil's Thrall"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Red Hulk"); // Villain, mana value 6
        //
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant"); // mana value 4

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Evil's Thrall", "Hill Giant");

        checkPermanentCount("turn 1: playerA controls stolen creature", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Hill Giant", 1);
        checkAbility("turn 1: stolen creature has haste", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Hill Giant", HasteAbility.class, true);
        checkPermanentCount("turn 2: playerA still controls stolen creature on opponent's turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "Hill Giant", 1);
        checkAbility("turn 2: haste wore off at end of turn 1", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "Hill Giant", HasteAbility.class, false);
        checkPermanentCount("turn 3: playerA still controls stolen creature on next own turn", 3, PhaseStep.PRECOMBAT_MAIN, playerA, "Hill Giant", 1);
        checkPermanentCount("turn 4: control returns to playerB after end of playerA's next turn", 4, PhaseStep.PRECOMBAT_MAIN, playerB, "Hill Giant", 1);

        setStrictChooseMode(true);
        setStopAt(4, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Hill Giant", 0);
        assertPermanentCount(playerB, "Hill Giant", 1);
    }
}
