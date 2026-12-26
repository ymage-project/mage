package mage.cards.w;

import java.util.UUID;

import mage.MageIdentifier;
import mage.MageInt;
import mage.abilities.common.MayCastFromGraveyardSourceAbility;
import mage.abilities.costs.Cost;
import mage.abilities.costs.CostsImpl;
import mage.abilities.costs.common.PayLifeCost;
import mage.abilities.costs.common.SacrificeTargetCost;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.filter.StaticFilters;

/**
 *
 * @author Jmlundeen
 */
public final class WickerfolkIndomitable extends CardImpl {

    public WickerfolkIndomitable(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT, CardType.CREATURE}, "{3}{B}");
        
        this.subtype.add(SubType.SCARECROW);
        this.power = new MageInt(4);
        this.toughness = new MageInt(3);

        // You may cast this card from your graveyard by paying 2 life and sacrificing an artifact or creature in addition to paying its other costs.
        this.addAbility(new MayCastFromGraveyardSourceAbility(
                new CostsImpl<Cost>(new PayLifeCost(2), new SacrificeTargetCost(StaticFilters.FILTER_CONTROLLED_PERMANENT_ARTIFACT_OR_CREATURE))
                        .setText("paying 2 life and sacrificing an artifact or creature"),
                MageIdentifier.WickerfolkIndomitableAlternateCast
        ));
    }

    private WickerfolkIndomitable(final WickerfolkIndomitable card) {
        super(card);
    }

    @Override
    public WickerfolkIndomitable copy() {
        return new WickerfolkIndomitable(this);
    }
}
