package org.tilley;
import org.rusherhack.client.api.RusherHackAPI;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.client.api.events.client.EventUpdate;

import org.rusherhack.core.event.subscribe.Subscribe;


public class SmartBounceModule extends ToggleableModule {
	private final NumberSetting<Float> jumpPitch = new NumberSetting<>("JumpPitch", 60f, 0f, 90f).incremental(1f);
	private final NumberSetting<Float> fastPitch = new NumberSetting<>("FastPitch", 75f, 0f, 90f).incremental(1f);
	private final NumberSetting<Float> range = new NumberSetting<>("Range", 4f, 1f, 5f).incremental(1f);

	private final ToggleableModule rusherElytraFly;
	private final NumberSetting<Float> rusherElytraFlyPitch;
	
	@SuppressWarnings("unchecked")
	public SmartBounceModule() {
		super("SmartBounce","Fix ebounce getting stuck on one block high obstacles", ModuleCategory.MOVEMENT);

		this.registerSettings(jumpPitch, fastPitch, range);

		this.rusherElytraFly = (ToggleableModule) RusherHackAPI.getModuleManager().getFeature("ElytraFly").get();
		this.rusherElytraFlyPitch = (NumberSetting<Float>) rusherElytraFly.getSetting("Bounce Settings").getSubSetting("PitchSpoof").getSubSetting("Pitch");
	}

	private float lastSetPitch = -1;

	@Override
	public void onDisable() {
		setPitch(fastPitch.getValue());
	}

	private void setPitch(float newPitch) {
		rusherElytraFlyPitch.setValue(newPitch);
	}

	@Subscribe
	private void onUpdate(EventUpdate event) {
		if (rusherElytraFly.isToggled()) {
			assert mc.player != null;
			assert mc.level != null;

			Vec3 eyePos = mc.player.position();
			Vec3 lookVec = mc.player.getLookAngle();
			Vec3 horizontalLook = new Vec3(lookVec.x, 0, lookVec.z).normalize();

			boolean blockAhead = false;
			for (int i = 1; i <= Math.round(range.getValue()); i++) {
				Vec3 checkPos = eyePos.add(horizontalLook.scale(i));
				BlockPos blockPos = BlockPos.containing(checkPos);
				if (!mc.level.getBlockState(blockPos).getCollisionShape(mc.level, blockPos).isEmpty()) {
					blockAhead = true;
					break;
				}
			}

			if (blockAhead && lastSetPitch != jumpPitch.getValue()) {
				lastSetPitch = jumpPitch.getValue();
				setPitch(jumpPitch.getValue());
			}

			if (!blockAhead && lastSetPitch != fastPitch.getValue()) {
				lastSetPitch = fastPitch.getValue();
				setPitch(fastPitch.getValue());
			}

		}
	}
}
