package com.skniro.industrial_elixir.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import com.skniro.industrial_elixir.IndustrialElixir;
import com.skniro.industrial_elixir.api.Helper;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = IndustrialElixir.MOD_ID, value = Dist.CLIENT)
public class ModKeyMappings {
    public static final KeyMapping.Category INDUSTRIAL_ELIXIR = KeyMapping.Category.register(Helper.id("industrial_elixir.keybinds"));
    public static final KeyMapping Mode_Switch_Keybind = new KeyMapping("key.industrial_elixir.mode_switch_key", InputConstants.Type.KEYBOARD, InputConstants.KEY_M, INDUSTRIAL_ELIXIR);
    public static final KeyMapping ALT_Keybind = new KeyMapping("key.industrial_elixir.alt_key", InputConstants.Type.KEYBOARD, InputConstants.KEY_LALT, INDUSTRIAL_ELIXIR);
    public static final KeyMapping Boost_Keybind  = new KeyMapping("key.industrial_elixir.boost_key", InputConstants.Type.KEYBOARD, InputConstants.KEY_LCONTROL, INDUSTRIAL_ELIXIR);

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(Mode_Switch_Keybind);
        event.register(ALT_Keybind);
        event.register(Boost_Keybind);
    }
}