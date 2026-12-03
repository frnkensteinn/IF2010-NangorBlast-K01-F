package nangorblast.view;

import java.awt.image.BufferedImage;

public class EntityAnimationState {

    private Sprite128Renderer.Direction direction = Sprite128Renderer.Direction.DOWN;
    private Sprite128Renderer.ActionState state = Sprite128Renderer.ActionState.IDLE;
    private int frame = 0;
    private double frameTimer = 0.0;
    private double actionLockTimer = 0.0;

    private static final int TOTAL_FRAMES = 6;
    private static final double WALK_FRAME_DURATION = 0.075;
    private static final double IDLE_FRAME_DURATION = 0.22;
    private static final double PLACE_BOMB_DURATION = 0.36;
    private static final double HURT_DURATION = 0.60;

    public void update(double dt, double dx, double dy) {
        if (Math.abs(dx) > 0.05 || Math.abs(dy) > 0.05) {
            if (Math.abs(dx) >= Math.abs(dy)) {
                direction = (dx > 0)
                        ? Sprite128Renderer.Direction.RIGHT
                        : Sprite128Renderer.Direction.LEFT;
            } else {
                direction = (dy > 0)
                        ? Sprite128Renderer.Direction.DOWN
                        : Sprite128Renderer.Direction.UP;
            }
        }

        if (actionLockTimer > 0.0) {
            actionLockTimer -= dt;
            double total = (state == Sprite128Renderer.ActionState.PLACE_BOMB)
                    ? PLACE_BOMB_DURATION
                    : HURT_DURATION;
            double progress = 1.0 - Math.max(0.0, actionLockTimer / total);
            frame = Math.min(TOTAL_FRAMES - 1, (int) (progress * TOTAL_FRAMES));
            if (actionLockTimer <= 0.0) {
                state = Sprite128Renderer.ActionState.IDLE;
                frame = 0;
                frameTimer = 0.0;
            }
            return;
        }

        boolean moving = Math.abs(dx) > 0.05 || Math.abs(dy) > 0.05;
        Sprite128Renderer.ActionState targetState = moving
                ? Sprite128Renderer.ActionState.WALK
                : Sprite128Renderer.ActionState.IDLE;

        if (targetState != state) {
            state = targetState;
            frame = 0;
            frameTimer = 0.0;
        }

        double frameDuration = (state == Sprite128Renderer.ActionState.WALK)
                ? WALK_FRAME_DURATION
                : IDLE_FRAME_DURATION;

        frameTimer += dt;
        while (frameTimer >= frameDuration) {
            frameTimer -= frameDuration;
            frame = (frame + 1) % TOTAL_FRAMES;
        }
    }

    public void triggerPlaceBomb() {
        state = Sprite128Renderer.ActionState.PLACE_BOMB;
        actionLockTimer = PLACE_BOMB_DURATION;
        frame = 0;
        frameTimer = 0.0;
    }

    public void triggerHurt() {
        state = Sprite128Renderer.ActionState.HURT;
        actionLockTimer = HURT_DURATION;
        frame = 0;
        frameTimer = 0.0;
    }

    public void setDirection(Sprite128Renderer.Direction dir) {
        if (dir != null) {
            this.direction = dir;
        }
    }

    public Sprite128Renderer.Direction getDirection() {
        return direction;
    }

    public Sprite128Renderer.ActionState getState() {
        return state;
    }

    public BufferedImage getSprite(Sprite128Renderer.CharacterType type) {
        return Sprite128Renderer.getCharacterSprite(type, direction, state, frame);
    }
}