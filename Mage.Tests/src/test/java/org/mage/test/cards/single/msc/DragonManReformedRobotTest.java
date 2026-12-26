package org.mage.test.cards.single.msc;

import mage.abilities.keyword.FlyingAbility;
import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

public class DragonManReformedRobotTest extends CardTestPlayerBase {

    @Test
    public void testPowerBattlefield() {
        addCard(Zone.BATTLEFIELD, playerA, "Dragon Man, Reformed Robot");
        addCard(Zone.BATTLEFIELD, playerA, "Coveted Jewel"); // cmc 6
        addCard(Zone.BATTLEFIELD, playerA, "Arcane Signet"); // cmc 2

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPowerToughness(playerA, "Dragon Man, Reformed Robot", 6, 5);
    }

    @Test
    public void testPowerFromGraveyard() {
        addCard(Zone.BATTLEFIELD, playerA, "Dragon Man, Reformed Robot");
        addCard(Zone.BATTLEFIELD, playerA, "Arcane Signet"); // mv 2
        addCard(Zone.GRAVEYARD, playerA, "Mercadian Atlas"); // mv 5

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPowerToughness(playerA, "Dragon Man, Reformed Robot", 5, 5);
    }

    @Test
    public void testPowerIgnored() {
        addCard(Zone.BATTLEFIELD, playerA, "Dragon Man, Reformed Robot");
        addCard(Zone.BATTLEFIELD, playerA, "Serra Angel"); // creature, mv 5
        addCard(Zone.GRAVEYARD, playerA, "Serra Angel"); // creature, mv 5
        addCard(Zone.GRAVEYARD, playerB, "Mercadian Atlas"); // opponent's graveyard
        addCard(Zone.BATTLEFIELD, playerB, "Coveted Jewel"); // opponent's permanent

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPowerToughness(playerA, "Dragon Man, Reformed Robot", 0, 5);
    }

    @Test
    public void testGraveyardCast() {
        addCard(Zone.GRAVEYARD, playerA, "Dragon Man, Reformed Robot");
        addCard(Zone.HAND, playerA, "Island");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Coveted Jewel");

        setStrictChooseMode(true);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Dragon Man, Reformed Robot");
        setChoice(playerA, "Island");

        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Dragon Man, Reformed Robot", 1);
        assertPowerToughness(playerA, "Dragon Man, Reformed Robot", 6, 5);
        assertGraveyardCount(playerA, "Island", 1);
    }

    @Test
    public void testGraveyardChooseDiscard() {
        addCard(Zone.BATTLEFIELD, playerA, "Muldrotha, the Gravetide");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.HAND, playerA, "Island");
        addCard(Zone.GRAVEYARD, playerA, "Dragon Man, Reformed Robot");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Dragon Man, Reformed Robot");
        setChoice(playerA, "Dragon Man, Reformed Robot");
        setChoice(playerA, "Island");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Dragon Man, Reformed Robot", 1);
        assertGraveyardCount(playerA, "Dragon Man, Reformed Robot", 0);
        assertGraveyardCount(playerA, "Island", 1);
    }

    @Test
    public void testGraveyardChooseNoDiscard() {
        addCard(Zone.BATTLEFIELD, playerA, "Muldrotha, the Gravetide");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.HAND, playerA, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerA, "Dragon Man, Reformed Robot");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Dragon Man, Reformed Robot");
        setChoice(playerA, "Muldrotha, the Gravetide");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Dragon Man, Reformed Robot", 1);
        assertGraveyardCount(playerA, "Dragon Man, Reformed Robot", 0);
        assertHandCount(playerA, "Grizzly Bears", 1);
        assertGraveyardCount(playerA, "Grizzly Bears", 0);
    }

    @Test
    public void testGraveyardCostReduced() {
        addCard(Zone.GRAVEYARD, playerA, "Dragon Man, Reformed Robot");
        addCard(Zone.BATTLEFIELD, playerA, "Grand Arbiter Augustin IV");
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        addCard(Zone.HAND, playerA, "Island");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Dragon Man, Reformed Robot");
        setChoice(playerA, "Island");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Dragon Man, Reformed Robot", 1);
        assertPowerToughness(playerA, "Dragon Man, Reformed Robot", 0, 5);
        assertTappedCount("Plains", true, 1);
        assertTappedCount("Island", true, 1);
        assertGraveyardCount(playerA, "Island", 1);
    }

    @Test
    public void testGraveyardCostIncreased() {
        addCard(Zone.GRAVEYARD, playerA, "Dragon Man, Reformed Robot");
        addCard(Zone.BATTLEFIELD, playerB, "Grand Arbiter Augustin IV");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 2);
        addCard(Zone.HAND, playerA, "Island");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Dragon Man, Reformed Robot");
        setChoice(playerA, "Island");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Dragon Man, Reformed Robot", 1);
        assertPowerToughness(playerA, "Dragon Man, Reformed Robot", 0, 5);
        assertTappedCount("Plains", true, 3);
        assertTappedCount("Island", true, 2);
        assertGraveyardCount(playerA, "Island", 1);
    }
}
