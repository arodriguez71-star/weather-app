# Weather App

A simple Java console weather app. Type a city and see the current temperature, conditions and wind.

Uses the free [Open-Meteo API](https://open-meteo.com/). No API key and no extra libraries are needed. You only need **Java 11 or newer**.

## Example

```
=== Weather App ===

Enter a city (or 'quit'): Seattle
Seattle, Washington
  Temperature: 45°F
  Conditions:  Light rain
  Wind:        7 mph
```

## Running it

**In your IDE (IntelliJ / VS Code / Eclipse):** open the project folder, open `src/Main.java`, and click Run.

**From the terminal** (inside the project folder):
```bash
javac -d out src/*.java
java -cp out Main
```

## Files

| File | What it does |
|------|--------------|
| `src/Main.java` | Starts the program, reads input, prints results |
| `src/WeatherService.java` | Calls the weather API and reads the response |
| `src/Weather.java` | Data class holding one location's weather |
| `src/WeatherCodes.java` | Turns weather codes (like 61) into words ("Light rain") |

## How to contribute (team workflow)

**First time only:**
```bash
git clone <repo-url>
cd weather-app
```

**Every time you work on something:**
```bash
git checkout main
git pull                          # get everyone's latest changes
git checkout -b your-feature-name # make your own branch
# ...edit files, run and test...
git add .
git commit -m "Describe what you changed"
git push -u origin your-feature-name
```

Then go to the repo on GitHub and click **Compare & pull request**. A teammate reviews it and merges it into `main`.

**Rules:** don't push directly to `main`, and always `git pull` before you start new work.

## Ideas for features

- 5-day forecast
- Celsius/Fahrenheit option
- Humidity and "feels like" temperature
- Save recent searches
- A GUI with Swing or JavaFX
- Unit tests with JUnit