package com.bingotiles;

import java.awt.Color;
import java.awt.Font;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.DynamicGridLayout;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

class BingoTilesPanel extends PluginPanel
{
	private static final Color POINTS_COLOR = new Color(127, 209, 139);
	private static final int CARD_PADDING = 10;
	private static final int TEXT_WIDTH = PluginPanel.PANEL_WIDTH - (CARD_PADDING * 2);

	BingoTilesPanel()
	{
		showMessage("Loading tiles...");
	}

	void showTeams(List<TeamStatus> teams)
	{
		if (teams.isEmpty())
		{
			showMessage("No teams yet.");
			return;
		}

		removeAll();
		for (TeamStatus team : teams)
		{
			add(createTeamCard(team));
		}
		refresh();
	}

	void showMessage(String message)
	{
		removeAll();
		add(createText(message, FontManager.getRunescapeFont(), ColorScheme.LIGHT_GRAY_COLOR));
		refresh();
	}

	private JPanel createTeamCard(TeamStatus team)
	{
		Font normalFont = FontManager.getRunescapeFont();
		Font boldFont = FontManager.getRunescapeBoldFont();
		Color gray = ColorScheme.LIGHT_GRAY_COLOR;

		JPanel card = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
		card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		card.setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));

		card.add(createText(team.teamName, normalFont, gray));

		if (team.currentTileName == null)
		{
			card.add(createText("No active tile", boldFont, Color.WHITE));
		}
		else
		{
			String progress = team.currentCount + " / " + team.requiredCount;
			card.add(createText(team.currentTileName, boldFont, Color.WHITE));
			card.add(createText(progress, normalFont, gray));
		}

		card.add(createText(team.points + " points", boldFont, POINTS_COLOR));
		return card;
	}

	// A text area is used because a JLabel can't wrap long tile names.
	private JTextArea createText(String text, Font font, Color color)
	{
		JTextArea textArea = new JTextArea(text);
		textArea.setFont(font);
		textArea.setForeground(color);
		textArea.setLineWrap(true);
		textArea.setWrapStyleWord(true);
		textArea.setEditable(false);
		textArea.setFocusable(false);
		textArea.setOpaque(false);

		// Swing needs the width up front to work out how many lines the text takes.
		textArea.setSize(TEXT_WIDTH, Short.MAX_VALUE);
		return textArea;
	}

	private void refresh()
	{
		revalidate();
		repaint();
	}
}
