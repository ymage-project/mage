package org.mage.test.cards.single.dft;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class KetramoseTheNewDawnTest extends CardTestPlayerBase {

    /**
     * Whenever one or more cards are put into exile from graveyards and/or the battlefield
     * during your turn, you draw a card and lose 1 life.
     */
    private final String ketramose = "Ketramose, the New Dawn";
    /**
     * {T}: Target player exiles a card from their graveyard.
     * {1}, Exile Relic of Progenitus: Exile all cards from all graveyards. Draw a card.
     */
    private final String relic = "Relic of Progenitus";
    /**
     * Exile target creature you control, then return it to the battlefield under its owner's control.
     */
    private final String ephemerate = "Ephemerate";

    @Test
    public void testExile() {
        setStrictChooseMode(true);

        addCard(Zone.BATTLEFIELD, playerA, ketramose);
        addCard(Zone.BATTLEFIELD, playerA, relic);
        addCard(Zone.HAND, playerA, ephemerate);
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 2);
        addCard(Zone.GRAVEYARD, playerA, "Forest", 10);
        addCard(Zone.GRAVEYARD, playerB, "Forest", 10);

        // exile single
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Target player");
        addTarget(playerA, playerB);
        addTarget(playerB, "Forest");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkLife("exile single - after", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 20 - 1);

        // exile multiple
        // must have two triggers: exile on cost and exile on resolve
        // exile on cost
        activateAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{1}, Exile {this}");
        checkStackSize("exile on cost - ability + trigger on stack", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 2);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN, 1);
        checkLife("exile on cost - after trigger", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 20 - 1 - 1);
        // exile on resolve
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkLife("exile on resolve - after trigger", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 20 - 1 - 1 - 1);

        // exile ketramose itself and return
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, ephemerate, ketramose);
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkLife("exile itself - must trigger", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 20 - 1 - 1 - 1 - 1);

        setStopAt(1, PhaseStep.END_TURN);
        execute();
    }

    @Test
    public void test_ExileStandaloneToken_DoesNotTrigger() {
        // Whenever one or more cards are put into exile from graveyards and/or the battlefield
        // during your turn, you draw a card and lose 1 life.
        addCard(Zone.BATTLEFIELD, playerA, ketramose);
        // Create a 1/1 green Saproling creature token.
        addCard(Zone.HAND, playerA, "Sprout"); // {G}
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        // Exile target creature. Its controller gains life equal to its power.
        addCard(Zone.HAND, playerA, "Swords to Plowshares"); // {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sprout");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Swords to Plowshares", "Saproling Token");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Saproling Token", 0);
        assertLife(playerA, 20 + 1); // +1 from Swords to Plowshares, 0 life lost to Ketramose
        assertHandCount(playerA, 0); // Ketramose did not trigger for a token
    }

    @Test
    public void test_ExileTokenCopyOfCreature_DoesNotTrigger() {
        // Whenever one or more cards are put into exile from graveyards and/or the battlefield
        // during your turn, you draw a card and lose 1 life.
        addCard(Zone.BATTLEFIELD, playerA, ketramose);
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears@original"); // 2/2
        // Create a token that's a copy of target creature you control.
        addCard(Zone.HAND, playerA, "Cackling Counterpart"); // {1}{U}{U}
        addCard(Zone.BATTLEFIELD, playerA, "Island", 3);
        // Return target creature to its owner's hand.
        addCard(Zone.HAND, playerA, "Unsummon"); // {U}
        addCard(Zone.BATTLEFIELD, playerA, "Island");
        // Exile target creature. Its controller gains life equal to its power.
        addCard(Zone.HAND, playerA, "Swords to Plowshares"); // {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {U}", 3);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Cackling Counterpart", "@original");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {U}", 1);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Unsummon", "@original");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        // Only the token copy of Grizzly Bears remains on the battlefield
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Swords to Plowshares", "Grizzly Bears");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Grizzly Bears", 0);
        assertExileCount(playerA, "Grizzly Bears", 0);
        assertHandCount(playerA, "Grizzly Bears", 1);
        assertLife(playerA, 20 + 2); // +2 from Swords to Plowshares, 0 life lost to Ketramose
        assertHandCount(playerA, 1); // only bounced Grizzly Bears, no Ketramose draw
    }

    @Test
    public void test_ExileTokenWithCardMutatedUnderneath_Triggers() {
        // Whenever one or more cards are put into exile from graveyards and/or the battlefield
        // during your turn, you draw a card and lose 1 life.
        addCard(Zone.BATTLEFIELD, playerA, ketramose);
        // Create a 1/1 green Saproling creature token.
        addCard(Zone.HAND, playerA, "Sprout"); // {G}
        addCard(Zone.BATTLEFIELD, playerA, "Forest");
        // Mutate {3}{U}. Flying. Whenever this creature mutates, draw a card.
        addCard(Zone.HAND, playerA, "Dreamtail Heron");
        addCard(Zone.BATTLEFIELD, playerA, "Island", 4);
        // Exile target creature. Its controller gains life equal to its power.
        addCard(Zone.HAND, playerA, "Swords to Plowshares"); // {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains");

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {G}", 1);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Sprout");
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);

        activateManaAbility(1, PhaseStep.PRECOMBAT_MAIN, playerA, "{T}: Add {U}", 4);
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Dreamtail Heron using Mutate", "Saproling Token");
        setChoice(playerA, true); // mutate under, keeping the Saproling Token on top
        waitStackResolved(1, PhaseStep.PRECOMBAT_MAIN);
        checkHandCount("after mutate draw", 1, PhaseStep.PRECOMBAT_MAIN, playerA, 1 + 1); // Swords + 1 drawn

        // Exile the merged permanent (token on top, Dreamtail Heron card underneath)
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Swords to Plowshares", "Saproling Token");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertPermanentCount(playerA, "Saproling Token", 0);
        assertExileCount(playerA, "Dreamtail Heron", 1);
        assertLife(playerA, 20 + 1 - 1); // +1 from Swords (1/1 Saproling on top), -1 from Ketramose trigger
        assertHandCount(playerA, 1 + 1); // 1 from mutate draw + 1 from Ketramose trigger
    }
}