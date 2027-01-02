package org.mage.test.cards.single.hob;

import mage.abilities.keyword.FlyingAbility;
import mage.constants.CardType;
import mage.constants.PhaseStep;
import mage.constants.SubType;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class TheEaglesAreComingTest extends CardTestPlayerBase {

    @Test
    public void testKicked() {
        addCard(Zone.BATTLEFIELD, playerA, "Balduvian Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.HAND, playerA, "The Eagles Are Coming!");
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 6);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "The Eagles Are Coming!");
        setChoice(playerA, true);
        addTarget(playerA, "Balduvian Bears^Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Bird Soldier Token", 2);
        assertPowerToughness(playerA, "Bird Soldier Token", 4, 4);
        assertColor(playerA, "Bird Soldier Token", "W", true);
        assertType("Bird Soldier Token", CardType.CREATURE, SubType.BIRD);
        assertType("Bird Soldier Token", CardType.CREATURE, SubType.SOLDIER);
        assertAbility(playerA, "Bird Soldier Token", FlyingAbility.getInstance(), true, 2);
        assertHandCount(playerA, "Balduvian Bears", 1);
        assertHandCount(playerA, "Grizzly Bears", 1);
    }

    @Test
    public void test_NotKicked_Creates44BirdSoldierTokenWithFlying() {
        // Kicker {2}{W}{W}
        // Choose target creature you own. If this spell was kicked, instead choose any number of target creatures you own.
        // Return each chosen creature to your hand. At the beginning of the next upkeep, create a 4/4 white Bird Soldier
        // creature token with flying for each creature returned to your hand this way.
        addCard(Zone.HAND, playerA, "The Eagles Are Coming!"); // {1}{W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        //
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "The Eagles Are Coming!");
        setChoice(playerA, false); // do not kick
        addTarget(playerA, "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertHandCount(playerA, "Grizzly Bears", 1);
        assertPermanentCount(playerA, "Bird Soldier Token", 1);
        assertPowerToughness(playerA, "Bird Soldier Token", 4, 4);
        assertColor(playerA, "Bird Soldier Token", "W", true);
        assertType("Bird Soldier Token", CardType.CREATURE, SubType.BIRD);
        assertType("Bird Soldier Token", CardType.CREATURE, SubType.SOLDIER);
        assertAbility(playerA, "Bird Soldier Token", FlyingAbility.getInstance(), true);
    }
}
