package mage.cards.t;

import java.util.UUID;
import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.condition.common.IsBeingCastFromZoneCondition;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.asthought.PlayFromNotOwnHandZoneTargetEffect;
import mage.abilities.effects.common.continuous.OncePerTurnPayZeroInsteadEffect;
import mage.abilities.keyword.TrampleAbility;
import mage.cards.*;
import mage.constants.*;
import mage.filter.common.FilterCreatureCard;
import mage.game.Game;
import mage.target.common.TargetCardInYourGraveyard;
import mage.filter.StaticFilters;

/**
 *
 * @author Grath
 */
public final class TlincalliHunter extends AdventureCard {

    private static final FilterCreatureCard filter = new FilterCreatureCard("creature");

    public TlincalliHunter(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, new CardType[]{CardType.SORCERY}, "{5}{G}{G}", "Retrieve Prey", "{1}{G}");
        
        this.subtype.add(SubType.SCORPION);
        this.subtype.add(SubType.SCOUT);
        this.power = new MageInt(7);
        this.toughness = new MageInt(7);

        // Trample
        this.addAbility(TrampleAbility.getInstance());

        // Once each turn, you may pay {0} rather than pay the mana cost for a creature spell you cast from exile.
        this.addAbility(new SimpleStaticAbility(
                new OncePerTurnPayZeroInsteadEffect(IsBeingCastFromZoneCondition.EXILE, filter)
        ));

        // Retrieve Prey
        // Exile target creature card from your graveyard. Until the end of your next turn, you may cast that card.
        this.getSpellCard().getSpellAbility().addEffect(new RetrievePreyEffect());
        this.getSpellCard().getSpellAbility().addTarget(new TargetCardInYourGraveyard(StaticFilters.FILTER_CARD_CREATURE_YOUR_GRAVEYARD));
        this.finalizeAdventure();
    }

    private TlincalliHunter(final TlincalliHunter card) {
        super(card);
    }

    @Override
    public TlincalliHunter copy() {
        return new TlincalliHunter(this);
    }
}

class RetrievePreyEffect extends OneShotEffect {

    RetrievePreyEffect() {
        super(Outcome.Benefit);
        staticText = "exile target creature card from your graveyard. Until the end of your next turn, you may cast " +
                "that card";
    }

    private RetrievePreyEffect(final RetrievePreyEffect effect) {
        super(effect);
    }

    @Override
    public RetrievePreyEffect copy() {
        return new RetrievePreyEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Card card = game.getCard(source.getFirstTarget());
        if (card == null) {
            return false;
        }
        PlayFromNotOwnHandZoneTargetEffect.exileAndPlayFromExile(
                game, source, card, TargetController.YOU,
                Duration.UntilEndOfYourNextTurn,
                false, false, true
        );
        return true;
    }
}
