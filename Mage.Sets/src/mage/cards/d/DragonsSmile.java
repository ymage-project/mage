package mage.cards.d;

import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.DealsCombatDamageToAPlayerTriggeredAbility;
import mage.abilities.common.SimpleStaticAbility;
import mage.abilities.condition.CompoundCondition;
import mage.abilities.condition.common.IsBeingCastFromZoneCondition;
import mage.abilities.condition.common.MyTurnCondition;
import mage.abilities.dynamicvalue.common.SavedDamageValue;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.continuous.OncePerTurnPayZeroInsteadEffect;
import mage.abilities.keyword.CrewAbility;
import mage.abilities.keyword.FlyingAbility;
import mage.cards.Card;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.SuperType;
import mage.constants.SubType;
import mage.constants.Zone;
import mage.game.Game;
import mage.players.Player;
import mage.util.CardUtil;

import java.util.Set;
import java.util.UUID;

public final class DragonsSmile extends CardImpl {

    public DragonsSmile(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.ARTIFACT}, "{5}{R}{R}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.VEHICLE);
        this.power = new MageInt(4);
        this.toughness = new MageInt(5);

        // Flying
        this.addAbility(FlyingAbility.getInstance());

        // Once during each of your turns, you may pay {0} rather than pay the mana cost for a spell you cast from exile.
        this.addAbility(new SimpleStaticAbility(new DragonsSmilePayZeroInsteadEffect()));

        // Whenever Dragon's Smile deals combat damage to a player, that player exiles that many cards from the top of their library. You may play those cards this turn.
        this.addAbility(new DealsCombatDamageToAPlayerTriggeredAbility(new DragonsSmileEffect(), false, true));

        // Crew 3
        this.addAbility(new CrewAbility(3));
    }

    private DragonsSmile(final DragonsSmile card) {
        super(card);
    }

    @Override
    public DragonsSmile copy() {
        return new DragonsSmile(this);
    }
}

class DragonsSmilePayZeroInsteadEffect extends OncePerTurnPayZeroInsteadEffect {

    DragonsSmilePayZeroInsteadEffect() {
        super(
                new CompoundCondition(
                        IsBeingCastFromZoneCondition.EXILE.toString(),
                        MyTurnCondition.instance,
                        IsBeingCastFromZoneCondition.EXILE
                ),
                null
        );
        this.staticText = "Once during each of your turns, you may pay {0} rather than pay the mana cost for a spell you cast from exile.";
    }

    private DragonsSmilePayZeroInsteadEffect(final DragonsSmilePayZeroInsteadEffect effect) {
        super(effect);
    }

    @Override
    public DragonsSmilePayZeroInsteadEffect copy() {
        return new DragonsSmilePayZeroInsteadEffect(this);
    }
}

class DragonsSmileEffect extends OneShotEffect {

    DragonsSmileEffect() {
        super(Outcome.Benefit);
        this.staticText = "that player exiles that many cards from the top of their library. You may play those cards this turn";
    }

    private DragonsSmileEffect(final DragonsSmileEffect effect) {
        super(effect);
    }

    @Override
    public DragonsSmileEffect copy() {
        return new DragonsSmileEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        Player damagedPlayer = game.getPlayer(this.getTargetPointer().getFirst(game, source));
        if (damagedPlayer == null) {
            return false;
        }
        Set<Card> cards = damagedPlayer.getLibrary().getTopCards(
                game, SavedDamageValue.AMOUNT.calculate(game, source, this)
        );
        damagedPlayer.moveCards(cards, Zone.EXILED, source, game);
        cards.stream()
                .filter(card -> Zone.EXILED.equals(game.getState().getZone(card.getId())))
                .forEach(card -> CardUtil.makeCardPlayable(
                        game, source, card, false, Duration.EndOfTurn, false
                ));
        return true;
    }
}
