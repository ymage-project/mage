package mage.cards.q;

import mage.MageIdentifier;
import mage.MageInt;
import mage.abilities.common.DealsDamageToAnyTriggeredAbility;
import mage.abilities.common.MayCastFromGraveyardSourceAbility;
import mage.abilities.condition.common.MyTurnCondition;
import mage.abilities.costs.Cost;
import mage.abilities.costs.CostsImpl;
import mage.abilities.costs.common.RemoveCounterCost;
import mage.abilities.dynamicvalue.common.SavedDamageValue;
import mage.abilities.effects.common.counter.AddCountersTargetEffect;
import mage.abilities.keyword.TrampleAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SetTargetPointer;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.counters.CounterType;
import mage.filter.StaticFilters;
import mage.filter.common.FilterControlledCreaturePermanent;
import mage.filter.predicate.permanent.CounterAnyPredicate;
import mage.target.common.TargetControlledPermanent;

import java.util.UUID;

/**
 * @author PurpleCrowbar
 */
public final class QuilledGreatwurm extends CardImpl {

    private static final FilterControlledCreaturePermanent filter = new FilterControlledCreaturePermanent();

    static {
        filter.add(CounterAnyPredicate.instance);
    }

    public QuilledGreatwurm(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{4}{G}{G}");
        this.subtype.add(SubType.WURM);
        this.power = new MageInt(7);
        this.toughness = new MageInt(7);

        // Trample
        this.addAbility(TrampleAbility.getInstance());

        // Whenever a creature you control deals combat damage during your turn, put that many +1/+1 counters on it.
        this.addAbility(new DealsDamageToAnyTriggeredAbility(
                Zone.BATTLEFIELD, new AddCountersTargetEffect(CounterType.P1P1.createInstance(), SavedDamageValue.MANY),
                StaticFilters.FILTER_CONTROLLED_A_CREATURE, SetTargetPointer.PERMANENT, true, false
        ).withTriggerCondition(MyTurnCondition.instance));

        // You may cast this card from your graveyard by removing six counters from among creatures you control in addition to paying its other costs.
        this.addAbility(new MayCastFromGraveyardSourceAbility(
                new CostsImpl<Cost>(new RemoveCounterCost(new TargetControlledPermanent(1, 6, filter, true), null, 6))
                        .setText("removing six counters from among creatures you control"),
                MageIdentifier.QuilledGreatwurmAlternateCast
        ));
    }

    private QuilledGreatwurm(final QuilledGreatwurm card) {
        super(card);
    }

    @Override
    public QuilledGreatwurm copy() {
        return new QuilledGreatwurm(this);
    }
}
