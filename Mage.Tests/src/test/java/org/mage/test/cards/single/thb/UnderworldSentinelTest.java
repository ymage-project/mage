package org.mage.test.cards.single.thb;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class UnderworldSentinelTest extends CardTestPlayerBase {

    @Test
    public void test_AttackExileThenDies_ReturnsExiledCreatureUnderYourControl() {
        // Whenever this creature attacks, exile target creature card from your graveyard.
        // When this creature dies, put all cards exiled with it onto the battlefield.
        addCard(Zone.BATTLEFIELD, playerA, "Underworld Sentinel");
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerA, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);

        attack(1, playerA, "Underworld Sentinel", playerB);
        addTarget(playerA, "Grizzly Bears");

        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Murder", "Underworld Sentinel");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertGraveyardCount(playerA, "Underworld Sentinel", 1);
        assertExileCount(playerA, "Grizzly Bears", 0);
        assertPermanentCount(playerA, "Grizzly Bears", 1);
    }

    @Test
    public void test_StolenAfterExilingThenDies_ReturnsExiledCreatureUnderControllersControl() {
        // Underworld Sentinel
        // If you gain control of another player's Underworld Sentinel and it then dies, you'll put
        // the exiled cards onto the battlefield under your control.
        // (2020-01-24)

        // Whenever this creature attacks, exile target creature card from your graveyard.
        // When this creature dies, put all cards exiled with it onto the battlefield.
        addCard(Zone.BATTLEFIELD, playerA, "Underworld Sentinel");
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        //
        // Enchant creature
        // You control enchanted creature.
        addCard(Zone.HAND, playerB, "Control Magic"); // {2}{U}{U}
        addCard(Zone.BATTLEFIELD, playerB, "Island", 4);
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerB, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 3);

        attack(1, playerA, "Underworld Sentinel", playerB);
        addTarget(playerA, "Grizzly Bears");

        activateManaAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{T}: Add {U}", 4);
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Control Magic", "Underworld Sentinel");
        waitStackResolved(2, PhaseStep.PRECOMBAT_MAIN);
        castSpell(2, PhaseStep.POSTCOMBAT_MAIN, playerB, "Murder", "Underworld Sentinel");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.END_TURN);
        execute();

        assertGraveyardCount(playerA, "Underworld Sentinel", 1);
        assertExileCount(playerA, "Grizzly Bears", 0);
        assertPermanentCount(playerA, "Grizzly Bears", 0);
        assertPermanentCount(playerB, "Grizzly Bears", 1);
    }

    @Test
    public void test_BlinkedAfterExilingThenDies_DoesNotReturnPreviouslyExiledCreature() {
        // Underworld Sentinel
        // If Underworld Sentinel leaves the battlefield without dying, the exiled creature cards are
        // exiled for the rest of the game. If Underworld Sentinel returns to the battlefield later,
        // it'll be a new object with no memory of the creatures it exiled previously.
        // (2020-01-24)

        // Whenever this creature attacks, exile target creature card from your graveyard.
        // When this creature dies, put all cards exiled with it onto the battlefield.
        addCard(Zone.BATTLEFIELD, playerA, "Underworld Sentinel");
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        //
        // Exile target creature you control, then return that card to the battlefield under your control.
        addCard(Zone.HAND, playerA, "Cloudshift"); // {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        //
        // Destroy target creature.
        addCard(Zone.HAND, playerA, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 3);

        attack(1, playerA, "Underworld Sentinel", playerB);
        addTarget(playerA, "Grizzly Bears");

        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Cloudshift", "Underworld Sentinel");
        waitStackResolved(1, PhaseStep.POSTCOMBAT_MAIN);
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Murder", "Underworld Sentinel");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertGraveyardCount(playerA, "Underworld Sentinel", 1);
        assertExileCount(playerA, "Grizzly Bears", 1);
        assertPermanentCount(playerA, "Grizzly Bears", 0);
    }
}
