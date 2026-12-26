package mage.abilities.dynamicvalue.common;

import mage.MageObject;
import mage.abilities.Ability;
import mage.abilities.dynamicvalue.DynamicValue;
import mage.abilities.effects.Effect;
import mage.abilities.hint.Hint;
import mage.abilities.hint.ValueHint;
import mage.filter.FilterCard;
import mage.filter.StaticFilters;
import mage.game.Game;
import mage.players.Player;

public class GreatestManaValueInGraveyard implements DynamicValue {

    private final FilterCard filter;

    public GreatestManaValueInGraveyard() {
        this(StaticFilters.FILTER_CARD_CARDS);
    }

    public GreatestManaValueInGraveyard(FilterCard filter) {
        this.filter = filter;
    }

    protected GreatestManaValueInGraveyard(final GreatestManaValueInGraveyard dynamicValue) {
        this.filter = dynamicValue.filter;
    }

    @Override
    public int calculate(Game game, Ability sourceAbility, Effect effect) {
        Player player = game.getPlayer(sourceAbility.getControllerId());
        if (player == null) {
            return 0;
        }
        return player.getGraveyard()
                .getCards(filter, sourceAbility.getControllerId(), sourceAbility, game)
                .stream()
                .mapToInt(MageObject::getManaValue)
                .max()
                .orElse(0);
    }

    @Override
    public GreatestManaValueInGraveyard copy() {
        return new GreatestManaValueInGraveyard(this);
    }

    @Override
    public String getMessage() {
        return "the greatest mana value among " + filter.getMessage() + " in your graveyard";
    }

    @Override
    public String toString() {
        return "X";
    }

    public Hint getHint() {
        return new ValueHint("Greatest mana value among " + filter.getMessage() + " in your graveyard", this);
    }
}
