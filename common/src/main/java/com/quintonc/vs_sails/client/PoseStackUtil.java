package com.quintonc.vs_sails.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Quaternion;

public final class PoseStackUtil {
    private PoseStackUtil() {
    }

    /**
     * Minecraft only has PoseStack#rotateAround from 1.19.4 on.
     */
    public static void rotateAround(PoseStack poseStack, Quaternion rotation, float x, float y, float z) {
        poseStack.translate(x, y, z);
        poseStack.mulPose(rotation);
        poseStack.translate(-x, -y, -z);
    }
}
