package org.mage.test.cards.single.vow;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class CemeteryGatekeeperTest extends CardTestPlayerBase {

    @Test
    public void test_LandPlayedAndSacrificedInResponse_StillDealsDamage() {
        // When this creature enters, exile a card from a graveyard.
        // Whenever a player plays a land or casts a spell, if it shares a card type with the
        // exiled card, this creature deals 2 damage to that player.
        addCard(Zone.HAND, playerA, "Cemetery Gatekeeper"); // {1}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.GRAVEYARD, playerA, "Forest"); // Land
        //
        // {T}, Sacrifice this land: Search your library for a basic land card, put it onto the
        // battlefield tapped, then shuffle.
        addCard(Zone.HAND, playerB, "Evolving Wilds");
        addCard(Zone.LIBRARY, playerB, "Plains");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cemetery Gatekeeper");
        setChoice(playerA, "Forest"); // exile Forest from graveyard

        playLand(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Evolving Wilds");
        // Sacrifice Evolving Wilds in response to Cemetery Gatekeeper's trigger
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{T}, Sacrifice");
        addTarget(playerB, "Plains");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Forest", 1);
        assertGraveyardCount(playerB, "Evolving Wilds", 1);
        assertLife(playerB, 20 - 2);
    }

    @Test
    public void test_ArtifactLandDestroyedInResponse_SharesArtifactTypeViaLKI() {
        // When this creature enters, exile a card from a graveyard.
        // Whenever a player plays a land or casts a spell, if it shares a card type with the
        // exiled card, this creature deals 2 damage to that player.
        addCard(Zone.HAND, playerA, "Cemetery Gatekeeper"); // {1}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.GRAVEYARD, playerA, "Ornithopter"); // Artifact Creature
        //
        // Artifact Land
        addCard(Zone.HAND, playerB, "Seat of the Synod");
        // {T}, Sacrifice this land: Destroy target land.
        addCard(Zone.BATTLEFIELD, playerB, "Strip Mine");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cemetery Gatekeeper");
        setChoice(playerA, "Ornithopter");

        playLand(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Seat of the Synod");
        activateAbility(2, PhaseStep.PRECOMBAT_MAIN, playerB, "{T}, Sacrifice", "Seat of the Synod");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerB, "Seat of the Synod", 1);
        assertLife(playerB, 20 - 2);
    }

    @Test
    public void test_NonMatchingLandPlayed_DealsNoDamage() {
        // When this creature enters, exile a card from a graveyard.
        // Whenever a player plays a land or casts a spell, if it shares a card type with the
        // exiled card, this creature deals 2 damage to that player.
        addCard(Zone.HAND, playerA, "Cemetery Gatekeeper"); // {1}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 2);
        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears"); // Creature
        //
        addCard(Zone.HAND, playerB, "Forest"); // Land

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cemetery Gatekeeper");
        setChoice(playerA, "Grizzly Bears");

        playLand(2, PhaseStep.PRECOMBAT_MAIN, playerB, "Forest");

        setStrictChooseMode(true);
        setStopAt(2, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertLife(playerB, 20);
    }
}
