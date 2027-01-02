package org.mage.test.cards.single.war;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class FinaleOfPromiseTest extends CardTestPlayerBase {

    @Test
    public void test_XTenWithSplitCard_CopiesCastHalfTwice() {
        // You may cast up to one target instant card and/or up to one target sorcery card from
        // your graveyard each with mana value X or less without paying their mana costs.
        // If a spell cast this way would be put into your graveyard, exile it instead.
        // If X is 10 or more, copy each of those spells twice. You may choose new targets for the copies.
        addCard(Zone.HAND, playerA, "Finale of Promise"); // {X}{R}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 12);
        //
        // Fire {1}{R} (Instant) // Ice {1}{U} (Instant): Tap target permanent. Draw a card.
        addCard(Zone.GRAVEYARD, playerA, "Fire // Ice");
        addCard(Zone.BATTLEFIELD, playerB, "Island");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Finale of Promise");
        setChoice(playerA, "X=10");
        addTarget(playerA, "Fire // Ice"); // target 1: instant
        addTarget(playerA, TestPlayer.TARGET_SKIP); // target 2: no sorcery
        setChoice(playerA, true); // cast Fire // Ice without paying its mana cost
        setChoice(playerA, "Cast Ice");
        addTarget(playerA, "Island"); // original Ice target
        setChoice(playerA, false); // keep target for copy 1
        setChoice(playerA, false); // keep target for copy 2

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Fire // Ice", 1);
        assertHandCount(playerA, 3); // original Ice + 2 copies draw 3 cards total
    }

    @Test
    public void test_XTenWithModalDoubleFacedInstant_CopiesSpellTwice() {
        // You may cast up to one target instant card and/or up to one target sorcery card from
        // your graveyard each with mana value X or less without paying their mana costs.
        // If a spell cast this way would be put into your graveyard, exile it instead.
        // If X is 10 or more, copy each of those spells twice. You may choose new targets for the copies.
        addCard(Zone.HAND, playerA, "Finale of Promise"); // {X}{R}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 12);
        //
        // Spikefield Hazard {R} (Instant): Spikefield Hazard deals 1 damage to any target.
        // // Spikefield Cave (Land)
        addCard(Zone.GRAVEYARD, playerA, "Spikefield Hazard");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Finale of Promise");
        setChoice(playerA, "X=10");
        addTarget(playerA, "Spikefield Hazard"); // target 1: instant
        addTarget(playerA, TestPlayer.TARGET_SKIP); // target 2: no sorcery
        setChoice(playerA, true); // cast without paying its mana cost
        addTarget(playerA, playerB); // original target
        setChoice(playerA, false); // keep target for copy 1
        setChoice(playerA, false); // keep target for copy 2

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Spikefield Hazard", 1);
        assertLife(playerB, 20 - 3); // 1 damage from original + 2 copies
    }

    @Test
    public void test_XLessThanTenWithSplitCard_CastsWithoutCopying() {
        // You may cast up to one target instant card and/or up to one target sorcery card from
        // your graveyard each with mana value X or less without paying their mana costs.
        // If a spell cast this way would be put into your graveyard, exile it instead.
        // If X is 10 or more, copy each of those spells twice. You may choose new targets for the copies.
        addCard(Zone.HAND, playerA, "Finale of Promise"); // {X}{R}{R}
        addCard(Zone.BATTLEFIELD, playerA, "Mountain", 6);
        //
        // Fire {1}{R} // Ice {1}{U}: Tap target permanent. Draw a card.
        addCard(Zone.GRAVEYARD, playerA, "Fire // Ice");
        addCard(Zone.BATTLEFIELD, playerB, "Island");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Finale of Promise");
        setChoice(playerA, "X=4");
        addTarget(playerA, "Fire // Ice");
        addTarget(playerA, TestPlayer.TARGET_SKIP);
        setChoice(playerA, true);
        setChoice(playerA, "Cast Ice");
        addTarget(playerA, "Island");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertExileCount(playerA, "Fire // Ice", 1);
        assertHandCount(playerA, 1); // cast once, no copies
    }
}
