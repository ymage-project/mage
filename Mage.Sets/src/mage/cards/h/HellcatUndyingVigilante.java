package mage.cards.h;

import java.util.List;
import java.util.UUID;
import mage.MageInt;
import mage.abilities.Ability;
import mage.abilities.common.DiesSourceTriggeredAbility;
import mage.abilities.effects.OneShotEffect;
import mage.abilities.effects.common.ReturnToBattlefieldUnderOwnerControlWithCounterTargetEffect;
import mage.abilities.effects.common.continuous.GainAbilityTargetEffect;
import mage.abilities.effects.common.continuous.LoseAllAbilitiesTargetEffect;
import mage.abilities.keyword.HasteAbility;
import mage.cards.CardImpl;
import mage.cards.CardSetInfo;
import mage.constants.CardType;
import mage.constants.Duration;
import mage.constants.Outcome;
import mage.constants.SetTargetPointer;
import mage.constants.SubType;
import mage.constants.SuperType;
import mage.counters.CounterType;
import mage.game.Game;
import mage.game.permanent.Permanent;
import mage.target.targetpointer.FixedTarget;
import mage.util.CardUtil;

/**
 *
 * @author nandmp, JayDi85
 */
public final class HellcatUndyingVigilante extends CardImpl {

    public HellcatUndyingVigilante(UUID ownerId, CardSetInfo setInfo) {
        super(ownerId, setInfo, new CardType[]{CardType.CREATURE}, "{G}{G}");

        this.supertype.add(SuperType.LEGENDARY);
        this.subtype.add(SubType.HUMAN);
        this.subtype.add(SubType.HERO);
        this.power = new MageInt(2);
        this.toughness = new MageInt(2);

        // Haste
        this.addAbility(HasteAbility.getInstance());

        // When Hellcat dies, return her to the battlefield under her owner's control with a +1/+1 counter on her. She loses all abilities and gains haste.
        this.addAbility(new DiesSourceTriggeredAbility(
                new HellcatUndyingVigilanteReturnEffect(), false, SetTargetPointer.CARD
        ));
    }

    private HellcatUndyingVigilante(final HellcatUndyingVigilante card) {
        super(card);
    }

    @Override
    public HellcatUndyingVigilante copy() {
        return new HellcatUndyingVigilante(this);
    }
}

class HellcatUndyingVigilanteReturnEffect extends OneShotEffect {

    HellcatUndyingVigilanteReturnEffect() {
        super(Outcome.PutCreatureInPlay);
        staticText = "return her to the battlefield under her owner's control with a +1/+1 counter on her. "
                + "She loses all abilities and gains haste";
    }

    private HellcatUndyingVigilanteReturnEffect(final HellcatUndyingVigilanteReturnEffect effect) {
        super(effect);
    }

    @Override
    public HellcatUndyingVigilanteReturnEffect copy() {
        return new HellcatUndyingVigilanteReturnEffect(this);
    }

    @Override
    public boolean apply(Game game, Ability source) {
        List<UUID> targets = getTargetPointer().getTargets(game, source);
        if (targets.isEmpty()) {
            return false;
        }
        OneShotEffect returnEffect = new ReturnToBattlefieldUnderOwnerControlWithCounterTargetEffect(
                CounterType.P1P1.createInstance()
        );
        returnEffect.setTargetPointer(getTargetPointer().copy());
        returnEffect.apply(game, source);
        game.processAction();
        for (UUID cardId : targets) {
            Permanent permanent = CardUtil.getPermanentFromCardPutToBattlefield(game.getCard(cardId), game);
            if (permanent != null) {
                FixedTarget fixedTarget = new FixedTarget(permanent, game);
                game.addEffect(new LoseAllAbilitiesTargetEffect(Duration.Custom)
                        .setTargetPointer(fixedTarget), source);
                game.addEffect(new GainAbilityTargetEffect(HasteAbility.getInstance(), Duration.Custom)
                        .setTargetPointer(fixedTarget), source);
            }
        }
        return true;
    }
}
