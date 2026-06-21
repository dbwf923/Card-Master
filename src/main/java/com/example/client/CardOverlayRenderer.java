package com.example.client;

import com.example.CardMaster;
import com.example.component.ModComponents.CardType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;

/**
 * 客户端渲染类 - 实现类似不死图腾的屏幕中央显示效果
 */
public class CardOverlayRenderer implements HudRenderCallback {

    private static int displayTicks = 0;
    private static CardType displayedCard = CardType.NONE;
    private static final int TOTAL_DURATION = 80; // 4秒 = 80 ticks
    private static final int FADE_IN_DURATION = 20; // 淡入1秒 = 20 ticks
    private static final int FULL_DISPLAY_DURATION = 40; // 完全显现2秒 = 40 ticks
    private static final int FADE_OUT_DURATION = 20; // 淡出1秒 = 20 ticks

    private static final Identifier BACK_TEXTURE = Identifier.of(CardMaster.MOD_ID, "textures/item/back.png");
    private static final Identifier DIAMONDS_TEXTURE = Identifier.of(CardMaster.MOD_ID, "textures/item/diamonds.png");
    private static final Identifier HEARTS_TEXTURE = Identifier.of(CardMaster.MOD_ID, "textures/item/hearts.png");
    private static final Identifier PLUM_BLOSSOM_TEXTURE = Identifier.of(CardMaster.MOD_ID, "textures/item/plum_blossom.png");
    private static final Identifier SPADES_TEXTURE = Identifier.of(CardMaster.MOD_ID, "textures/item/spades.png");

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (displayTicks > 0) {
            // 渲染卡牌图标在屏幕中央
            renderCardInCenter(context, displayedCard);
            displayTicks--;
        }
    }

    /**
     * 在屏幕中央渲染卡牌图标
     */
    private void renderCardInCenter(DrawContext context, CardType cardType) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }

        // 获取屏幕尺寸
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        // 使用固定的绝对大小（128像素）
        int iconSize = 128;

        // 计算中心位置
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;

        // 获取对应的纹理
        Identifier texture = getTextureForCardType(cardType);

        // 计算淡入淡出的透明度
        int alpha = calculateAlpha();

        // 计算旋转角度（只在淡入阶段旋转）
        float rotationAngle = calculateRotation();

        // 设置透明度
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alpha / 255.0f);

        // 应用旋转变换
        if (rotationAngle != 0) {
            // 保存当前矩阵状态
            context.getMatrices().push();

            // 移动到中心点
            context.getMatrices().translate(centerX, centerY, 0);

            // 旋转（绕Z轴旋转，即屏幕平面旋转）
            // 将角度转换为弧度
            float radians = rotationAngle * (float) Math.PI / 180.0f;
            Quaternionf rotation = new Quaternionf().rotateZ(radians);
            context.getMatrices().multiply(rotation);

            // 移动回去（因为旋转是围绕中心点进行的）
            context.getMatrices().translate(-iconSize / 2, -iconSize / 2, 0);

            // 渲染图标
            context.drawTexture(texture, 0, 0, 0, 0, iconSize, iconSize, iconSize, iconSize);

            // 恢复矩阵状态
            context.getMatrices().pop();
        } else {
            // 不旋转时直接渲染
            int x = centerX - iconSize / 2;
            int y = centerY - iconSize / 2;
            context.drawTexture(texture, x, y, 0, 0, iconSize, iconSize, iconSize, iconSize);
        }

        // 恢复渲染状态
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.disableBlend();
    }

    /**
     * 计算淡入淡出的透明度
     */
    private int calculateAlpha() {
        int remainingTicks = displayTicks;

        // 淡入阶段（前20 ticks）
        if (remainingTicks > TOTAL_DURATION - FADE_IN_DURATION) {
            // 从0逐渐增加到255
            int fadeInProgress = TOTAL_DURATION - remainingTicks;
            return (fadeInProgress * 255) / FADE_IN_DURATION;
        }
        // 完全显现阶段（中间40 ticks）
        else if (remainingTicks > FADE_OUT_DURATION) {
            // 保持255
            return 255;
        }
        // 淡出阶段（后20 ticks）
        else {
            // 从255逐渐减少到0
            return (remainingTicks * 255) / FADE_OUT_DURATION;
        }
    }

    /**
     * 计算旋转角度（只在淡入阶段旋转）
     */
    private float calculateRotation() {
        int remainingTicks = displayTicks;

        // 只在淡入阶段旋转
        if (remainingTicks > TOTAL_DURATION - FADE_IN_DURATION) {
            int fadeInProgress = TOTAL_DURATION - remainingTicks;
            // 在1秒内旋转360度（一圈）
            return (fadeInProgress * 360.0f) / FADE_IN_DURATION;
        }

        return 0;
    }

    /**
     * 根据卡牌类型获取纹理
     */
    private Identifier getTextureForCardType(CardType cardType) {
        switch (cardType) {
            case DIAMONDS:
                return DIAMONDS_TEXTURE;
            case HEARTS:
                return HEARTS_TEXTURE;
            case PLUM_BLOSSOM:
                return PLUM_BLOSSOM_TEXTURE;
            case SPADES:
                return SPADES_TEXTURE;
            default:
                return BACK_TEXTURE;
        }
    }

    /**
     * 触发显示卡牌效果
     */
    public static void triggerDisplay(CardType cardType) {
        displayedCard = cardType;
        displayTicks = TOTAL_DURATION; // 4秒 = 80 ticks
    }

    /**
     * 注册渲染回调
     */
    public static void register() {
        HudRenderCallback.EVENT.register(new CardOverlayRenderer());
    }
}