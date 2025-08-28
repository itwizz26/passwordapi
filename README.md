![Alt text](warp-logo.svg "Warp Dev")

# PasswordAPI

PasswordAPI is a Java 17/Maven console application that demonstrates brute-force dictionary attacks using HTTP Basic Authentication.
It generates a password dictionary, attempts authentication against the Warp Recruitment API, and uploads a zipped submission once the correct password is found.

⚠️ Disclaimer: This project is built only for the Warp Recruitment Challenge.
It should not be used against any other system without explicit permission.

## Features

- Generates a dictionary of password permutations
- Brute-force authentication attempts against an API (/api/authenticate)
- Uses HTTP Basic Authentication with username John
- Retrieves a temporary upload URL upon success
- Builds and uploads a ZIP file containing CV, dictionary, and source code
- Rate-limit handling (1 request / 5 minutes, with penalties)
- Includes unit tests with JUnit

## Requirements

- Java 17 (or higher)
- Maven 3.8+

## Project Structure
```
PasswordAPI/
 ├── src/
 │   ├── main/java/com/passwordapi/
 │   │   ├── PasswordApi.java        # Entry point
 │   │   ├── Authenticator.java      # Handles brute-force authentication
 │   │   ├── GenerateDictionary.java # Generates dictionary file
 │   │   ├── SubmissionBuilder.java  # Builds ZIP submission
 │   │   └── Uploader.java           # Handles uploads
 │   └── test/java/com/passwordapi/
 │       ├── BaseApiTest.java
 │       ├── AuthenticatorTest.java
 │       ├── GenerateDictionaryTest.java
 │       └── UploaderTest.java
 ├── pom.xml                        # Maven settings file
 └── README.md                      # Documentation
 ```

## Build

Compile the project with Maven:
```
mvn clean package
```

## Run

Run the application with:
```
mvn exec:java -Dexec.mainClass="com.passwordapi.PasswordApi"
```

Or if you prefer running the JAR:

```
java -cp target/PasswordAPI-1.0-SNAPSHOT.jar com.passwordapi.PasswordApi
```

## Tests

Run all tests with:

```
mvn test
```

## Usage Flow

1. The dictionary file is generated (dict.txt).
2. Authentication is attempted for each password:
    ```
    GET /api/authenticate
    Authorization: Basic base64(John:password)
    ```

3. On success (HTTP 200), the response body contains a temporary upload URL.
4. The CV + dictionary + source code are zipped.
5. The ZIP is uploaded to the given temporary URL.

## Example Output

When running the application, you’ll see logs like this:

```
Password REST API!
Dictionary file generated at: dict.txt

1. Failed with password: password Status: 401
2. Failed with password: p@ssword Status: 401
3. Failed with password: passw0rd Status: 401
4. Failed with password: pa55word Status: 401
...
42. Password found: p@55w0rd
Temporary URL: http://recruitment.warpdevelopment.co.za/temp/abc123xyz

📦 Building submission ZIP...
✅ Submission.zip created successfully.

📤 Uploading submission.zip to: http://recruitment.warpdevelopment.co.za/temp/abc123xyz
✅ Upload successful!
```

If you exceed the upload rate limit:
```
429 Too Many Requests - Please wait 5 minutes before retrying.
Penalty applied: 15 minutes
```

## Rate Limiting Notes

- The upload endpoint allows 1 request every 5 minutes.
- If rate limit is exceeded, you’ll receive HTTP 429 with penalty info.
- Each failed attempt after a rate limit hit adds 15 minutes penalty.

## Author

[Tankiso Daniel Mathebula](https://github.com/itwizz26)

Senior Software Engineer | AI & Backend Development

[MIT](https://choosealicense.com/licenses/mit/) | &copy; 2025