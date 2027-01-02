package org.mage.test.cards.abilities.oneshot;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class WishEffectTest extends CardTestPlayerBase {

    @Test
    public void test_KarnTheGreatCreator_ChoosesFaceUpExiledArtifact() {
        // -2: You may reveal an artifact card you own from outside the game or choose a face-up
        // artifact card you own in exile. Put that card into your hand.
        addCard(Zone.BATTLEFIELD, playerA, "Karn, the Great Creator");
        addCard(Zone.EXILED, playerA, "Ornithopter");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "-2:");
        setChoice(playerA, true); // use wish effect
        setChoice(playerA, "Ornithopter");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Ornithopter", 0);
        assertHandCount(playerA, "Ornithopter", 1);
    }

    @Test
    public void test_KarnTheGreatCreator_CannotChooseFaceDownForetoldArtifact() {
        // Karn, the Great Creator
        // Karn's last ability can't get a face-down card in exile, even if you know it's an artifact card.
        // (2019-05-03)

        // -2: You may reveal an artifact card you own from outside the game or choose a face-up
        // artifact card you own in exile. Put that card into your hand.
        addCard(Zone.BATTLEFIELD, playerA, "Karn, the Great Creator");
        // Foretell {0} (During your turn, you may pay {2} and exile this card from your hand face down.)
        addCard(Zone.HAND, playerA, "Scorn Effigy"); // Artifact Creature
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Foretell");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "-2:");
        setChoice(playerA, true); // use wish effect, but no face-up artifact card is available

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Scorn Effigy", 1);
        assertHandCount(playerA, "Scorn Effigy", 0);
    }

    @Test
    public void test_CoaxFromTheBlindEternities_ChoosesFaceUpExiledEldrazi() {
        // You may reveal an Eldrazi card you own from outside the game or choose a face-up
        // Eldrazi card you own in exile. Put that card into your hand.
        addCard(Zone.HAND, playerA, "Coax from the Blind Eternities"); // {2}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        //
        addCard(Zone.EXILED, playerA, "Matter Reshaper"); // Eldrazi

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Coax from the Blind Eternities");
        setChoice(playerA, true); // use wish effect
        setChoice(playerA, "Matter Reshaper");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Matter Reshaper", 0);
        assertHandCount(playerA, "Matter Reshaper", 1);
    }

    @Test
    public void test_CoaxFromTheBlindEternities_CannotChooseFaceDownExiledEldrazi() {
        // Coax from the Blind Eternities
        // A card that is exiled face down has no characteristics. You can't choose it, even if you're
        // allowed to look at it.
        // (2016-07-13)

        // You may reveal an Eldrazi card you own from outside the game or choose a face-up
        // Eldrazi card you own in exile. Put that card into your hand.
        addCard(Zone.HAND, playerA, "Coax from the Blind Eternities"); // {2}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        //
        // {T}: Each player exiles the top card of their library face down.
        addCard(Zone.BATTLEFIELD, playerA, "Pyxis of Pandemonium");
        addCard(Zone.LIBRARY, playerA, "Matter Reshaper");
        skipInitShuffling();

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Each player exiles");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Coax from the Blind Eternities");
        setChoice(playerA, true); // use wish effect, but the exiled Eldrazi is face down

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Matter Reshaper", 1);
        assertHandCount(playerA, "Matter Reshaper", 0);
    }
}
