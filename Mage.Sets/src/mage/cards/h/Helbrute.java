package mage.cards.h;

import mage.MageIdentifier;
import mage.MageInt;
import mage.abilities.common.MayCastFromGraveyardSourceAbility;
import mage.abilities.costs.Cost;
import mage.abilities.costs.CostsImpl;
import mage.abilities.costs.common.ExileFromGraveCost;
import mage.abilities.keyword.HasteAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.filter.FilterCard;
import mage.filter.predicate.mageobject.AnotherPredicate;
import mage.target.common.TargetCardInYourGraveyard;

import java.util.UUID;

/**
 * @author PurpleCrowbar
 */
public final class Helbrute extends CardImpl {

    private static final FilterCard filter = new FilterCard("another creature card from your graveyard");

    static {
        filter.add(AnotherPredicate.instance);
    }

    public Helbrute(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT, CardType.CREATURE}, "{3}{B}{R}");

        this.subtype.add(SubType.ASTARTES, SubType.DREADNOUGHT);
        this.power = new MageInt(5);
        this.toughness = new MageInt(4);

        // Haste
        this.addAbility(HasteAbility.getInstance());

        // Sarcophagus — You may cast Helbrute from your graveyard by exiling another creature card from your graveyard in addition to paying its other costs.
        this.addAbility(new MayCastFromGraveyardSourceAbility(
                new CostsImpl<Cost>(new ExileFromGraveCost(new TargetCardInYourGraveyard(filter)))
                        .setText("exiling another creature card from your graveyard"),
                MageIdentifier.HelbruteAlternateCast
        ).withFlavorWord("Sarcophagus"));
    }

    private Helbrute(final Helbrute card) {
        super(card);
    }

    @Override
    public Helbrute copy() {
        return new Helbrute(this);
    }
}
