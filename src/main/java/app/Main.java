package app;

import javax.swing.JFrame;

/** Entry point: decides WHICH pieces go in; AppBuilder knows HOW to build them. */
public class Main {
    public static void main(String[] args) {
        final AppBuilder appBuilder = new AppBuilder();
        final JFrame application = appBuilder
                // 1) home page first, then all views
                .addHomeView()
                .addTeamStatsRepView()
                .addUseCase2View()
                .addUseCase3View()
                .addUseCase4View()
                .addUseCase5View()
                // 2) then all use cases
                .addTeamStatsRepUseCase()
                .addUseCase2UseCase()
                .addUseCase3UseCase()
                .addUseCase4UseCase()
                .addUseCase5UseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
