# NBA Data Analytical Tool

## Team Information

### Team Members
- Osborn Sun
- Shivanshu Rajeev
- Quinton Gao
- Lankai Yang
- Jiahong Zheng

---

## Project Description

### Domain

Sports analytics (NBA). The NBA Data Analytical Tool is a Java Swing desktop application that pulls
real NBA data from [API-NBA (api-sports.io)](https://api-sports.io/documentation/nba/v2) and lets
basketball fans look up team season statistics, predict match outcomes, predict the MVP of an
upcoming matchup, compare two players side by side, and review the box score of completed games.

The project is a CSC207 team project at the University of Toronto, built with **Clean
Architecture** and **SOLID** principles.

### Features

The app opens on a **home page** with one button per feature. Every feature page has a
**Back to Home** button.

| Feature | What it does |
|---------|--------------|
| **Team Statistics** | Enter a team name and season year to see that team's full season statistics (points, shooting splits, rebounds, assists, steals, blocks, turnovers, plus/minus, biggest lead, longest run, and more) in a table. |
| **Predict Match Outcome** | Enter a home team, an away team and a match date, choose which statistical factors the model should consider, and get each team's predicted win probability and expected point margin. Predictions are saved and the 10 most recent are shown, even after a restart. |
| **Predict Next Matchup MVP** | Enter two teams to find their next scheduled game, the top scorers on each side, and a predicted MVP with their points per game. |
| **Compare Players** | Enter two player names and a season to see both players' per-game averages on side-by-side cards, with the better value in each stat highlighted. |
| **Match Statistics** | Pick a team and season from drop-downs to list completed games (newest first), then select a game to view its box score. |

### Tech Stack

- **Language:** Java 17
- **UI:** Java Swing
- **Build tool:** Maven
- **HTTP:** `java.net.http.HttpClient` (OkHttp is also declared as a dependency)
- **JSON:** [org.json](https://github.com/stleary/JSON-java)
- **Testing:** JUnit 5 (Jupiter)
- **Style:** Checkstyle (CSC207 configuration in `mystyle.xml`)

---

## User Stories

### User Story 1: Team Season Summary (Osborn Sun)
As a basketball fan, I want to enter an NBA team's name and a season year so that I can see a
summary of that team's performance that season in a clean table.

### User Story 2: Match Outcome Prediction (Shivanshu Rajeev)
As a basketball fan, I want to enter the names of two competing teams and the date of their match
so that I can view each team's predicted probability of winning.

### User Story 3: Next Matchup MVP (Quinton Gao)
As a basketball fan, I want to enter the names of two competing teams so I can view the potential
MVP for their next matchup.

### User Story 4: Player Card Comparison (Lankai Yang)
As a basketball fan, I want to enter the names of two NBA players and a season year so that I can
see both players' season averages side by side on player cards, with the better value in each stat
highlighted.

### User Story 5: Match Statistics (Jiahong Zheng)
As a basketball fan, I want to select a completed NBA game and view both teams' statistics so that
I can compare their performances and understand the outcome of the match.

---

## Use Cases

All use cases share the same precondition: the application is running and `API_SPORTS_KEY` is
set to a valid key. On any API failure the user sees an error message instead of invalid data.

### Use Case 1: Search Team Season Statistics (Osborn Sun)

**Trigger:** The user clicks **Show Statistics** after entering a team name and a season year.

**Main success scenario:**
1. The user enters a team name and a season year.
2. The user clicks **Show Statistics**.
3. The system looks up the team in the API to get its team ID.
4. The system requests that team's statistics for the chosen season.
5. The system displays the statistics in a table.

### Use Case 2: Predict Match Outcome (Shivanshu Rajeev)

**Trigger:** The user clicks **Predict** after entering two team names, a match date and at least
one factor.

**Main success scenario:**
1. The user enters the home and away teams, selects the match date and ticks the factors to use.
2. The user clicks **Predict**.
3. The system works out the season from the date.
4. The system looks up both teams and retrieves their season statistics.
5. The system builds the prediction model from the selected factors and calculates the expected
   margin and each team's win probability.
6. The system saves the prediction to the history file.
7. The system displays both win probabilities, the margin, the model description and the 10 most
   recent predictions.

### Use Case 3: Predict Next Matchup MVP (Quinton Gao)

**Trigger:** The user clicks **Find MVP** after entering the names of two teams.

**Main success scenario:**
1. The user enters the names of two teams.
2. The user clicks **Find MVP**.
3. The system looks up both teams in the API to retrieve their team IDs.
4. The system finds the next scheduled regular-season game between the two teams.
5. The system retrieves the per-game player statistics for both teams for the season.
6. The system takes the top two scorers (points per game) from each team as candidates and picks
   one of the four as the predicted MVP.
7. The system displays the date of the next matchup, the predicted MVP's name, team, points per
   game and games played, and the list of candidates.

### Use Case 4: Compare Player Cards (Lankai Yang)

**Trigger:** The user clicks **Compare** after entering two player names and a season year.

**Main success scenario:**
1. The user enters the names of two players and a season year.
2. The user clicks **Compare**.
3. The system searches the API for each player to get the player ID (exact full-name match first,
   then a unique player whose name contains every word typed).
4. The system requests each player's game statistics for that season.
5. The system calculates each player's per-game averages (MIN, PTS, REB, AST, STL, BLK, TO, FG%,
   3P%, FT%).
6. The system creates a player card for each player and decides who leads in each stat.
7. The system displays the two cards side by side and highlights the leader in each stat.

### Use Case 5: View Match Statistics (Jiahong Zheng)

**Trigger:** The user clicks **Find Games** after selecting a team and a season.

**Main success scenario:**
1. The user selects an NBA team and a season year.
2. The system retrieves completed games involving the selected team for that season.
3. The system displays the completed games, newest first.
4. The user selects a game and clicks **View Statistics**.
5. The system retrieves the selected game's information and team statistics using its game ID.
6. The system displays the final score, quarter-by-quarter scores and both teams' statistics,
   including rebounds, assists, steals, blocks, turnovers and shooting percentages.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Osborn Sun | Search Team Season Stats (interactor, controller, presenter, and the Team Stats view with its results table) |
| Shivanshu Rajeev | Predict Match Outcome (interactor, controller, presenter, and the Match Prediction view displaying each team's predicted win probability) |
| Quinton Gao | Predict Next MVP (interactor, controller, presenter, and the MVP Prediction view displaying the next match's date and the potential MVP) |
| Lankai Yang | Compare Player Cards (interactor, controller, presenter, and the Player Card view showing two cards side by side with the leading stat highlighted) |
| Jiahong Zheng | View Match Statistics (interactor, controller, presenter, and the Match Statistics view displaying completed games, scores and team statistics) |

---

## Entities

### Entity 1 – SeasonTeam / SeasonTeamStats
Represents a team (ID, name, season) and its season totals and percentages.

### Entity 2 – MatchPrediction
Represents the predicted outcome of a match between two teams.

Attributes: home team, away team, match date, home win probability, model description.

### Entity 3 – Match prediction model (`entity.predictionDecorators`)
`MatchupModel`, `BaselineModel`, the factor decorators, `StatFactor` and `WinProbability`.

### Entity 4 – MvpCandidate
Represents a player's scoring average for the season.

Attributes: player ID, player name, team, points per game, games played.

### Entity 5 – MvpPrediction
Represents the upcoming game, the chosen MVP and the candidates.

### Entity 6 – Player / PlayerGameStats / PlayerSeasonAverages
A player's ID and full name, one game line, and the per-game averages for a season.

### Entity 7 – Stat
The comparable player stats (games played, minutes, points, rebounds, assists, steals, blocks,
turnovers, FG%, 3P%, FT%) and whether higher or lower is better. Drives the highlighting on the
player cards.

### Entity 8 – Game
Represents an NBA game: ID, date, status, home and away teams, scores.

### Entity 9 – BoxScore
Represents a completed game's scores (final and per quarter) and both teams' statistics.

---

## API Usage

**API Name:** API-NBA v2 (API-SPORTS)

**Documentation:** [https://api-sports.io/documentation/nba/v2](https://api-sports.io/documentation/nba/v2)

**How it is used in the program:**

Requests go to `https://v2.nba.api-sports.io`. The key is read from the `API_SPORTS_KEY`
environment variable (never committed to the repo) and sent in the `x-apisports-key` header.

All requests go through one shared `ApiGateway` (`ApiClient` wrapped in `CachingApiGateway`).
`ApiClient` uses a 15-second timeout, returns the response's `response` array, and turns HTTP
errors and API error objects (bad token, rate limit, plan limits, and so on) into a
`DataAccessException` that the use cases show to the user.

| Endpoint | Used by |
|----------|---------|
| `/teams?name=...`, `/teams?search=...` | Team lookup (Team Statistics, Predict Match, Predict MVP) |
| `/teams/statistics?id=...&season=...` | Team Statistics, Predict Match |
| `/games?h2h=<id1>-<id2>&season=...` | Predict MVP (next game between two teams) |
| `/players/statistics?team=...&season=...` | Predict MVP (player scoring averages) |
| `/players?search=...` | Compare Players (player lookup) |
| `/players/statistics?id=...&season=...` | Compare Players (player game lines) |
| `/games?team=...&season=...&league=standard` | Match Statistics (team's games) |
| `/games?id=...`, `/games/statistics?id=...` | Match Statistics (box score) |
## Design Diagrams

### UML Class Diagram

The program follows Clean Architecture: dependencies point inwards only. The diagram below shows
the Predict Match Outcome use case; the other four use cases follow the same structure.

```mermaid
classDiagram
    class PredictMatchView
    class PredictMatchController {
        +execute(homeTeam, awayTeam, matchDate, factors)
        +loadHistory()
    }
    class PredictMatchInputBoundary {
        <<interface>>
        +execute(PredictMatchInputData)
        +loadHistory()
    }
    class PredictMatchInteractor
    class PredictMatchOutputBoundary {
        <<interface>>
        +prepareSuccessView(PredictMatchOutputData)
        +prepareFailView(String)
        +prepareHistoryView(List~String~)
    }
    class PredictMatchPresenter
    class PredictMatchViewModel
    class PredictMatchDataAccessInterface {
        <<interface>>
        +getSeasonTeam(teamName, season) SeasonTeam
    }
    class PredictionHistoryDataAccessInterface {
        <<interface>>
        +save(MatchPrediction)
        +loadRecent(limit) List~MatchPrediction~
    }
    class ApiTeamDataAccessObject
    class FilePredictionHistoryDataAccessObject
    class ApiGateway {
        <<interface>>
        +get(path) JSONArray
    }
    class ApiClient
    class CachingApiGateway
    class MatchupModel {
        <<interface>>
        +predictMargin(home, away) double
        +describe() String
    }
    class BaselineModel
    class ModelDecorator {
        <<abstract>>
    }
    class StatFactor {
        <<enumeration>>
        +buildModel(selected) MatchupModel
    }

    PredictMatchView --> PredictMatchController
    PredictMatchView ..> PredictMatchViewModel : observes
    PredictMatchController --> PredictMatchInputBoundary
    PredictMatchInputBoundary <|.. PredictMatchInteractor
    PredictMatchInteractor --> PredictMatchOutputBoundary
    PredictMatchOutputBoundary <|.. PredictMatchPresenter
    PredictMatchPresenter --> PredictMatchViewModel
    PredictMatchInteractor --> PredictMatchDataAccessInterface
    PredictMatchInteractor --> PredictionHistoryDataAccessInterface
    PredictMatchDataAccessInterface <|.. ApiTeamDataAccessObject
    PredictionHistoryDataAccessInterface <|.. FilePredictionHistoryDataAccessObject
    ApiTeamDataAccessObject --> ApiGateway
    ApiGateway <|.. ApiClient
    ApiGateway <|.. CachingApiGateway
    CachingApiGateway o-- ApiGateway : wraps
    PredictMatchInteractor ..> StatFactor
    StatFactor ..> MatchupModel : builds
    MatchupModel <|.. BaselineModel
    MatchupModel <|.. ModelDecorator
    ModelDecorator o-- MatchupModel : wraps
```

### Sequence Diagrams

**Predict Match Outcome**

```mermaid
sequenceDiagram
    actor User
    participant View as PredictMatchView
    participant Controller as PredictMatchController
    participant Interactor as PredictMatchInteractor
    participant DAO as ApiTeamDataAccessObject
    participant History as FilePredictionHistoryDataAccessObject
    participant Presenter as PredictMatchPresenter
    participant VM as PredictMatchViewModel

    User->>View: Enter teams, date and factors, click Predict
    View->>Controller: execute(home, away, date, factors)
    Controller->>Interactor: execute(PredictMatchInputData)
    Interactor->>Interactor: validate input, work out season
    Interactor->>DAO: getSeasonTeam(home, season)
    Interactor->>DAO: getSeasonTeam(away, season)
    DAO-->>Interactor: SeasonTeam x2
    Interactor->>Interactor: StatFactor.buildModel(factors)<br/>margin -> WinProbability
    Interactor->>History: save(MatchPrediction)
    Interactor->>Presenter: prepareSuccessView(PredictMatchOutputData)
    Presenter->>VM: update state, fire property change
    VM-->>View: property change
    View-->>User: Win probabilities, margin, recent history
```

If validation fails, a team is not found or the API call fails, the interactor calls
`prepareFailView(message)` instead and the view shows the message.
