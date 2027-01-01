package mage.cards.c;

import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.condition.common.IsBeingCastFromZoneCondition;
import mage.abilities.effects.common.ExileTopXMayPlayUntilEffect;
import mage.abilities.effects.common.continuous.OncePerTurnPayZeroInsteadEffect;
import mage.abilities.triggers.BeginningOfUpkeepTriggeredAbility;
import mage.cards.CardSetInfo;
import mage.cards.RoomCard;
import mage.constants.Duration;

import java.util.UUID;

/**
 *
 * @author notgreat
 */
public final class CharredFoyerWarpedSpace extends RoomCard {

    public CharredFoyerWarpedSpace(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, "{3}{R}", "{4}{R}{R}");


        // Charred Foyer
        // At the beginning of your upkeep, exile the top card of your library. You may play it this turn.
        this.getLeftHalfCard().addAbility(new BeginningOfUpkeepTriggeredAbility(new ExileTopXMayPlayUntilEffect(1, Duration.EndOfTurn)));

        // Warped Space
        // Once each turn, you may pay {0} rather than pay the mana cost for a spell you cast from exile.
        this.getRightHalfCard().addAbility(new SimpleStaticAbility(
                new OncePerTurnPayZeroInsteadEffect(IsBeingCastFromZoneCondition.EXILE, null)
        ));
    }

    private CharredFoyerWarpedSpace(final CharredFoyerWarpedSpace card) {
        super(card);
    }

    @Override
    public CharredFoyerWarpedSpace copy() {
        return new CharredFoyerWarpedSpace(this);
    }
}
