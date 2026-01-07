# Scorely-API

Scorely is a comprehensive esports management and notification platform built with Spring Boot and JHipster. It provides tools for tracking esports matches, managing teams and players, and delivering real-time notifications to users through Firebase Cloud Messaging (FCM).

## Key Features

- **Esports Management**: Manage matches, brackets, teams, players, and news.
- **Engagement Tools**: User predictions and achievements system.
- **Real-time Notifications**: Integrated with Firebase Cloud Messaging (FCM) for instant updates.
- **API First**: Documented with OpenAPI/Swagger for easy integration.

## Configuration

### Firebase Setup

To enable notifications, you must configure Firebase:

1.  **Service Account**: Obtain a Firebase service account private key JSON file from the [Firebase Console](https://console.firebase.google.com/).
2.  **Configuration Path**: Place the JSON file in `src/main/resources/config/` (e.g., `escore-firebase-adminsdk.json`).
3.  **Application Properties**: Update `src/main/resources/config/application.yml` (or your profile-specific config) to point to this file:

    ```yaml
    app:
      firebase-configuration-file: 'config/your-firebase-adminsdk-file.json'
    ```

### Database

By default, the application is configured to use a development database. For production, ensure you configure the datasource properties in `src/main/resources/config/application-prod.yml`.

## Development

To start the application in the `dev` profile, run:

```bash
./mvnw
```

### API Documentation

When running in `dev` profile, Swagger UI is available at:
[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Testing

Run the following command to execute the tests:

```bash
./mvnw verify
```

## Building for Production

To build an optimized production JAR:

```bash
./mvnw -Pprod clean verify
```

The resulting JAR will be in the `target/` directory. You can run it with:

```bash
java -jar target/*.jar
```

## Docker Support

You can start the required infrastructure (like the database) using Docker Compose:

```bash
docker compose -f src/main/docker/services.yml up -d
```

To build a Docker image of the application:

```bash
./mvnw -Pprod verify jib:dockerBuild
```
