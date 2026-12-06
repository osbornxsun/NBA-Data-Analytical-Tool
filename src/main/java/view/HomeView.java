package view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.home.HomeViewModel;
import interface_adapter.navigation.NavigationController;

/**
 * Home page: a title plus one button per use case.
 * Buttons are added from AppBuilder with addNavigationButton(...), so HomeView
 * never depends on any other use case's classes (Open/Closed Principle).
 */
public class HomeView extends JPanel {
    private final HomeViewModel homeViewModel;
    private final JPanel buttonPanel = new JPanel();
    private NavigationController navigationController;

    public HomeView(HomeViewModel homeViewModel) {
        this.homeViewModel = homeViewModel;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        final JLabel title = new JLabel(HomeViewModel.TITLE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JLabel subtitle = new JLabel(HomeViewModel.SUBTITLE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(8));
        add(subtitle);
        add(Box.createVerticalStrut(20));
        add(buttonPanel);
    }

    public String getViewName() {
        return HomeViewModel.VIEW_NAME;
    }

    public void setNavigationController(NavigationController navigationController) {
        this.navigationController = navigationController;
    }

    /**
     * Adds a button that opens another screen.
     * @param label    text on the button, e.g. "Team Stats"
     * @param viewName the target view's VIEW_NAME, e.g. TeamStatsRepViewModel.VIEW_NAME
     */
    public void addNavigationButton(String label, String viewName) {
        final JButton button = new JButton(label);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(260, 40));
        button.addActionListener(event -> {
            if (navigationController != null) {
                navigationController.switchTo(viewName);
            }
        });
        buttonPanel.add(button);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.revalidate();
    }
}
