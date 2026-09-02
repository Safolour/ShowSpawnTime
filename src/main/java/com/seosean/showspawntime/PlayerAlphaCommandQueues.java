package com.seosean.showspawntime;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;

public final class PlayerAlphaCommandQueues {
    private PlayerAlphaCommandQueues() {
    }

    public static SubmitNodeCollector wrap(SubmitNodeCollector delegate, float alpha) {
        float clampedAlpha = PlayerRenderAlpha.clamp(alpha);
        return clampedAlpha >= 1.0F ? delegate
                : (SubmitNodeCollector) proxy(delegate, clampedAlpha, true);
    }

    private static Object proxy(Object delegate, float alpha, boolean ordered) {
        Class<?> type = ordered ? SubmitNodeCollector.class : OrderedSubmitNodeCollector.class;
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, args) -> invoke(proxy, delegate, alpha, method, args));
    }

    private static Object invoke(Object proxy, Object delegate, float alpha, Method method, Object[] args)
            throws Throwable {
        if (args != null) {
            switch (method.getName()) {
                case "order" -> {
                    Object result = call(proxy, delegate, method, args);
                    return proxy(result, alpha, false);
                }
                case "submitModel" -> {
                    if (submitDefaultModel(proxy, method, args)) {
                        return null;
                    }
                    if (!method.isDefault()) {
                        applyModelAlpha(args, 3, alpha);
                    }
                }
                case "submitModelPart" -> {
                    if (!method.isDefault()) {
                        applyModelAlpha(args, 2, alpha);
                    }
                }
                case "submitItem" -> {
                    if (args.length > 5 && args[5] instanceof int[] colors) {
                        args[5] = PlayerRenderAlpha.captureItemAlpha(colors, alpha);
                    }
                    if (args.length > 6 && args[6] instanceof List<?> quads) {
                        args[6] = ModernPlayerAlphaRenderLayer.translucentItemQuads(quads);
                    }
                    if (args.length > 7 && args[7] instanceof RenderType renderType) {
                        args[7] = ModernPlayerAlphaRenderLayer.translucent(renderType);
                    }
                }
                case "submitCustomGeometry" -> {
                    if (args.length >= 3 && args[1] instanceof RenderType renderType) {
                        args[1] = ModernPlayerAlphaRenderLayer.translucent(renderType);
                    }
                }
            }
        }
        return call(proxy, delegate, method, args);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static boolean submitDefaultModel(Object proxy, Method method, Object[] args) {
        if (!method.isDefault() || args.length != 8) {
            return false;
        }
        RenderType layer = switch (args[3]) {
            case RenderType renderType -> renderType;
            case Identifier texture when args[0] instanceof Model<?> model -> model.renderType(texture);
            default -> null;
        };
        if (layer == null || !(args[0] instanceof Model model)) {
            return false;
        }
        OrderedSubmitNodeCollector collector = (OrderedSubmitNodeCollector) proxy;
        collector.submitModel(
                model,
                args[1],
                (PoseStack) args[2],
                layer,
                (int) args[4],
                (int) args[5],
                -1,
                null,
                (int) args[6],
                (ModelFeatureRenderer.CrumblingOverlay) args[7]);
        return true;
    }

    private static void applyModelAlpha(Object[] args, int renderTypeIndex, float alpha) {
        if (args.length > renderTypeIndex && args[renderTypeIndex] instanceof RenderType renderType) {
            args[renderTypeIndex] = ModernPlayerAlphaRenderLayer.translucent(renderType);
        }
        if (args.length > 6 && args[6] instanceof Integer color) {
            args[6] = PlayerRenderAlpha.multiplyArgbAlpha(color, alpha);
        }
    }

    private static Object call(Object proxy, Object delegate, Method method, Object[] args) throws Throwable {
        try {
            if (method.isDefault()) {
                return InvocationHandler.invokeDefault(proxy, method, args == null ? new Object[0] : args);
            }
            return method.invoke(delegate, args);
        } catch (InvocationTargetException exception) {
            throw exception.getCause();
        }
    }
}
