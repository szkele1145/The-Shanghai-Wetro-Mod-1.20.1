package com.xhg78999.shmetro.network;

import com.xhg78999.shmetro.gui.GuiShanghaiSign;
import com.xhg78999.shmetro.network.SHMPacketDefine;
import io.netty.buffer.Unpooled;
import java.util.Set;
import mtr.RegistryClient;
import mtr.mappings.ScreenMapper;
import mtr.mappings.UtilitiesClient;
import mtr.packet.PacketTrainDataBase;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;

public class SHMPacketTrainDataGuiClient
extends PacketTrainDataBase {
    public static void openSHMSignScreenS2C(Minecraft minecraftClient, FriendlyByteBuf packet) {
        BlockPos pos = packet.readBlockPos();
        minecraftClient.execute(() -> {
            if (!(minecraftClient.screen instanceof GuiShanghaiSign)) {
                UtilitiesClient.setScreen((Minecraft)minecraftClient, (ScreenMapper)new GuiShanghaiSign(pos));
            }
        });
    }

    public static void sendSHMSignIdsC2S(BlockPos signPos, Set<Long> selectedIds, String[] signIds) {
        FriendlyByteBuf packet = new FriendlyByteBuf(Unpooled.buffer());
        packet.writeBlockPos(signPos);
        java.util.Set<Long> ids = selectedIds == null ? java.util.Collections.emptySet() : selectedIds;
        // 与服务端上限保持一致(SHMPacketTrainDataGuiServer.MAX_SELECTED_IDS / MAX_SIGN_LENGTH):
        // 超限时截断并打 warn。服务端本来也会拒绝超限包, 这里提前拦住纯属纵深防御,
        // 好让上游调用方立刻发现自己传了错数据, 而不是静默失败。
        if (ids.size() > SHMPacketTrainDataGuiServer.MAX_SELECTED_IDS) {
            com.xhg78999.shmetro.Main.LOGGER.warn("SHM: 指示牌 selectedIds 超限, 已截断(" + ids.size() + " -> " + SHMPacketTrainDataGuiServer.MAX_SELECTED_IDS + ")");
            java.util.Set<Long> trimmed = new java.util.HashSet<Long>(SHMPacketTrainDataGuiServer.MAX_SELECTED_IDS);
            for (Long id : ids) {
                if (trimmed.size() >= SHMPacketTrainDataGuiServer.MAX_SELECTED_IDS) break;
                trimmed.add((Long) id);
            }
            ids = trimmed;
        }
        packet.writeInt(ids.size());
        ids.forEach(arg_0 -> ((FriendlyByteBuf)packet).writeLong(arg_0));
        String[] types = signIds == null ? new String[0] : signIds;
        if (types.length > SHMPacketTrainDataGuiServer.MAX_SIGN_LENGTH) {
            com.xhg78999.shmetro.Main.LOGGER.warn("SHM: 指示牌 signIds 超限, 已截断(" + types.length + " -> " + SHMPacketTrainDataGuiServer.MAX_SIGN_LENGTH + ")");
            String[] trimmed = new String[SHMPacketTrainDataGuiServer.MAX_SIGN_LENGTH];
            System.arraycopy(types, 0, trimmed, 0, trimmed.length);
            types = trimmed;
        }
        packet.writeInt(types.length);
        for (String signType : types) {
            packet.writeUtf(signType == null ? "" : signType);
        }
        RegistryClient.sendToServer((ResourceLocation)SHMPacketDefine.PACKET_SHM_SIGN_TYPES, (FriendlyByteBuf)packet);
    }
}

