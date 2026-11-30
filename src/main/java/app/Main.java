package app;

import javax.swing.JFrame;

/** Entry point */
public class Main {
    public static void main(String[] args) {
        final AppBuilder appBuilder = new AppBuilder();
        final JFrame application = appBuilder
                // 1) home page first, then all views
                .addHomeView()
                .addTeamStatsRepView()
                .addPredictMatchView()
                .addUseCase3View()
                .addUseCase4View()
                .addUseCase5View()
                // 2) then all use cases
                .addTeamStatsRepUseCase()
                .addPredictMatchUseCase()
                .addUseCase3UseCase()
                .addUseCase4UseCase()
                .addUseCase5UseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
