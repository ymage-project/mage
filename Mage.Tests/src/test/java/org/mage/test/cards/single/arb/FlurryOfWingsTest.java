package org.mage.test.cards.single.arb;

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
public class FlurryOfWingsTest extends CardTestPlayerBase {

    @Test
    public void test_AttackingCreatures_CreatesBirdSoldierTokensWithFlying() {
        // Create X 1/1 white Bird Soldier creature tokens with flying, where X is the number of attacking creatures.
        addCard(Zone.HAND, playerA, "Flurry of Wings"); // {G}{W}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");
        addCard(Zone.BATTLEFIELD, playerA, "Silvercoat Lion");

        attack(1, playerA, "Grizzly Bears", playerB);
        attack(1, playerA, "Silvercoat Lion", playerB);
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerA, "Flurry of Wings");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Bird Soldier Token", 2);
        assertPowerToughness(playerA, "Bird Soldier Token", 1, 1);
        assertColor(playerA, "Bird Soldier Token", "W", true);
        assertType("Bird Soldier Token", CardType.CREATURE, SubType.BIRD);
        assertType("Bird Soldier Token", CardType.CREATURE, SubType.SOLDIER);
        assertAbility(playerA, "Bird Soldier Token", FlyingAbility.getInstance(), true, 2);
    }

    @Test
    public void test_OutsideCombat_CreatesNoTokens() {
        // Flurry of Wings
        // If Flurry of Wings is cast before attackers have been declared or after combat ends,
        // it won't do anything.
        // (2009-05-01)

        // Create X 1/1 white Bird Soldier creature tokens with flying, where X is the number of attacking creatures.
        addCard(Zone.HAND, playerA, "Flurry of Wings"); // {G}{W}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Plains");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Flurry of Wings");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Bird Soldier Token", 0);
    }
}
