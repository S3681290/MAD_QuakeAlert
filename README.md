# QuakeAlert

**Student name:** CHIMATA KARTHIK  
**Student number:** S3681290  
**Module:** CIS4034-N Mobile App Development  

## About the app

QuakeAlert is an Android app that helps people find information about recent earthquakes around the world. I chose this project because earthquake data is not always easy to understand, especially for someone who does not know much about earthquakes.

The app shows the place, magnitude, depth and time of each earthquake. Users can look at events on a map, filter the list and set alerts for earthquakes near their location. The app also includes safety tips and keeps recently downloaded records on the phone for offline viewing.

## Main features

- Splash screen when the app opens.
- Recent earthquake list with magnitude, place, depth and time.
- Refresh button and pull down to refresh the earthquake list.
- Filters for magnitude, time and distance from the user.
- Map with coloured markers for different earthquake magnitudes.
- Detail screen with more information about a selected earthquake.
- Optional location access to find nearby earthquakes.
- Adjustable earthquake alerts with notifications and vibration.
- Safety tips for before, during and after an earthquake.
- Offline access to previously saved earthquake records.
- Option to delete saved earthquake data and settings.
- Light and dark themes.

## What is needed to run the app

- Android Studio with its Gradle tools installed.
- Android SDK 35 for building the project.
- An Android phone or emulator running Android 8.0 (API 26) or above.
- Internet access to download dependencies and earthquake data.
- Google Play services for the location feature. An emulator with a Google Play system image is recommended.

The project is written in Kotlin and uses Gradle with Kotlin DSL. The original project settings use Kotlin 2.0.21, a minimum SDK of 26 and a target SDK of 34. The exact dependency settings are included in the source project.

## How to install and run

1. Extract the submitted ZIP file to a folder on the computer. Alternatively, download or clone the source from the GitHub repository linked below.
2. Open Android Studio and select **Open**.
3. If using the submission ZIP, open the Android Studio project inside the `Source` folder. Choose the folder that contains `settings.gradle.kts` and `gradlew`.
4. Wait for Android Studio to finish the Gradle sync. Install any missing Android SDK components if asked.
5. Open Device Manager and choose an Android emulator, or connect an Android phone with USB debugging enabled.
6. Select the `app` run configuration and press the green Run button.
7. The app should open on the selected device. Make sure the device has internet access when loading earthquake data for the first time.

To clone the project using Git:

```bash
git clone https://github.com/S3681290/MAD_QuakeAlert.git
```

## How to use QuakeAlert

The Quakes tab shows recent earthquake records, with the latest events at the top. Select the magnitude or time options to narrow down the results. Tap an earthquake card to see its full details.

The Map tab displays earthquake markers. Green represents small earthquakes below magnitude 3.0, orange represents medium earthquakes from 3.0 to 4.9, and red represents strong earthquakes of magnitude 5.0 or above.

The Alerts tab contains the location and notification settings. To use nearby alerts, allow approximate location access, allow notifications, turn on earthquake alerts and choose a minimum magnitude and distance. The test alert button can be used to check notifications.

The Safety tab gives general advice about what to do before, during and after an earthquake.

## Technologies and libraries

| Technology | Use in the app |
| --- | --- |
| Kotlin | Main programming language |
| Jetpack Compose and Material 3 | Screen layouts and design |
| Navigation Compose | Moving between screens |
| ViewModel | Managing screen data and selected filters |
| Retrofit and Gson | Downloading and reading earthquake data |
| Room and KSP | Saving earthquake records locally |
| SharedPreferences | Saving alert settings, approximate location and refresh time |
| osmdroid and OpenStreetMap | Displaying the map and earthquake markers |
| Google Play services location | Getting the approximate device location |
| WorkManager | Scheduling background earthquake checks |
| JUnit | Testing small parts of the application |

## Earthquake data

The app uses the free earthquake data feed provided by the United States Geological Survey (USGS).

Data feed: https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/all_day.geojson

The feed contains earthquakes recorded during the last 24 hours. The app keeps downloaded earthquake records for up to seven days, removing older records when refreshing. This means the last week filter depends on the records already collected and does not download a full week of historical data at once.

## Project structure

The main Kotlin files are in `app/src/main/java/com/example/quakealert/`.

```text
MAD_QuakeAlert/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/quakealert/
│       │   │   ├── MainActivity.kt
│       │   │   ├── alerts/
│       │   │   ├── data/
│       │   │   ├── navigation/
│       │   │   ├── screens/
│       │   │   ├── ui/theme/
│       │   │   └── viewmodel/
│       │   └── res/
│       └── test/
│           └── java/com/example/quakealert/
│               └── QuakeToolsTest.kt
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── gradlew.bat
```

The data package handles the earthquake feed, database and saved settings. The screens package contains the user interface. The viewmodel package connects the screen data with the repository, while the alerts package handles the background checks and notifications.

## Development process

I divided the project into five sprints to make the work easier to manage.

| Sprint | Main focus |
| --- | --- |
| 1 | Project setup, navigation and earthquake data retrieval |
| 2 | Recent earthquake list, Room database, refresh and offline use |
| 3 | Map, earthquake details and filters |
| 4 | Approximate location, nearby alerts and notifications |
| 5 | Safety guidance, privacy settings, splash screen, design improvements and testing |

GitHub is used for source code and version history. Trello is used for planning and tracking the sprint tasks. The sprint plans and reviews explain the development work in more detail.

## Testing the app

The project includes the `QuakeToolsTest.kt` file for unit testing. It covers magnitude categories, rounding location values, relative time and magnitude filtering.

To run these tests, open the test file in Android Studio, right click on the file and select **Run QuakeToolsTest**.

The following features can also be checked manually on the emulator or a real phone.

- Open the app and check that recent earthquake records appear.
- Change the filters and open an earthquake detail screen.
- Allow location and notifications, then send a test alert.
- Switch off the internet after downloading data and check the saved list.
- Open the safety tips and check the delete data option.
- Change the device theme and screen orientation.

A captured Android Studio build shows a successful Gradle build in 23 seconds. A successful build does not confirm that every unit test or device feature has passed. Run the tests on the device before relying on any of the results.

## Privacy and permissions

The app does not require a login or a user account. Approximate location is used to calculate the distance between the phone and an earthquake. The design keeps that location on the device instead of sending it to an application server. Users can choose whether to allow location access and notifications.

The app uses internet access to retrieve earthquake records and map tiles. The earthquake feed uses HTTPS. Saved earthquake records and settings can be removed from the Alerts tab using the Delete all data option.

## Known limitations

- Background earthquake checks are scheduled roughly every 15 minutes. Android may delay them further, so notifications are not immediate.
- Offline records may be out of date until the next successful refresh.
- The downloaded data can change when USGS updates an earthquake record.
- Nearby filters and alerts need a location reading. Permission alone does not guarantee that a location is available.
- At the time of taking the map screenshot, OpenStreetMap returned a 403 access error. Earthquake markers remained visible, but the background map tiles did not load. The map tile configuration needs attention.

QuakeAlert is an information app. It does not predict earthquakes and is not an official early warning system. Users should follow the advice of their local emergency services.

## Project links

- GitHub repository: https://github.com/S3681290/MAD_QuakeAlert
- Trello sprint board: https://trello.com/b/h8zvUlWn/quakealert-sprint-board
- USGS earthquake information: https://earthquake.usgs.gov/
- Map data: https://www.openstreetmap.org/

## Acknowledgements

The project uses earthquake records from the United States Geological Survey and map data from OpenStreetMap contributors. Android Studio and the libraries listed above supported the development of the application.

This app was developed as a student project for the Mobile App Development module.
