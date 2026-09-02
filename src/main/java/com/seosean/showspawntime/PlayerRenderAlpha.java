package com.seosean.showspawntime;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.Map;
import java.util.WeakHashMap;

public final class PlayerRenderAlpha {
    private static final ThreadLocal<Deque<Float>> SCOPES = ThreadLocal.withInitial(ArrayDeque::new);
    private static final Map<int[], Float> ITEM_ALPHAS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<EntityRenderState, Float> FIRE_ALPHAS = Collections.synchronizedMap(new WeakHashMap<>());

    private PlayerRenderAlpha() {
    }

    public static float fromState(EntityRenderState state) {
        return state instanceof AvatarRenderState
                ? clamp(((PlayerRenderStateAlpha) state).showspawntime$getAlpha())
                : 1.0F;
    }

    public static float clamp(float alpha) {
        return Float.isNaN(alpha) ? 1.0F : Math.clamp(alpha, 0.0F, 1.0F);
    }

    public static boolean fullyHidden(EntityRenderState state) {
        return fromState(state) <= 0.0F;
    }

    public static Scope push(float alpha) {
        Deque<Float> scopes = SCOPES.get();
        scopes.push(clamp(alpha));
        return new Scope(scopes);
    }

    public static float current() {
        Deque<Float> scopes = SCOPES.get();
        return scopes.isEmpty() ? 1.0F : scopes.peek();
    }

    public static boolean active() {
        return current() < 1.0F;
    }

    public static int multiplyAlpha(int originalAlpha, float alpha) {
        return Math.round(originalAlpha * clamp(alpha));
    }

    public static int multiplyArgbAlpha(int color, float alpha) {
        int multipliedAlpha = multiplyAlpha(color >>> 24, alpha);
        return color & 0x00FFFFFF | multipliedAlpha << 24;
    }

    public static int[] captureItemAlpha(int[] colors, float alpha) {
        if (colors == null) {
            return null;
        }
        int[] copy = colors.clone();
        ITEM_ALPHAS.put(copy, clamp(alpha));
        return copy;
    }

    public static float itemAlpha(int[] colors) {
        if (colors == null) {
            return current();
        }
        Float captured = ITEM_ALPHAS.get(colors);
        return captured != null ? captured : current();
    }

    public static void captureFireAlpha(EntityRenderState state, float alpha) {
        FIRE_ALPHAS.put(state, clamp(alpha));
    }

    public static float fireAlpha(EntityRenderState state) {
        return FIRE_ALPHAS.getOrDefault(state, 1.0F);
    }

    public static final class Scope implements AutoCloseable {
        private final Deque<Float> scopes;
        private boolean closed;

        private Scope(Deque<Float> scopes) {
            this.scopes = scopes;
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            scopes.pop();
            closed = true;
            if (scopes.isEmpty()) {
                SCOPES.remove();
            }
        }
    }
}
