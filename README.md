# LeagueTracker

A tracker for your league games, added manually.

Purpose is to store data for players, display stats, calculate custom
scores for games and have them make better choices.


## Features

## 1. Games View

  Games tab displays the users games in a table. 
  
  ![Games View](src/main/java/fi/jyu/ohj2/ipetresx/league/Data/screenshots/gamestab.png)


Games include information about: game result, game duration, played role, user champion, kills, deaths and assists (KDA), bought items, enemy champion, game rating 
Users can: 
Add game. Edit game. Delete game. Open editing window by double-clicking a game.
 

--------------------------------------------------------------------------------------------------
## 2. Game Editing View

    The game editing window allows users to enter or modify information about a game. 


  ![Game Editing View](src/main/java/fi/jyu/ohj2/ipetresx/league/Data/screenshots/edittab.png)
         
The user can select: Their champion and enemy champion, 
a role, items. Kills, deaths and assists. Game duration and game result.
Champion and item selections can be searched using the search boxes.
The application also displays champion, role and item icons. 
The application checks the entered information before accepting it.
For example, it prevents missing required selections, negative KDA values and invalid game durations. The user can confirm the changes or exit without saving them. 

--------------------------------------------------------------------------------------------------
## 3. Statistics View

The Stats tab show user's performance.

  ![Statistics View](src/main/java/fi/jyu/ohj2/ipetresx/league/Data/screenshots/statstab.png)
    
It contains all time statistics and statistics for the five recent games. The statistics include: KDA, win rate, gold per minute, average game lenght. Role games, most played champions and most played classes.


## Running the Application

1. Clone or download the project repository.
2. Open the project in IntelliJ IDEA.
3. Make sure the project is configured with a compatible JDK.
4. Wait for Maven to load and download the required dependencies.
5. Locate the main application class and run its main method.