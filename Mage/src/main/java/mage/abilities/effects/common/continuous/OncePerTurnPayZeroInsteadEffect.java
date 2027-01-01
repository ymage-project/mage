package mage.abilities.effects.common.continuous;

import mage.abilities.Ability;
import mage.abilities.condition.Condition;
import mage.abilities.costs.AlternativeCostSourceAbility;
import mage.abilities.costs.mana.ManaCostsImpl;
import mage.abilities.effects.ContinuousEffectImpl;
import mage.constants.Duration;
import mage.constants.Layer;
import mage.constants.Outcome;
import mage.constants.SubLayer;
import mage.filter.FilterCard;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.players.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class OncePerTurnPayZeroInsteadEffect extends ContinuousEffectImpl {

    private final Condition condition;
    private final FilterCard filter;
    private final Map<UUID, OncePerTurnAlternativeCost> alternativeCosts = new HashMap<>();

    public OncePerTurnPayZeroInsteadEffect(Condition condition, FilterCard filter) {
        super(Duration.WhileOnBattlefield, Outcome.Benefit);
        this.condition = condition;
        this.filter = filter;
        this.staticText = "Once each turn, you may pay {0} rather than pay the mana cost for a "
                + (filter == null ? "" : filter.getMessage() + " ")
                + condition + ".";
    }

    protected OncePerTurnPayZeroInsteadEffect(final OncePerTurnPayZeroInsteadEffect effect) {
        super(effect);
        this.condition = effect.condition;
        this.filter = effect.filter;
        this.alternativeCosts.putAll(effect.alternativeCosts);
    }

    @Override
    public OncePerTurnPayZeroInsteadEffect copy() {
        return new OncePerTurnPayZeroInsteadEffect(this);
    }

    @Override
    public boolean apply(Layer layer, SubLayer sublayer, Ability source, Game game) {
        Player controller = game.getPlayer(source.getControllerId());
        Permanent sourcePermanent = game.getPermanent(source.getSourceId());
        if (controller == null || sourcePermanent == null) {
            return false;
        }
        String key = sourcePermanent.getId().toString()
                + sourcePermanent.getZoneChangeCounter(game)
                + sourcePermanent.getTurnsOnBattlefield();
        if (game.getState().getValue(key) == null) {
            OncePerTurnAlternativeCost alternateCostAbility = this.alternativeCosts.computeIfAbsent(
                    source.getSourceId(),
                    id -> new OncePerTurnAlternativeCost(this.condition, this.filter, key)
            );
            alternateCostAbility.setSourceId(source.getSourceId());
            if (!controller.getAlternativeSourceCosts().contains(alternateCostAbility)) {
                controller.getAlternativeSourceCosts().add(alternateCostAbility);
            }
        }
        return true;
    }

    @Override
    public boolean apply(Game game, Ability source) {
        return false;
    }

    @Override
    public boolean hasLayer(Layer layer) {
        return layer == Layer.RulesEffects;
    }
}

class OncePerTurnAlternativeCost extends AlternativeCostSourceAbility {

    private final String key;

    OncePerTurnAlternativeCost(Condition condition, FilterCard filter, String key) {
        super(new ManaCostsImpl<>("{0}"), condition, null, filter, true);
        this.key = key;
    }

    private OncePerTurnAlternativeCost(final OncePerTurnAlternativeCost ability) {
        super(ability);
        this.key = ability.key;
    }

    @Override
    public OncePerTurnAlternativeCost copy() {
        return new OncePerTurnAlternativeCost(this);
    }

    @Override
    public boolean activateAlternativeCosts(Ability ability, Game game) {
        if (!super.activateAlternativeCosts(ability, game)) {
            return false;
        }
        game.getState().setValue(this.key, true);
        return true;
    }
}
