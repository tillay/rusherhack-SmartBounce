package org.tilley;

import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;

public class SmartBoostModule extends ToggleableModule {

    private final ToggleableModule rusherElytraFly = (ToggleableModule) RusherHackAPI.getModuleManager().getFeature("ElytraFly").get();
    private final ToggleableModule rusherRotationLock = (ToggleableModule) RusherHackAPI.getModuleManager().getFeature("RotationLock").get();
    private final BooleanSetting rusherElytraFlyBoost = (BooleanSetting) rusherElytraFly.getSetting("Bounce Settings").getSubSetting("Boost");

    public SmartBoostModule() {
        super("SmartBoost","Automatically toggle the Boost option of Ebounce to optimize for travel", ModuleCategory.MOVEMENT);
    }

    @Override
    public void onEnable() {
        if (rusherElytraFlyBoost == null) {
            ChatUtils.print("This module requires RusherHack Plus");
            this.setToggled(false);
        }
    }

    @Override
    public void onDisable() {
        this.setToggled(false);
    }

    @Subscribe
    private void onUpdate(EventUpdate event) {
        if (rusherElytraFly.isToggled()) {
            assert mc.player != null;
            assert mc.level != null;

            double XOffset = Math.round((mc.player.position().x - (long) mc.player.position().x) * 100.0) / 100.0;
            double ZOffset = Math.round((mc.player.position().z - (long) mc.player.position().z) * 100.0) / 100.0;

            boolean isBoostinTime = ((ZOffset == 0.3 || ZOffset == 0.7 || XOffset == 0.3 || XOffset == 0.7) && rusherRotationLock.isToggled());

            if (rusherElytraFlyBoost != null) {
                if (isBoostinTime != rusherElytraFlyBoost.getValue()) rusherElytraFlyBoost.setValue(isBoostinTime);
            }
        }
    }
}
