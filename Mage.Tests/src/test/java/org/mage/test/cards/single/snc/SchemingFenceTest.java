package org.mage.test.cards.single.snc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class SchemingFenceTest extends CardTestPlayerBase {

    @Test
    public void test_SpendAnyColorMana_ToActivateStolenAbility() {
        // As this creature enters, you may choose a nonland permanent.
        // Activated abilities of the chosen permanent can't be activated.
        // This creature has all activated abilities of the chosen permanent except for loyalty abilities.
        // You may spend mana as though it were mana of any color to activate those abilities.
        addCard(Zone.HAND, playerA, "Scheming Fence"); // {W}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        // Additional white mana only (no black mana) to pay {B} of Evolved Sleeper's stolen ability
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        //
        // {B}: This creature becomes a Human Cleric with base power and toughness 2/2.
        addCard(Zone.BATTLEFIELD, playerB, "Evolved Sleeper");
        addCard(Zone.BATTLEFIELD, playerB, "Swamp");

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {W}", 1);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {U}", 1);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Scheming Fence");
        setChoice(playerA, "Evolved Sleeper");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        // PlayerA activates the stolen {B} ability on Scheming Fence using white mana from Plains
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{B}:");

        // On Turn 2 (opponent's turn with untapped Swamp), Evolved Sleeper's ability is still disabled
        checkPlayableAbility("chosen permanent ability disabled on opponent's turn", 2, PhaseStep.PRECOMBAT_MAIN, playerB, "{B}:", false);

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPowerToughness(playerA, "Scheming Fence", 2, 2);
        assertPowerToughness(playerB, "Evolved Sleeper", 1, 1);
    }

    @Test
    public void test_BouncedManifestedAndTurnedFaceUp_DoesNotRetainPreviousChoice() {
        // As this creature enters, you may choose a nonland permanent.
        // Activated abilities of the chosen permanent can't be activated.
        addCard(Zone.HAND, playerA, "Scheming Fence"); // {W}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        // Return target creature to its owner's hand.
        addCard(Zone.HAND, playerA, "Unsummon"); // {U}
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        // {T}: Manifest a card from your hand.
        addCard(Zone.BATTLEFIELD, playerA, "Scroll of Fate");
        // Mana to turn manifested Scheming Fence face up ({W}{U})
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        // {B}: This creature becomes a Human Cleric with base power and toughness 2/2.
        addCard(Zone.BATTLEFIELD, playerB, "Evolved Sleeper");
        addCard(Zone.BATTLEFIELD, playerB, "Swamp");

        // Turn 1: Scheming Fence enters normally and chooses Evolved Sleeper
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {W}", 1);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {U}", 1);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Scheming Fence");
        setChoice(playerA, "Evolved Sleeper");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        // Bounce Scheming Fence, manifest it face down, and turn it face up (as-enters choice never runs)
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {U}", 1);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Unsummon", "Scheming Fence");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Manifest");
        addTarget(playerA, "Scheming Fence");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{W}{U}: Turn this face-down permanent face up.");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        // Turn 2: Turned-face-up Scheming Fence is a new object with no chosen permanent,
        // so Evolved Sleeper can activate its {B} ability again.
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{B}:");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Scheming Fence", 1);
        assertPowerToughness(playerB, "Evolved Sleeper", 2, 2);
    }

    @Test
    public void test_BlinkedAndNoPermanentChosen_DoesNotRetainPreviousChoice() {
        // As this creature enters, you may choose a nonland permanent.
        // Activated abilities of the chosen permanent can't be activated.
        addCard(Zone.HAND, playerA, "Scheming Fence"); // {W}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        // Exile target creature you control, then return that card to the battlefield under your control.
        addCard(Zone.HAND, playerA, "Cloudshift"); // {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        //
        // {B}: This creature becomes a Human Cleric with base power and toughness 2/2.
        addCard(Zone.BATTLEFIELD, playerB, "Evolved Sleeper");
        addCard(Zone.BATTLEFIELD, playerB, "Swamp");

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {W}", 1);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {U}", 1);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Scheming Fence");
        setChoice(playerA, "Evolved Sleeper");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        // Blink Scheming Fence and decline to choose any permanent
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cloudshift", "Scheming Fence");
        setChoice(playerA, TestPlayer.CHOICE_SKIP);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        // Evolved Sleeper can now activate its {B} ability
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{B}:");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPowerToughness(playerB, "Evolved Sleeper", 2, 2);
    }
}
