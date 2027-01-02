package org.mage.test.cards.single.inv;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class GlobalRuinTest extends CardTestPlayerBase {

    @Test
    public void test_EachBasicLandTypeKept_RestSacrificed() {
        // Global Ruin ruling:
        // You sacrifice all lands other than the chosen ones. Since you can only choose lands with basic land types,
        // any non-basic lands that don't have a basic land type (even if they have some other land type, as in the
        // case of Cloudpost) are necessarily going to be sacrificed.
        // (2010-08-15)

        // Each player chooses from the lands they control a land of each basic land type, then sacrifices the rest.
        addCard(Zone.HAND, playerA, "Global Ruin"); // {4}{W}
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Swamp", 1);
        //
        addCard(Zone.BATTLEFIELD, playerA, "Wastes", 1); // basic land without a basic land type, must be sacrificed

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Global Ruin");
        addTarget(playerA, "Forest"); // Forest to keep
        addTarget(playerA, "Island"); // Island to keep
        addTarget(playerA, "Mountain"); // Mountain to keep
        addTarget(playerA, "Plains"); // Plains to keep
        addTarget(playerA, "Swamp"); // Swamp to keep

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Forest", 1);
        assertPermanentCount(playerA, "Island", 1);
        assertPermanentCount(playerA, "Mountain", 1);
        assertPermanentCount(playerA, "Plains", 1);
        assertPermanentCount(playerA, "Swamp", 1);
        assertPermanentCount(playerA, "Wastes", 0);
        assertGraveyardCount(playerA, "Wastes", 1);
    }

    @Test
    public void test_DualLandChosenForFirstMatchingBasicLandType() {
        // Global Ruin ruling:
        // If a land counts as multiple basic land types, you can choose it for either or for both of those land types.
        // (2004-10-04)

        // Each player chooses from the lands they control a land of each basic land type, then sacrifices the rest.
        addCard(Zone.HAND, playerA, "Global Ruin"); // {4}{W}
        addCard(Zone.BATTLEFIELD, playerA, "Tropical Island", 1); // Forest Island
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Island", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 1);
        addCard(Zone.BATTLEFIELD, playerA, "Wastes", 1); // no basic land type, must be sacrificed

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Global Ruin");
        addTarget(playerA, "Tropical Island"); // chosen for Forest
        addTarget(playerA, "Island"); // chosen for Island
        addTarget(playerA, "Plains"); // chosen for Plains

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertPermanentCount(playerA, "Tropical Island", 1);
        assertPermanentCount(playerA, "Island", 1);
        assertPermanentCount(playerA, "Plains", 1);
        assertPermanentCount(playerA, "Forest", 0);
        assertPermanentCount(playerA, "Wastes", 0);
        assertGraveyardCount(playerA, "Forest", 1);
        assertGraveyardCount(playerA, "Wastes", 1);
    }
}
