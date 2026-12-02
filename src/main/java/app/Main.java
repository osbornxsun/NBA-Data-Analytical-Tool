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
                .addPredictMvpView()
                .addComparePlayersView()
                .addMatchStatisticsView()
                // 2) then all use cases
                .addTeamStatsRepUseCase()
                .addPredictMatchUseCase()
                .addPredictMvpUseCase()
                .addComparePlayersUseCase()
                .addMatchStatisticsUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
