package org.mage.test.cards.single.thb;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class StormHeraldTest extends CardTestPlayerBase {

    @Test
    public void test_FlashedOnOpponentsTurn_ExilesAtYourNextEndStepAndReplacesLeavesBattlefield() {
        // When this creature enters, return any number of Aura cards from your graveyard to the
        // battlefield attached to creatures you control. Exile those Auras at the beginning of your
        // next end step. If those Auras would leave the battlefield, exile them instead of putting
        // them anywhere else.
        addCard(Zone.HAND, playerA, "Storm Herald"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        // You may cast spells as though they had flash.
        addCard(Zone.BATTLEFIELD, playerA, "Leyline of Anticipation");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears"); // 2/2
        // Enchant creature. Enchanted creature gets +2/+1.
        addCard(Zone.GRAVEYARD, playerA, "Unholy Strength", 2);
        //
        // Destroy target artifact or enchantment.
        addCard(Zone.HAND, playerB, "Disenchant"); // {1}{W}
        addCard(Zone.BATTLEFIELD, playerB, "Plains", 2);

        // Cast Storm Herald on opponent's turn (turn 2)
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerA, "Storm Herald");
        addTarget(playerA, "Unholy Strength^Unholy Strength");
        setChoice(playerA, "Grizzly Bears"); // attach first Unholy Strength
        setChoice(playerA, "Grizzly Bears"); // attach second Unholy Strength

        // Must NOT be exiled at opponent's end step (turn 2); both still on battlefield on turn 3
        checkPermanentCount("both Auras survive opponent's end step", 3, PhaseStep.PRECOMBAT_MAIN, playerA, "Unholy Strength", 2);

        // Destroy one Unholy Strength on turn 3 before playerA's end step -> must be exiled instead of graveyard
        castSpell(3, PhaseStep.PRECOMBAT_MAIN, playerB, "Disenchant", "Unholy Strength");
        checkExileCount("destroyed Aura exiled instead of graveyard", 3, PhaseStep.BEGIN_COMBAT, playerA, "Unholy Strength", 1);
        checkGraveyardCount("destroyed Aura not in graveyard", 3, PhaseStep.BEGIN_COMBAT, playerA, "Unholy Strength", 0);
        checkPermanentCount("second Aura still on battlefield before end step", 3, PhaseStep.BEGIN_COMBAT, playerA, "Unholy Strength", 1);

        // Second Aura is exiled at playerA's next end step (end of turn 3)
        setStrictChooseMode(true);
        setStopAt(4, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Unholy Strength", 0);
        assertGraveyardCount(playerA, "Unholy Strength", 0);
        assertExileCount(playerA, "Unholy Strength", 2);
    }

    @Test
    public void test_AuraFlickered_NoLongerAffectedByStormHerald() {
        // Storm Herald
        // If an effect exiles an Aura returned this way, that effect exiles it, not Storm Herald's
        // effect. If that effect returns the Aura to the battlefield, it won't be affected by Storm
        // Herald's effect anymore.
        // (2020-01-24)

        // When this creature enters, return any number of Aura cards from your graveyard to the
        // battlefield attached to creatures you control. Exile those Auras at the beginning of your
        // next end step. If those Auras would leave the battlefield, exile them instead of putting
        // them anywhere else.
        addCard(Zone.HAND, playerA, "Storm Herald"); // {2}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 3);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        // Enchant creature. Enchanted creature gets +2/+1.
        addCard(Zone.GRAVEYARD, playerA, "Unholy Strength");
        //
        // Exile target creature or enchantment, then return it to the battlefield under its owner's control.
        addCard(Zone.HAND, playerA, "Flicker of Fate"); // {1}{W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        //
        // Destroy target artifact or enchantment.
        addCard(Zone.HAND, playerB, "Disenchant"); // {1}{W}
        addCard(Zone.BATTLEFIELD, playerB, "Plains", 2);

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {R}", 3);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Storm Herald");
        addTarget(playerA, "Unholy Strength");
        setChoice(playerA, "Grizzly Bears");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        // Flicker the returned Aura so it becomes a new object
        castSpell(1, PhaseStep.POSTCOMBAT_MAIN, playerA, "Flicker of Fate", "Unholy Strength");
        setChoice(playerA, "Grizzly Bears"); // attach returned Unholy Strength

        // Survives playerA's end step on turn 1
        checkPermanentCount("flickered Aura survives end step", 2, PhaseStep.PRECOMBAT_MAIN, playerA, "Unholy Strength", 1);

        // Destroying the flickered Aura sends it to graveyard, not exile
        castSpell(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Disenchant", "Unholy Strength");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Unholy Strength", 0);
        assertExileCount(playerA, "Unholy Strength", 0);
        assertGraveyardCount(playerA, "Unholy Strength", 1);
    }
}
