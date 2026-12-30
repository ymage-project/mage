package org.mage.test.cards.single.afr;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class DemilichTest extends CardTestPlayerBase {

    @Test
    public void testCostReduction() {
        // This spell costs {U} less to cast for each instant and sorcery you've cast this turn.
        // You may cast Demilich from your graveyard by exiling four instants and/or sorcery cards
        // from your graveyard in addition to paying its other costs.
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.GRAVEYARD, playerA, "Demilich");
        addCard(Zone.GRAVEYARD, playerA, "Shock", 4);

        addCard(Zone.HAND, playerA, "Lightning Bolt", 3);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Demilich");
        setChoice(playerA, "Shock^Shock^Shock^Shock");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertLife(playerB, 11);
        assertPermanentCount(playerA, "Demilich", 1);
        assertExileCount(playerA, "Shock", 4);
        assertTapped("Island", true);
    }
}
