package org.mage.test.cards.single.clb;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class TlincalliHunterTest extends CardTestPlayerBase {

    @Test
    public void test_PayZeroInstead_ForCreatureFromExile() {
        addCard(Zone.BATTLEFIELD, playerA, "Tlincalli Hunter");
        addCard(Zone.HAND, playerA, "Tlincalli Hunter", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Retrieve Prey", "Grizzly Bears", true);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
    }

    @Test
    public void test_PayZeroInstead_OnOpponentsTurn() {
        addCard(Zone.BATTLEFIELD, playerA, "Tlincalli Hunter");
        addCard(Zone.BATTLEFIELD, playerA, "Vedalken Orrery");
        addCard(Zone.HAND, playerA, "Tlincalli Hunter", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Retrieve Prey", "Grizzly Bears", true);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
    }

    @Test
    public void test_PayZeroInstead_DoesNotApplyToNoncreatureFromExile() {
        addCard(Zone.BATTLEFIELD, playerA, "Tlincalli Hunter");
        addCard(Zone.BATTLEFIELD, playerA, "Wild Wasteland");
        addCard(Zone.LIBRARY, playerA, "Lightning Bolt", 1);
        addCard(Zone.LIBRARY, playerA, "Forest", 1);
        skipInitShuffling();

        checkExileCount("Bolt exiled by Wild Wasteland",
                1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", 1);
        checkExileCount("Forest exiled by Wild Wasteland",
                1, PhaseStep.PRECOMBAT_MAIN, playerA, "Forest", 1);
        checkPlayableAbility("Bolt is not playable for free",
                1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Lightning Bolt", false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();
    }
}
