package mage.cards.d;

import mage.MageIdentifier;
import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.MayCastFromGraveyardSourceAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.costs.Cost;
import mage.abilities.costs.CostsImpl;
import mage.abilities.costs.common.DiscardCardCost;
import mage.abilities.dynamicvalue.DynamicValue;
import mage.abilities.dynamicvalue.MaximumDynamicValue;
import mage.abilities.dynamicvalue.common.GreatestAmongPermanentsValue;
import mage.abilities.dynamicvalue.common.GreatestManaValueInGraveyard;
import mage.abilities.effects.Effect;
import mage.abilities.effects.common.continuous.SetBasePowerSourceEffect;
import mage.abilities.hint.Hint;
import mage.abilities.hint.ValueHint;
import mage.abilities.keyword.FlyingAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.constants.Zone;
import mage.filter.FilterPermanent;
import mage.filter.StaticFilters;
import mage.filter.common.FilterControlledPermanent;
import mage.filter.predicate.Predicates;
import mage.game.Game;

import java.util.UUID;

public final class DragonManReformedRobot extends CardImpl {

    public DragonManReformedRobot(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT, CardType.CREATURE}, "{2}{W}{U}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.DRAGON);
        this.subtype.add(SubType.ROBOT);
        this.power = new MageInt(0);
        this.toughness = new MageInt(5);

        // Flying
        this.addAbility(FlyingAbility.getInstance());

        // Dragon Man's power is equal to the greatest mana value among noncreature permanents you control
        // and noncreature cards in your graveyard.
        this.addAbility(new SimpleStaticAbility(
                Zone.ALL,
                new SetBasePowerSourceEffect(DragonManReformedRobotValue.instance)
                        .setText("{this}'s power is equal to the greatest mana value among noncreature permanents " +
                                "you control and noncreature cards in your graveyard")
        ).addHint(DragonManReformedRobotValue.instance.getHint()));

        // You may cast this card from your graveyard by discarding a card in addition to paying its other costs.
        this.addAbility(new MayCastFromGraveyardSourceAbility(
                new CostsImpl<Cost>(new DiscardCardCost()).setText("discarding a card"),
                MageIdentifier.DragonManReformedRobotAlternateCast
        ));
    }

    private DragonManReformedRobot(final DragonManReformedRobot card) {
        super(card);
    }

    @Override
    public DragonManReformedRobot copy() {
        return new DragonManReformedRobot(this);
    }
}

enum DragonManReformedRobotValue implements DynamicValue {
    instance;

    private static final FilterPermanent filter = new FilterControlledPermanent("noncreature permanents you control");
    private static final DynamicValue xValue;

    static {
        filter.add(Predicates.not(CardType.CREATURE.getPredicate()));
        xValue = new MaximumDynamicValue(
                new GreatestAmongPermanentsValue(GreatestAmongPermanentsValue.Quality.ManaValue, filter),
                new GreatestManaValueInGraveyard(StaticFilters.FILTER_CARD_NON_CREATURE)
        );
    }

    @Override
    public int calculate(Game game, Ability sourceAbility, Effect effect) {
        return xValue.calculate(game, sourceAbility, effect);
    }

    @Override
    public DragonManReformedRobotValue copy() {
        return instance;
    }

    @Override
    public String getMessage() {
        return "the greatest mana value among noncreature permanents you control and noncreature cards in your graveyard";
    }

    @Override
    public String toString() {
        return "X";
    }

    public Hint getHint() {
        return new ValueHint(
                "Greatest mana value among noncreature permanents you control and noncreature cards in your graveyard",
                this
        );
    }
}
