package mage.cards.d;

import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.condition.common.IsBeingCastFromZoneCondition;
import mage.abilities.effects.common.continuous.OncePerTurnPayZeroInsteadEffect;
import mage.abilities.keyword.IndestructibleAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.filter.FilterCard;
import mage.filter.predicate.mageobject.ColorlessPredicate;

import java.util.UUID;

/**
 * @author PurpleCrowbar
 */
public final class DarksteelMonolith extends CardImpl {

    private static final FilterCard filter = new FilterCard("colorless");

    static {
        filter.add(ColorlessPredicate.instance);
    }

    public DarksteelMonolith(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT}, "{8}");

        // Indestructible
        this.addAbility(IndestructibleAbility.getInstance());

        // Once each turn, you may pay {0} rather than pay the mana cost for a colorless spell that you cast from your hand.
        this.addAbility(new SimpleStaticAbility(
                new OncePerTurnPayZeroInsteadEffect(IsBeingCastFromZoneCondition.HAND, filter)
        ));
    }

    private DarksteelMonolith(final DarksteelMonolith card) {
        super(card);
    }

    @Override
    public DarksteelMonolith copy() {
        return new DarksteelMonolith(this);
    }
}
