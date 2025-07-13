Top 10 Word Occurrences

This Java application reads a text, CSV, or JSON file, counts word frequencies, and displays the top 10 most frequent words. It supports both command-line (CLI) and REST API interfaces. Files are read in chunks, and processing is done using multithreading with progress tracking and resumability.

⸻

Features
•	Supports .txt, .csv, .json file formats
•	Chunk-based file reading
•	Multithreaded processing (configurable thread pool)
•	Progress log to allow resume on interruption
•	SLF4J logging
•	JUnit tests with good coverage
•	Dual interface: CLI + REST API

⸻

Project Structure

src/main/java/com/supriya/topten/top_ten_occurrences
├── cli                     # CLI runner class
├── controller              # REST controller
├── core                   # WordCountCoordinator
├── filetype               # Format-specific readers + factory
├── model                  # WordCountResult class
├── service                # Service interface
├── service/impl           # WordCountServiceImpl
├── util                   # ChunkProcessor, ProgressManager


⸻

How to Run (CLI)

Compile

mvn clean package

Run

java -cp target/classes com.supriya.topten.top_ten_occurrences.cli.WordCountCommandLineRunner <file> [chunkSize] [threadCount]

Example:

java -cp target/classes com.supriya.topten.top_ten_occurrences.cli.WordCountCommandLineRunner tempest.txt 500 4

Alternatively, use the provided script:

chmod +x run.sh
./run.sh tempest.csv 400 4


⸻

REST API

Start the Spring Boot application:

mvn spring-boot:run

Endpoint: /api/wordcount

Example GET Request:

GET http://localhost:8080/api/wordcount?file=tempest.txt&linesPerChunk=500&threadPoolSize=4&fresh=true

Optional Parameters:

Param	Description
file	File name/path
linesPerChunk	Number of lines per chunk (default: 500)
threadPoolSize	Number of threads (default: 4)
fresh	Delete existing progress log (true/false)

Reset Progress Log

DELETE /api/wordcount/reset?file=progress_tempest.txt.log


⸻

Testing

Run All Tests

mvn test

Includes:
•	Unit tests for ChunkProcessor, ChunkProgressManager
•	Format detection via FileReaderFactory
•	Service-level integration test

⸻

File Format Handling
•	.txt: plain text lines
•	.csv: comma-separated, reads column 0 by default
•	.json: array of strings or { "lines": ["..."] }

⸻

Tech Stack
•	Java 21
•	Spring Boot
•	Maven
•	Lombok
•	JUnit 5
•	SLF4J (logging)
•	Jackson (JSON parsing)

⸻

Notes
•	Progress files are named progress_<filename>.log and reused for REST; CLI deletes them on each run.
•	Multipart upload is not implemented to keep the focus on logic and performance.

⸻

Author

Supriya Prasanth
GitHub: supriya-prasanth