package org.mage.test.cards.single.khm;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class KayaTheInexorableTest extends CardTestPlayerBase {

    @Test
    public void test_Emblem_CastLegendaryFromHandGraveyardAndExile() {
        // -7: You get an emblem with "At the beginning of your upkeep, you may cast a legendary spell
        // from your hand, from your graveyard, or from among cards you own in exile without paying its mana cost."
        addCard(Zone.BATTLEFIELD, playerA, "Kaya the Inexorable"); // starting loyalty 5
        addCounters(1, PhaseStep.UPKEEP, playerA, "Kaya the Inexorable", CounterType.LOYALTY, 2);
        //
        addCard(Zone.HAND, playerA, "Isamaru, Hound of Konda");
        addCard(Zone.GRAVEYARD, playerA, "Mox Amber");
        addCard(Zone.EXILED, playerA, "Squee, Goblin Nabob");

        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "-7:");

        // Turn 3 upkeep: cast from Hand
        setChoice(playerA, true); // use emblem trigger
        setChoice(playerA, "Hand");
        setChoice(playerA, true); // cast without paying mana cost

        // Turn 5 upkeep: cast from Graveyard (Kaya is also in graveyard after -7)
        setChoice(playerA, true); // use emblem trigger
        setChoice(playerA, "Graveyard");
        setChoice(playerA, "Mox Amber");
        setChoice(playerA, true); // cast without paying mana cost

        // Turn 7 upkeep: cast from Exile
        setChoice(playerA, true); // use emblem trigger
        setChoice(playerA, "Exile");
        setChoice(playerA, true); // cast without paying mana cost

        setStrictChooseMode(true);
        setStopAt(7, PhaseStep.PRECOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Isamaru, Hound of Konda", 1);
        assertPermanentCount(playerA, "Mox Amber", 1);
        assertPermanentCount(playerA, "Squee, Goblin Nabob", 1);
        assertHandCount(playerA, "Isamaru, Hound of Konda", 0);
        assertGraveyardCount(playerA, "Mox Amber", 0);
        assertExileCount(playerA, "Squee, Goblin Nabob", 0);
    }
}
