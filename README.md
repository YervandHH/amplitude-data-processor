# Amplitude Data Processor

## 📖 Overview

The **Amplitude Data Processor** is a Java-based application for retrieving, extracting, processing, and filtering user event data exported from [Amplitude](https://amplitude.com). It is designed to:

* Download Amplitude exports via their APIs.
* Extract compressed `.zip` and `.gz` archives.
* Parse JSON-formatted Amplitude event data.
* Filter events and user properties based on configurable selectors.
* Save processed data back to disk in structured JSON format.
* Provide utility services for configuration management, file handling, and encryption.

This project is especially useful for teams who want to automate the retrieval and transformation of Amplitude analytics data into a format more suitable for downstream analysis or ingestion into other systems.

---

## ⚙️ Setup & Usage

### 1. Prerequisites

* Java 17 or later
* Maven 3.x
* Amplitude API key (set as environment variable)

### 2. Configuration

Configurations are managed via the `Configuration` class. Key aspects include:

* API keys (loaded from environment variables, optionally encrypted).
* Input/output directories.
* Custom filtering JSONs.

Set environment variables before running:

---

## 📂 Project Structure

```
amplitude-data-processor/
 ├── src/main/java/ai/podcastle/
 │   ├── App.java                   # Entry point
 │   ├── configuration/             # Config & secrets
 │   ├── io/                        # File handling & processing
 │   ├── model/                     # Data models
 │   ├── api/                       # API clients
 │   └── service/                   # Business logic
```

---

## 🧩 Classes & Methods

### `App.java`

* **Purpose**: The application entry point. Orchestrates the workflow by calling services.
* **Main Flow**:

    1. Loads configuration.
    2. Uses `AmplitudeExtractorService` to fetch/export data.
    3. Extracts and processes files.
    4. Saves results.

---

### Configuration Layer

#### `Configuration.java`

* Loads and manages environment-based configurations.
* Provides access to:

    * API keys
    * Directory paths (input/output/temp)
    * Custom filters

#### `CryptoUtil.java`

* **Encrypt(String data, String secret)** → Returns encrypted string.
* **Decrypt(String data, String secret)** → Returns decrypted string.
* Uses AES encryption.
* Recommended to store the secret in environment variables, not hardcoded.

#### `PathConstants.java`

* Centralizes filesystem path constants for input, output, and temp directories.

---

### File & IO Layer

#### `DirectoryManager.java`

* Ensures directories exist (creates if missing).
* Provides cleanup utilities.

#### `FileSaver.java`

* Saves processed JSON to disk.
* Handles overwriting or versioning of existing files.

#### `ZipExtractor.java`

* Extracts `.zip` archives into directories.
* Used after API export download.

#### `GzFileReader.java`

* Reads `.gz` files containing JSON arrays of events.
* Returns parsed `UserEvent` objects using Jackson.

#### `UserEventWriter.java`

* Writes filtered user events back to `.json` format.

#### `UserEventFilterer.java`

* Filters events based on `EventAndPropertySelector`.
* Example: keep only subscription or cancel events.

---

### Models

#### `UserEvent.java`

* POJO representing a single Amplitude user event.
* Contains fields like `eventType`, `userId`, `timestamp`, etc.

#### `EventAndPropertySelector.java`

* Defines rules for selecting/filtering events and properties.
* Example JSON config:

```json
{
  "events": ["subscription_start", "subscription_cancel"],
  "properties": ["plan", "region"]
}
```

---

### API Layer

#### `AmplitudeAPIClient.java`

* Handles communication with Amplitude APIs.
* **downloadExport(String apiKey, String dateRange)** → Downloads zipped export files.

#### `BaseAPIHelper.java`

* Provides low-level HTTP helpers (headers, authentication, retries).

---

### Services

#### `AmplitudeExtractorService.java`

* Orchestrates downloading, extracting, and preparing Amplitude data.
* Uses `AmplitudeAPIClient` + `ZipExtractor`.

#### `AmplitudeExportService.java`

* Focused on parsing and exporting events into filtered datasets.
* Uses `GzFileReader`, `UserEventFilterer`, `UserEventWriter`.

---

## 🔐 Secrets & Security

* API keys should be stored in environment variables.
* If sensitive data is saved locally, use `CryptoUtil` to encrypt it.
* Never commit secrets into version control.

---

## 🚀 Extending the Project

* Add new filters by extending `UserEventFilterer`.
* Support new output formats by extending `UserEventWriter`.
* Plug in new data sources by creating new API clients similar to `AmplitudeAPIClient`.

---

## ✅ Example Workflow

1. Run the app.
2. It downloads Amplitude export for given date range.
3. Extracts `.zip` and `.gz` files.
4. Reads JSON events from `.gz` files into `UserEvent` objects.
5. Filter events (e.g. only cancellations).
6. Saves results as `filtered_events.json`.

---

## 📜 License

MIT License (adapt if you have another).
