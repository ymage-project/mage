package mage.cards.h;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.EntersBattlefieldTriggeredAbility;
import mage.abilities.dynamicvalue.common.GreatestManaValueInGraveyard;
import mage.abilities.effects.common.counter.AddCountersTargetEffect;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.counters.CounterType;
import mage.target.common.TargetCreaturePermanent;
import mage.target.targetadjustment.ForEachPlayerTargetsAdjuster;
import mage.target.targetpointer.EachTargetPointer;

import java.util.UUID;

/**
 *
 * @author muz
 */
public final class HapatraTheDesertFang extends CardImpl {

    private static final GreatestManaValueInGraveyard xValue = new GreatestManaValueInGraveyard();

    public HapatraTheDesertFang(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{2}{B}{B}{G}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HUMAN);
        this.subtype.add(SubType.CLERIC);
        this.power = new MageInt(3);
        this.toughness = new MageInt(3);

        // When Hapatra enters, for each opponent, put X -1/-1 counters on up to one target creature that player controls, where X is the greatest mana value among cards in your graveyard.
        Ability ability = new EntersBattlefieldTriggeredAbility(new AddCountersTargetEffect(
                CounterType.M1M1.createInstance(), xValue
        ).setTargetPointer(new EachTargetPointer())).addHint(xValue.getHint());
        ability.addTarget(new TargetCreaturePermanent(0, 1));
        ability.setTargetAdjuster(new ForEachPlayerTargetsAdjuster(false, true));
        this.addAbility(ability);
    }

    private HapatraTheDesertFang(final HapatraTheDesertFang card) {
        super(card);
    }

    @Override
    public HapatraTheDesertFang copy() {
        return new HapatraTheDesertFang(this);
    }
}
