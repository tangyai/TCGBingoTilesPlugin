package com.bingotiles;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

// Not a unit test: this starts RuneLite with the plugin already loaded.
public class BingoTilesPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(BingoTilesPlugin.class);
		RuneLite.main(args);
	}
}
