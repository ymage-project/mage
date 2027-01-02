package org.mage.test.cards.single.leg;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class BloodLustTest extends CardTestPlayerBase {

    @Test
    public void test_ToughnessLessThanFive_ToughnessReductionLockedIn() {
        // Blood Lust
        // Has changed slightly in functionality, with the old continuous nature of the toughness
        // reduction gone away; the toughness change remains static. For example, if you have three
        // Swamps and Nightmare on the battlefield and then cast Blood Lust on it, it will become 7/1.
        // If one of your Swamps is subsequently destroyed, your Nightmare will become 6/0 and be put
        // in the graveyard.
        // (2005-11-01)

        // If target creature has toughness 5 or greater, it gets +4/-4 until end of turn.
        // Otherwise, it gets +4/-X until end of turn, where X is its toughness minus 1.
        addCard(Zone.HAND, playerA, "Blood Lust"); // {1}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        //
        // Nightmare's power and toughness are each equal to the number of Swamps you control.
        addCard(Zone.BATTLEFIELD, playerA, "Nightmare");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);
        //
        // Destroy target land.
        addCard(Zone.HAND, playerA, "Stone Rain"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Blood Lust", "Nightmare");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPT("after Blood Lust on 3/3 Nightmare", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Nightmare", 3 + 4, 3 - 2);

        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Stone Rain", "Swamp");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Swamp", 2);
        assertPermanentCount(playerA, "Nightmare", 0);
        assertGraveyardCount(playerA, "Nightmare", 1);
    }

    @Test
    public void test_ToughnessFiveOrGreater_MinusFourLockedInWhenToughnessDrops() {
        // Blood Lust
        // Has changed slightly in functionality, with the old continuous nature of the toughness
        // reduction gone away; the toughness change remains static. For example, if you have three
        // Swamps and Nightmare on the battlefield and then cast Blood Lust on it, it will become 7/1.
        // If one of your Swamps is subsequently destroyed, your Nightmare will become 6/0 and be put
        // in the graveyard.
        // (2005-11-01)

        // If target creature has toughness 5 or greater, it gets +4/-4 until end of turn.
        // Otherwise, it gets +4/-X until end of turn, where X is its toughness minus 1.
        addCard(Zone.HAND, playerA, "Blood Lust"); // {1}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        //
        // Nightmare's power and toughness are each equal to the number of Swamps you control.
        addCard(Zone.BATTLEFIELD, playerA, "Nightmare");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 5);
        //
        // Destroy target land.
        addCard(Zone.HAND, playerA, "Stone Rain"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Blood Lust", "Nightmare");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPT("after Blood Lust on 5/5 Nightmare", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Nightmare", 5 + 4, 5 - 4);

        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Stone Rain", "Swamp");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Swamp", 4);
        assertPermanentCount(playerA, "Nightmare", 0);
        assertGraveyardCount(playerA, "Nightmare", 1);
    }

    @Test
    public void test_ToughnessSix_GetsPlusFourMinusFourUntilEndOfTurn() {
        // If target creature has toughness 5 or greater, it gets +4/-4 until end of turn.
        // Otherwise, it gets +4/-X until end of turn, where X is its toughness minus 1.
        addCard(Zone.HAND, playerA, "Blood Lust"); // {1}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        //
        // Target creature gets +3/+3 until end of turn.
        addCard(Zone.HAND, playerA, "Giant Growth"); // {G}
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        //
        addCard(Zone.BATTLEFIELD, playerA, "Hill Giant"); // 3/3

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Giant Growth", "Hill Giant");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Blood Lust", "Hill Giant");
        checkPT("6/6 Hill Giant gets +4/-4", 1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Hill Giant", 3 + 3 + 4, 3 + 3 - 4);
        checkPT("effect ends at end of turn", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "Hill Giant", 3, 3);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();
    }

    @Test
    public void test_ToughnessIncreasesToFiveAfterResolution_ConditionRemainsLockedIn() {
        // Blood Lust
        // Has changed slightly in functionality, with the old continuous nature of the toughness
        // reduction gone away; the toughness change remains static. For example, if you have three
        // Swamps and Nightmare on the battlefield and then cast Blood Lust on it, it will become 7/1.
        // If one of your Swamps is subsequently destroyed, your Nightmare will become 6/0 and be put
        // in the graveyard.
        // (2005-11-01)

        // If target creature has toughness 5 or greater, it gets +4/-4 until end of turn.
        // Otherwise, it gets +4/-X until end of turn, where X is its toughness minus 1.
        addCard(Zone.HAND, playerA, "Blood Lust"); // {1}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        //
        // Search your library for up to two basic land cards, put them onto the battlefield tapped, then shuffle.
        addCard(Zone.HAND, playerA, "Explosive Vegetation"); // {3}{G}
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 4);
        addCard(Zone.LIBRARY, playerA, "Swamp", 2);
        //
        // Nightmare's power and toughness are each equal to the number of Swamps you control.
        addCard(Zone.BATTLEFIELD, playerA, "Nightmare");
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Blood Lust", "Nightmare");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkPT("after Blood Lust on 3/3 Nightmare", 1, PhaseStep.PRECOMBAT_MAIN, playerA, "Nightmare", 3 + 4, 3 - 2);

        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Explosive Vegetation");
        addTarget(playerA, "Swamp^Swamp");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Swamp", 5);
        // Locked in +4/-2 from when Nightmare had toughness 3, so with 5 Swamps it must be 9/3 (not 9/1).
        assertPowerToughness(playerA, "Nightmare", 5 + 4, 5 - 2);
    }
}
