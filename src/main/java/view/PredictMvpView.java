package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import interface_adapter.predict_mvp.PredictMvpController;
import interface_adapter.predict_mvp.PredictMvpState;
import interface_adapter.predict_mvp.PredictMvpViewModel;
import interface_adapter.predict_mvp.PredictMvpViewModelListener;

/**
 * The View for the Predict MVP use case.
 * The user enters two team names and clicks Find MVP; the view shows the
 * next game between them and the predicted MVP.
 */
public class PredictMvpView extends JPanel implements PredictMvpViewModelListener {

    private final String viewName = PredictMvpViewModel.VIEW_NAME;
    private final PredictMvpViewModel viewModel;
    private PredictMvpController controller;

    private final JTextField team1Field = new JTextField(12);
    private final JTextField team2Field = new JTextField(12);
    private final JButton findButton = new JButton(PredictMvpViewModel.FIND_BUTTON_LABEL);

    private final JLabel titleLabel = new JLabel(PredictMvpViewModel.TITLE_LABEL);
    private final JLabel errorLabel = new JLabel(" ");
    private final JLabel matchupLabel = new JLabel(" ");
    private final JLabel mvpLabel = new JLabel(" ");
    private final JLabel statsLabel = new JLabel(" ");
    private final JLabel candidatesLabel = new JLabel(" ");

    /**
     * Creates the view and registers it as a listener on the view model.
     */
    public PredictMvpView(PredictMvpViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addListener(this);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildResultPanel(), BorderLayout.CENTER);

        findButton.addActionListener(e -> onFind());
        team1Field.addActionListener(e -> onFind());
        team2Field.addActionListener(e -> onFind());
    }

    private JPanel buildTopPanel() {
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Team 1:"));
        searchRow.add(team1Field);
        searchRow.add(new JLabel("Team 2:"));
        searchRow.add(team2Field);
        searchRow.add(findButton);

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        errorLabel.setForeground(Color.RED);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);
        searchRow.setAlignmentX(LEFT_ALIGNMENT);
        errorLabel.setAlignmentX(LEFT_ALIGNMENT);
        top.add(titleLabel);
        top.add(searchRow);
        top.add(errorLabel);
        return top;
    }

    private JPanel buildResultPanel() {
        mvpLabel.setFont(mvpLabel.getFont().deriveFont(Font.BOLD, 18f));

        JPanel result = new JPanel();
        result.setLayout(new BoxLayout(result, BoxLayout.Y_AXIS));
        for (JLabel label : new JLabel[] {matchupLabel, mvpLabel, statsLabel, candidatesLabel}) {
            label.setAlignmentX(LEFT_ALIGNMENT);
            label.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            result.add(label);
        }
        return result;
    }

    /** Reads the inputs and passes them to the controller. */
    private void onFind() {
        controller.execute(team1Field.getText().trim(), team2Field.getText().trim());
    }

    /**
     * Redraws the view from the current state.
     */
    @Override
    public void stateChanged() {
        PredictMvpState state = viewModel.getState();

        String error = state.getErrorMessage();
        errorLabel.setText(error == null ? " " : error);

        matchupLabel.setText(orBlank(state.getMatchupLine()));
        mvpLabel.setText(orBlank(state.getMvpLine()));
        statsLabel.setText(orBlank(state.getStatsLine()));
        candidatesLabel.setText(orBlank(state.getCandidatesLine()));
    }

    private static String orBlank(String text) {
        return text == null || text.isEmpty() ? " " : text;
    }

    public void setController(PredictMvpController controller) {
        this.controller = controller;
    }

    public String getViewName() {
        return viewName;
    }
}
