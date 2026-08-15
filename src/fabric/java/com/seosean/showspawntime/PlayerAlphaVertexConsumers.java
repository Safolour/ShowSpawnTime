package com.seosean.showspawntime;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;

import java.util.function.UnaryOperator;

public final class PlayerAlphaVertexConsumers {
    private PlayerAlphaVertexConsumers() {
    }

    public static VertexConsumerProvider wrap(VertexConsumerProvider delegate, float alpha) {
        return wrap(delegate, alpha, UnaryOperator.identity());
    }

    public static VertexConsumerProvider wrap(VertexConsumerProvider delegate, float alpha,
                                              UnaryOperator<RenderLayer> layerMapper) {
        float clampedAlpha = PlayerRenderAlpha.clamp(alpha);
        if (clampedAlpha >= 1.0F) {
            return delegate;
        }
        return layer -> new AlphaVertexConsumer(
                delegate.getBuffer(layerMapper.apply(layer)), clampedAlpha);
    }

    public static VertexConsumer wrap(VertexConsumer delegate, float alpha) {
        float clampedAlpha = PlayerRenderAlpha.clamp(alpha);
        return clampedAlpha >= 1.0F ? delegate : new AlphaVertexConsumer(delegate, clampedAlpha);
    }

    private static final class AlphaVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final float alpha;

        private AlphaVertexConsumer(VertexConsumer delegate, float alpha) {
            this.delegate = delegate;
            this.alpha = alpha;
        }

        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int originalAlpha) {
            delegate.color(red, green, blue, PlayerRenderAlpha.multiplyAlpha(originalAlpha, alpha));
            return this;
        }

        @Override
        public VertexConsumer color(int color) {
            delegate.color(PlayerRenderAlpha.multiplyArgbAlpha(color, alpha));
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            delegate.texture(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            delegate.overlay(u, v);
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            delegate.light(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }

        public VertexConsumer lineWidth(float width) {
            try {
                delegate.getClass().getMethod("lineWidth", float.class).invoke(delegate, width);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException(exception);
            }
            return this;
        }
    }
}
