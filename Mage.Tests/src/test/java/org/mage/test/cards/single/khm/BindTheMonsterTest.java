package org.mage.test.cards.single.khm;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Ignore;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class BindTheMonsterTest extends CardTestPlayerBase {

    @Test
    public void test_EnchantedCreatureDiesInResponse_StillDealsLastKnownPowerDamage() {
        // Bind the Monster
        // If Bind the Monster is no longer on the battlefield as the enters-the-battlefield ability
        // resolves, use the power of the creature it was last enchanting to determine how much damage
        // is dealt. Damage is dealt even if that creature is also not on the battlefield at that time.
        // (2021-02-05)

        // Enchant creature
        // When this Aura enters, tap enchanted creature. It deals damage to you equal to its power.
        // Enchanted creature doesn't untap during its controller's untap step.
        addCard(Zone.HAND, playerA, "Bind the Monster"); // {U}
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant"); // 3/3
        // Destroy target creature.
        addCard(Zone.HAND, playerB, "Murder"); // {1}{B}{B}
        addCard(Zone.BATTLEFIELD, playerB, "Swamp", 3);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Bind the Monster", "Hill Giant");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1); // Bind the Monster enters; ETB trigger is on stack
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Murder", "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Bind the Monster", 1);
        assertGraveyardCount(playerB, "Hill Giant", 1);
        assertLife(playerA, 20 - 3);
    }

    @Test
    @Ignore("TODO: enable after attached permanent LKI/ZCC blink fix")
    public void test_EnchantedCreatureBlinkedInResponse_DoesNotTapNewCreatureAndDealsOldPower() {
        // Bind the Monster
        // If Bind the Monster is no longer on the battlefield as the enters-the-battlefield ability
        // resolves, use the power of the creature it was last enchanting to determine how much damage
        // is dealt. Damage is dealt even if that creature is also not on the battlefield at that time.
        // (2021-02-05)

        // Enchant creature
        // When this Aura enters, tap enchanted creature. It deals damage to you equal to its power.
        // Enchanted creature doesn't untap during its controller's untap step.
        addCard(Zone.HAND, playerA, "Bind the Monster"); // {U}
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant"); // 3/3
        // Target creature gets +3/+3 until end of turn.
        addCard(Zone.HAND, playerB, "Giant Growth"); // {G}
        addCard(Zone.BATTLEFIELD, playerB, "Forest");
        // Exile target creature you control, then return that card to the battlefield under your control.
        addCard(Zone.HAND, playerB, "Cloudshift"); // {W}
        addCard(Zone.BATTLEFIELD, playerB, "Plains");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Bind the Monster", "Hill Giant");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1); // Bind the Monster enters; ETB trigger is on stack
        // Pump Hill Giant to 6/6, then blink it so the old 6/6 leaves and a new untapped 3/3 enters
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Giant Growth", "Hill Giant");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Cloudshift", "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Bind the Monster", 1);
        assertPermanentCount(playerB, "Hill Giant", 1);
        assertTapped("Hill Giant", false); // new blinked object must NOT be tapped
        assertLife(playerA, 20 - 6); // old enchanted Hill Giant had power 6 when it left
    }

    @Test
    public void test_EnchantedCreatureStaysOnBattlefield_TapsAndDealsDamage() {
        // Enchant creature
        // When this Aura enters, tap enchanted creature. It deals damage to you equal to its power.
        // Enchanted creature doesn't untap during its controller's untap step.
        addCard(Zone.HAND, playerA, "Bind the Monster"); // {U}
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.BATTLEFIELD, playerB, "Hill Giant"); // 3/3

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Bind the Monster", "Hill Giant");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertTapped("Hill Giant", true);
        assertLife(playerA, 20 - 3);
    }
}
