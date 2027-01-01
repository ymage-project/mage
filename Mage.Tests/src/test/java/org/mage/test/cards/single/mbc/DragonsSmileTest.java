package org.mage.test.cards.single.mbc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class DragonsSmileTest extends CardTestPlayerBase {

    @Test
    public void test_CrewAndCombatDamage_ExilesCardsFromDamagedPlayerAndAllowsPlayingThem() {
        addCard(Zone.BATTLEFIELD, playerA, "Dragon's Smile");
        addCard(Zone.BATTLEFIELD, playerA, "Silvercoat Lion", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);

        skipInitShuffling();
        removeAllCardsFromLibrary(playerB);
        addCard(Zone.LIBRARY, playerB, "Lightning Bolt", 1);
        addCard(Zone.LIBRARY, playerB, "Forest", 1);
        addCard(Zone.LIBRARY, playerB, "Island", 1);
        addCard(Zone.LIBRARY, playerB, "Grizzly Bears", 1);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Crew 3");
        setChoice(playerA, "Silvercoat Lion^Silvercoat Lion");
        attack(1, playerA, "Dragon's Smile", playerB);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Lightning Bolt", playerB);
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerB, 20 - 4 - 3);
        assertPowerToughness(playerA, "Dragon's Smile", 4, 5);
        assertGraveyardCount(playerB, "Lightning Bolt", 1);
        assertExileCount(playerB, "Forest", 1);
        assertExileCount(playerB, "Island", 1);
        assertExileCount(playerB, "Grizzly Bears", 1);
    }

    @Test
    public void test_PlayMdfcFromExile() {
        addCard(Zone.BATTLEFIELD, playerA, "Dragon's Smile");
        addCard(Zone.BATTLEFIELD, playerA, "Silvercoat Lion", 2);
        skipInitShuffling();
        removeAllCardsFromLibrary(playerB);
        addCard(Zone.LIBRARY, playerB, "Forest", 3);
        addCard(Zone.LIBRARY, playerB, "Valki, God of Lies", 1);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Crew 3");
        setChoice(playerA, "Silvercoat Lion^Silvercoat Lion");
        attack(1, playerA, "Dragon's Smile", playerB);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Tibalt, Cosmic Impostor");
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Tibalt, Cosmic Impostor", 1);
    }

    @Test
    public void test_PayZeroInstead_OnlyDuringYourTurns() {
        addCard(Zone.BATTLEFIELD, playerA, "Dragon's Smile");
        addCard(Zone.BATTLEFIELD, playerA, "Vedalken Orrery");
        addCard(Zone.HAND, playerA, "Tlincalli Hunter", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 2);
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Retrieve Prey", "Grizzly Bears", true);
        checkPlayableAbility("Bears is not playable for free on opponent's turn",
                2, PhaseStep.PRECOMBAT_MAIN, playerA, "Cast Grizzly Bears", false);
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears");
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(3, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
    }

    @Test
    public void test_PayZeroInstead_ExtraTurnResetsOncePerYourTurns() {
        addCard(Zone.BATTLEFIELD, playerA, "Dragon's Smile");
        addCard(Zone.HAND, playerA, "Tlincalli Hunter", 2);
        addCard(Zone.HAND, playerA, "Time Walk", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 4);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 4);
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears", 1);
        addCard(Zone.GRAVEYARD, playerA, "Silvercoat Lion", 1);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Retrieve Prey", "Grizzly Bears", true);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Retrieve Prey", "Silvercoat Lion", true);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Grizzly Bears", true);
        setChoice(playerA, "1");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Time Walk", true);

        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerA, "Silvercoat Lion");
        setChoice(playerA, "1");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 1);
        assertPermanentCount(playerA, "Silvercoat Lion", 1);
    }

}
