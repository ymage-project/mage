package org.mage.test.cards.single.tdm;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class LieInWaitTest extends CardTestPlayerBase {

    @Test
    public void test_BothTargetsLegal_ReturnsCardAndDealsPowerDamage() {
        // Return target creature card from your graveyard to your hand.
        // Lie in Wait deals damage equal to that card's power to target creature.
        addCard(Zone.HAND, playerA, "Lie in Wait"); // {B}{G}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp");
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.GRAVEYARD, playerA, "Hill Giant"); // 3/3
        addCard(Zone.BATTLEFIELD, playerB, "Craw Wurm"); // 6/4

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lie in Wait", "Hill Giant^Craw Wurm");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Hill Giant", 0);
        assertHandCount(playerA, "Hill Giant", 1);
        assertPermanentCount(playerB, "Craw Wurm", 1);
        assertDamageReceived(playerB, "Craw Wurm", 3);
    }

    @Test
    public void test_GraveyardCardPowerDependsOnGraveyard_UsesPowerInGraveyard() {
        // Lie in Wait
        // Use the power of the card in the graveyard to determine how much damage Lie in Wait
        // deals to the target creature.
        // (2025-04-04)

        // Return target creature card from your graveyard to your hand.
        // Lie in Wait deals damage equal to that card's power to target creature.
        addCard(Zone.HAND, playerA, "Lie in Wait"); // {B}{G}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp");
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        // Boneyard Wurm's power and toughness are each equal to the number of creature cards in your graveyard.
        addCard(Zone.GRAVEYARD, playerA, "Boneyard Wurm");
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerA, "Silvercoat Lion");
        //
        addCard(Zone.BATTLEFIELD, playerB, "Craw Wurm"); // 6/4

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lie in Wait", "Boneyard Wurm^Craw Wurm");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertHandCount(playerA, "Boneyard Wurm", 1);
        // Boneyard Wurm had power 3 in the graveyard (3 creature cards), then drops to 2 after returning to hand.
        assertDamageReceived(playerB, "Craw Wurm", 3);
    }

    @Test
    public void test_GraveyardTargetExiledInResponse_DoesNotReturnBattlefieldCreatureOrDealDamage() {
        // Return target creature card from your graveyard to your hand.
        // Lie in Wait deals damage equal to that card's power to target creature.
        addCard(Zone.HAND, playerA, "Lie in Wait"); // {B}{G}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp");
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.GRAVEYARD, playerA, "Hill Giant"); // 3/3
        //
        // {G}: Exile target card from a graveyard. If it was a creature card, put a +1/+1 counter on this creature and you gain 1 life.
        addCard(Zone.BATTLEFIELD, playerB, "Scavenging Ooze");
        addCard(Zone.BATTLEFIELD, playerB, "Forest");
        addCard(Zone.BATTLEFIELD, playerB, "Craw Wurm"); // 6/4

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lie in Wait", "Hill Giant^Craw Wurm");
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerB, "{G}: Exile target card", "Hill Giant", "Lie in Wait");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Hill Giant", 1);
        assertHandCount(playerA, "Hill Giant", 0);
        assertPermanentCount(playerB, "Craw Wurm", 1);
        assertHandCount(playerB, "Craw Wurm", 0);
        assertDamageReceived(playerB, "Craw Wurm", 0);
    }

    @Test
    public void test_CreatureTargetGainsHexproofInResponse_StillReturnsCardAndDealsNoDamage() {
        // Return target creature card from your graveyard to your hand.
        // Lie in Wait deals damage equal to that card's power to target creature.
        addCard(Zone.HAND, playerA, "Lie in Wait"); // {B}{G}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Swamp");
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        //
        addCard(Zone.GRAVEYARD, playerA, "Hill Giant"); // 3/3
        //
        // Target creature you control gets +2/+2 and gains hexproof until end of turn.
        addCard(Zone.HAND, playerB, "Blossoming Defense"); // {G}
        addCard(Zone.BATTLEFIELD, playerB, "Forest");
        addCard(Zone.BATTLEFIELD, playerB, "Craw Wurm"); // 6/4

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Lie in Wait", "Hill Giant^Craw Wurm");
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerB, "Blossoming Defense", "Craw Wurm", "Lie in Wait");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Hill Giant", 0);
        assertHandCount(playerA, "Hill Giant", 1);
        assertPermanentCount(playerB, "Craw Wurm", 1);
        assertDamageReceived(playerB, "Craw Wurm", 0);
    }
}
