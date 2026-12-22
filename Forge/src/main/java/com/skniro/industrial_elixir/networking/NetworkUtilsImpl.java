package com.skniro.industrial_elixir.networking;

import com.skniro.industrial_elixir.block.entity.machine.MetalFormerBlockEntity;
import com.skniro.industrial_elixir.item.init.JetpackHelper;
import com.skniro.industrial_elixir.item.init.QuantumSuitItem;
import com.skniro.industrial_elixir.networking.packet.BoostJumpC2SPayload;
import com.skniro.industrial_elixir.networking.packet.JetpackInputC2SPayload;
import com.skniro.industrial_elixir.networking.packet.MetalFormerStateC2SPayload;
import com.skniro.industrial_elixir.networking.packet.ToggleHoverC2SPayload;
import com.skniro.industrial_elixir.networking.packet.ToggleNightVisionC2SPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.network.CustomPayloadEvent;

public class NetworkUtilsImpl {

    public static void handleMetalFormerState(MetalFormerStateC2SPayload payload, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) return;
        ServerLevel world = player.level();
        if (!world.isLoaded(payload.pos())) {
            return;
        }

        BlockEntity be = world.getBlockEntity(payload.pos());
        if (be instanceof MetalFormerBlockEntity machine) {
            MetalFormerBlockEntity.MetalFormerState[] states = MetalFormerBlockEntity.MetalFormerState.values();
            int stateIndex = payload.state();
            if (stateIndex >= 0 && stateIndex < states.length) {
                machine.setState(states[stateIndex]);
            }
        }
    }

    public static void handleToggleNightVision(ToggleNightVisionC2SPayload payload, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) return;
        QuantumSuitItem.toggleNightVision(player.getUUID());
    }

    public static void handleBoostJump(BoostJumpC2SPayload payload, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) return;
        QuantumSuitItem.performBoostJump(player);
    }

    public static void handleToggleHover(ToggleHoverC2SPayload payload, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) return;
        JetpackHelper.toggleHover(player.getUUID());
    }

    public static void handleJetpackInput(JetpackInputC2SPayload payload, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) return;
        JetpackHelper.updateInput(
                player.getUUID(),
                payload.jumpHeld(),
                payload.forwardHeld(),
                payload.strafe()
        );
    }
}
