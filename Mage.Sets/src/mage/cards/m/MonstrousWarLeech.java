package mage.cards.m;

import mage.MageInt;
import mage.abilities.common.EntersBattlefieldAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.condition.common.KickedCondition;
import mage.abilities.dynamicvalue.common.GreatestManaValueInGraveyard;
import mage.abilities.effects.common.MillCardsControllerEffect;
import mage.abilities.effects.common.continuous.SetBasePowerToughnessSourceEffect;
import mage.abilities.keyword.KickerAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.SubType;
import mage.constants.Zone;

import java.util.UUID;

/**
 * @author TheElk801
 */
public final class MonstrousWarLeech extends CardImpl {

    private static final GreatestManaValueInGraveyard xValue = new GreatestManaValueInGraveyard();

    public MonstrousWarLeech(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{3}{B}");

        this.subtype.add(SubType.LEECH);
        this.subtype.add(SubType.HORROR);
        this.power = new MageInt(0);
        this.toughness = new MageInt(0);

        // Kicker {U}
        this.addAbility(new KickerAbility("{U}"));

        // As Monstrous War-Leech enters the battlefield, if it was kicked, mill four cards.
        this.addAbility(new EntersBattlefieldAbility(
                new MillCardsControllerEffect(4), KickedCondition.ONCE,
                "As {this} enters, if it was kicked, mill four cards.", ""
        ));

        // Monstrous War-Leech's power and toughness are each equal to the highest mana value among cards in your graveyard.
        this.addAbility(new SimpleStaticAbility(
                Zone.ALL,
                new SetBasePowerToughnessSourceEffect(xValue)
        ).addHint(xValue.getHint()));
    }

    private MonstrousWarLeech(final MonstrousWarLeech card) {
        super(card);
    }

    @Override
    public MonstrousWarLeech copy() {
        return new MonstrousWarLeech(this);
    }
}
