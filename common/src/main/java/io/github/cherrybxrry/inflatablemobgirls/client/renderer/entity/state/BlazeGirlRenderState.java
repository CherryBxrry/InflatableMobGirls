package io.github.cherrybxrry.inflatablemobgirls.client.renderer.entity.state;

import io.github.cherrybxrry.inflatablemobgirls.Constants;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;

public class BlazeGirlRenderState extends HoldingInflatableMobGirlRenderState {
    private static final Identifier DEFAULT_TEXTURE = Constants.id("textures/entity/blaze_girl/blaze_girl.png");

    public final AnimationState idleFloat0Animation = new AnimationState();
    public final AnimationState idleFloat1Animation = new AnimationState();
    public final AnimationState idleFloat2Animation = new AnimationState();

    public final AnimationState idleStand0Animation = new AnimationState();
    public final AnimationState idleStand1Animation = new AnimationState();
    public final AnimationState idleStand2Animation = new AnimationState();

    public final AnimationState sit0Animation = new AnimationState();
    public final AnimationState sit1Animation = new AnimationState();
    public final AnimationState sit2Animation = new AnimationState();

    public final AnimationState inflate1Animation = new AnimationState();
    public final AnimationState inflate2Animation = new AnimationState();

    public final AnimationState sitInflate1Animation = new AnimationState();
    public final AnimationState sitInflate2Animation = new AnimationState();

    public final AnimationState meleeAttackAnimation = new AnimationState();
    public final AnimationState meleeAttackFloatingAnimation = new AnimationState();
    public final AnimationState rangedAttackAnimation = new AnimationState();

    public final AnimationState blink0Animation = new AnimationState();
    public final AnimationState blink1Animation = new AnimationState();
    public final AnimationState blink2Animation = new AnimationState();

    public boolean isFloating = false;
    public Identifier texture = DEFAULT_TEXTURE;
}
