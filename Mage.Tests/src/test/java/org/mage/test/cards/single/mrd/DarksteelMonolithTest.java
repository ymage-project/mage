package org.mage.test.cards.single.mrd;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class DarksteelMonolithTest extends CardTestPlayerBase {

    @Test
    public void test_PayZeroInstead_ForColorlessSpellFromHand() {
        addCard(Zone.BATTLEFIELD, playerA, "Darksteel Monolith");
        addCard(Zone.HAND, playerA, "Sol Ring", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sol Ring");
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Sol Ring", 1);
    }

    @Test
    public void test_PayZeroInstead_DoesNotApplyToColoredSpellFromHand() {
        addCard(Zone.BATTLEFIELD, playerA, "Darksteel Monolith");
        addCard(Zone.HAND, playerA, "Lightning Bolt", 1);

        checkPlayableAbility("Bolt is not playable for free",
                1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Lightning Bolt", false);

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerB, 20);
    }
}
