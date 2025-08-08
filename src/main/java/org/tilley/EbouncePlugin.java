package org.tilley;

import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.plugin.Plugin;

public class EbouncePlugin extends Plugin {
	
	@Override
	public void onLoad() {
		
		this.getLogger().info("Loaded SmartBounce plugin!");

		final SmartBounceModule SmartBounceModule = new SmartBounceModule();
		RusherHackAPI.getModuleManager().registerFeature(SmartBounceModule);

		final SmartBoostModule SmartBoostModule = new SmartBoostModule();
		RusherHackAPI.getModuleManager().registerFeature(SmartBoostModule);


	}

	@Override
	public void onUnload() {
		this.getLogger().info("SmartBounce plugin unloaded!");
	}
	
}