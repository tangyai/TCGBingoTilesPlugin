package com.bingotiles;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.temporal.ChronoUnit;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.task.Schedule;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Slf4j
@PluginDescriptor(
	name = "Bingo Tiles",
	description = "Shows each bingo team's current tile in a side panel"
)
public class BingoTilesPlugin extends Plugin
{
	private static final String API_URL = "http://127.0.0.1:8080/team-statuses";
	private static final int SECONDS_BETWEEN_REFRESHES = 5;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private OkHttpClient httpClient;

	@Inject
	private Gson gson;

	private BingoTilesPanel panel;
	private NavigationButton sidebarButton;

	@Override
	protected void startUp()
	{
		panel = new BingoTilesPanel();

		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "icon.png");
		sidebarButton = NavigationButton.builder()
			.tooltip("Bingo Tiles")
			.icon(icon)
			.priority(5)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(sidebarButton);

		loadTiles();
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(sidebarButton);
	}

	@Schedule(period = SECONDS_BETWEEN_REFRESHES, unit = ChronoUnit.SECONDS)
	public void loadTiles()
	{
		Request request = new Request.Builder().url(API_URL).build();

		// enqueue() makes the request in the background, so the game never waits on the API.
		httpClient.newCall(request).enqueue(new Callback()
		{
			@Override
			public void onFailure(Call call, IOException error)
			{
				log.debug("Could not reach the bingo API", error);
				showMessage("Can't reach the bingo API. Is it running?");
			}

			@Override
			public void onResponse(Call call, Response response)
			{
				handleResponse(response);
			}
		});
	}

	private void handleResponse(Response response)
	{
		// Closes the response when the block ends, even if something goes wrong.
		try (response)
		{
			if (!response.isSuccessful())
			{
				showMessage("The bingo API returned an error (" + response.code() + ").");
				return;
			}

			String json = response.body().string();
			TeamStatusesResponse statuses = gson.fromJson(json, TeamStatusesResponse.class);
			SwingUtilities.invokeLater(() -> panel.showTeams(statuses.teams));
		}
		catch (IOException | JsonParseException error)
		{
			log.debug("Could not read the bingo API response", error);
			showMessage("Couldn't read the bingo API's response.");
		}
	}

	private void showMessage(String message)
	{
		SwingUtilities.invokeLater(() -> panel.showMessage(message));
	}
}
