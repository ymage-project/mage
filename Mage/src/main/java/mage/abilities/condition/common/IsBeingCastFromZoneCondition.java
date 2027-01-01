package mage.abilities.condition.common;

import mage.MageObject;
import mage.abilities.Ability;
import mage.abilities.SpellAbility;
import mage.abilities.condition.Condition;
import mage.cards.Card;
import mage.cards.ModalDoubleFacedCardHalf;
import mage.cards.SpellOptionCard;
import mage.cards.SplitCardHalf;
import mage.constants.Zone;
import mage.game.Game;
import mage.game.stack.Spell;

import java.util.UUID;

public enum IsBeingCastFromZoneCondition implements Condition {
    HAND(Zone.HAND, true, "spell that you cast from your hand"),
    EXILE(Zone.EXILED, false, "spell you cast from exile");

    private final Zone zone;
    private final boolean mustBeOwnedByController;
    private final String text;

    IsBeingCastFromZoneCondition(Zone zone, boolean mustBeOwnedByController, String text) {
        this.zone = zone;
        this.mustBeOwnedByController = mustBeOwnedByController;
        this.text = text;
    }

    @Override
    public String toString() {
        return this.text;
    }

    @Override
    public boolean apply(Game game, Ability source) {
        if (!(source instanceof SpellAbility)) {
            return false;
        }
        MageObject object = game.getObject(source);
        if (object instanceof SplitCardHalf || object instanceof SpellOptionCard || object instanceof ModalDoubleFacedCardHalf) {
            UUID mainCardId = ((Card) object).getMainCard().getId();
            object = game.getObject(mainCardId);
        }
        if (object instanceof Spell) { // needed to check if it can be cast by alternate cost
            Spell spell = (Spell) object;
            return this.zone.equals(spell.getFromZone())
                    && (!this.mustBeOwnedByController || spell.getOwnerId().equals(source.getControllerId()));
        }
        if (object instanceof Card) { // needed for the check what's playable
            Card card = (Card) object;
            if (this.mustBeOwnedByController && !card.getOwnerId().equals(source.getControllerId())) {
                return false;
            }
            switch (this.zone) {
                case HAND:
                    return game.getPlayer(card.getOwnerId()).getHand().get(card.getId(), game) != null;
                case EXILED:
                    return game.getExile().getCard(card.getId(), game) != null;
                default:
                    return false;
            }
        }
        return false;
    }
}
