# Amplitude Data Export & Extraction Tool

This project provides a modular Java tool to **export data from Amplitude**, **unzip the export**, and **process events into per-user JSON files**. The code is designed with **clean OOP principles**, **single responsibility**, and is **fully testable**.

---

## Project Structure

### 1. `BaseAPIHelper`

**Purpose:**
Base class providing HTTP request utilities and response validation for API clients.

**Key Features:**

* `getRequestSpecification()` – returns a `RequestSpecification` with base URL and authorization header.
* `assertResponseStatus(Response response, int expectedStatus)` – asserts the HTTP response code.

---

### 2. `AmplitudeAPIClient` extends `BaseAPIHelper`

**Purpose:**
Handles HTTP requests to the Amplitude Export API.

**Constructor:**

```
public AmplitudeAPIClient(String apiKey)
```

* `apiKey` – Authorization key for the Amplitude API.

**Key Methods:**

* `Response fetchExport(String startDate, String endDate)`

    * Makes an HTTP GET request to Amplitude for the given date range.
    * Returns the response.
    * Throws `AmplitudeExportException` if the request fails.

---

### 3. `FileSaver`

**Purpose:**
Saves an `InputStream` to a file on disk.

**Key Methods:**

* `void save(InputStream input, Path outputFile)`

    * Writes the contents of the input stream to `outputFile`, creating parent directories if necessary.
    * Throws `FileSaveException` on error.

---

### 4. `ZipExtractor`

**Purpose:**
Unzips a `.zip` file to a target directory.

**Key Methods:**

* `void unzip(Path zipFile, Path targetDir)`

    * Extracts all entries in `zipFile` to `targetDir`. Creates directories as needed.
    * Throws `ZipExtractionException` on error.

---

### 5. `AmplitudeExportService`

**Purpose:**
Orchestrates the workflow of exporting data from Amplitude, saving the ZIP, and unzipping it.

**Constructor:**

```
public AmplitudeExportService(AmplitudeAPIClient apiClient, FileSaver fileSaver, ZipExtractor zipExtractor)
```

**Key Methods:**

* `void exportData(String startDate, String endDate)`
  Performs the full workflow:

    1. Fetch export from Amplitude via `AmplitudeAPIClient`.
    2. Save the response ZIP using `FileSaver`.
    3. Extract ZIP contents with `ZipExtractor`.

---

### 6. `UserEvent`

**Purpose:**
POJO representing a filtered Amplitude event for a user.

**Fields:**

* `String eventType` – Event type.
* `int eventId` – Event ID.
* `String eventTime` – Timestamp of the event.

---

### 7. `GzFileReader`

**Purpose:**
Reads `.json.gz` files and converts JSON events into `UserEvent`s, grouped by `user_id`.

**Constructor:**

```
public GzFileReader(ObjectMapper mapper)
```

**Key Methods:**

* `Map<String, List<UserEvent>> readEvents(List<Path> gzFiles)`

    * Reads each `.json.gz` file, filters events by required fields, and groups them by `user_id`. Returns a map of `user_id` → list of events.

---

### 8. `UserEventWriter`

**Purpose:**
Writes grouped `UserEvent`s into per-user JSON files.

**Constructor:**

```
public UserEventWriter(ObjectMapper mapper)
```

**Key Methods:**

* `void writeEvents(Path outputDir, Map<String, List<UserEvent>> userEvents)`

    * Writes each user's events to a separate JSON file in `outputDir`. Creates directories as needed.

---

### 9. `AmplitudeExtractorService`

**Purpose:**
Orchestrates the workflow of reading `.json.gz` files and generating per-user JSON.

**Constructor:**

```
public AmplitudeExtractorService(ObjectMapper mapper)
```

**Key Methods:**

* `void extract(Path inputDir, Path outputDir)`

    1. Finds all `.json.gz` files in `inputDir`.
    2. Reads events using `GzFileReader`.
    3. Writes per-user JSON files using `UserEventWriter`.

---

### 10. `Main`

**Purpose:**
Entry point for the application. Performs full workflow: export → unzip → extract.

**Example Usage:**

```java
public static void main(String[] args) {
    String apiKey = "...";
    AmplitudeExportService exportService = new AmplitudeExportService(
            new AmplitudeAPIClient(apiKey),
            new FileSaver(),
            new ZipExtractor()
    );

    ObjectMapper mapper = new ObjectMapper();
    AmplitudeExtractorService extractorService = new AmplitudeExtractorService(mapper);

    // Export and unzip
    exportService.exportData("20250825T00", "20250827T00");

    // Process extracted files
    extractorService.extract(Paths.get("src/main/export/unzipped"),
                             Paths.get("src/main/export/users"));
}
```

---

### Workflow Diagram

```text
+---------------------+     +----------------+       +-------------------+
|  AmplitudeAPIClient | --> |   FileSaver    | -->   |   ZipExtractor    |
+---------------------+     +----------------+       +-------------------+
           |                         |                         |
           v                         v                         v
   Fetch export ZIP          Save ZIP to disk          Extract ZIP files

                           +--------------------------+
                           | AmplitudeExtractorService|
                           +--------------------------+
                                        |
                                        v
                            +------------------------+
                            |     GzFileReader       |
                            +------------------------+
                                        |
                                        v
                           Group events by user_id
                                        |
                                        v
                            +------------------------+
                            |   UserEventWriter      |
                            +------------------------+
                                        |
                                        v
                             Write per-user JSON files
```

---

### Key Design Highlights

* **Single Responsibility Principle (SRP):** Each class has one clear responsibility.
* **OOP & Testable:** Services and readers/writers are decoupled for easy unit testing.
* **Dependency Injection:** `ObjectMapper` and services are injected for flexibility.
* **Logger Usage:** Replaces `System.out.println` for production-grade logging.
* **Configurable Paths & API Keys:** Can be passed as parameters, no hardcoded secrets in methods.
