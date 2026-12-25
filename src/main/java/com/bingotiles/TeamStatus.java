package com.bingotiles;

import com.google.gson.annotations.SerializedName;

class TeamStatus
{
	@SerializedName("team_name")
	String teamName;

	int points;

	// Null before the game has been started.
	@SerializedName("current_tile_name")
	String currentTileName;

	@SerializedName("current_count")
	int currentCount;

	@SerializedName("required_count")
	int requiredCount;
}
