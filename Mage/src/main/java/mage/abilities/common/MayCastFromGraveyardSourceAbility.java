package mage.abilities.common;

import mage.MageIdentifier;
import mage.abilities.Ability;
import mage.abilities.SpellAbility;
import mage.abilities.StaticAbility;
import mage.abilities.costs.Cost;
import mage.abilities.costs.Costs;
import mage.abilities.effects.AsThoughEffectImpl;
import mage.cards.Card;
import mage.constants.AsThoughEffectType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.Zone;
import mage.game.Game;
import mage.players.Player;

import java.util.Optional;
import java.util.UUID;

/**
 * @author TheElk801
 */
public class MayCastFromGraveyardSourceAbility extends StaticAbility {

    public MayCastFromGraveyardSourceAbility() {
        this(null, null);
    }

    public MayCastFromGraveyardSourceAbility(Costs<Cost> additionalCosts, MageIdentifier identifier) {
        super(Zone.GRAVEYARD, new MayCastFromGraveyardEffect(additionalCosts));
        if (additionalCosts != null && identifier == null) {
            throw new IllegalArgumentException("Wrong code usage: identifier must not be null when additionalCosts are provided");
        }
        Optional.ofNullable(identifier).ifPresent(this::setIdentifier);
    }

    private MayCastFromGraveyardSourceAbility(final MayCastFromGraveyardSourceAbility ability) {
        super(ability);
    }

    @Override
    public MayCastFromGraveyardSourceAbility copy() {
        return new MayCastFromGraveyardSourceAbility(this);
    }
}

class MayCastFromGraveyardEffect extends AsThoughEffectImpl {

    private final Costs<Cost> additionalCosts;

    MayCastFromGraveyardEffect(Costs<Cost> additionalCosts) {
        super(AsThoughEffectType.CAST_FROM_NOT_OWN_HAND_ZONE, Duration.EndOfGame, Outcome.PutCreatureInPlay);
        this.additionalCosts = additionalCosts;
        if (this.additionalCosts == null) {
            this.staticText = "you may cast this card from your graveyard";
        } else {
            this.staticText = "you may cast this card from your graveyard by " + this.additionalCosts.getText()
                    + " in addition to paying its other costs";
        }
    }

    private MayCastFromGraveyardEffect(final MayCastFromGraveyardEffect effect) {
        super(effect);
        this.additionalCosts = effect.additionalCosts != null ? effect.additionalCosts.copy() : null;
    }

    @Override
    public boolean apply(Game game, Ability source) {
        return true;
    }

    @Override
    public MayCastFromGraveyardEffect copy() {
        return new MayCastFromGraveyardEffect(this);
    }

    @Override
    public boolean applies(UUID objectId, Ability source, UUID affectedControllerId, Game game) {
        if (!objectId.equals(source.getSourceId()) || !source.isControlledBy(affectedControllerId)
                || game.getState().getZone(source.getSourceId()) != Zone.GRAVEYARD) {
            return false;
        }
        if (this.additionalCosts == null) {
            return true;
        }
        Card card = game.getCard(objectId);
        SpellAbility spellAbility = card != null ? card.getSpellAbility() : null;
        Player player = game.getPlayer(affectedControllerId);
        if (spellAbility == null || player == null) {
            return false;
        }
        Costs<Cost> costs = spellAbility.getCosts().copy();
        costs.addAll(this.additionalCosts);
        player.setCastSourceIdWithAlternateCosts(objectId, spellAbility.getManaCosts().copy(), costs,
                source.getIdentifier());
        return true;
    }
}
