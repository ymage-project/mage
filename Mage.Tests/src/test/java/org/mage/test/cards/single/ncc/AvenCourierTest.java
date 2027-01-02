package org.mage.test.cards.single.ncc;

import mage.constants.PhaseStep;
import mage.constants.Zone;
import mage.counters.CounterType;
import org.junit.Test;
import org.mage.test.player.TestPlayer;
import org.mage.test.serverside.base.CardTestPlayerBase;

/**
 * @author JayDi85
 */
public class AvenCourierTest extends CardTestPlayerBase {

    @Test
    public void test_Attack_ChooseBetweenTwoCounters() {
        // Aven Courier ruling:
        // You choose the target permanent to put a counter on as you put the triggered ability of Aven Courier on the
        // stack. You choose the kind of counter from a permanent as that ability resolves.
        // (2022-04-29)

        // Flying
        // Whenever this creature attacks, choose a counter on a permanent you control. Put a counter of that kind on
        // target permanent you control if it doesn't have a counter of that kind on it.
        addCard(Zone.BATTLEFIELD, playerA, "Aven Courier"); // 1/1 flying
        //
        // Put a shield counter on target creature. Scry 1.
        addCard(Zone.HAND, playerA, "Boon of Safety"); // {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 1);
        // Put a +1/+1 counter on target creature you control. Untap that creature.
        addCard(Zone.HAND, playerA, "Stony Strength"); // {G}
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 1);
        //
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears"); // 2/2, receives both counters
        addCard(Zone.BATTLEFIELD, playerA, "Silvercoat Lion"); // 2/2, target of Aven Courier trigger

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Boon of Safety", "Grizzly Bears", true);
        addTarget(playerA, TestPlayer.TARGET_SKIP); // keep top card on scry 1
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Stony Strength", "Grizzly Bears", true);

        attack(1, playerA, "Aven Courier");
        addTarget(playerA, "Silvercoat Lion"); // target permanent for Aven Courier trigger
        setChoice(playerA, true); // choose +1/+1 counter (first option) over shield counter

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Silvercoat Lion", CounterType.P1P1, 1);
        assertCounterCount(playerA, "Silvercoat Lion", CounterType.SHIELD, 0);
        assertPowerToughness(playerA, "Silvercoat Lion", 2 + 1, 2 + 1);
        assertLife(playerB, 20 - 1);
    }

    @Test
    public void test_Attack_ChooseSecondCounter() {
        // Flying
        // Whenever this creature attacks, choose a counter on a permanent you control. Put a counter of that kind on
        // target permanent you control if it doesn't have a counter of that kind on it.
        addCard(Zone.BATTLEFIELD, playerA, "Aven Courier"); // 1/1 flying
        //
        // Put a shield counter on target creature. Scry 1.
        addCard(Zone.HAND, playerA, "Boon of Safety"); // {W}
        addCard(Zone.BATTLEFIELD, playerA, "Plains", 1);
        // Put a +1/+1 counter on target creature you control. Untap that creature.
        addCard(Zone.HAND, playerA, "Stony Strength"); // {G}
        addCard(Zone.BATTLEFIELD, playerA, "Forest", 1);
        //
        addCard(Zone.BATTLEFIELD, playerA, "Grizzly Bears"); // 2/2, receives both counters
        addCard(Zone.BATTLEFIELD, playerA, "Silvercoat Lion"); // 2/2, target of Aven Courier trigger

        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Boon of Safety", "Grizzly Bears", true);
        addTarget(playerA, TestPlayer.TARGET_SKIP); // keep top card on scry 1
        castSpell(1, PhaseStep.PRECOMBAT_MAIN, playerA, "Stony Strength", "Grizzly Bears", true);

        attack(1, playerA, "Aven Courier");
        addTarget(playerA, "Silvercoat Lion"); // target permanent for Aven Courier trigger
        setChoice(playerA, false); // choose shield counter (second option) over +1/+1 counter

        setStrictChooseMode(true);
        setStopAt(1, PhaseStep.END_TURN);
        execute();

        assertCounterCount(playerA, "Silvercoat Lion", CounterType.P1P1, 0);
        assertCounterCount(playerA, "Silvercoat Lion", CounterType.SHIELD, 1);
        assertPowerToughness(playerA, "Silvercoat Lion", 2, 2);
        assertLife(playerB, 20 - 1);
    }
}
