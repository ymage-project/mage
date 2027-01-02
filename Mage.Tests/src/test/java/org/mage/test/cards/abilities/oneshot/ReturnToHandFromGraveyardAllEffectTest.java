package org.mage.test.cards.abilities.oneshot;

import mage.abilities.SpellAbility;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.abilities.effects.common.ReturnToHandFromGraveyardAllEffect;
import mage.constants.CardType;
import mage.constants.PhaseStep;
import mage.constants.SpellAbilityType;
import mage.constants.TargetController;
import mage.constants.Zone;
import mage.filter.StaticFilters;
import org.junit.Test;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class ReturnToHandFromGraveyardAllEffectTest extends CardTestPlayerBase {

    @Test
    public void test_Opponent_ReturnsOnlyOpponentsMatchingCards() {
        SpellAbility spell = new SpellAbility(new ManaCostsImpl<>("{0}"), "Return Opponent Creatures", Zone.HAND, SpellAbilityType.BASE);
        spell.addEffect(new ReturnToHandFromGraveyardAllEffect(StaticFilters.FILTER_CARD_CREATURE, TargetController.OPPONENT));
        addCustomCardWithSpell(playerA, spell, null, CardType.SORCERY);

        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerB, "Silvercoat Lion");
        addCard(Zone.GRAVEYARD, playerB, "Lightning Bolt");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Return Opponent Creatures");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Grizzly Bears", 1);
        assertHandCount(playerA, "Grizzly Bears", 0);
        assertGraveyardCount(playerB, "Silvercoat Lion", 0);
        assertHandCount(playerB, "Silvercoat Lion", 1);
        assertGraveyardCount(playerB, "Lightning Bolt", 1);
        assertHandCount(playerB, "Lightning Bolt", 0);
    }

    @Test
    public void test_You_ReturnsOnlyControllersMatchingCards() {
        SpellAbility spell = new SpellAbility(new ManaCostsImpl<>("{0}"), "Return Own Creatures", Zone.HAND, SpellAbilityType.BASE);
        spell.addEffect(new ReturnToHandFromGraveyardAllEffect(StaticFilters.FILTER_CARD_CREATURE, TargetController.YOU));
        addCustomCardWithSpell(playerA, spell, null, CardType.SORCERY);

        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerA, "Lightning Bolt");
        addCard(Zone.GRAVEYARD, playerB, "Silvercoat Lion");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Return Own Creatures");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Grizzly Bears", 0);
        assertHandCount(playerA, "Grizzly Bears", 1);
        assertGraveyardCount(playerA, "Lightning Bolt", 1);
        assertHandCount(playerA, "Lightning Bolt", 0);
        assertGraveyardCount(playerB, "Silvercoat Lion", 1);
        assertHandCount(playerB, "Silvercoat Lion", 0);
    }

    @Test
    public void test_EachPlayer_ReturnsAllPlayersMatchingCards() {
        SpellAbility spell = new SpellAbility(new ManaCostsImpl<>("{0}"), "Return All Creatures", Zone.HAND, SpellAbilityType.BASE);
        spell.addEffect(new ReturnToHandFromGraveyardAllEffect(StaticFilters.FILTER_CARD_CREATURE, TargetController.EACH_PLAYER));
        addCustomCardWithSpell(playerA, spell, null, CardType.SORCERY);

        addCard(Zone.GRAVEYARD, playerA, "Grizzly Bears");
        addCard(Zone.GRAVEYARD, playerA, "Lightning Bolt");
        addCard(Zone.GRAVEYARD, playerB, "Silvercoat Lion");

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Return All Creatures");

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.POSTCOMBAT_MAIN);
        execute();

        assertGraveyardCount(playerA, "Grizzly Bears", 0);
        assertHandCount(playerA, "Grizzly Bears", 1);
        assertGraveyardCount(playerA, "Lightning Bolt", 1);
        assertHandCount(playerA, "Lightning Bolt", 0);
        assertGraveyardCount(playerB, "Silvercoat Lion", 0);
        assertHandCount(playerB, "Silvercoat Lion", 1);
    }
}
