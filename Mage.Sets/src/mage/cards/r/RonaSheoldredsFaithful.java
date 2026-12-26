package mage.cards.r;

import mage.MageIdentifier;
import mage.MageInt;
import mage.abilities.common.MayCastFromGraveyardSourceAbility;
import mage.abilities.common.SpellCastControllerTriggeredAbility;
import mage.abilities.costs.Cost;
import mage.abilities.costs.CostsImpl;
import mage.abilities.costs.common.DiscardTargetCost;
import mage.abilities.effects.common.LoseLifeOpponentsEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.filter.StaticFilters;
import mage.target.common.TargetCardInHand;

import java.util.UUID;

/**
 * @author TheElk801
 */
public final class RonaSheoldredsFaithful extends CardImpl {

    public RonaSheoldredsFaithful(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{1}{U}{B}{B}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HUMAN);
        this.subtype.add(SubType.WIZARD);
        this.power = new MageInt(3);
        this.toughness = new MageInt(4);

        // Whenever you cast an instant or sorcery spell, each opponent loses 1 life.
        this.addAbility(new SpellCastControllerTriggeredAbility(
                new LoseLifeOpponentsEffect(1),
                StaticFilters.FILTER_SPELL_AN_INSTANT_OR_SORCERY, false
        ));

        // You may cast Rona, Sheoldred's Faithful from your graveyard by discarding two cards in addition to paying its other costs.
        this.addAbility(new MayCastFromGraveyardSourceAbility(
                new CostsImpl<Cost>(new DiscardTargetCost(new TargetCardInHand(2, StaticFilters.FILTER_CARD_CARDS)))
                        .setText("discarding two cards"),
                MageIdentifier.RonaSheoldredsFaithfulAlternateCast
        ));
    }

    private RonaSheoldredsFaithful(final RonaSheoldredsFaithful card) {
        super(card);
    }

    @Override
    public RonaSheoldredsFaithful copy() {
        return new RonaSheoldredsFaithful(this);
    }
}
