package org.mage.test.cards.single.rna;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class CavalcadeOfCalamityTest extends CardTestPlayerBase {

    @Test
    public void test_AttackerDiesBeforeTriggerResolves_StillDealsDamageToPlayer() {
        // Cavalcade of Calamity
        // The power of the attacking creature is checked only when the ability triggers. Once it
        // triggers, Cavalcade of Calamity will deal 1 damage to the appropriate player or
        // planeswalker even if the creature's power changes or the creature leaves the battlefield
        // before the ability resolves.
        // (2019-01-25)

        // Whenever a creature you control with power 1 or less attacks, this enchantment deals 1
        // damage to the player or planeswalker that creature is attacking.
        addCard(Zone.BATTLEFIELD, playerA, "Cavalcade of Calamity");
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves"); // 1/1
        //
        // Shock deals 2 damage to any target.
        addCard(Zone.HAND, playerB, "Shock"); // {R}
        addCard(Zone.BATTLEFIELD, playerB, "Mountain");

        attack(1, playerA, "Llanowar Elves", playerB);
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerB, "Shock", "Llanowar Elves");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Llanowar Elves", 1);
        assertLife(playerB, 20 - 1);
    }

    @Test
    public void test_AttackingPlaneswalker_DealsDamageToPlaneswalker() {
        // Whenever a creature you control with power 1 or less attacks, this enchantment deals 1
        // damage to the player or planeswalker that creature is attacking.
        addCard(Zone.BATTLEFIELD, playerA, "Cavalcade of Calamity");
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves"); // 1/1
        //
        addCard(Zone.BATTLEFIELD, playerB, "Jace Beleren"); // starting loyalty 3
        // Shock deals 2 damage to any target.
        addCard(Zone.HAND, playerB, "Shock"); // {R}
        addCard(Zone.BATTLEFIELD, playerB, "Mountain");

        attack(1, playerA, "Llanowar Elves", "Jace Beleren");
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerB, "Shock", "Llanowar Elves");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Llanowar Elves", 1);
        assertCounterCount(playerB, "Jace Beleren", CounterType.LOYALTY, 3 - 1);
    }

    @Test
    public void test_AttackingPlaneswalkerBlinkedInResponse_DoesNotDamageNewPlaneswalker() {
        // Whenever a creature you control with power 1 or less attacks, this enchantment deals 1
        // damage to the player or planeswalker that creature is attacking.
        addCard(Zone.BATTLEFIELD, playerA, "Cavalcade of Calamity");
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves"); // 1/1
        //
        addCard(Zone.BATTLEFIELD, playerB, "Jace Beleren"); // starting loyalty 3
        // You may cast spells as though they had flash.
        addCard(Zone.BATTLEFIELD, playerB, "Leyline of Anticipation");
        // Exile target nontoken permanent, then return it to the battlefield under its owner's control.
        addCard(Zone.HAND, playerB, "Flicker"); // {1}{W}
        addCard(Zone.BATTLEFIELD, playerB, "Plains", 2);

        attack(1, playerA, "Llanowar Elves", "Jace Beleren");
        // Blink Jace Beleren in response; the returned Jace is a new object not being attacked
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerB, "Flicker", "Jace Beleren");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerB, "Jace Beleren", 1);
        assertCounterCount(playerB, "Jace Beleren", CounterType.LOYALTY, 3);
    }

    @Test
    public void test_AttackingBattle_DealsNoDamageToBattle() {
        // Whenever a creature you control with power 1 or less attacks, this enchantment deals 1
        // damage to the player or planeswalker that creature is attacking.
        addCard(Zone.BATTLEFIELD, playerA, "Cavalcade of Calamity");
        addCard(Zone.BATTLEFIELD, playerA, "Llanowar Elves"); // 1/1
        //
        // Battle - Siege, Defense 3. When this Siege enters, search your library for up to two basic land cards...
        addCard(Zone.HAND, playerA, "Invasion of Zendikar"); // {3}{G}
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 4);
        //
        // Shock deals 2 damage to any target.
        addCard(Zone.HAND, playerB, "Shock"); // {R}
        addCard(Zone.BATTLEFIELD, playerB, "Mountain");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Invasion of Zendikar");
        addTarget(playerA, TestPlayer.TARGET_SKIP); // search 0 lands
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        attack(1, playerA, "Llanowar Elves", "Invasion of Zendikar");
        // Remove attacker before combat damage so only Cavalcade trigger could deal damage
        castSpell(1, PhaseStep.DECLARE_ATTACKERS, playerB, "Shock", "Llanowar Elves");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Llanowar Elves", 1);
        assertCounterCount(playerA, "Invasion of Zendikar", CounterType.DEFENSE, 3);
    }
}
