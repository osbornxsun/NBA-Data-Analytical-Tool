package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

import interface_adapter.home.HomeViewModel;
import interface_adapter.navigation.NavigationController;

/**
 * Wraps any use-case view and adds a "Back to Home" button underneath it.
 * Use cases don't need to change their own views to get the button
 * (Open/Closed Principle); AppBuilder wraps each view when adding it.
 */
public class PageWithBackButton extends JPanel {
    public static final String BACK_BUTTON_LABEL = "Back to Home";

    public PageWithBackButton(JComponent page, NavigationController navigationController) {
        super(new BorderLayout());
        add(page, BorderLayout.CENTER);

        final JButton backButton = new JButton(BACK_BUTTON_LABEL);
        backButton.addActionListener(event -> navigationController.switchTo(HomeViewModel.VIEW_NAME));

        final JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonBar.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        buttonBar.add(backButton);
        add(buttonBar, BorderLayout.SOUTH);
    }
}
