package com.skniro.industrial_elixir.networking;

import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.networking.packet.BoostJumpC2SPayload;
import com.skniro.industrial_elixir.networking.packet.JetpackInputC2SPayload;
import com.skniro.industrial_elixir.networking.packet.MetalFormerStateC2SPayload;
import com.skniro.industrial_elixir.networking.packet.ToggleHoverC2SPayload;
import com.skniro.industrial_elixir.networking.packet.ToggleNightVisionC2SPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;

public class ModMessages {
    private static Channel<CustomPacketPayload> channel;

    public static void register() {
        if (channel != null) return;
        channel = ChannelBuilder.named(Identifier.fromNamespaceAndPath(IndustrialElixir.MOD_ID, "main"))
                .networkProtocolVersion(1)
                .payloadChannel()
                .play()
                .serverbound()
                .addMain(MetalFormerStateC2SPayload.TYPE, MetalFormerStateC2SPayload.CODEC, NetworkUtilsImpl::handleMetalFormerState)
                .addMain(ToggleNightVisionC2SPayload.TYPE, ToggleNightVisionC2SPayload.CODEC, NetworkUtilsImpl::handleToggleNightVision)
                .addMain(BoostJumpC2SPayload.TYPE, BoostJumpC2SPayload.CODEC, NetworkUtilsImpl::handleBoostJump)
                .addMain(ToggleHoverC2SPayload.TYPE, ToggleHoverC2SPayload.CODEC, NetworkUtilsImpl::handleToggleHover)
                .addMain(JetpackInputC2SPayload.TYPE, JetpackInputC2SPayload.CODEC, NetworkUtilsImpl::handleJetpackInput)
                .build();
    }

    public static void sendToServer(CustomPacketPayload payload) {
        if (channel != null) {
            channel.send(payload, PacketDistributor.SERVER.noArg());
        }
    }
}
