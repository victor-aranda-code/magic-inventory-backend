# MagicInventory Backend

The **MagicInventory Backend** is a state-of-the-art inventory management server built with **Java 21** and **Spring Boot 3.4.1**. It leverages the power of **Azure AI** to provide a "magical" experience, allowing users to manage their items with unprecedented ease through AI-powered automation and semantic search.

## ✨ Key Features

-   **AI-Powered Metadata Autocomplete**: Automatically extracts item names, categories, locations, and descriptions from images using **Azure OpenAI (GPT-4 Vision)**.
-   **Semantic Search**: High-performance search allowing users to find items using natural language or image similarity, powered by **Vector Embeddings**.
-   **Secure Authentication**: Robust security layer using **Spring Security** and **JWT (JSON Web Tokens)** for stateless session management.
-   **Flexible Storage**: Utilizes **MongoDB** for a schema-less, scalable database approach, perfect for storing diverse item metadata and custom attributes.
-   **CI/CD Ready**: Integrated with **GitHub Actions** for automated builds and **SonarQube/SonarCloud** for continuous code quality and security analysis.
-   **Coverage Tracking**: Full unit and integration testing reports generated with **JaCoCo**.

## 🛠️ Tech Stack

-   **Language**: Java 21
-   **Framework**: Spring Boot 3.4.1
-   **Database**: MongoDB (Atlas or Local)
-   **Security**: Spring Security + JJWT
-   **AI Services**: Azure OpenAI (GPT-4 Vision & Text Embeddings)
-   **Testing**: JUnit 5, Mockito, JaCoCo
-   **Build Tool**: Maven
-   **Containerization**: Docker

## 🚀 Getting Started

### Prerequisites

-   **JDK 21** or higher
-   **Maven 3.8+**
-   **MongoDB** instance (Local or Atlas)
-   **Azure OpenAI Service** account

### Environment Variables

To run the project, you need to configure the following environment variables:

| Variable | Description |
| :--- | :--- |
| `MONGODB_URI` | Your MongoDB connection string |
| `JWT_SECRET` | Secret key for JWT signing |
| `OPENAI_API_KEY` | Your Azure OpenAI API Key |
| `AZURE_ENDPOINT` | Your Azure OpenAI Service endpoint |
| `AZURE_DEPLOYMENT_NAME` | Deployment name for the Vision model (e.g., GPT-4) |
| `AZURE_OPENAI_EMBEDDING_DEPLOYMENT_NAME` | Deployment name for the Embeddings model |

### Running Locally

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/victor-aranda-code/magic-inventory-backend
    cd magic-inventory-backend
    ```

2.  **Install dependencies**:
    ```bash
    ./mvnw clean install
    ```

3.  **Run the application**:
    ```bash
    ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
    ```

The server will start on [http://localhost:8080](http://localhost:8080).

## 🧪 Testing & Quality

### Run Tests
```bash
./mvnw test
```

### Coverage Report
Generate the JaCoCo coverage report:
```bash
./mvnw verify
```
The report will be available at `target/site/jacoco/index.html`.

### Code Analysis
This project uses **SonarCloud** for quality gates. You can run a local analysis if you have the token:
```bash
./mvnw sonar:sonar -Dsonar.token=YOUR_TOKEN
```

## 🐳 Docker Support

Build the Docker image:
```bash
docker build -t magic-inventory-backend .
```

## ☸️ Deployment

> [!NOTE]
> The infrastructure orchestration, including **Kubernetes** manifests (`deployment.yml`) and **Docker Compose** configuration, is managed within the [frontend project repository](https://github.com/victor-aranda-code/magic-inventory-frontend).

## 📡 API Endpoints (Highlights)

-   `POST /api/v1/auth/login` - Authenticate and receive a JWT.
-   `POST /api/v1/ai/autocomplete` - Upload an image to get AI-generated metadata.
-   `POST /api/v1/ai/search` - Semantic search using text or image queries.
-   `GET /api/v1/inventory` - List user items.

---

## 📝 Future Improvements (TODO)

- [ ] **HTTPS Support**: Currently, the server runs on HTTP. SSL/TLS configuration is needed for production environments.
- [ ] **Enhanced Rate Limiting**: Implement API rate limiting to protect AI endpoints.
- [ ] **Advanced Vector Search**: Optimize semantic search performance for larger datasets.

---

## 📄 License

This project is licensed under the **MIT License**.

## 🤖 AI Disclosure

Parts of the code and documentation in this project were generated or assisted by **Artificial Intelligence**.

