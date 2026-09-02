package com.seosean.showspawntime;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class PlayerAlphaVertexConsumers {
    private PlayerAlphaVertexConsumers() {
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
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int originalAlpha) {
            delegate.setColor(red, green, blue, PlayerRenderAlpha.multiplyAlpha(originalAlpha, alpha));
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            delegate.setColor(PlayerRenderAlpha.multiplyArgbAlpha(color, alpha));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            delegate.setLineWidth(width);
            return this;
        }
    }
}
