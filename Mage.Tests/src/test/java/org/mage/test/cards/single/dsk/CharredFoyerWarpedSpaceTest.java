package org.mage.test.cards.single.dsk;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class CharredFoyerWarpedSpaceTest extends CardTestPlayerBase {

    @Test
    public void test_PayZeroInstead_FromExile() {
        addCard(Zone.HAND, playerA, "Charred Foyer // Warped Space");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 10);
        addCard(Zone.LIBRARY, playerA, "Lightning Bolt", 1);
        skipInitShuffling();

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Charred Foyer", true);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{4}{R}{R}: Unlock the right half.");

        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerB, 20 - 3);
        assertGraveyardCount(playerA, "Lightning Bolt", 1);
        assertTappedCount("Mountain", false, 10);
    }

    @Test
    public void test_PayZeroInstead_OnlyOncePerTurn() {
        addCard(Zone.HAND, playerA, "Charred Foyer // Warped Space", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 20);
        skipInitShuffling();
        removeAllCardsFromLibrary(playerA);
        addCard(Zone.LIBRARY, playerA, "Mountain", 10);
        addCard(Zone.LIBRARY, playerA, "Lightning Bolt", 2);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Charred Foyer", true);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{4}{R}{R}: Unlock the right half.");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Charred Foyer", true);

        setChoice(playerA, "Charred Foyer");
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        setChoice(playerA, "1");
        castSpell(3, PhaseStep.POSTCOMBAT_MAIN, playerA, "Lightning Bolt", playerB);

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerB, 20 - 6);
        assertGraveyardCount(playerA, "Lightning Bolt", 2);
        assertTappedCount("Mountain", true, 1);
    }
}
